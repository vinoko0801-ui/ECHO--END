package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EchoDao {
    @Query("SELECT * FROM user_workspace_profiles WHERE userId = :workspaceId LIMIT 1")
    fun observeProfile(workspaceId: String): Flow<UserWorkspaceProfileEntity?>

    @Query("SELECT * FROM user_workspace_profiles WHERE userId = :workspaceId LIMIT 1")
    suspend fun getProfileOnce(workspaceId: String): UserWorkspaceProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserWorkspaceProfileEntity)

    @Query("UPDATE user_workspace_profiles SET personaRole = :role, updatedAtMillis = :updatedAt WHERE userId = :workspaceId")
    suspend fun updatePersonaRole(workspaceId: String, role: String, updatedAt: Long)

    @Query("UPDATE user_workspace_profiles SET licenseActivated = 1, licenseKey = :licenseKey, personaRole = :role, updatedAtMillis = :updatedAt WHERE userId = :workspaceId")
    suspend fun activateLicense(workspaceId: String, licenseKey: String, role: String, updatedAt: Long)

    @Query("SELECT * FROM memory_documents ORDER BY createdAtMillis DESC")
    fun observeMemoryDocuments(): Flow<List<MemoryDocumentEntity>>

    @Query("SELECT COUNT(*) FROM memory_documents")
    suspend fun countMemoryDocuments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryDocument(doc: MemoryDocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryDocuments(docs: List<MemoryDocumentEntity>)

    @Query("DELETE FROM memory_documents WHERE id = :docId")
    suspend fun deleteMemoryDocument(docId: String)

    @Query("DELETE FROM memory_documents WHERE id IN (:ids)")
    suspend fun deleteMemoryDocumentsByIds(ids: List<String>)

    @Query("SELECT * FROM authorized_employees ORDER BY createdAtMillis DESC")
    fun observeAuthorizedEmployees(): Flow<List<AuthorizedEmployeeEntity>>

    @Query("SELECT * FROM authorized_employees WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findEmployeeByEmail(email: String): AuthorizedEmployeeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuthorizedEmployee(emp: AuthorizedEmployeeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuthorizedEmployees(employees: List<AuthorizedEmployeeEntity>)

    @Query("UPDATE authorized_employees SET passkey = :newPasskey, updatedAtMillis = :updatedAt WHERE id = :empId")
    suspend fun updateEmployeePasskey(empId: String, newPasskey: String, updatedAt: Long)

    @Query("UPDATE authorized_employees SET status = :status, updatedAtMillis = :updatedAt WHERE id = :empId")
    suspend fun updateEmployeeStatus(empId: String, status: String, updatedAt: Long)

    @Query("DELETE FROM authorized_employees WHERE id = :empId")
    suspend fun deleteAuthorizedEmployee(empId: String)

    @Query("DELETE FROM authorized_employees WHERE id IN (:ids)")
    suspend fun deleteAuthorizedEmployeesByIds(ids: List<String>)

    @Query("SELECT * FROM search_history ORDER BY createdAtMillis DESC")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(entry: SearchHistoryEntryEntity)

    @Query("SELECT * FROM team_radars ORDER BY createdAtMillis DESC")
    fun observeTeamRadars(): Flow<List<TeamRadarEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeamRadars(radars: List<TeamRadarEntryEntity>)

    @Query("DELETE FROM team_radars WHERE id IN (:ids)")
    suspend fun deleteTeamRadarsByIds(ids: List<String>)
}
