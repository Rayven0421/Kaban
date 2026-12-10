package com.aetherbyte.kaban.data.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.preferences.PreferencesDataSource
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataSource: PreferencesDataSource
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataSource.preferences

    override suspend fun setThemeMode(mode: ThemeMode): AppResult<Unit> = safeCall {
        dataSource.setThemeMode(mode)
    }

    override suspend fun setCurrency(code: String): AppResult<Unit> = safeCall {
        dataSource.setCurrency(code)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean): AppResult<Unit> = safeCall {
        dataSource.setOnboardingCompleted(completed)
    }

    override suspend fun setLastBackupAt(epochMs: Long): AppResult<Unit> = safeCall {
        dataSource.setLastBackupAt(epochMs)
    }

    override suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit> = safeCall {
        dataSource.setBiometricEnabled(enabled)
    }

    override suspend fun setDisplayName(name: String?): AppResult<Unit> = safeCall {
        dataSource.setDisplayName(name)
    }

    override suspend fun setWelcomeSeen(seen: Boolean): AppResult<Unit> = safeCall {
        dataSource.setWelcomeSeen(seen)
    }

    override suspend fun deviceId(): String = dataSource.deviceId()
}
