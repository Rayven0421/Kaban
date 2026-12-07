package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.preferences.PreferencesDataSource
import com.aetherbyte.kaban.domain.calc.BalanceCalculator
import com.aetherbyte.kaban.domain.calc.GoalCalculator
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.validation.GoalValidator
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class SavingsRepositoryTest {

    private lateinit var db: KabanDatabase
    private lateinit var savingsRepository: SavingsRepositoryImpl
    private lateinit var transactionRepository: TransactionRepositoryImpl
    private val clock = Clock.systemDefaultZone()
    private lateinit var prefsFile: File
    private val balanceCalculator = BalanceCalculator()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, clock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        db.openHelper.writableDatabase

        prefsFile = File(context.cacheDir, "test_prefs_savings_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { prefsFile }
        )
        val preferencesRepo = PreferencesRepositoryImpl(PreferencesDataSource(dataStore))

        savingsRepository = SavingsRepositoryImpl(
            savingsGoalDao = db.savingsGoalDao(),
            transactionDao = db.transactionDao(),
            preferencesRepository = preferencesRepo,
            validator = GoalValidator(),
            calculator = GoalCalculator(),
            clock = clock
        )

        transactionRepository = TransactionRepositoryImpl(
            database = db,
            transactionDao = db.transactionDao(),
            categoryDao = db.categoryDao(),
            goalDao = db.savingsGoalDao(),
            preferencesRepository = preferencesRepo,
            validator = TransactionValidator(),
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

    private suspend fun setupFixture() {
        db.savingsGoalDao().insertAll(
            listOf(
                SavingsGoalEntity(
                    id = "goal_laptop",
                    name = "Laptop",
                    targetAmountMinor = 4000000,
                    targetDate = LocalDate.of(2027, 6, 30),
                    description = null,
                    colorArgb = -1,
                    iconKey = "laptop",
                    isArchived = false,
                    createdAt = 1000,
                    updatedAt = 1000
                ),
                SavingsGoalEntity(
                    id = "goal_emergency",
                    name = "Emergency fund",
                    targetAmountMinor = 1000000,
                    targetDate = null,
                    description = null,
                    colorArgb = -1,
                    iconKey = "shield",
                    isArchived = false,
                    createdAt = 2000,
                    updatedAt = 2000
                )
            )
        )

        // Opening income 1,400,000
        transactionRepository.add(
            TransactionInput(
                type = TransactionType.INCOME,
                amountMinor = 1400000,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_income_opening"
            )
        )

        // Deposit Laptop 200,000
        transactionRepository.add(
            TransactionInput(
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 200000,
                date = LocalDate.of(2026, 11, 5),
                goalId = "goal_laptop"
            )
        )

        // Deposit Emergency 50,000
        transactionRepository.add(
            TransactionInput(
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 50000,
                date = LocalDate.of(2026, 11, 7),
                goalId = "goal_emergency"
            )
        )

        // Withdrawal Laptop 30,000
        transactionRepository.add(
            TransactionInput(
                type = TransactionType.SAVINGS_WITHDRAWAL,
                amountMinor = 30000,
                date = LocalDate.of(2026, 11, 12),
                goalId = "goal_laptop"
            )
        )
    }

    @Test
    fun observeGoals_fixtureProgressMatches() = runBlocking {
        setupFixture()

        val goals = savingsRepository.observeGoals().first()
        assertEquals(2, goals.size)

        val laptop = goals.first { it.goal.id == "goal_laptop" }
        assertEquals(170000L, laptop.savedMinor)

        val emergency = goals.first { it.goal.id == "goal_emergency" }
        assertEquals(50000L, emergency.savedMinor)
    }

    @Test
    fun archiveGoal_hidesFromObserveGoals_keepsSavings() = runBlocking {
        setupFixture()

        savingsRepository.setArchived("goal_laptop", true)

        val unarchivedGoals = savingsRepository.observeGoals(includeArchived = false).first()
        assertEquals(1, unarchivedGoals.size)
        assertEquals("goal_emergency", unarchivedGoals[0].goal.id)

        val allGoals = savingsRepository.observeGoals(includeArchived = true).first()
        assertEquals(2, allGoals.size)
        val laptop = allGoals.first { it.goal.id == "goal_laptop" }
        assertTrue(laptop.goal.isArchived)
        assertEquals(170000L, laptop.savedMinor)
    }

    @Test
    fun deleteGoal_cascadesTransactions_andBalanceRisesBy170000() = runBlocking {
        setupFixture()

        val initialTotals = transactionRepository.observeBalanceTotals().first()
        val initialAvailable = balanceCalculator.availableBalance(initialTotals)

        savingsRepository.delete("goal_laptop")

        val goals = savingsRepository.observeGoals(includeArchived = true).first()
        assertEquals(1, goals.size)
        assertFalse(goals.any { it.goal.id == "goal_laptop" })

        val afterTotals = transactionRepository.observeBalanceTotals().first()
        assertEquals(initialAvailable + 170000L, balanceCalculator.availableBalance(afterTotals))
    }
}
