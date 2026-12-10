package com.example.peternakanku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ternakku_session")

data class UserSession(
    val token: String = "",
    val username: String = "",
    val email: String = ""
) {
    val isLoggedIn: Boolean get() = token.isNotBlank()
}

class SessionManager(private val context: Context) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            token = prefs[KEY_TOKEN] ?: "",
            username = prefs[KEY_USERNAME] ?: "",
            email = prefs[KEY_EMAIL] ?: ""
        )
    }

    suspend fun getToken(): String {
        return context.dataStore.data.map { it[KEY_TOKEN] ?: "" }.first()
    }

    suspend fun saveSession(token: String, username: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USERNAME] = username
            prefs[KEY_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
