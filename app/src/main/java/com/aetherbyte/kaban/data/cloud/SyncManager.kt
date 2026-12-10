package com.aetherbyte.kaban.data.cloud

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ApplicationScope
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.domain.model.AccountInspection
import com.aetherbyte.kaban.domain.model.SyncState
import com.aetherbyte.kaban.domain.model.SyncStatus
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(FlowPreview::class)
@Singleton
class SyncManager @Inject constructor(
    @ApplicationScope private val scope: CoroutineScope,
    private val authRepository: AuthRepository,
    private val syncEngine: SyncEngine,
    private val networkMonitor: NetworkMonitor,
    private val categoryDao: CategoryDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val preferencesRepository: PreferencesRepository,
    private val dataManagementRepository: DataManagementRepository,
    private val remoteDataSource: RemoteDataSource,
    private val cloudAvailability: CloudAvailability,
    private val clock: Clock
) : SyncRepository {

    private val _status = MutableStateFlow(SyncStatus(state = SyncState.SIGNED_OUT, pendingCount = 0))
    override val status: Flow<SyncStatus> = _status.asStateFlow()

    private val isForeground = MutableStateFlow(true)
    private var failureCount = 0
    private var isStarted = false
    private var syncJob: Job? = null

    val pendingCountFlow: Flow<Int> = combine(
        categoryDao.pendingCount(),
        savingsGoalDao.pendingCount(),
        budgetDao.pendingCount(),
        transactionDao.pendingCount(),
        pendingDeletionDao.count()
    ) { c, g, b, t, pd -> c + g + b + t + pd }.distinctUntilChanged()

    fun start() {
        if (isStarted) return
        isStarted = true

        if (!cloudAvailability.isAvailable) {
            _status.value = SyncStatus(state = SyncState.UNAVAILABLE, pendingCount = 0)
            return
        }

        // Register process lifecycle observer
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                isForeground.value = true
            }

            override fun onStop(owner: LifecycleOwner) {
                isForeground.value = false
            }
        })

        // Main sync triggers collector
        scope.launch {
            combine(
                authRepository.currentUser,
                networkMonitor.isOnline,
                pendingCountFlow,
                isForeground
            ) { user, isOnline, pendingCount, inForeground ->
                SyncTrigger(user?.uid, isOnline, pendingCount, inForeground)
            }.collect { trigger ->
                val uid = trigger.uid
                if (uid == null) {
                    _status.value = SyncStatus(state = SyncState.SIGNED_OUT, pendingCount = trigger.pendingCount)
                } else if (!trigger.isOnline) {
                    _status.value = SyncStatus(state = SyncState.OFFLINE, pendingCount = trigger.pendingCount)
                } else {
                    // Triggers sync when signed in and online
                    runSyncPass(uid, trigger.pendingCount)
                }
            }
        }

        // Debounced pending count trigger
        pendingCountFlow
            .debounce(3000L)
            .onEach { count ->
                val user = authRepository.currentUser.first()
                val online = networkMonitor.isOnline.first()
                if (user != null && online && cloudAvailability.isAvailable) {
                    runSyncPass(user.uid, count)
                }
            }
            .launchIn(scope)

        // Realtime change signal listener
        scope.launch {
            authRepository.currentUser.collect { user ->
                if (user != null && cloudAvailability.isAvailable) {
                    remoteDataSource.observeChangeSignal(user.uid).collect { signal ->
                        if (signal != null && isForeground.value && networkMonitor.isOnline.first()) {
                            val myDeviceId = preferencesRepository.deviceId()
                            if (signal.deviceId != myDeviceId) {
                                runSyncPass(user.uid, pendingCountFlow.first())
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun runSyncPass(uid: String, pendingCount: Int) {
        if (!cloudAvailability.isAvailable) return
        _status.value = _status.value.copy(state = SyncState.SYNCING, pendingCount = pendingCount)
        val result = syncEngine.syncOnce(uid)
        if (result is AppResult.Success) {
            failureCount = 0
            val newPending = pendingCountFlow.first()
            _status.value = SyncStatus(
                state = SyncState.IDLE,
                pendingCount = newPending,
                lastSyncedAtEpochMs = clock.millis()
            )
        } else {
            failureCount++
            val state = if (failureCount >= 3) SyncState.ERROR else SyncState.SYNCING
            _status.value = SyncStatus(
                state = state,
                pendingCount = pendingCount,
                errorMessage = "Sync failed"
            )
            val delayMs = SyncBackoff.nextDelayMs(failureCount)
            delay(delayMs)
        }
    }

    override suspend fun syncNow(): AppResult<Unit> {
        val user = authRepository.currentUser.first() ?: return AppResult.Failure(
            com.aetherbyte.kaban.core.common.AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.NOT_SIGNED_IN)
        )
        if (!networkMonitor.isOnline.first()) {
            return AppResult.Failure(
                com.aetherbyte.kaban.core.common.AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.OFFLINE)
            )
        }
        scope.launch {
            runSyncPass(user.uid, pendingCountFlow.first())
        }
        return AppResult.Success(Unit)
    }

    override suspend fun inspectAccount(): AppResult<AccountInspection> {
        val user = authRepository.currentUser.first() ?: return AppResult.Failure(
            com.aetherbyte.kaban.core.common.AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.NOT_SIGNED_IN)
        )
        val profileRes = remoteDataSource.getProfile(user.uid)
        val cloudProfile = if (profileRes is AppResult.Success) profileRes.value else null
        val hasDataRes = remoteDataSource.hasAnyData(user.uid)
        val cloudHasData = if (hasDataRes is AppResult.Success) hasDataRes.value else false

        val localHasData = (pendingCountFlow.first() > 0) || (categoryDao.observeAll().first().isNotEmpty())
        val prefs = preferencesRepository.preferences.first()

        return AppResult.Success(
            AccountInspection(
                cloudCurrency = cloudProfile?.currencyCode,
                cloudHasData = cloudHasData,
                localHasData = localHasData,
                lastSyncedUid = null
            )
        )
    }

    override suspend fun completeFirstSync(choice: FirstSyncChoice): AppResult<Unit> {
        val user = authRepository.currentUser.first() ?: return AppResult.Failure(
            com.aetherbyte.kaban.core.common.AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.NOT_SIGNED_IN)
        )
        return syncEngine.firstSync(user.uid, choice)
    }

    override suspend fun deleteCloudData(): AppResult<Unit> {
        val user = authRepository.currentUser.first() ?: return AppResult.Failure(
            com.aetherbyte.kaban.core.common.AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.NOT_SIGNED_IN)
        )
        return remoteDataSource.deleteAllUserData(user.uid)
    }

    private data class SyncTrigger(
        val uid: String?,
        val isOnline: Boolean,
        val pendingCount: Int,
        val isForeground: Boolean
    )
}
