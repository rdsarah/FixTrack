package com.example.fixtrack_final.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val IS_LOGGED_IN_KEY = stringPreferencesKey("is_logged_in")
    }

    val userRoleFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_ROLE_KEY] ?: "RESIDENT"
    }

    val userIdFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    val userEmailFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_EMAIL_KEY]
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN_KEY] == "true"
    }

    suspend fun saveUserRole(role: String) {
        context.dataStore.edit { mutablePreferences: MutablePreferences ->
            mutablePreferences.set(USER_ROLE_KEY, role)
        }
    }

    suspend fun saveUserSession(userId: String, email: String, role: String) {
        context.dataStore.edit { mutablePreferences: MutablePreferences ->
            mutablePreferences.set(USER_ID_KEY, userId)
            mutablePreferences.set(USER_EMAIL_KEY, email)
            mutablePreferences.set(USER_ROLE_KEY, role)
            mutablePreferences.set(IS_LOGGED_IN_KEY, "true")
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { mutablePreferences: MutablePreferences ->
            mutablePreferences.set(USER_ID_KEY, "")
            mutablePreferences.set(USER_EMAIL_KEY, "")
            mutablePreferences.set(IS_LOGGED_IN_KEY, "false")
        }
    }
}
