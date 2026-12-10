package com.aetherbyte.kaban.data.preferences

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val DEVICE_ID = stringPreferencesKey("device_id")
    }

    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e("Kaban", "Error reading preferences DataStore", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeModeString = prefs[Keys.THEME_MODE]
            val themeMode = themeModeString?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM

            val currencyCode = prefs[Keys.CURRENCY_CODE] ?: "PHP"
            val onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            val lastBackupAt = prefs[Keys.LAST_BACKUP_AT]
            val biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false
            val displayName = prefs[Keys.DISPLAY_NAME]
            val welcomeSeen = prefs[Keys.WELCOME_SEEN] ?: false

            UserPreferences(
                themeMode = themeMode,
                currencyCode = currencyCode,
                onboardingCompleted = onboardingCompleted,
                lastBackupAtEpochMs = lastBackupAt,
                biometricEnabled = biometricEnabled,
                displayName = displayName,
                welcomeSeen = welcomeSeen
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setCurrency(code: String) {
        dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = code
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setLastBackupAt(epochMs: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_BACKUP_AT] = epochMs
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setDisplayName(name: String?) {
        dataStore.edit { prefs ->
            val trimmed = name?.trim()
            if (trimmed.isNullOrBlank()) {
                prefs.remove(Keys.DISPLAY_NAME)
            } else {
                prefs[Keys.DISPLAY_NAME] = trimmed
            }
        }
    }

    suspend fun setWelcomeSeen(seen: Boolean = true) {
        dataStore.edit { prefs ->
            prefs[Keys.WELCOME_SEEN] = seen
        }
    }

    suspend fun deviceId(): String {
        val prefs = dataStore.data.first()
        val existing = prefs[Keys.DEVICE_ID]
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val newId = UUID.randomUUID().toString()
        dataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.DEVICE_ID] = newId
        }
        return newId
    }
}
