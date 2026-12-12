package com.emirgasic.forecastfm.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore("auth_prefs")

@Serializable
data class SavedAccountSession(
    val userId: String,
    val email: String,
    val token: String,
    val refreshToken: String,
    val username: String = "",
    val profileImageUrl: String = ""
)

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
        private val SAVED_ACCOUNTS_KEY = stringPreferencesKey("saved_accounts")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun saveTokens(
        token: String,
        refreshToken: String,
        userId: String,
        email: String,
        username: String = "",
        profileImageUrl: String = ""
    ) {
        val currentSaved = getSavedAccounts().first()
        val existing = currentSaved.firstOrNull { it.userId == userId }

        val updatedAccount = SavedAccountSession(
            userId = userId,
            email = email.ifBlank { existing?.email.orEmpty() },
            token = token,
            refreshToken = refreshToken,
            username = username.ifBlank { existing?.username.orEmpty() },
            profileImageUrl = profileImageUrl.ifBlank { existing?.profileImageUrl.orEmpty() }
        )

        val updatedList = currentSaved
            .filterNot { it.userId == userId } + updatedAccount

        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[REFRESH_TOKEN_KEY] = refreshToken
            preferences[USER_ID_KEY] = userId
            preferences[EMAIL_KEY] = updatedAccount.email
            preferences[SAVED_ACCOUNTS_KEY] = json.encodeToString(updatedList)
        }
    }

    suspend fun updateAccountProfile(
        userId: String,
        username: String,
        profileImageUrl: String,
        email: String? = null
    ) {
        val currentSaved = getSavedAccounts().first()
        val updatedList = currentSaved.map { account ->
            if (account.userId == userId) {
                account.copy(
                    username = username.ifBlank { account.username },
                    profileImageUrl = profileImageUrl.ifBlank { account.profileImageUrl },
                    email = email?.takeIf { it.isNotBlank() } ?: account.email
                )
            } else {
                account
            }
        }

        context.dataStore.edit { preferences ->
            preferences[SAVED_ACCOUNTS_KEY] = json.encodeToString(updatedList)
        }
    }

    suspend fun switchToAccount(userId: String): Boolean {
        val target = getSavedAccounts().first().firstOrNull { it.userId == userId } ?: return false
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = target.token
            preferences[REFRESH_TOKEN_KEY] = target.refreshToken
            preferences[USER_ID_KEY] = target.userId
            preferences[EMAIL_KEY] = target.email
        }
        return true
    }

    suspend fun removeSavedAccount(userId: String) {
        val currentUserId = getUserId().first()
        val remaining = getSavedAccounts().first().filterNot { it.userId == userId }

        context.dataStore.edit { preferences ->
            preferences[SAVED_ACCOUNTS_KEY] = json.encodeToString(remaining)
            if (currentUserId == userId) {
                preferences.remove(TOKEN_KEY)
                preferences.remove(REFRESH_TOKEN_KEY)
                preferences.remove(USER_ID_KEY)
                preferences.remove(EMAIL_KEY)
            }
        }
    }

    fun getSavedAccounts(): Flow<List<SavedAccountSession>> {
        return context.dataStore.data.map { preferences ->
            val raw = preferences[SAVED_ACCOUNTS_KEY] ?: return@map emptyList()
            try {
                json.decodeFromString<List<SavedAccountSession>>(raw)
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun clearTokens() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(EMAIL_KEY)
        }
    }

    fun getToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }
    }

    fun getRefreshToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[REFRESH_TOKEN_KEY]
        }
    }

    fun getUserId(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[USER_ID_KEY]
        }
    }

    fun getUserEmail(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[EMAIL_KEY]
        }
    }

    fun isLoggedIn(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY] != null
        }
    }
}