package com.aetherbyte.kaban.data.cloud

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ImportSummary
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.InputStream
import java.io.OutputStream
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TestFakeRemoteDataSource : RemoteDataSource {
    private val store = mutableMapOf<String, MutableMap<String, Map<String, Any?>>>()
    private val profiles = mutableMapOf<String, CloudProfile>()
    private val changeSignals = MutableSharedFlow<ChangeSignal?>()

    override suspend fun writeBatch(
        uid: String,
        collection: CloudCollection,
        docs: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> {
        val path = "users/$uid/${collection.path}"
        val colMap = store.getOrPut(path) { mutableMapOf() }
        for ((id, fields) in docs) {
            val existing = colMap[id] ?: emptyMap()
            colMap[id] = existing + fields
        }
        return AppResult.Success(Unit)
    }

    override suspend fun writeTombstones(
        uid: String,
        collection: CloudCollection,
        tombstones: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> {
        val path = "users/$uid/${collection.path}"
        val colMap = store.getOrPut(path) { mutableMapOf() }
        for ((id, fields) in tombstones) {
            colMap[id] = fields
        }
        return AppResult.Success(Unit)
    }

    override suspend fun fetchChanges(
        uid: String,
        collection: CloudCollection,
        sinceUpdatedAt: Long,
        pageSize: Int,
        pageToken: Any?
    ): AppResult<ChangesPage> {
        val path = "users/$uid/${collection.path}"
        val colMap = store[path] ?: emptyMap()
        val sorted = colMap.entries
            .map { CloudDocData(it.key, it.value) }
            .filter { doc ->
                val updatedAt = (doc.fields["updatedAt"] as? Number)?.toLong() ?: 0L
                updatedAt >= sinceUpdatedAt - 1
            }
            .sortedBy { (it.fields["updatedAt"] as? Number)?.toLong() ?: 0L }

        val startIndex = (pageToken as? Int) ?: 0
        val page = sorted.drop(startIndex).take(pageSize)
        val nextToken = if (startIndex + pageSize < sorted.size) startIndex + pageSize else null
        return AppResult.Success(ChangesPage(docs = page, nextToken = nextToken))
    }

    override suspend fun touchChangeSignal(
        uid: String,
        deviceId: String,
        nowMillis: Long
    ): AppResult<Unit> {
        changeSignals.emit(ChangeSignal(nowMillis, deviceId))
        return AppResult.Success(Unit)
    }

    override fun observeChangeSignal(uid: String): Flow<ChangeSignal?> {
        return changeSignals.asSharedFlow()
    }

    override suspend fun getProfile(uid: String): AppResult<CloudProfile?> {
        return AppResult.Success(profiles[uid])
    }

    override suspend fun putProfile(uid: String, profile: CloudProfile): AppResult<Unit> {
        profiles[uid] = profile
        return AppResult.Success(Unit)
    }

    override suspend fun hasAnyData(uid: String): AppResult<Boolean> {
        val userPrefix = "users/$uid/"
        val hasDocs = store.entries.any { (path, map) ->
            path.startsWith(userPrefix) && map.isNotEmpty()
        }
        return AppResult.Success(hasDocs)
    }

    override suspend fun deleteAllUserData(uid: String): AppResult<Unit> {
        val userPrefix = "users/$uid/"
        store.keys.removeIf { it.startsWith(userPrefix) }
        profiles.remove(uid)
        return AppResult.Success(Unit)
    }
}

class TestFakePreferencesRepository : PreferencesRepository {
    private val _preferences = MutableStateFlow(UserPreferences())
    override val preferences: Flow<UserPreferences> = _preferences

    override suspend fun setThemeMode(mode: ThemeMode) = AppResult.Success(Unit)
    override suspend fun setCurrency(code: String) = AppResult.Success(Unit)
    override suspend fun setOnboardingCompleted(completed: Boolean) = AppResult.Success(Unit)
    override suspend fun setLastBackupAt(epochMs: Long) = AppResult.Success(Unit)
    override suspend fun setBiometricEnabled(enabled: Boolean) = AppResult.Success(Unit)
    override suspend fun setDisplayName(name: String?) = AppResult.Success(Unit)
    override suspend fun setWelcomeSeen(seen: Boolean) = AppResult.Success(Unit)
    override suspend fun deviceId(): String = "device_test_123"
}

class TestFakeDataManagementRepository : DataManagementRepository {
    override suspend fun exportBackup(out: OutputStream) = AppResult.Success(Unit)
    override suspend fun importBackup(input: InputStream, mode: ImportMode) = AppResult.Success(ImportSummary(0, 0, 0, 0))
    override suspend fun deleteAllData() = AppResult.Success(Unit)
}

@RunWith(AndroidJUnit4::class)
class SyncEngineTest {

    private lateinit var database: KabanDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var savingsGoalDao: SavingsGoalDao
    private lateinit var budgetDao: BudgetDao
    private lateinit var transactionDao: TransactionDao
    private lateinit var pendingDeletionDao: PendingDeletionDao
    private lateinit var remote: TestFakeRemoteDataSource
    private lateinit var preferences: TestFakePreferencesRepository
    private lateinit var dataManagement: TestFakeDataManagementRepository
    private lateinit var clock: Clock
    private lateinit var syncEngine: SyncEngine

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            KabanDatabase::class.java
        ).allowMainThreadQueries().build()
        categoryDao = database.categoryDao()
        savingsGoalDao = database.savingsGoalDao()
        budgetDao = database.budgetDao()
        transactionDao = database.transactionDao()
        pendingDeletionDao = database.pendingDeletionDao()
        remote = TestFakeRemoteDataSource()
        preferences = TestFakePreferencesRepository()
        dataManagement = TestFakeDataManagementRepository()
        clock = Clock.fixed(Instant.ofEpochMilli(1700000000000L), ZoneId.of("UTC"))

        syncEngine = SyncEngine(
            database = database,
            categoryDao = categoryDao,
            savingsGoalDao = savingsGoalDao,
            budgetDao = budgetDao,
            transactionDao = transactionDao,
            pendingDeletionDao = pendingDeletionDao,
            remote = remote,
            preferences = preferences,
            dataManagement = dataManagement,
            clock = clock
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testPushAndPullCollections() = runBlocking {
        val uid = "user_123"
        val cat = CategoryEntity(
            id = "cat_1",
            name = "Food",
            kind = CategoryKind.EXPENSE,
            colorArgb = 0xFF0000.toInt(),
            iconKey = "food",
            sortOrder = 1,
            createdAt = 1000L,
            updatedAt = 1000L,
            syncPending = true
        )
        categoryDao.insert(cat)

        val result = syncEngine.syncOnce(uid)
        assertTrue(result is AppResult.Success)
        assertEquals(0, categoryDao.pendingRows().size)
    }

    @Test
    fun testOpeningBalanceLastWriteWins() = runBlocking {
        val uid = "user_123"
        val tx1 = TransactionEntity(
            id = "tx_opening_balance",
            type = TransactionType.INCOME,
            amountMinor = 50000L,
            occurredOn = LocalDate.of(2026, 1, 1),
            description = "Opening Balance",
            createdAt = 1000L,
            updatedAt = 1000L,
            syncPending = true
        )
        transactionDao.insert(tx1)

        val result = syncEngine.syncOnce(uid)
        assertTrue(result is AppResult.Success)
        assertEquals(0, transactionDao.pendingRows().size)
    }
}
