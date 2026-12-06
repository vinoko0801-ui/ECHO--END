package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.EchoAiRepository
import com.example.data.EchoRepository
import com.example.model.ActiveSession
import com.example.model.AuthorizedEmployee
import com.example.model.ChatMessage
import com.example.model.EchoCitation
import com.example.model.EmployeeStatus
import com.example.model.MemoryCategory
import com.example.model.MemoryDocument
import com.example.model.PersonaRole
import com.example.model.ProactiveAlert
import com.example.model.ProjectAnalysisResult
import com.example.model.SearchHistoryEntry
import com.example.model.SearchMode
import com.example.model.TeamRadarEntry
import com.example.model.UiState
import com.example.model.UserWorkspaceProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "EchoViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class EchoViewModel(
    private val repository: EchoRepository,
    private val aiRepository: EchoAiRepository,
    private val activeSession: ActiveSession
) : ViewModel() {

    val profileState: StateFlow<UiState<UserWorkspaceProfile?>> =
        repository.observeProfile()
            .map<UserWorkspaceProfile?, UiState<UserWorkspaceProfile?>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Profile stream error", error)
                emit(UiState.Error(error.message ?: "Failed to load user profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val documentsState: StateFlow<UiState<List<MemoryDocument>>> =
        repository.observeMemoryDocuments()
            .map<List<MemoryDocument>, UiState<List<MemoryDocument>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Documents stream error", error)
                emit(UiState.Error(error.message ?: "Failed to load memory library"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val employeesState: StateFlow<UiState<List<AuthorizedEmployee>>> =
        repository.observeAuthorizedEmployees()
            .map<List<AuthorizedEmployee>, UiState<List<AuthorizedEmployee>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Employees stream error", error)
                emit(UiState.Error(error.message ?: "Failed to load active credentials"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val historyState: StateFlow<UiState<List<SearchHistoryEntry>>> =
        repository.observeSearchHistory()
            .map<List<SearchHistoryEntry>, UiState<List<SearchHistoryEntry>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "History stream error", error)
                emit(UiState.Error(error.message ?: "Failed to load search history"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val radarsState: StateFlow<UiState<List<TeamRadarEntry>>> =
        repository.observeTeamRadars()
            .map<List<TeamRadarEntry>, UiState<List<TeamRadarEntry>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Radars stream error", error)
                emit(UiState.Error(error.message ?: "Failed to load teams radar"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _adminMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val adminMessages: StateFlow<List<ChatMessage>> = _adminMessages.asStateFlow()

    private val _isChatGenerating = MutableStateFlow(false)
    val isChatGenerating: StateFlow<Boolean> = _isChatGenerating.asStateFlow()

    private val _isAdminChatBusy = MutableStateFlow(false)
    val isAdminChatBusy: StateFlow<Boolean> = _isAdminChatBusy.asStateFlow()

    private val _analysisState = MutableStateFlow<UiState<ProjectAnalysisResult?>>(UiState.Success(null))
    val analysisState: StateFlow<UiState<ProjectAnalysisResult?>> = _analysisState.asStateFlow()

    private val _proactiveAlert = MutableStateFlow<ProactiveAlert?>(null)
    val proactiveAlert: StateFlow<ProactiveAlert?> = _proactiveAlert.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _accessBlockedMessage = MutableStateFlow<String?>(null)
    val accessBlockedMessage: StateFlow<String?> = _accessBlockedMessage.asStateFlow()

    private val _isVerifyingAccess = MutableStateFlow(activeSession.role == PersonaRole.EMPLOYEE)
    val isVerifyingAccess: StateFlow<Boolean> = _isVerifyingAccess.asStateFlow()

    private val _verifiedEmployeeName = MutableStateFlow<String?>(
        activeSession.displayName.takeIf { activeSession.role == PersonaRole.EMPLOYEE }
    )
    val verifiedEmployeeName: StateFlow<String?> = _verifiedEmployeeName.asStateFlow()

    private val _verifiedEmployeeTeam = MutableStateFlow<String?>(
        activeSession.teamName.takeIf { activeSession.role == PersonaRole.EMPLOYEE }
    )
    val verifiedEmployeeTeam: StateFlow<String?> = _verifiedEmployeeTeam.asStateFlow()

    private val _isRefreshingRadar = MutableStateFlow(false)
    val isRefreshingRadar: StateFlow<Boolean> = _isRefreshingRadar.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val isAdmin = activeSession.role == PersonaRole.ADMIN
                repository.ensureWorkspaceInitialized(
                    role = activeSession.role,
                    workmail = activeSession.workmail,
                    displayName = activeSession.displayName,
                    teamName = activeSession.teamName,
                    rememberMe = activeSession.rememberMe
                ).onSuccess {
                    if (!isAdmin) {
                        val emp = repository.findEmployeeByWorkmail(activeSession.workmail)
                        when {
                            emp == null -> {
                                _accessBlockedMessage.value =
                                    "Access denied: '${activeSession.workmail}' is not approved by an Admin yet."
                            }
                            emp.resolvedStatus == EmployeeStatus.SUSPENDED -> {
                                _accessBlockedMessage.value =
                                    "Access suspended for ${emp.email}. Contact your Admin to reactivate credentials."
                            }
                            emp.resolvedStatus != EmployeeStatus.ACTIVE -> {
                                _accessBlockedMessage.value =
                                    "Access pending Admin approval for ${emp.email}."
                            }
                            else -> {
                                _verifiedEmployeeName.value = emp.fullName.ifBlank { activeSession.displayName }
                                _verifiedEmployeeTeam.value = emp.teamName.ifBlank { activeSession.teamName }
                            }
                        }
                    }
                    if (_accessBlockedMessage.value == null) {
                        val displayIdentity = activeSession.workmail.ifBlank { "workspace" }
                        _statusBanner.value = "Signed in as ${activeSession.role.label} ($displayIdentity)"
                    }
                }.onFailure { err ->
                    if (!isAdmin) {
                        _accessBlockedMessage.value =
                            err.localizedMessage ?: "Failed to verify Admin approval for Employee Portal."
                    }
                    _statusBanner.value = err.localizedMessage ?: "Failed to initialize workspace profile."
                }
            } finally {
                _isVerifyingAccess.value = false
            }
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissProactiveAlert() {
        _proactiveAlert.value = null
    }

    fun switchPersonaRole(role: PersonaRole) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.switchPersonaRole(role)
                .onSuccess {
                    _accessBlockedMessage.value = null
                    _isVerifyingAccess.value = false
                    _statusBanner.value = "Switched active portal to ${role.label}"
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to switch role"
                }
            _isBusy.value = false
        }
    }

    fun activateLicense(licenseKey: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.activateEnterpriseLicense(licenseKey)
                .onSuccess {
                    _statusBanner.value = "Enterprise license activated for Admin."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "License activation failed"
                }
            _isBusy.value = false
        }
    }

    // Admin AI Provisioning Chat: Ask Admin AI or paste employee roster text
    fun sendAdminChatPrompt(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty() || _isAdminChatBusy.value) return

        val looksLikeRoster = trimmed.contains("@") && (trimmed.contains(",") || trimmed.lines().size >= 2)
        if (looksLikeRoster) {
            provisionEmployeesFromText("Pasted_Employee_Sheet.txt", trimmed)
            return
        }

        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        val priorHistory = _adminMessages.value
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()

        _adminMessages.update {
            it + ChatMessage(id = userMsgId, isUser = true, text = trimmed) +
                ChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)
        }
        _isAdminChatBusy.value = true

        viewModelScope.launch {
            try {
                val (replyText, citations) = aiRepository.askMemoryStream(
                    question = trimmed,
                    history = priorHistory,
                    documents = docs,
                    employeeTeam = "Admin Operations",
                    onPartialText = { partial ->
                        _adminMessages.update { msgs ->
                            msgs.map { m -> if (m.id == aiMsgId) m.copy(text = partial, isStreaming = true) else m }
                        }
                    }
                )
                _adminMessages.update { msgs ->
                    msgs.map { m ->
                        if (m.id == aiMsgId) {
                            m.copy(
                                text = replyText.ifBlank { "No matching records found in company memory." },
                                citations = citations,
                                isStreaming = false
                            )
                        } else m
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _adminMessages.update { msgs ->
                    msgs.map { m ->
                        if (m.id == aiMsgId) m.copy(text = "Error: ${e.localizedMessage}", isStreaming = false) else m
                    }
                }
            } finally {
                _isAdminChatBusy.value = false
            }
        }
    }

    fun provisionEmployeesFromFileUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isAdminChatBusy.value = true
            val (fileName, rawText) = readFileFromUri(context, uri)
            if (rawText.isBlank()) {
                _statusBanner.value = "Could not extract text from $fileName."
                _isAdminChatBusy.value = false
                return@launch
            }
            provisionEmployeesFromTextInternal(fileName, rawText)
            _isAdminChatBusy.value = false
        }
    }

    fun provisionEmployeesFromText(sourceName: String, rawText: String) {
        viewModelScope.launch {
            _isAdminChatBusy.value = true
            provisionEmployeesFromTextInternal(sourceName, rawText)
            _isAdminChatBusy.value = false
        }
    }

    private suspend fun provisionEmployeesFromTextInternal(sourceName: String, rawText: String) {
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()

        _adminMessages.update {
            it + ChatMessage(id = userMsgId, isUser = true, text = "Uploaded employee sheet: $sourceName") +
                ChatMessage(
                    id = aiMsgId,
                    isUser = false,
                    text = "Splitting names, emails, teams, and passkeys from $sourceName...",
                    isStreaming = true
                )
        }

        try {
            val parsed = aiRepository.parseEmployeeRosterStructured(sourceName, rawText)
            if (parsed.isEmpty()) {
                _adminMessages.update { msgs ->
                    msgs.map { m ->
                        if (m.id == aiMsgId) {
                            m.copy(
                                text = "Could not find employee email addresses inside $sourceName. Ensure the PDF/CSV/TXT contains names and emails.",
                                isStreaming = false
                            )
                        } else m
                    }
                }
                return
            }

            repository.upsertProvisionedEmployees(parsed)
                .onSuccess { count ->
                    _adminMessages.update { msgs ->
                        msgs.map { m ->
                            if (m.id == aiMsgId) {
                                m.copy(
                                    text = "Provisioned $count employee credentials from $sourceName and granted Employee Portal access.",
                                    provisionedEmployees = parsed,
                                    isStreaming = false
                                )
                            } else m
                        }
                    }
                    _statusBanner.value = "Provisioned $count employees into Active Credentials."
                }
                .onFailure { err ->
                    _adminMessages.update { msgs ->
                        msgs.map { m ->
                            if (m.id == aiMsgId) {
                                m.copy(text = "Save failed: ${err.localizedMessage}", isStreaming = false)
                            } else m
                        }
                    }
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Employee provisioning failed", e)
            _adminMessages.update { msgs ->
                msgs.map { m ->
                    if (m.id == aiMsgId) {
                        m.copy(
                            text = "Error splitting sheet: ${e.localizedMessage ?: "Unknown error"}",
                            isStreaming = false
                        )
                    } else m
                }
            }
        }
    }

    // Employee Chat Box: Ask Memory + Similarity Percentage + Cross-Team Solved Detection
    fun askMemory(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isChatGenerating.value) return

        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        val priorHistory = _chatMessages.value
        val employeeTeam = _verifiedEmployeeTeam.value
            ?: (profileState.value as? UiState.Success)?.data?.teamName
            ?: "Platform Engineering"
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()

        _chatMessages.update { current ->
            current + ChatMessage(id = userMsgId, isUser = true, text = trimmed) +
                ChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)
        }
        _isChatGenerating.value = true

        val isComparisonQuery = aiRepository.isComparisonIntent(trimmed)
        viewModelScope.launch {
            try {
                val insightDeferred = async {
                    if (docs.isNotEmpty() || isComparisonQuery) {
                        aiRepository.evaluateEmployeeQueryInsight(trimmed, docs, employeeTeam)
                    } else null
                }
                val chatDeferred = async {
                    aiRepository.askMemoryStream(
                        question = trimmed,
                        history = priorHistory,
                        documents = docs,
                        employeeTeam = employeeTeam,
                        onPartialText = { partial ->
                            _chatMessages.update { msgs ->
                                msgs.map {
                                    if (it.id == aiMsgId) it.copy(text = partial, isStreaming = true) else it
                                }
                            }
                        }
                    )
                }

                val insight = runCatching { insightDeferred.await() }.getOrNull()
                val (replyText, citations) = chatDeferred.await()

                val finalText = replyText.ifBlank {
                    "No response returned. Please rephrase your question or upload a file to analyze."
                }

                if (insight != null && insight.hasRelevantMatch && insight.solvedByAnotherTeam && insight.similarityPercent >= 45) {
                    val matchedDoc = docs.firstOrNull {
                        it.sourceFileName.equals(insight.matchedFileName, ignoreCase = true)
                    }
                    _proactiveAlert.value = ProactiveAlert(
                        isPolicyConflict = false,
                        title = "${insight.similarityPercent}% Match — Solved by ${insight.matchedTeamName}",
                        subtitle = insight.crossTeamSummary.ifBlank {
                            "${insight.matchedTeamName} already solved this in ${insight.matchedFileName} (${insight.matchedPageRef})."
                        },
                        matchPercent = insight.similarityPercent,
                        linkedDocId = matchedDoc?.id
                    )
                } else {
                    _proactiveAlert.value = null
                }

                val visibleInsight = insight?.takeIf {
                    it.hasRelevantMatch || it.isComparison || (it.differentiationTable?.rows?.isNotEmpty() == true)
                }

                _chatMessages.update { msgs ->
                    msgs.map {
                        if (it.id == aiMsgId) {
                            it.copy(
                                text = finalText,
                                citations = citations,
                                similarityInsight = visibleInsight,
                                isStreaming = false
                            )
                        } else {
                            it
                        }
                    }
                }

                repository.addSearchHistory(
                    queryText = trimmed,
                    mode = SearchMode.ASK_MEMORY,
                    summaryPreview = finalText.take(220),
                    similarityScore = insight?.similarityPercent ?: if (citations.isNotEmpty()) 88 else 52
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Ask Memory timed out", e)
                replaceStreamingError(aiMsgId, "Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Ask Memory failed", e)
                replaceStreamingError(
                    aiMsgId,
                    e.localizedMessage ?: "Failed to query Project Echo AI."
                )
            } finally {
                _isChatGenerating.value = false
            }
        }
    }

    // Employee Chat Box File Attachment: compares file against portal memory and reports similarity % & detailed cross-team solution
    fun analyzeEmployeeChatFileUri(context: Context, uri: Uri) {
        if (_isChatGenerating.value) return
        viewModelScope.launch {
            val (fileName, rawText) = readFileFromUri(context, uri)
            if (rawText.isBlank()) {
                _statusBanner.value = "Could not extract text from $fileName."
                return@launch
            }
            val prompt = "Compare my uploaded file '$fileName' against ONLY the matching company memory files, report the exact similarity percentage, give a clear differentiation comparison, tell me if another team solved this, and provide the accurate solution:\n\n${rawText.take(3500)}"
            askMemory(prompt)
        }
    }

    private fun replaceStreamingError(aiMsgId: String, errorText: String) {
        _chatMessages.update { msgs ->
            msgs.map {
                if (it.id == aiMsgId) {
                    it.copy(text = "Error: $errorText", isStreaming = false)
                } else {
                    it
                }
            }
        }
        _statusBanner.value = errorText
    }

    fun analyzeProject(
        projectTitle: String,
        projectText: String,
        saveToMemory: Boolean = true
    ) {
        val cleanTitle = projectTitle.trim().ifBlank { "Untitled Project Proposal" }
        val cleanBody = projectText.trim()
        if (cleanBody.isEmpty()) {
            _statusBanner.value = "Enter project notes or pick a file to analyze."
            return
        }

        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        _analysisState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val result = aiRepository.analyzeProjectStructured(
                    projectTitle = cleanTitle,
                    projectText = cleanBody,
                    documents = docs
                )
                _analysisState.value = UiState.Success(result)

                when {
                    result.policyConflictDetected -> {
                        _proactiveAlert.value = ProactiveAlert(
                            isPolicyConflict = true,
                            title = "Policy Conflict Detected",
                            subtitle = result.policyConflictReason.ifBlank {
                                "Violates Security_Data_Retention_Policy.pdf Sec 4.2"
                            },
                            matchPercent = result.similarityPercent,
                            linkedDocId = result.citations.firstOrNull()?.docId
                        )
                    }
                    result.similarityPercent >= 75 -> {
                        _proactiveAlert.value = ProactiveAlert(
                            isPolicyConflict = false,
                            title = "${result.similarityPercent}% Match — Solved Before",
                            subtitle = "Closely matches ${result.matchedSourceTitle} (${result.matchedPageRef}). Review past mistakes before building.",
                            matchPercent = result.similarityPercent,
                            linkedDocId = result.citations.firstOrNull()?.docId
                        )
                    }
                    else -> {
                        _proactiveAlert.value = null
                    }
                }

                if (saveToMemory) {
                    val draft = aiRepository.classifyAndSummarizeDocument(cleanTitle, cleanBody, docs)
                    val linkedDocs = docs.filter { d ->
                        result.citations.any { it.docId == d.id }
                    }
                    repository.addMemoryDocument(
                        title = draft.title.ifBlank { cleanTitle },
                        category = draft.category,
                        sourceFileName = "${cleanTitle.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40)}.txt",
                        pageRef = "Submitted Note",
                        summary = draft.summary.ifBlank { result.bestRecommendedApproach.take(260) },
                        content = cleanBody,
                        pastMistakes = result.pastMistakes,
                        linkedDocIds = linkedDocs.map { it.id },
                        linkedDocTitles = linkedDocs.map { it.sourceFileName },
                        teamName = draft.teamName,
                        sharedCrossTeam = result.sharedCrossTeam || draft.sharedCrossTeam
                    )
                }

                repository.addSearchHistory(
                    queryText = cleanTitle,
                    mode = SearchMode.ANALYZE_PROJECT,
                    summaryPreview = result.bestRecommendedApproach.take(240),
                    similarityScore = result.similarityPercent
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Project analysis timed out", e)
                _analysisState.value = UiState.Error("Analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Project analysis failed", e)
                _analysisState.value = UiState.Error(e.localizedMessage ?: "Analysis failed.")
            }
        }
    }

    fun analyzeSelectedFile(context: Context, uri: Uri) {
        viewModelScope.launch {
            _analysisState.value = UiState.Loading
            val (fileName, extractedText) = readFileFromUri(context, uri)
            if (extractedText.isBlank()) {
                _analysisState.value = UiState.Error("Could not extract readable text from $fileName.")
                return@launch
            }
            analyzeProject(
                projectTitle = fileName,
                projectText = extractedText,
                saveToMemory = true
            )
        }
    }

    // Library: Upload file and let AI analyze + organize it into Projects, Discussion, Solved Problems, Bugs, or Policies
    fun uploadLibraryFileWithAi(context: Context, uri: Uri) {
        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val (fileName, extractedText) = readFileFromUri(context, uri)
                if (extractedText.isBlank()) {
                    _statusBanner.value = "Could not extract readable text from $fileName."
                    return@launch
                }
                val draft = aiRepository.classifyAndSummarizeDocument(fileName, extractedText, docs)
                repository.addMemoryDocument(
                    title = draft.title,
                    category = draft.category,
                    sourceFileName = fileName,
                    pageRef = "p.1",
                    summary = draft.summary,
                    content = extractedText,
                    pastMistakes = draft.pastMistakes,
                    linkedDocIds = emptyList(),
                    linkedDocTitles = emptyList(),
                    teamName = draft.teamName,
                    sharedCrossTeam = draft.sharedCrossTeam
                ).onSuccess {
                    _statusBanner.value = "AI analyzed '$fileName' and filed it under ${draft.category.label}."
                }.onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Upload failed."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusBanner.value = e.localizedMessage ?: "AI classification failed."
            } finally {
                _isBusy.value = false
            }
        }
    }

    // Library: Manual file upload with explicit folder selection
    fun uploadLibraryFileManually(
        title: String,
        category: MemoryCategory,
        teamName: String,
        sourceFileName: String,
        content: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val cleanTitle = title.trim().ifBlank { sourceFileName.ifBlank { "Manual Document" } }
            val cleanContent = content.trim().ifBlank { cleanTitle }
            repository.addMemoryDocument(
                title = cleanTitle,
                category = category,
                sourceFileName = sourceFileName.trim().ifBlank { "Manual_Upload.txt" },
                pageRef = "Manual",
                summary = cleanContent.take(260),
                content = cleanContent,
                pastMistakes = emptyList(),
                linkedDocIds = emptyList(),
                linkedDocTitles = emptyList(),
                teamName = teamName.trim().ifBlank { "Platform Engineering" },
                sharedCrossTeam = false
            ).onSuccess {
                _statusBanner.value = "Uploaded '$cleanTitle' to ${category.label}."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Manual upload failed."
            }
            _isBusy.value = false
        }
    }

    suspend fun extractFileTextForManualUpload(context: Context, uri: Uri): Pair<String, String> =
        readFileFromUri(context, uri)

    fun deleteMemoryDocument(docId: String) {
        val role = (profileState.value as? UiState.Success)?.data?.resolvedRole ?: PersonaRole.EMPLOYEE
        if (role != PersonaRole.ADMIN) {
            _statusBanner.value = "Only Admins can delete files from the Library."
            return
        }
        viewModelScope.launch {
            repository.deleteMemoryDocument(docId)
                .onSuccess { _statusBanner.value = "Document removed from Library." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Delete failed" }
        }
    }

    fun importWhitelistCsvUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val (fileName, csvText) = readFileFromUri(context, uri)
            if (csvText.isBlank()) {
                _statusBanner.value = "Selected file ($fileName) was empty."
                _isBusy.value = false
                return@launch
            }
            repository.importAuthorizedEmployeesCsv(csvText)
                .onSuccess { count ->
                    _statusBanner.value = "Imported $count credentials from $fileName."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Import failed"
                }
            _isBusy.value = false
        }
    }

    fun addEmployeeManually(
        email: String,
        fullName: String,
        teamName: String,
        roleTitle: String,
        passkey: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addAuthorizedEmployee(
                email = email,
                fullName = fullName,
                teamName = teamName,
                roleTitle = roleTitle,
                passkey = passkey
            )
                .onSuccess { _statusBanner.value = "Added $email to Active Credentials." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to add employee" }
            _isBusy.value = false
        }
    }

    fun changeEmployeePasskey(empId: String, newPasskey: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateEmployeePasskey(empId, newPasskey)
                .onSuccess { _statusBanner.value = "Updated employee passkey." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Passkey update failed" }
            _isBusy.value = false
        }
    }

    fun toggleSuspendEmployee(emp: AuthorizedEmployee) {
        val nextStatus = if (emp.resolvedStatus == EmployeeStatus.SUSPENDED) {
            EmployeeStatus.ACTIVE
        } else {
            EmployeeStatus.SUSPENDED
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateEmployeeStatus(emp.id, nextStatus)
                .onSuccess {
                    _statusBanner.value = "${emp.fullName} is now ${nextStatus.label}."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to update credential status"
                }
            _isBusy.value = false
        }
    }

    fun removeEmployee(empId: String) {
        viewModelScope.launch {
            repository.deleteAuthorizedEmployee(empId)
                .onSuccess { _statusBanner.value = "Credential removed." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to remove employee" }
        }
    }

    fun refreshTeamsRadarWithAi() {
        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        if (docs.isEmpty() || _isRefreshingRadar.value) return
        viewModelScope.launch {
            _isRefreshingRadar.value = true
            try {
                val synthesized = aiRepository.synthesizeTeamsRadar(docs)
                if (synthesized.isNotEmpty()) {
                    repository.upsertTeamRadars(synthesized)
                    _statusBanner.value = "Team Overview refreshed with ${synthesized.size} AI team summaries & progress."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teams Radar synthesis timed out", e)
                _statusBanner.value = "Team Overview AI refresh timed out."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teams Radar synthesis failed", e)
                _statusBanner.value = e.localizedMessage ?: "Failed to refresh Team Overview."
            } finally {
                _isRefreshingRadar.value = false
            }
        }
    }

    fun findCitationForDoc(docId: String?): EchoCitation? {
        if (docId.isNullOrBlank()) return null
        val docs = (documentsState.value as? UiState.Success)?.data.orEmpty()
        val doc = docs.firstOrNull { it.id == docId } ?: return null
        return EchoCitation(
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

    private suspend fun readFileFromUri(context: Context, uri: Uri): Pair<String, String> =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            var displayName = "Uploaded_Document.txt"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        displayName = cursor.getString(idx) ?: displayName
                    }
                }
            }

            val bytes = resolver.openInputStream(uri)?.use { input ->
                input.readBytes().take(180_000).toByteArray()
            } ?: ByteArray(0)

            val rawText = if (displayName.endsWith(".pdf", ignoreCase = true)) {
                val decoded = bytes.decodeToString()
                val printable = Regex("[\\x20-\\x7E\\n]{5,}").findAll(decoded)
                    .map { it.value.trim() }
                    .filter { !it.startsWith("/") && !it.contains("endobj") && !it.contains("stream") }
                    .take(160)
                    .joinToString("\n")
                printable.ifBlank {
                    "PDF Document Uploaded: $displayName (${bytes.size} bytes)."
                }
            } else {
                bytes.decodeToString()
            }

            displayName to rawText.take(12_000)
        }
}
