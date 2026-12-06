package com.example.model

enum class PersonaRole(val label: String) {
    ADMIN("Admin"),
    EMPLOYEE("Employee");

    companion object {
        fun fromRaw(raw: String?): PersonaRole =
            entries.firstOrNull { it.name == raw } ?: EMPLOYEE
    }
}

enum class MemoryCategory(val label: String) {
    PROJECT("Projects"),
    DISCUSSION("Discussion"),
    SOLVED_PROBLEM("Solved Problems"),
    BUG("Bugs"),
    GMAIL_DETAIL("Gmail Details"),
    RECENT_PROBLEM("Recent Problems"),
    POLICY("Policies");

    companion object {
        fun fromRaw(raw: String?): MemoryCategory =
            entries.firstOrNull { it.name == raw } ?: PROJECT
    }
}

enum class EmployeeStatus(val label: String) {
    ACTIVE("Active"),
    INVITED("Invited"),
    SUSPENDED("Suspended");

    companion object {
        fun fromRaw(raw: String?): EmployeeStatus =
            entries.firstOrNull { it.name == raw } ?: INVITED
    }
}

enum class SearchMode(val label: String) {
    ASK_MEMORY("Ask Memory"),
    ANALYZE_PROJECT("Analyze Project");

    companion object {
        fun fromRaw(raw: String?): SearchMode =
            entries.firstOrNull { it.name == raw } ?: ASK_MEMORY
    }
}

enum class RadarSeverity(val label: String) {
    HIGH("High Impact"),
    MEDIUM("Medium Impact"),
    LOW("Low Impact");

    companion object {
        fun fromRaw(raw: String?): RadarSeverity =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class AdminWorkspaceTab(val label: String) {
    AI_PROVISIONING_CHAT("AI Provisioning Chat"),
    TEAMS_RADAR("Teams Radar"),
    ACTIVE_CREDENTIALS("Active Credentials")
}

enum class AppViewMode(val label: String) {
    AUTO("Auto"),
    DESKTOP_FULLSCREEN("Desktop"),
    MOBILE("Mobile")
}

data class ActiveSession(
    val sessionId: String,
    val role: PersonaRole,
    val workmail: String,
    val displayName: String,
    val teamName: String,
    val rememberMe: Boolean
)

data class UserWorkspaceProfile(
    val id: String = "",
    val userId: String = "",
    val email: String = "",
    val workmail: String = "",
    val rememberMe: Boolean = false,
    val displayName: String = "",
    val personaRole: String = PersonaRole.EMPLOYEE.name,
    val teamName: String = "Platform Engineering",
    val organizationName: String = "Enterprise",
    val licenseActivated: Boolean = false,
    val licenseKey: String? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val resolvedRole: PersonaRole
        get() = PersonaRole.fromRaw(personaRole)
}

data class MemoryDocument(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = MemoryCategory.PROJECT.name,
    val sourceFileName: String = "",
    val pageRef: String = "p.1",
    val summary: String = "",
    val content: String = "",
    val pastMistakes: List<String> = emptyList(),
    val linkedDocIds: List<String> = emptyList(),
    val linkedDocTitles: List<String> = emptyList(),
    val teamName: String = "Platform Engineering",
    val sharedCrossTeam: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val resolvedCategory: MemoryCategory
        get() = MemoryCategory.fromRaw(category)
}

data class AuthorizedEmployee(
    val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val teamName: String = "",
    val roleTitle: String = "",
    val passkey: String = "",
    val status: String = EmployeeStatus.ACTIVE.name,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val resolvedStatus: EmployeeStatus
        get() = EmployeeStatus.fromRaw(status)
}

data class SearchHistoryEntry(
    val id: String = "",
    val userId: String = "",
    val queryText: String = "",
    val mode: String = SearchMode.ASK_MEMORY.name,
    val summaryPreview: String = "",
    val similarityScore: Long = 0L,
    val createdAtMillis: Long = 0L
) {
    val resolvedMode: SearchMode
        get() = SearchMode.fromRaw(mode)
}

data class TeamRadarEntry(
    val id: String = "",
    val userId: String = "",
    val teamName: String = "",
    val conversationSummary: String = "",
    val sharedProblemTitle: String = "",
    val severity: String = RadarSeverity.MEDIUM.name,
    val affectedTeams: List<String> = emptyList(),
    val recommendedFix: String = "",
    val progressPercent: Long = 72L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val resolvedSeverity: RadarSeverity
        get() = RadarSeverity.fromRaw(severity)
}

data class EchoCitation(
    val docId: String,
    val sourceFileName: String,
    val pageRef: String,
    val title: String,
    val summary: String,
    val content: String,
    val teamName: String,
    val category: MemoryCategory
)

data class ProvisionedEmployeeResult(
    val fullName: String,
    val email: String,
    val passkey: String,
    val teamName: String,
    val roleTitle: String
)

data class DifferentiationRow(
    val aspect: String,
    val currentOrUploadedValue: String,
    val referenceMemoryValue: String,
    val verdict: String = ""
)

data class DifferentiationTable(
    val title: String = "Differentiation Table",
    val leftColumnHeader: String,
    val rightColumnHeader: String,
    val rows: List<DifferentiationRow>
)

data class EmployeeSimilarityInsight(
    val similarityPercent: Int,
    val matchedFileName: String,
    val matchedPageRef: String,
    val matchedTeamName: String,
    val solvedByAnotherTeam: Boolean,
    val crossTeamSummary: String,
    val insightsAndPastNotes: List<String>,
    val hasRelevantMatch: Boolean = true,
    val isComparison: Boolean = false,
    val differentiationTable: DifferentiationTable? = null
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val citations: List<EchoCitation> = emptyList(),
    val provisionedEmployees: List<ProvisionedEmployeeResult> = emptyList(),
    val similarityInsight: EmployeeSimilarityInsight? = null,
    val isStreaming: Boolean = false
)

data class ClassifiedDocumentDraft(
    val title: String,
    val category: MemoryCategory,
    val summary: String,
    val pastMistakes: List<String>,
    val teamName: String,
    val sharedCrossTeam: Boolean
)

data class ProjectAnalysisResult(
    val projectTitle: String,
    val similarityPercent: Int,
    val matchedSourceTitle: String,
    val matchedPageRef: String,
    val pastMistakes: List<String>,
    val sharedCrossTeam: Boolean,
    val sharedTeamsLabel: String,
    val policyConflictDetected: Boolean,
    val policyConflictReason: String,
    val bestRecommendedApproach: String,
    val citations: List<EchoCitation>
)

data class ProactiveAlert(
    val isPolicyConflict: Boolean,
    val title: String,
    val subtitle: String,
    val matchPercent: Int,
    val linkedDocId: String? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
