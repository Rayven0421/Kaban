package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.preferences.PreferencesDataSource
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.validation.BudgetValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class BudgetRepositoryTest {

    private lateinit var db: KabanDatabase
    private lateinit var repository: BudgetRepositoryImpl
    private val clock = Clock.systemDefaultZone()
    private lateinit var prefsFile: File

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, clock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        db.openHelper.writableDatabase

        prefsFile = File(context.cacheDir, "test_prefs_budget_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { prefsFile }
        )
        val preferencesRepo = PreferencesRepositoryImpl(PreferencesDataSource(dataStore))

        repository = BudgetRepositoryImpl(
            database = db,
            budgetDao = db.budgetDao(),
            transactionDao = db.transactionDao(),
            categoryDao = db.categoryDao(),
            preferencesRepository = preferencesRepo,
            validator = BudgetValidator(),
            calculator = BudgetCalculator(),
            clock = clock
        )
    }

    @After
    fun tearDown() {
        db.close()
        if (prefsFile.exists()) {
            prefsFile.delete()
        }
    }

    @Test
    fun createMonthlyBudget_success() = runBlocking {
        val input = BudgetInput(
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000,
            startDate = LocalDate.of(2026, 11, 15)
        )
        val result = repository.create(input)
        assertTrue(result is AppResult.Success)
        val budget = (result as AppResult.Success).value
        assertEquals(LocalDate.of(2026, 11, 1), budget.startDate)
    }

    @Test
    fun createOverlappingMonthlyBudget_conflict() = runBlocking {
        val input1 = BudgetInput(
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000,
            startDate = LocalDate.of(2026, 11, 1)
        )
        val res1 = repository.create(input1)
        assertTrue(res1 is AppResult.Success)

        val input2 = BudgetInput(
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 600000,
            startDate = LocalDate.of(2026, 11, 10)
        )
        val res2 = repository.create(input2)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.BUDGET_OVERLAP)), res2)
    }

    @Test
    fun observeProgress_nov2026_matchesProgress() = runBlocking {
        val input = BudgetInput(
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000,
            startDate = LocalDate.of(2026, 11, 1)
        )
        repository.create(input)

        val progress = repository.observeProgress(YearMonth.of(2026, 11)).first()
        assertEquals(1, progress.size)
        assertEquals(500000L, progress[0].budget.amountMinor)
    }
}
