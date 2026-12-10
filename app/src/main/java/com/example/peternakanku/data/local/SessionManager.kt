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

