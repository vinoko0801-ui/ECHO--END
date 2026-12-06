package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.AuthorizedEmployee
import com.example.model.MemoryDocument
import com.example.model.SearchHistoryEntry
import com.example.model.TeamRadarEntry
import com.example.model.UserWorkspaceProfile
import org.json.JSONArray

class EchoTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }
        }.getOrDefault(emptyList())
    }
}

@Entity(tableName = "user_workspace_profiles")
data class UserWorkspaceProfileEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val workmail: String,
    val rememberMe: Boolean,
    val displayName: String,
    val personaRole: String,
    val teamName: String,
    val organizationName: String,
    val licenseActivated: Boolean,
    val licenseKey: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = UserWorkspaceProfile(
        id = userId,
        userId = userId,
        email = email,
        workmail = workmail,
        rememberMe = rememberMe,
        displayName = displayName,
        personaRole = personaRole,
        teamName = teamName,
        organizationName = organizationName,
        licenseActivated = licenseActivated,
        licenseKey = licenseKey,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "memory_documents")
data class MemoryDocumentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val category: String,
    val sourceFileName: String,
    val pageRef: String,
    val summary: String,
    val content: String,
    val pastMistakes: List<String>,
    val linkedDocIds: List<String>,
    val linkedDocTitles: List<String>,
    val teamName: String,
    val sharedCrossTeam: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = MemoryDocument(
        id = id,
        userId = userId,
        title = title,
        category = category,
        sourceFileName = sourceFileName,
        pageRef = pageRef,
        summary = summary,
        content = content,
        pastMistakes = pastMistakes,
        linkedDocIds = linkedDocIds,
        linkedDocTitles = linkedDocTitles,
        teamName = teamName,
        sharedCrossTeam = sharedCrossTeam,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "authorized_employees")
data class AuthorizedEmployeeEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val email: String,
    val fullName: String,
    val teamName: String,
    val roleTitle: String,
    val passkey: String,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = AuthorizedEmployee(
        id = id,
        userId = userId,
        email = email,
        fullName = fullName,
        teamName = teamName,
        roleTitle = roleTitle,
        passkey = passkey,
        status = status,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "search_history")
data class SearchHistoryEntryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val queryText: String,
    val mode: String,
    val summaryPreview: String,
    val similarityScore: Long,
    val createdAtMillis: Long
) {
    fun toDomain() = SearchHistoryEntry(
        id = id,
        userId = userId,
        queryText = queryText,
        mode = mode,
        summaryPreview = summaryPreview,
        similarityScore = similarityScore,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "team_radars")
data class TeamRadarEntryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val teamName: String,
    val conversationSummary: String,
    val sharedProblemTitle: String,
    val severity: String,
    val affectedTeams: List<String>,
    val recommendedFix: String,
    val progressPercent: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = TeamRadarEntry(
        id = id,
        userId = userId,
        teamName = teamName,
        conversationSummary = conversationSummary,
        sharedProblemTitle = sharedProblemTitle,
        severity = severity,
        affectedTeams = affectedTeams,
        recommendedFix = recommendedFix,
        progressPercent = progressPercent,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}
