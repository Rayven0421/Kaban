package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.backup.BackupDocument
import com.aetherbyte.kaban.data.backup.BackupSerializer
import com.aetherbyte.kaban.data.backup.BackupValidator
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class DataManagementRepositoryTest {

    private lateinit var db: KabanDatabase
    private lateinit var repository: DataManagementRepositoryImpl
    private lateinit var testPrefs: TestPreferencesRepository
    private val fixedClock = Clock.fixed(Instant.parse("2026-11-20T10:00:00Z"), ZoneId.of("UTC"))

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, fixedClock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        db.openHelper.writableDatabase

        testPrefs = TestPreferencesRepository()

        repository = DataManagementRepositoryImpl(
            database = db,
            categoryDao = db.categoryDao(),
            transactionDao = db.transactionDao(),
            budgetDao = db.budgetDao(),
            goalDao = db.savingsGoalDao(),
            validator = BackupValidator(),
            preferencesRepository = testPrefs,
            clock = fixedClock,
            context = context,
            ioDispatcher = Dispatchers.Main
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun exportAndReplaceAllImport_restoresIdenticalData() = runBlocking {
        val cat = CategoryEntity(
            id = "cat_test_1",
            name = "Test Cat",
            kind = CategoryKind.EXPENSE,
            colorArgb = -1,
            iconKey = "star",
            systemKey = null,
            isArchived = false,
            sortOrder = 20,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.categoryDao().insert(cat)

        val goal = SavingsGoalEntity(
            id = "goal_test_1",
            name = "Test Goal",
            targetAmountMinor = 100000,
            targetDate = LocalDate.of(2027, 1, 1),
            description = "Desc",
            colorArgb = -1,
            iconKey = "flag",
            isArchived = false,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.savingsGoalDao().insert(goal)

        val tx = TransactionEntity(
            id = "tx_test_1",
            type = TransactionType.EXPENSE,
            amountMinor = 5000,
            occurredOn = LocalDate.of(2026, 11, 15),
            categoryId = "cat_test_1",
            goalId = null,
            description = "Coffee",
            note = null,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.transactionDao().insert(tx)

        val budget = BudgetEntity(
            id = "b_test_1",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = "cat_test_1",
            amountMinor = 50000,
            startDate = LocalDate.of(2026, 11, 1),
            endDate = null,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.budgetDao().insert(budget)

        val out = ByteArrayOutputStream()
        val exportResult = repository.exportBackup(out)
        assertTrue(exportResult is AppResult.Success)

        val deleteResult = repository.deleteAllData()
        assertTrue(deleteResult is AppResult.Success)
        assertEquals(14, db.categoryDao().getAll().size)
        assertEquals(0, db.transactionDao().getAll().size)
        assertEquals(0, db.budgetDao().getAll().size)
        assertEquals(0, db.savingsGoalDao().getAll().size)

        val input = ByteArrayInputStream(out.toByteArray())
        val importResult = repository.importBackup(input, ImportMode.REPLACE_ALL)
        assertTrue(importResult is AppResult.Success)

        val catsAfter = db.categoryDao().getAll()
        val txsAfter = db.transactionDao().getAll()
        val budgetsAfter = db.budgetDao().getAll()
        val goalsAfter = db.savingsGoalDao().getAll()

        assertTrue(catsAfter.any { it.id == "cat_test_1" })
        assertEquals(1, txsAfter.size)
        assertEquals("tx_test_1", txsAfter.first().id)
        assertEquals(1, budgetsAfter.size)
        assertEquals("b_test_1", budgetsAfter.first().id)
        assertEquals(1, goalsAfter.size)
        assertEquals("goal_test_1", goalsAfter.first().id)
    }

    @Test
    fun mergeImport_newerUpdatedAtWinsAndMissingRowsAdded() = runBlocking {
        val catOriginal = CategoryEntity(
            id = "cat_test_1",
            name = "Old Name",
            kind = CategoryKind.EXPENSE,
            colorArgb = -1,
            iconKey = "star",
            systemKey = null,
            isArchived = false,
            sortOrder = 20,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.categoryDao().insert(catOriginal)

        val doc = BackupDocument(
            backupSchemaVersion = 1,
            appVersionName = "1.0.0",
            createdAtEpochMs = 2000,
            currencyCode = "PHP",
            categories = listOf(
                com.aetherbyte.kaban.data.backup.BackupCategory(
                    id = "cat_test_1",
                    name = "New Name",
                    kind = CategoryKind.EXPENSE.name,
                    colorArgb = -1,
                    iconKey = "star",
                    systemKey = null,
                    isArchived = false,
                    sortOrder = 20,
                    createdAt = 1000,
                    updatedAt = 2000
                ),
                com.aetherbyte.kaban.data.backup.BackupCategory(
                    id = "cat_test_2",
                    name = "Added Cat",
                    kind = CategoryKind.EXPENSE.name,
                    colorArgb = -1,
                    iconKey = "star",
                    systemKey = null,
                    isArchived = false,
                    sortOrder = 21,
                    createdAt = 1500,
                    updatedAt = 1500
                )
            ),
            transactions = emptyList(),
            budgets = emptyList(),
            savingsGoals = emptyList()
        )

        val out = ByteArrayOutputStream()
        BackupSerializer.encode(doc, out)

        val input = ByteArrayInputStream(out.toByteArray())
        val importResult = repository.importBackup(input, ImportMode.MERGE)
        assertTrue(importResult is AppResult.Success)

        val catUpdated = db.categoryDao().getById("cat_test_1")
        assertEquals("New Name", catUpdated?.name)

        val catNew = db.categoryDao().getById("cat_test_2")
        assertEquals("Added Cat", catNew?.name)
    }

    @Test
    fun invalidFile_changesNothingInDatabase() = runBlocking {
        val initialCats = db.categoryDao().getAll().size

        val invalidJson = ByteArrayInputStream("{ malformed json }".toByteArray())
        val result = repository.importBackup(invalidJson, ImportMode.REPLACE_ALL)

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.BACKUP_INVALID), (result as AppResult.Failure).error)

        assertEquals(initialCats, db.categoryDao().getAll().size)
    }

    @Test
    fun deleteAllData_leavesOnlyDefaultCategoriesAndClearsData() = runBlocking {
        val cat = CategoryEntity(
            id = "cat_custom",
            name = "Custom",
            kind = CategoryKind.EXPENSE,
            colorArgb = -1,
            iconKey = "star",
            systemKey = null,
            isArchived = false,
            sortOrder = 50,
            createdAt = 1000,
            updatedAt = 1000
        )
        db.categoryDao().insert(cat)

        val result = repository.deleteAllData()
        assertTrue(result is AppResult.Success)

        val cats = db.categoryDao().getAll()
        assertEquals(14, cats.size)
        assertTrue(cats.none { it.id == "cat_custom" })
        assertEquals(0, db.transactionDao().getAll().size)
        assertEquals(0, db.budgetDao().getAll().size)
        assertEquals(0, db.savingsGoalDao().getAll().size)
    }

    private class TestPreferencesRepository : PreferencesRepository {
        private val _prefs = MutableStateFlow(UserPreferences())
        override val preferences: Flow<UserPreferences> = _prefs

        override suspend fun setThemeMode(mode: ThemeMode): AppResult<Unit> {
            _prefs.update { it.copy(themeMode = mode) }
            return AppResult.Success(Unit)
        }

        override suspend fun setCurrency(code: String): AppResult<Unit> {
            _prefs.update { it.copy(currencyCode = code) }
            return AppResult.Success(Unit)
        }

        override suspend fun setOnboardingCompleted(completed: Boolean): AppResult<Unit> {
            _prefs.update { it.copy(onboardingCompleted = completed) }
            return AppResult.Success(Unit)
        }

        override suspend fun setLastBackupAt(epochMs: Long): AppResult<Unit> {
            _prefs.update { it.copy(lastBackupAtEpochMs = epochMs) }
            return AppResult.Success(Unit)
        }
    }
}
