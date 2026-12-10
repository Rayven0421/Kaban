package com.aetherbyte.kaban.data.cloud

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.repository.AuthRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncEngine: SyncEngine,
    private val authRepository: AuthRepository,
    private val cloudAvailability: CloudAvailability
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!cloudAvailability.isAvailable) {
            return Result.success()
        }

        val currentUser = authRepository.currentUser.first() ?: return Result.success()

        val syncResult = syncEngine.syncOnce(currentUser.uid)
        return if (syncResult is AppResult.Success) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
