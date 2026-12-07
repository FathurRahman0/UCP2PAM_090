package com.example.ternakku.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ternakku.data.model.UserResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

/** Sesi yang tersimpan di perangkat. */
data class StoredSession(
    val token: String?,
    val user: UserResponse?
)

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("user_username")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
    }

    val token: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    val session: Flow<StoredSession> = context.dataStore.data.map { preferences ->
        val id = preferences[USER_ID_KEY]
        val username = preferences[USERNAME_KEY]

        val user = if (id != null && username != null) {
            UserResponse(
                id = id,
                username = username,
                email = preferences[EMAIL_KEY]
            )
        } else {
            null
        }

        StoredSession(
            token = preferences[TOKEN_KEY],
            user = user
        )
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    /** Menyimpan token dan data user dalam satu transaksi. */
    suspend fun saveSession(token: String, user: UserResponse) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[USER_ID_KEY] = user.id
            preferences[USERNAME_KEY] = user.username
            if (user.email != null) {
                preferences[EMAIL_KEY] = user.email
            } else {
                preferences.remove(EMAIL_KEY)
            }
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }

    /** Menghapus token dan data user (dipakai saat logout). */
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(USERNAME_KEY)
            preferences.remove(EMAIL_KEY)
        }
    }
}