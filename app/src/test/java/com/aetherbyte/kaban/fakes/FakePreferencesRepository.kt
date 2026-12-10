package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

class FakePreferencesRepository(
    initialPreferences: UserPreferences = UserPreferences()
) : PreferencesRepository {

    private val _preferences = MutableStateFlow(initialPreferences)
    var failNext = false

    override val preferences: Flow<UserPreferences> = _preferences

    override suspend fun setThemeMode(mode: ThemeMode): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(themeMode = mode) }
        return AppResult.Success(Unit)
    }

    override suspend fun setCurrency(code: String): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(currencyCode = code) }
        return AppResult.Success(Unit)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(onboardingCompleted = completed) }
        return AppResult.Success(Unit)
    }

    override suspend fun setLastBackupAt(epochMs: Long): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(lastBackupAtEpochMs = epochMs) }
        return AppResult.Success(Unit)
    }

    override suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(biometricEnabled = enabled) }
        return AppResult.Success(Unit)
    }

    override suspend fun setDisplayName(name: String?): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(displayName = name?.trim()?.takeIf { it.isNotBlank() }) }
        return AppResult.Success(Unit)
    }

    override suspend fun setWelcomeSeen(seen: Boolean): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _preferences.update { it.copy(welcomeSeen = seen) }
        return AppResult.Success(Unit)
    }

    override suspend fun deviceId(): String = "fake_device_id_123"
}
