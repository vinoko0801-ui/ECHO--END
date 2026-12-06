package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ActiveSession
import com.example.model.PersonaRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "echo_session_prefs"
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val SESSION_ID = stringPreferencesKey("session_id")
        val ROLE = stringPreferencesKey("role")
        val WORKMAIL = stringPreferencesKey("workmail")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val TEAM_NAME = stringPreferencesKey("team_name")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val SAVED_WORKMAIL = stringPreferencesKey("saved_workmail")
        val PURGED_DEFAULT_SAMPLE_V1 = booleanPreferencesKey("purged_default_sample_v1")
    }

    val activeSession: Flow<ActiveSession?> = context.sessionDataStore.data.map { prefs ->
        if (prefs[Keys.IS_SIGNED_IN] != true) {
            null
        } else {
            val workmail = prefs[Keys.WORKMAIL].orEmpty()
            val role = PersonaRole.fromRaw(prefs[Keys.ROLE])
            ActiveSession(
                sessionId = prefs[Keys.SESSION_ID].orEmpty().ifBlank { "nexatech_workspace" },
                role = role,
                workmail = workmail,
                displayName = prefs[Keys.DISPLAY_NAME].orEmpty().ifBlank { "Workspace User" },
                teamName = prefs[Keys.TEAM_NAME].orEmpty().ifBlank { "General" },
                rememberMe = prefs[Keys.REMEMBER_ME] ?: false
            )
        }
    }

    val rememberedWorkmail: Flow<String> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.SAVED_WORKMAIL].orEmpty()
    }

    suspend fun isDefaultSamplePurged(): Boolean {
        return context.sessionDataStore.data.first()[Keys.PURGED_DEFAULT_SAMPLE_V1] == true
    }

    suspend fun markDefaultSamplePurged() {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.PURGED_DEFAULT_SAMPLE_V1] = true
        }
    }

    suspend fun saveActiveSession(session: ActiveSession) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = true
            prefs[Keys.SESSION_ID] = session.sessionId
            prefs[Keys.ROLE] = session.role.name
            prefs[Keys.WORKMAIL] = session.workmail
            prefs[Keys.DISPLAY_NAME] = session.displayName
            prefs[Keys.TEAM_NAME] = session.teamName
            prefs[Keys.REMEMBER_ME] = session.rememberMe
            if (session.rememberMe && session.workmail.isNotBlank()) {
                prefs[Keys.SAVED_WORKMAIL] = session.workmail
            } else if (!session.rememberMe) {
                prefs.remove(Keys.SAVED_WORKMAIL)
            }
        }
    }

    suspend fun updateSessionRole(role: PersonaRole) {
        context.sessionDataStore.edit { prefs ->
            if (prefs[Keys.IS_SIGNED_IN] == true) {
                prefs[Keys.ROLE] = role.name
            }
        }
    }

    suspend fun clearActiveSession() {
        context.sessionDataStore.edit { prefs ->
            val remember = prefs[Keys.REMEMBER_ME] ?: false
            val savedMail = prefs[Keys.SAVED_WORKMAIL]
            prefs[Keys.IS_SIGNED_IN] = false
            prefs.remove(Keys.SESSION_ID)
            prefs.remove(Keys.ROLE)
            prefs.remove(Keys.WORKMAIL)
            prefs.remove(Keys.DISPLAY_NAME)
            prefs.remove(Keys.TEAM_NAME)
            if (!remember) {
                prefs.remove(Keys.SAVED_WORKMAIL)
            } else if (!savedMail.isNullOrBlank()) {
                prefs[Keys.SAVED_WORKMAIL] = savedMail
            }
        }
    }
}
