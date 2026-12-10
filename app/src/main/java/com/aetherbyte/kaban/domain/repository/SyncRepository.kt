package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.data.cloud.FirstSyncChoice
import com.aetherbyte.kaban.domain.model.AccountInspection
import com.aetherbyte.kaban.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    val status: Flow<SyncStatus>
    suspend fun syncNow(): AppResult<Unit>
    suspend fun inspectAccount(): AppResult<AccountInspection>
    suspend fun completeFirstSync(choice: FirstSyncChoice): AppResult<Unit>
    suspend fun deleteCloudData(): AppResult<Unit>
}
