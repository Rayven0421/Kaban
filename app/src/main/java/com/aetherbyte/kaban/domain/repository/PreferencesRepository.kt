package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode): AppResult<Unit>
    suspend fun setCurrency(code: String): AppResult<Unit>
    suspend fun setOnboardingCompleted(completed: Boolean = true): AppResult<Unit>
    suspend fun setLastBackupAt(epochMs: Long): AppResult<Unit>
    suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit>
    suspend fun setDisplayName(name: String?): AppResult<Unit>
    suspend fun setWelcomeSeen(seen: Boolean = true): AppResult<Unit>
    suspend fun deviceId(): String
}
