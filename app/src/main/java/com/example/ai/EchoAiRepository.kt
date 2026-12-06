package com.example.ai

import android.util.Log
import com.example.data.SeedTeamRadarItem
import com.example.model.ChatMessage
import com.example.model.ClassifiedDocumentDraft
import com.example.model.DifferentiationRow
import com.example.model.DifferentiationTable
import com.example.model.EchoCitation
import com.example.model.EmployeeSimilarityInsight
import com.example.model.MemoryCategory
import com.example.model.MemoryDocument
import com.example.model.ProjectAnalysisResult
import com.example.model.ProvisionedEmployeeResult
import com.example.model.RadarSeverity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.abs

private const val TAG = "EchoAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class EchoAiRepository {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "similarityPercent" to Schema.integer(description = "0 to 100 similarity score against past organizational memory"),
            "matchedSourceTitle" to Schema.string(description = "Source filename of the strongest matching past document"),
            "matchedPageRef" to Schema.string(description = "Page or section reference of the strongest match"),
            "pastMistakes" to Schema.array(
                items = Schema.string(),
                description = "Concrete mistakes made in past projects or incidents that apply here"
            ),
            "sharedCrossTeam" to Schema.boolean(description = "True if multiple teams encountered this exact problem"),
            "sharedTeamsLabel" to Schema.string(description = "Names of teams affected or 'Single Team'"),
            "policyConflictDetected" to Schema.boolean(description = "True if the input violates any company security or data retention policy"),
            "policyConflictReason" to Schema.string(description = "Clear explanation of the policy conflict or empty string if none"),
            "bestRecommendedApproach" to Schema.string(description = "Actionable engineering recommendation synthesized from past successes")
        )
    )

    private val radarSchema = Schema.obj(
        properties = mapOf(
            "radars" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "teamName" to Schema.string(),
                        "conversationSummary" to Schema.string(),
                        "sharedProblemTitle" to Schema.string(),
                        "severity" to Schema.enumeration(listOf("HIGH", "MEDIUM", "LOW")),
                        "affectedTeams" to Schema.array(items = Schema.string()),
                        "recommendedFix" to Schema.string(),
                        "progressPercent" to Schema.integer(description = "Estimated progress percentage 0 to 100")
                    )
                )
            )
        )
    )

    private val rosterSchema = Schema.obj(
        properties = mapOf(
            "employees" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "fullName" to Schema.string(description = "Employee full name"),
                        "email" to Schema.string(description = "Employee corporate email address"),
                        "passkey" to Schema.string(description = "Extracted or generated 6-12 char access passkey"),
                        "teamName" to Schema.string(description = "Team or department name"),
                        "roleTitle" to Schema.string(description = "Job title or role")
                    )
                )
            )
        )
    )

    private val documentClassifierSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Concise descriptive document title"),
            "category" to Schema.enumeration(listOf("PROJECT", "DISCUSSION", "SOLVED_PROBLEM", "BUG", "POLICY")),
            "summary" to Schema.string(description = "2-sentence summary of the file and its technical takeaway"),
            "pastMistakes" to Schema.array(items = Schema.string()),
            "teamName" to Schema.string(description = "Owning team name"),
            "sharedCrossTeam" to Schema.boolean(description = "True if relevant across multiple teams")
        )
    )

    private val employeeSimilaritySchema = Schema.obj(
        properties = mapOf(
            "hasRelevantMatch" to Schema.boolean(description = "True ONLY if a library file directly relates to the query or uploaded content"),
            "similarityPercent" to Schema.integer(description = "0 to 100 similarity score against the strongest directly matching portal file (0 if unrelated)"),
            "matchedFileName" to Schema.string(description = "Exact sourceFileName of the strongest directly matching document, or 'No direct match'"),
            "matchedPageRef" to Schema.string(description = "Page or section ref of the matching document, or '-'"),
            "matchedTeamName" to Schema.string(description = "Team that authored the matched document, or 'None'"),
            "solvedByAnotherTeam" to Schema.boolean(description = "True ONLY if another team solved or documented this exact problem (similarity >= 45)"),
            "crossTeamSummary" to Schema.string(description = "Concise 1-sentence summary referencing ONLY the directly matching team/file"),
            "insightsAndPastNotes" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 strictly relevant technical takeaways or past mistakes from the matched file ONLY (no unrelated docs)"
            ),
            "isComparison" to Schema.boolean(description = "True whenever the user asks to compare, differentiate, evaluate vs/against, or uploaded a file to compare"),
            "differentiationTable" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(description = "Short title describing what is being compared"),
                    "leftColumnHeader" to Schema.string(description = "Label for the first item / uploaded file / Option A"),
                    "rightColumnHeader" to Schema.string(description = "Label for the second item / matched file / Option B"),
                    "rows" to Schema.array(
                        items = Schema.obj(
                            properties = mapOf(
                                "aspect" to Schema.string(description = "Criterion or dimension compared (e.g., Root Cause, Latency, Security, Fix)"),
                                "currentOrUploadedValue" to Schema.string(description = "Concise value or behavior for the left column"),
                                "referenceMemoryValue" to Schema.string(description = "Concise value or behavior for the right column"),
                                "verdict" to Schema.string(description = "Short status tag: Match, Different, Better, Gap, or Conflict")
                            )
                        )
                    )
                ),
                description = "Structured side-by-side differentiation table (required with 4-6 crisp rows when isComparison is true)"
            )
        ),
        optionalProperties = listOf("differentiationTable")
    )

    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryAnalysisModel by lazy { createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, analysisSchema) }
    private val fallbackAnalysisModel by lazy { createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, analysisSchema) }

    private val primaryRadarModel by lazy { createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, radarSchema) }
    private val fallbackRadarModel by lazy { createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, radarSchema) }

    private val primaryRosterModel by lazy { createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, rosterSchema) }
    private val fallbackRosterModel by lazy { createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, rosterSchema) }

    private val primaryClassifierModel by lazy { createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, documentClassifierSchema) }
    private val fallbackClassifierModel by lazy { createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, documentClassifierSchema) }

    private val primarySimilarityModel by lazy { createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, employeeSimilaritySchema) }
    private val fallbackSimilarityModel by lazy { createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, employeeSimilaritySchema) }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Project Echo, an intelligent organizational & engineering AI assistant. " +
                        "Respond warmly to greetings and immediately give the best, clearest, most accurate solution to whatever the user writes. " +
                        "When matching Library files are provided, base your answer strictly on the directly relevant files and cite them inline as [sourceFileName · pageRef]. " +
                        "NEVER mention, list, or cite unrelated files, unrelated teams, or unrelated incidents. " +
                        "When no Library file matches (or the Library is empty), deliver the best, accurate, actionable solution directly from expert knowledge. " +
                        "If comparing two options or files, provide a concise direct verdict and recommended choice (do NOT draw large ASCII/markdown tables in prose because a structured Differentiation Table card is rendered in the UI)."
                )
            }
        )

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildKnowledgeContext(documents: List<MemoryDocument>): String {
        if (documents.isEmpty()) {
            return "No directly matching organizational documents were found for this specific query."
        }
        return documents.take(12).joinToString(separator = "\n---\n") { doc ->
            buildString {
                append("SOURCE: [${doc.sourceFileName} · ${doc.pageRef}]\n")
                append("TITLE: ${doc.title}\n")
                append("CATEGORY: ${doc.resolvedCategory.label} | TEAM: ${doc.teamName} | CROSS_TEAM: ${doc.sharedCrossTeam}\n")
                append("SUMMARY: ${doc.summary}\n")
                if (doc.pastMistakes.isNotEmpty()) {
                    append("PAST_MISTAKES: ${doc.pastMistakes.joinToString("; ")}\n")
                }
                append("CONTENT: ${doc.content.take(1800)}")
            }
        }
    }

    fun isComparisonIntent(queryText: String): Boolean {
        val lower = queryText.lowercase()
        val signals = listOf(
            "compare", "comparison", "differ", "difference", "different",
            "differentiation", "versus", " vs ", "contrast", "uploaded file",
            "against existing", "against company", "check against", "similarities",
            "pros and cons", "table"
        )
        return signals.any { it in lower }
    }

    private fun selectRelevantDocuments(
        queryText: String,
        documents: List<MemoryDocument>
    ): List<MemoryDocument> {
        if (documents.isEmpty()) return emptyList()
        val lowerQuery = queryText.lowercase()

        val broadOverviewSignals = listOf(
            "summarize problems solved by other teams",
            "show key past architecture decisions",
            "all teams",
            "all files",
            "company overview",
            "list all"
        )
        if (broadOverviewSignals.any { it in lowerQuery }) {
            return documents.take(6)
        }

        val stopWords = setOf(
            "the", "and", "for", "with", "this", "that", "from", "have", "what",
            "how", "why", "who", "when", "where", "are", "was", "were", "can",
            "could", "should", "would", "our", "your", "their", "about", "give",
            "show", "tell", "find", "please", "into", "onto", "over", "under",
            "team", "teams", "file", "files", "document", "documents", "company",
            "memory", "portal", "compare", "between", "difference", "different",
            "differentiation", "uploaded", "existing", "using", "problem", "problems",
            "solved", "solution", "accurate", "related", "similarity", "report",
            "summarize", "details", "another", "against", "same", "similar", "check"
        )

        val tokens = Regex("[a-z0-9]{3,}")
            .findAll(lowerQuery)
            .map { it.value }
            .filter { it !in stopWords }
            .distinct()
            .toList()

        if (tokens.isEmpty()) return emptyList()

        val scored = documents.map { doc ->
            val titleLower = doc.title.lowercase()
            val fileLower = doc.sourceFileName.lowercase()
            val teamLower = doc.teamName.lowercase()
            val summaryLower = doc.summary.lowercase()
            val mistakesLower = doc.pastMistakes.joinToString(" ").lowercase()
            val contentLower = doc.content.lowercase()

            var score = 0
            if (fileLower.isNotBlank() && lowerQuery.contains(fileLower)) {
                score += 20
            }
            if (titleLower.isNotBlank() && lowerQuery.contains(titleLower)) {
                score += 15
            }
            for (tok in tokens) {
                if (fileLower.contains(tok)) score += 6
                if (titleLower.contains(tok)) score += 5
                if (teamLower.contains(tok)) score += 3
                if (summaryLower.contains(tok)) score += 4
                if (mistakesLower.contains(tok)) score += 3
                if (contentLower.contains(tok)) score += 2
            }
            doc to score
        }.sortedByDescending { it.second }

        val maxScore = scored.firstOrNull()?.second ?: 0
        if (maxScore < 4) return emptyList()

        val threshold = maxOf(4, (maxScore * 0.40).toInt())
        val maxKeep = if (isComparisonIntent(queryText)) 4 else 3
        return scored
            .filter { it.second >= threshold }
            .take(maxKeep)
            .map { it.first }
    }

    suspend fun parseEmployeeRosterStructured(
        sourceName: String,
        rawText: String
    ): List<ProvisionedEmployeeResult> {
        val prompt = """
            You are an enterprise IT provisioning AI for Project Echo Admin Portal.
            Parse the uploaded employee roster file ($sourceName) below and extract EVERY employee record.
            Split out each person's:
            - fullName
            - email (corporate email)
            - passkey (use the exact passkey/password/pin from the file if present; otherwise generate a clean 8-character passkey like ECHO-4821)
            - teamName (e.g. Platform Engineering, Infrastructure, Payments Core, Security, Mobile)
            - roleTitle (job title or 'Engineer')

            UPLOADED FILE CONTENT:
            ${rawText.take(12000)}
        """.trimIndent()

        val jsonString = runWithFallback(primaryRosterModel, fallbackRosterModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) return emptyList()
        val root = JSONObject(jsonString)
        val arr = root.optJSONArray("employees") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val email = obj.optString("email").trim().lowercase()
            if (!email.contains("@")) return@mapNotNull null
            val name = obj.optString("fullName").trim().ifBlank { email.substringBefore("@") }
            val passkey = obj.optString("passkey").trim().ifBlank {
                "ECHO-${1000 + abs(email.hashCode()) % 9000}"
            }
            val team = obj.optString("teamName").trim().ifBlank { "Platform Engineering" }
            val role = obj.optString("roleTitle").trim().ifBlank { "Engineer" }
            ProvisionedEmployeeResult(
                fullName = name,
                email = email,
                passkey = passkey,
                teamName = team,
                roleTitle = role
            )
        }
    }

    suspend fun classifyAndSummarizeDocument(
        fileName: String,
        rawText: String,
        existingDocs: List<MemoryDocument>
    ): ClassifiedDocumentDraft {
        val existingSummary = existingDocs.take(8).joinToString("\n") {
            "- ${it.sourceFileName} (${it.resolvedCategory.label}, ${it.teamName})"
        }
        val prompt = """
            You are Project Echo's Memory Library auto-organizer.
            Analyze the uploaded file ($fileName) and classify it into EXACTLY ONE category:
            - PROJECT: Architecture RFC, spec, roadmap, or new project proposal
            - DISCUSSION: Email thread, meeting notes, Slack/team chat transcript
            - SOLVED_PROBLEM: Post-mortem with verified fix, resolved outage, or solution playbook
            - BUG: Bug report, error trace, active defect, or regression ticket
            - POLICY: Compliance rule, security mandate, or company guideline

            Also extract a crisp title, 2-sentence summary, past mistakes/risks (if any), owning teamName, and whether it is sharedCrossTeam.

            EXISTING LIBRARY FILES (for context):
            $existingSummary

            FILE CONTENT:
            ${rawText.take(8000)}
        """.trimIndent()

        val jsonString = runWithFallback(primaryClassifierModel, fallbackClassifierModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            return ClassifiedDocumentDraft(
                title = fileName,
                category = MemoryCategory.PROJECT,
                summary = rawText.take(220).ifBlank { "Uploaded file $fileName" },
                pastMistakes = emptyList(),
                teamName = "Platform Engineering",
                sharedCrossTeam = false
            )
        }

        val json = JSONObject(jsonString)
        val cat = MemoryCategory.fromRaw(json.optString("category"))
        val mistakesArr = json.optJSONArray("pastMistakes")
        val mistakes = if (mistakesArr != null) {
            (0 until mistakesArr.length()).mapNotNull { idx ->
                mistakesArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        return ClassifiedDocumentDraft(
            title = json.optString("title").ifBlank { fileName },
            category = cat,
            summary = json.optString("summary").ifBlank { rawText.take(220) },
            pastMistakes = mistakes,
            teamName = json.optString("teamName").ifBlank { "Platform Engineering" },
            sharedCrossTeam = json.optBoolean("sharedCrossTeam", false)
        )
    }

    suspend fun evaluateEmployeeQueryInsight(
        queryText: String,
        documents: List<MemoryDocument>,
        employeeTeam: String = "Platform Engineering"
    ): EmployeeSimilarityInsight {
        val wantsComparison = isComparisonIntent(queryText)
        val relevantDocs = selectRelevantDocuments(queryText, documents)

        if (relevantDocs.isEmpty() && !wantsComparison) {
            return EmployeeSimilarityInsight(
                similarityPercent = 0,
                matchedFileName = "No direct match",
                matchedPageRef = "-",
                matchedTeamName = "None",
                solvedByAnotherTeam = false,
                crossTeamSummary = "No directly related document found in the Memory Library for this topic.",
                insightsAndPastNotes = listOf(
                    "Only strictly relevant company files are matched to avoid unrelated results."
                ),
                hasRelevantMatch = false,
                isComparison = false,
                differentiationTable = null
            )
        }

        val contextBlock = if (relevantDocs.isNotEmpty()) {
            buildKnowledgeContext(relevantDocs)
        } else {
            "No library documents matched. Compare the items/approaches in the employee query directly."
        }
        val prompt = """
            Evaluate this employee query / uploaded snippet strictly against the filtered relevant files below (if any).
            Employee's current team: $employeeTeam
            Comparison requested: $wantsComparison

            RELEVANT PORTAL FILES:
            $contextBlock

            EMPLOYEE QUERY OR UPLOADED CONTENT:
            ${queryText.take(4000)}

            STRICT RULES:
            1. Only report a library match (hasRelevantMatch=true) if a portal file ACTUALLY addresses the same technical topic or problem. If none match or no files exist, set hasRelevantMatch=false and similarityPercent=0.
            2. Do NOT reference unrelated files, unrelated teams, or unrelated incidents.
            3. Set solvedByAnotherTeam=true ONLY when hasRelevantMatch=true and similarityPercent >= 45 and another team solved/documented that exact problem.
            4. If Comparison requested is true OR the query compares two options/files/approaches, set isComparison=true and populate differentiationTable with 4 to 6 accurate, side-by-side rows comparing ONLY the subjects requested (columns: aspect, currentOrUploadedValue, referenceMemoryValue, verdict).
        """.trimIndent()

        val jsonString = runWithFallback(primarySimilarityModel, fallbackSimilarityModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            val fallbackDoc = relevantDocs.firstOrNull()
            return EmployeeSimilarityInsight(
                similarityPercent = if (fallbackDoc != null) 68 else 0,
                matchedFileName = fallbackDoc?.sourceFileName ?: "No direct match",
                matchedPageRef = fallbackDoc?.pageRef ?: "-",
                matchedTeamName = fallbackDoc?.teamName ?: "None",
                solvedByAnotherTeam = fallbackDoc != null,
                crossTeamSummary = fallbackDoc?.let {
                    "Matched ${it.sourceFileName} (${it.pageRef}) from ${it.teamName}."
                } ?: "No directly related file found in the Memory Library.",
                insightsAndPastNotes = listOfNotNull(fallbackDoc?.summary),
                hasRelevantMatch = fallbackDoc != null,
                isComparison = wantsComparison,
                differentiationTable = null
            )
        }

        val json = JSONObject(jsonString)
        val hasMatch = json.optBoolean("hasRelevantMatch", relevantDocs.isNotEmpty())
        val rawPercent = json.optInt("similarityPercent", if (hasMatch) 75 else 0).coerceIn(0, 100)
        val finalPercent = if (hasMatch) rawPercent else 0
        val notesArr = json.optJSONArray("insightsAndPastNotes")
        val notes = if (notesArr != null) {
            (0 until notesArr.length()).mapNotNull { i ->
                notesArr.optString(i).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }

        val tableObj = json.optJSONObject("differentiationTable")
        val parsedTable = if (tableObj != null) {
            val rowsArr = tableObj.optJSONArray("rows")
            val parsedRows = if (rowsArr != null) {
                (0 until rowsArr.length()).mapNotNull { idx ->
                    val r = rowsArr.optJSONObject(idx) ?: return@mapNotNull null
                    val aspect = r.optString("aspect").trim()
                    val left = r.optString("currentOrUploadedValue").trim()
                    val right = r.optString("referenceMemoryValue").trim()
                    val verdict = r.optString("verdict").trim()
                    if (aspect.isBlank() && left.isBlank() && right.isBlank()) return@mapNotNull null
                    DifferentiationRow(
                        aspect = aspect.ifBlank { "Criteria" },
                        currentOrUploadedValue = left.ifBlank { "-" },
                        referenceMemoryValue = right.ifBlank { "-" },
                        verdict = verdict
                    )
                }
            } else {
                emptyList()
            }
            if (parsedRows.isNotEmpty()) {
                DifferentiationTable(
                    title = tableObj.optString("title").ifBlank { "Comparison & Differentiation Table" },
                    leftColumnHeader = tableObj.optString("leftColumnHeader").ifBlank { "Current / Option A" },
                    rightColumnHeader = tableObj.optString("rightColumnHeader").ifBlank { "Portal Match / Option B" },
                    rows = parsedRows
                )
            } else null
        } else null

        val isComp = json.optBoolean("isComparison", wantsComparison) || parsedTable != null

        return EmployeeSimilarityInsight(
            similarityPercent = finalPercent,
            matchedFileName = if (hasMatch) {
                json.optString("matchedFileName").ifBlank {
                    relevantDocs.firstOrNull()?.sourceFileName ?: "Matched_Document.pdf"
                }
            } else {
                "No direct match"
            },
            matchedPageRef = if (hasMatch) json.optString("matchedPageRef").ifBlank { "p.1" } else "-",
            matchedTeamName = if (hasMatch) json.optString("matchedTeamName").ifBlank { "Engineering" } else "None",
            solvedByAnotherTeam = hasMatch && finalPercent >= 45 && json.optBoolean("solvedByAnotherTeam", false),
            crossTeamSummary = json.optString("crossTeamSummary").ifBlank {
                if (hasMatch) "Matched relevant solution in company memory." else "No directly related document found in the Memory Library."
            },
            insightsAndPastNotes = notes,
            hasRelevantMatch = hasMatch,
            isComparison = isComp,
            differentiationTable = parsedTable
        )
    }

    suspend fun askMemoryStream(
        question: String,
        history: List<ChatMessage>,
        documents: List<MemoryDocument>,
        employeeTeam: String = "Platform Engineering",
        onPartialText: (String) -> Unit
    ): Pair<String, List<EchoCitation>> {
        val relevantDocs = selectRelevantDocuments(question, documents)
        val wantsComparison = isComparisonIntent(question)
        val contextBlock = buildKnowledgeContext(relevantDocs)
        val chatHistory = history
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(6)
            .map { msg ->
                content(if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val groundedPrompt = when {
            relevantDocs.isEmpty() && documents.isEmpty() -> {
                """
                    CURRENT USER TEAM: $employeeTeam
                    USER MESSAGE:
                    $question

                    INSTRUCTIONS:
                    - Give the best, clearest, most helpful and accurate answer directly.
                    - If this is a greeting, reply warmly and ask how you can help today.
                    - If this is a technical/problem question, provide concrete root causes, steps, and best practices right away.
                    ${if (wantsComparison) "- Because this is a comparison, keep prose concise (summary verdict + recommended choice) without large markdown tables since a structured Differentiation Table card is rendered above your reply." else ""}
                """.trimIndent()
            }
            relevantDocs.isEmpty() -> {
                """
                    CURRENT USER TEAM: $employeeTeam
                    USER MESSAGE:
                    $question

                    INSTRUCTIONS:
                    - None of the uploaded Library documents matched this exact topic; do NOT force or mention unrelated documents.
                    - Give the best, accurate, direct solution from expert knowledge right away (and briefly note in one short phrase that no Library file matched this topic).
                    ${if (wantsComparison) "- Keep prose brief because the structured Differentiation Table card above your reply covers the side-by-side comparison." else ""}
                """.trimIndent()
            }
            else -> {
                """
                    FILTERED RELEVANT COMPANY DOCUMENTS (USE ONLY WHAT DIRECTLY ANSWERS THE QUESTION):
                    $contextBlock

                    CURRENT USER TEAM: $employeeTeam
                    QUESTION / REQUEST:
                    $question

                    STRICT ACCURACY INSTRUCTIONS:
                    - Answer ONLY using information that directly solves or addresses the user's exact question.
                    - Do NOT pad your answer with unrelated documents, unrelated incidents, or unrelated teams.
                    - Give the exact, accurate technical solution (root cause, verified fix steps, exact headers/TTLs/configs) and name the team + file that solved it.
                    - Cite ONLY directly used document(s) using exact bracket format: [sourceFileName · pageRef].
                    ${if (wantsComparison) "- Because this is a comparison, keep your prose concise (summary verdict + recommended fix) without drawing raw markdown tables—the UI renders a dedicated Differentiation Table card." else ""}
                """.trimIndent()
            }
        }

        val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(groundedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }

        val citations = extractCitations(fullText, relevantDocs)
        return fullText to citations
    }

    suspend fun analyzeProjectStructured(
        projectTitle: String,
        projectText: String,
        documents: List<MemoryDocument>
    ): ProjectAnalysisResult {
        val contextBlock = buildKnowledgeContext(documents)
        val prompt = """
            You are Project Echo's project similarity, mistake detection, and policy conflict engine.
            Analyze the submitted project proposal/file against the organization's memory library below.

            ORGANIZATIONAL MEMORY LIBRARY:
            $contextBlock

            SUBMITTED PROJECT TITLE: $projectTitle
            SUBMITTED PROJECT CONTENT:
            ${projectText.take(6000)}

            Evaluate:
            1. similarityPercent (0-100) comparing against past projects or solved incidents.
            2. matchedSourceTitle & matchedPageRef of the strongest matching document.
            3. pastMistakes: concrete mistakes from history that threaten this project.
            4. sharedCrossTeam & sharedTeamsLabel: whether multiple teams share this blocker.
            5. policyConflictDetected & policyConflictReason: check strictly against company policies (e.g., storing unencrypted JWTs, raw PII, PANs in Redis, bypassing encryption, or exceeding retention limits).
            6. bestRecommendedApproach: clear, proven engineering architecture recommendation.
        """.trimIndent()

        val jsonString = runWithFallback(primaryAnalysisModel, fallbackAnalysisModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Project Echo returned an empty analysis payload.")
        }

        val json = JSONObject(jsonString)
        val similarity = json.optInt("similarityPercent", 75).coerceIn(0, 100)
        val matchedTitle = json.optString("matchedSourceTitle", "No matching document")
        val matchedRef = json.optString("matchedPageRef", "p.1")
        val mistakesArr = json.optJSONArray("pastMistakes")
        val mistakes = if (mistakesArr != null) {
            (0 until mistakesArr.length()).mapNotNull { idx ->
                mistakesArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        val sharedCrossTeam = json.optBoolean("sharedCrossTeam", false)
        val sharedTeamsLabel = json.optString("sharedTeamsLabel", "Single Team")
        val policyConflict = json.optBoolean("policyConflictDetected", false)
        val policyReason = json.optString("policyConflictReason", "")
        val bestApproach = json.optString("bestRecommendedApproach", "")

        val matchedDocs = documents.filter { doc ->
            doc.sourceFileName.equals(matchedTitle, ignoreCase = true) ||
                bestApproach.contains(doc.sourceFileName, ignoreCase = true) ||
                policyReason.contains(doc.sourceFileName, ignoreCase = true) ||
                (policyConflict && doc.resolvedCategory == MemoryCategory.POLICY)
        }.ifEmpty { documents.take(2) }

        val citations = matchedDocs.map { doc ->
            EchoCitation(
                docId = doc.id,
                sourceFileName = doc.sourceFileName,
                pageRef = doc.pageRef,
                title = doc.title,
                summary = doc.summary,
                content = doc.content,
                teamName = doc.teamName,
                category = doc.resolvedCategory
            )
        }

        return ProjectAnalysisResult(
            projectTitle = projectTitle,
            similarityPercent = similarity,
            matchedSourceTitle = matchedTitle,
            matchedPageRef = matchedRef,
            pastMistakes = mistakes,
            sharedCrossTeam = sharedCrossTeam,
            sharedTeamsLabel = sharedTeamsLabel,
            policyConflictDetected = policyConflict,
            policyConflictReason = policyReason,
            bestRecommendedApproach = bestApproach,
            citations = citations
        )
    }

    suspend fun synthesizeTeamsRadar(documents: List<MemoryDocument>): List<SeedTeamRadarItem> {
        val contextBlock = buildKnowledgeContext(documents)
        val prompt = """
            Analyze all organizational documents below and synthesize up to 4 team overview cards
            highlighting each team's chat summary, shared engineering problems, progress percentage (0-100), and recommended fixes for Admins.

            DOCUMENTS:
            $contextBlock
        """.trimIndent()

        val jsonString = runWithFallback(primaryRadarModel, fallbackRadarModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) return emptyList()
        val root = JSONObject(jsonString)
        val arr = root.optJSONArray("radars") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val teamName = obj.optString("teamName").ifBlank { "Engineering" }
            val summary = obj.optString("conversationSummary").ifBlank { return@mapNotNull null }
            val title = obj.optString("sharedProblemTitle").ifBlank { return@mapNotNull null }
            val sev = RadarSeverity.fromRaw(obj.optString("severity"))
            val teamsArr = obj.optJSONArray("affectedTeams")
            val teams = if (teamsArr != null) {
                (0 until teamsArr.length()).mapNotNull { j -> teamsArr.optString(j).takeIf { it.isNotBlank() } }
            } else {
                listOf(teamName)
            }
            val fix = obj.optString("recommendedFix").ifBlank { "Review linked post-mortem." }
            val progress = obj.optInt("progressPercent", 75).coerceIn(0, 100)
            SeedTeamRadarItem(
                docId = "ai_radar_${i}_${title.hashCode().toString().replace("-", "n")}",
                teamName = teamName,
                conversationSummary = summary,
                sharedProblemTitle = title,
                severity = sev,
                affectedTeams = teams,
                recommendedFix = fix,
                progressPercent = progress
            )
        }
    }

    private fun extractCitations(text: String, documents: List<MemoryDocument>): List<EchoCitation> {
        val matched = documents.filter { doc ->
            text.contains(doc.sourceFileName, ignoreCase = true) ||
                text.contains(doc.title, ignoreCase = true)
        }
        return matched.map { doc ->
            EchoCitation(
                docId = doc.id,
                sourceFileName = doc.sourceFileName,
                pageRef = doc.pageRef,
                title = doc.title,
                summary = doc.summary,
                content = doc.content,
                teamName = doc.teamName,
                category = doc.resolvedCategory
            )
        }
    }
}
