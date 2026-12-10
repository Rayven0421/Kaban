package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.data.cloud.FirstSyncChoice
import com.aetherbyte.kaban.domain.model.AccountInspection
import com.aetherbyte.kaban.domain.model.SyncState
import com.aetherbyte.kaban.domain.model.SyncStatus
import com.aetherbyte.kaban.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeSyncRepository(
    initialStatus: SyncStatus = SyncStatus(state = SyncState.SIGNED_OUT, pendingCount = 0)
) : SyncRepository {

    private val _status = MutableStateFlow(initialStatus)
    override val status: Flow<SyncStatus> = _status.asStateFlow()

    var failNext = false
    var inspectAccountResult: AccountInspection = AccountInspection(
        cloudCurrency = null,
        cloudHasData = false,
        localHasData = false,
        lastSyncedUid = null
    )

    fun setStatus(newStatus: SyncStatus) {
        _status.value = newStatus
    }

    override suspend fun syncNow(): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _status.update { it.copy(state = SyncState.IDLE) }
        return AppResult.Success(Unit)
    }

    override suspend fun inspectAccount(): AppResult<AccountInspection> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        return AppResult.Success(inspectAccountResult)
    }

    override suspend fun completeFirstSync(choice: FirstSyncChoice): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        _status.update { it.copy(state = SyncState.IDLE) }
        return AppResult.Success(Unit)
    }

    override suspend fun deleteCloudData(): AppResult<Unit> {
        if (failNext) return AppResult.Failure(AppError.Storage)
        return AppResult.Success(Unit)
    }
}
