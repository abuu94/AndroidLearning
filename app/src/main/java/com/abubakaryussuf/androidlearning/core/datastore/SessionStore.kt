package com.abubakaryussuf.androidlearning.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shoplocal_prefs")

class SessionStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map {
        !it[Keys.ACCESS_TOKEN].isNullOrBlank()
    }

    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.ONBOARDING_DONE] ?: false
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.DARK_MODE] ?: false
    }

    fun getAccessTokenBlocking(): String? = runBlocking {
        context.dataStore.data.first()[Keys.ACCESS_TOKEN]
    }

    fun getRefreshTokenBlocking(): String? = runBlocking {
        context.dataStore.data.first()[Keys.REFRESH_TOKEN]
    }

    suspend fun saveTokens(access: String, refresh: String, email: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = access
            prefs[Keys.REFRESH_TOKEN] = refresh
            if (email != null) prefs[Keys.USER_EMAIL] = email
        }
    }

    suspend fun clearTokens() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_EMAIL)
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }
}
