package com.aetherbyte.kaban.data.cloud

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

object SyncSchedulerLogic {
    fun shouldSchedule(pendingCount: Int, isSignedIn: Boolean, isAvailable: Boolean): Boolean {
        return pendingCount > 0 && isSignedIn && isAvailable
    }
}

@Singleton
class SyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cloudAvailability: CloudAvailability
) {
    fun enqueueIfNeeded(pendingCount: Int, isSignedIn: Boolean) {
        if (!SyncSchedulerLogic.shouldSchedule(pendingCount, isSignedIn, cloudAvailability.isAvailable)) {
            cancel()
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        const val WORK_NAME = "kaban_sync"
    }
}
