package com.example.data

import android.content.Context
import com.example.data.local.AuthorizedEmployeeEntity
import com.example.data.local.EchoDao
import com.example.data.local.EchoDatabase
import com.example.data.local.MemoryDocumentEntity
import com.example.data.local.SearchHistoryEntryEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.TeamRadarEntryEntity
import com.example.data.local.UserWorkspaceProfileEntity
import com.example.model.ActiveSession
import com.example.model.AuthorizedEmployee
import com.example.model.EmployeeStatus
import com.example.model.MemoryCategory
import com.example.model.MemoryDocument
import com.example.model.PersonaRole
import com.example.model.ProvisionedEmployeeResult
import com.example.model.SearchHistoryEntry
import com.example.model.SearchMode
import com.example.model.TeamRadarEntry
import com.example.model.UserWorkspaceProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.abs

private const val WORKSPACE_ID = "nexatech_workspace"

class EchoRepository(
    private val dao: EchoDao,
    private val sessionPreferences: SessionPreferences
) {
    constructor(context: Context) : this(
        dao = EchoDatabase.getInstance(context).echoDao(),
        sessionPreferences = SessionPreferences(context.applicationContext)
    )

    val activeSession: Flow<ActiveSession?> = sessionPreferences.activeSession
    val rememberedWorkmail: Flow<String> = sessionPreferences.rememberedWorkmail

    private fun safeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(120).ifBlank { "doc_${UUID.randomUUID().toString().take(12)}" }
    }

    private fun defaultPasskeyFor(email: String): String {
        val num = 1000 + abs(email.lowercase().hashCode()) % 9000
        return "ECHO-$num"
    }

    fun observeProfile(userId: String = WORKSPACE_ID): Flow<UserWorkspaceProfile?> =
        dao.observeProfile(userId.ifBlank { WORKSPACE_ID }).map { it?.toDomain() }

    fun observeMemoryDocuments(): Flow<List<MemoryDocument>> =
        dao.observeMemoryDocuments().map { list -> list.map { it.toDomain() } }

    fun observeAuthorizedEmployees(): Flow<List<AuthorizedEmployee>> =
        dao.observeAuthorizedEmployees().map { list -> list.map { it.toDomain() } }

    fun observeSearchHistory(): Flow<List<SearchHistoryEntry>> =
        dao.observeSearchHistory().map { list -> list.map { it.toDomain() } }

    fun observeTeamRadars(): Flow<List<TeamRadarEntry>> =
        dao.observeTeamRadars().map { list -> list.map { it.toDomain() } }

    suspend fun authenticateWithWorkmailAndPasskey(
        role: PersonaRole,
        workmail: String,
        passkey: String,
        rememberMe: Boolean
    ): Result<ActiveSession> {
        val cleanWorkmail = workmail.trim().lowercase().take(200)
        return try {
            if (cleanWorkmail.isEmpty() || !cleanWorkmail.contains("@") || !cleanWorkmail.contains(".")) {
                return Result.failure(IllegalArgumentException("Enter a valid Workmail address."))
            }

            val now = System.currentTimeMillis()
            if (role == PersonaRole.ADMIN) {
                if (!cleanWorkmail.equals("demo@gmail.com", ignoreCase = true) || passkey != "Admin") {
                    return Result.failure(
                        IllegalArgumentException("Invalid Admin credentials. Use demo@gmail.com and passkey Admin.")
                    )
                }

                purgeDefaultSampleDataIfNeeded()

                val existing = dao.getProfileOnce(WORKSPACE_ID)
                val profile = UserWorkspaceProfileEntity(
                    userId = WORKSPACE_ID,
                    email = cleanWorkmail,
                    workmail = cleanWorkmail,
                    rememberMe = rememberMe,
                    displayName = "Enterprise Admin",
                    personaRole = PersonaRole.ADMIN.name,
                    teamName = "Admin Operations",
                    organizationName = "Enterprise",
                    licenseActivated = true,
                    licenseKey = existing?.licenseKey ?: "ECHO-2026-PRO",
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
                dao.upsertProfile(profile)

                val session = ActiveSession(
                    sessionId = "admin_${cleanWorkmail.hashCode()}",
                    role = PersonaRole.ADMIN,
                    workmail = cleanWorkmail,
                    displayName = "Enterprise Admin",
                    teamName = "Admin Operations",
                    rememberMe = rememberMe
                )
                sessionPreferences.saveActiveSession(session)
                Result.success(session)
            } else {
                if (passkey.length < 4) {
                    return Result.failure(
                        IllegalArgumentException("Enter your Admin-approved Passkey (at least 4 characters).")
                    )
                }

                val emp = dao.findEmployeeByEmail(cleanWorkmail)
                    ?: return Result.failure(
                        IllegalStateException(
                            "Access denied: '$cleanWorkmail' is not approved by an Admin yet. Ask an Admin (demo@gmail.com) to approve you via AI Provisioning Chat or Active Credentials."
                        )
                    )

                when (EmployeeStatus.fromRaw(emp.status)) {
                    EmployeeStatus.SUSPENDED -> {
                        return Result.failure(
                            IllegalStateException("Access suspended for ${emp.email}. Contact your Admin to reactivate credentials.")
                        )
                    }
                    EmployeeStatus.INVITED -> {
                        return Result.failure(
                            IllegalStateException("Access pending Admin approval for ${emp.email}.")
                        )
                    }
                    EmployeeStatus.ACTIVE -> Unit
                }

                if (emp.passkey != passkey) {
                    return Result.failure(
                        IllegalArgumentException(
                            "Invalid passkey for ${emp.email}. Ask your Admin to check or update your passkey in Active Credentials."
                        )
                    )
                }

                val existing = dao.getProfileOnce(WORKSPACE_ID)
                val profile = UserWorkspaceProfileEntity(
                    userId = WORKSPACE_ID,
                    email = emp.email,
                    workmail = emp.email,
                    rememberMe = rememberMe,
                    displayName = emp.fullName.ifBlank { cleanWorkmail.substringBefore("@") },
                    personaRole = PersonaRole.EMPLOYEE.name,
                    teamName = emp.teamName.ifBlank { "Platform Engineering" },
                    organizationName = "Enterprise",
                    licenseActivated = existing?.licenseActivated ?: true,
                    licenseKey = existing?.licenseKey ?: "ECHO-2026-PRO",
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
                dao.upsertProfile(profile)

                val session = ActiveSession(
                    sessionId = "emp_${emp.id}",
                    role = PersonaRole.EMPLOYEE,
                    workmail = emp.email,
                    displayName = emp.fullName.ifBlank { cleanWorkmail.substringBefore("@") },
                    teamName = emp.teamName.ifBlank { "Platform Engineering" },
                    rememberMe = rememberMe
                )
                sessionPreferences.saveActiveSession(session)
                Result.success(session)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        sessionPreferences.clearActiveSession()
    }

    suspend fun ensureWorkspaceInitialized(
        role: PersonaRole,
        workmail: String,
        displayName: String,
        teamName: String,
        rememberMe: Boolean
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val existing = dao.getProfileOnce(WORKSPACE_ID)
            val cleanWorkmail = workmail.trim().lowercase().ifBlank { "demo@gmail.com" }
            purgeDefaultSampleDataIfNeeded()
            dao.upsertProfile(
                UserWorkspaceProfileEntity(
                    userId = WORKSPACE_ID,
                    email = cleanWorkmail,
                    workmail = cleanWorkmail,
                    rememberMe = rememberMe,
                    displayName = displayName.ifBlank { if (role == PersonaRole.ADMIN) "Enterprise Admin" else "Employee User" },
                    personaRole = role.name,
                    teamName = teamName.ifBlank { "Platform Engineering" },
                    organizationName = "Enterprise",
                    licenseActivated = (role == PersonaRole.ADMIN) || (existing?.licenseActivated == true),
                    licenseKey = existing?.licenseKey ?: if (role == PersonaRole.ADMIN) "ECHO-2026-PRO" else null,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findEmployeeByWorkmail(workmail: String): AuthorizedEmployee? {
        val clean = workmail.trim().lowercase()
        if (clean.isBlank()) return null
        return dao.findEmployeeByEmail(clean)?.toDomain()
    }

    suspend fun switchPersonaRole(role: PersonaRole): Result<Unit> {
        return try {
            dao.updatePersonaRole(WORKSPACE_ID, role.name, System.currentTimeMillis())
            sessionPreferences.updateSessionRole(role)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun activateEnterpriseLicense(licenseKey: String): Result<Unit> {
        return try {
            val cleanKey = licenseKey.trim().take(64)
            require(cleanKey.length >= 4) { "License key must be at least 4 characters." }
            dao.activateLicense(WORKSPACE_ID, cleanKey, PersonaRole.ADMIN.name, System.currentTimeMillis())
            sessionPreferences.updateSessionRole(PersonaRole.ADMIN)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addMemoryDocument(
        title: String,
        category: MemoryCategory,
        sourceFileName: String,
        pageRef: String,
        summary: String,
        content: String,
        pastMistakes: List<String>,
        linkedDocIds: List<String>,
        linkedDocTitles: List<String>,
        teamName: String,
        sharedCrossTeam: Boolean
    ): Result<String> {
        return try {
            val now = System.currentTimeMillis()
            val docId = safeId("mem_${UUID.randomUUID().toString().take(12)}")
            val cleanTitle = title.trim().take(200).ifBlank { "Untitled Memory" }
            val cleanSummary = summary.trim().take(1000).ifBlank { cleanTitle }
            dao.upsertMemoryDocument(
                MemoryDocumentEntity(
                    id = docId,
                    userId = WORKSPACE_ID,
                    title = cleanTitle,
                    category = category.name,
                    sourceFileName = sourceFileName.trim().take(160).ifBlank { "Uploaded_Note.txt" },
                    pageRef = pageRef.trim().take(60).ifBlank { "p.1" },
                    summary = cleanSummary,
                    content = content.trim().take(24000).ifBlank { cleanSummary },
                    pastMistakes = pastMistakes.take(10).map { it.take(400) },
                    linkedDocIds = linkedDocIds.take(10).map { safeId(it) },
                    linkedDocTitles = linkedDocTitles.take(10).map { it.take(200) },
                    teamName = teamName.trim().take(80).ifBlank { "Platform Engineering" },
                    sharedCrossTeam = sharedCrossTeam,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMemoryDocument(docId: String): Result<Unit> {
        return try {
            require(docId.isNotBlank())
            dao.deleteMemoryDocument(docId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addAuthorizedEmployee(
        email: String,
        fullName: String,
        teamName: String,
        roleTitle: String,
        passkey: String = "",
        status: EmployeeStatus = EmployeeStatus.ACTIVE
    ): Result<Unit> {
        return try {
            val cleanEmail = email.trim().lowercase().take(200)
            require(cleanEmail.length >= 3 && cleanEmail.contains("@")) {
                "Enter a valid employee email address."
            }
            val now = System.currentTimeMillis()
            val empId = safeId("emp_${cleanEmail.substringBefore("@")}_${cleanEmail.hashCode()}")
            val resolvedPasskey = passkey.trim().take(64).ifBlank { defaultPasskeyFor(cleanEmail) }
            dao.upsertAuthorizedEmployee(
                AuthorizedEmployeeEntity(
                    id = empId,
                    userId = WORKSPACE_ID,
                    email = cleanEmail,
                    fullName = fullName.trim().take(120).ifBlank { cleanEmail.substringBefore("@") },
                    teamName = teamName.trim().take(80).ifBlank { "Engineering" },
                    roleTitle = roleTitle.trim().take(80).ifBlank { "Engineer" },
                    passkey = resolvedPasskey,
                    status = status.name,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertProvisionedEmployees(
        items: List<ProvisionedEmployeeResult>
    ): Result<Int> {
        return try {
            val now = System.currentTimeMillis()
            val entities = items.take(50).mapNotNull { item ->
                val cleanEmail = item.email.trim().lowercase().take(200)
                if (cleanEmail.length < 3 || !cleanEmail.contains("@")) return@mapNotNull null
                val empId = safeId("emp_${cleanEmail.substringBefore("@")}_${cleanEmail.hashCode()}")
                val resolvedPasskey = item.passkey.trim().take(64).ifBlank { defaultPasskeyFor(cleanEmail) }
                AuthorizedEmployeeEntity(
                    id = empId,
                    userId = WORKSPACE_ID,
                    email = cleanEmail,
                    fullName = item.fullName.trim().take(120).ifBlank { cleanEmail.substringBefore("@") },
                    teamName = item.teamName.trim().take(80).ifBlank { "Platform Engineering" },
                    roleTitle = item.roleTitle.trim().take(80).ifBlank { "Engineer" },
                    passkey = resolvedPasskey,
                    status = EmployeeStatus.ACTIVE.name,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            }
            if (entities.isNotEmpty()) {
                dao.upsertAuthorizedEmployees(entities)
            }
            Result.success(entities.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmployeePasskey(empId: String, newPasskey: String): Result<Unit> {
        return try {
            val cleanPasskey = newPasskey.trim().take(64)
            require(cleanPasskey.length >= 4) { "Passkey must be at least 4 characters." }
            dao.updateEmployeePasskey(empId, cleanPasskey, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmployeeStatus(empId: String, status: EmployeeStatus): Result<Unit> {
        return try {
            dao.updateEmployeeStatus(empId, status.name, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importAuthorizedEmployeesCsv(csvContent: String): Result<Int> {
        return try {
            val now = System.currentTimeMillis()
            val lines = csvContent.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toList()
            val entities = mutableListOf<AuthorizedEmployeeEntity>()
            for (line in lines) {
                if (line.lowercase().startsWith("email,") || line.lowercase().startsWith("name,")) {
                    continue
                }
                val cols = line.split(",").map { it.trim().trim('"') }
                val emailCol = cols.firstOrNull { it.contains("@") } ?: continue
                val nameCol = cols.firstOrNull { !it.contains("@") && it.isNotBlank() }
                    ?: emailCol.substringBefore("@")
                val teamCol = cols.getOrNull(2)?.takeIf { it.isNotBlank() } ?: "Engineering"
                val roleCol = cols.getOrNull(3)?.takeIf { it.isNotBlank() } ?: "Member"
                val passkeyCol = cols.getOrNull(4)?.takeIf { it.length >= 4 }
                    ?: defaultPasskeyFor(emailCol)
                val cleanEmail = emailCol.lowercase().take(200)
                val empId = safeId("emp_${cleanEmail.substringBefore("@")}_${cleanEmail.hashCode()}")
                entities += AuthorizedEmployeeEntity(
                    id = empId,
                    userId = WORKSPACE_ID,
                    email = cleanEmail,
                    fullName = nameCol.take(120),
                    teamName = teamCol.take(80),
                    roleTitle = roleCol.take(80),
                    passkey = passkeyCol.take(64),
                    status = EmployeeStatus.ACTIVE.name,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                if (entities.size >= 50) break
            }
            if (entities.isNotEmpty()) {
                dao.upsertAuthorizedEmployees(entities)
            }
            Result.success(entities.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAuthorizedEmployee(empId: String): Result<Unit> {
        return try {
            dao.deleteAuthorizedEmployee(empId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addSearchHistory(
        queryText: String,
        mode: SearchMode,
        summaryPreview: String,
        similarityScore: Int
    ): Result<Unit> {
        return try {
            val historyId = safeId("hist_${UUID.randomUUID().toString().take(12)}")
            dao.insertSearchHistory(
                SearchHistoryEntryEntity(
                    id = historyId,
                    userId = WORKSPACE_ID,
                    queryText = queryText.trim().take(500).ifBlank { "Memory Query" },
                    mode = mode.name,
                    summaryPreview = summaryPreview.trim().take(1000).ifBlank { "Completed" },
                    similarityScore = similarityScore.coerceIn(0, 100).toLong(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertTeamRadars(entries: List<SeedTeamRadarItem>): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val entities = entries.take(15).map { item ->
                TeamRadarEntryEntity(
                    id = safeId(item.docId),
                    userId = WORKSPACE_ID,
                    teamName = item.teamName.take(80),
                    conversationSummary = item.conversationSummary.take(1500),
                    sharedProblemTitle = item.sharedProblemTitle.take(200),
                    severity = item.severity.name,
                    affectedTeams = item.affectedTeams.take(10).map { it.take(80) },
                    recommendedFix = item.recommendedFix.take(1500),
                    progressPercent = item.progressPercent.coerceIn(0, 100).toLong(),
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            }
            dao.upsertTeamRadars(entities)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun purgeDefaultSampleDataIfNeeded() {
        if (sessionPreferences.isDefaultSamplePurged()) return
        val docIds = SampleEnterpriseDataset.memoryDocuments.map { safeId(it.docId) }
        val empIds = SampleEnterpriseDataset.authorizedEmployees.map { safeId(it.docId) }
        val radarIds = SampleEnterpriseDataset.teamRadars.map { safeId(it.docId) }
        if (docIds.isNotEmpty()) dao.deleteMemoryDocumentsByIds(docIds)
        if (empIds.isNotEmpty()) dao.deleteAuthorizedEmployeesByIds(empIds)
        if (radarIds.isNotEmpty()) dao.deleteTeamRadarsByIds(radarIds)
        sessionPreferences.markDefaultSamplePurged()
    }
}
