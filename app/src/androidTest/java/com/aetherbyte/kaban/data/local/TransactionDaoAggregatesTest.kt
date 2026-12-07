package com.aetherbyte.kaban.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TransactionDaoAggregatesTest {

    private lateinit var db: KabanDatabase
    private val clock = Clock.systemDefaultZone()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, clock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        // Trigger seeding
        db.openHelper.writableDatabase

        // Insert goals
        val goalDao = db.savingsGoalDao()
        val now = clock.millis()
        goalDao.insert(
            SavingsGoalEntity(
                id = "goal_laptop",
                name = "Laptop",
                targetAmountMinor = 4000000,
                targetDate = LocalDate.of(2027, 6, 30),
                description = null,
                colorArgb = 0,
                iconKey = "laptop",
                isArchived = false,
                createdAt = now,
                updatedAt = now
            )
        )
        goalDao.insert(
            SavingsGoalEntity(
                id = "goal_emergency",
                name = "Emergency fund",
                targetAmountMinor = 1000000,
                targetDate = null,
                description = null,
                colorArgb = 0,
                iconKey = "savings",
                isArchived = false,
                createdAt = now,
                updatedAt = now
            )
        )

        // Insert fixture transactions (§4)
        val txDao = db.transactionDao()
        val txs = listOf(
            TransactionEntity("tx_1", TransactionType.INCOME, 500000, LocalDate.of(2026, 10, 31), "cat_income_opening", null, "Opening balance", null, now, now),
            TransactionEntity("tx_2", TransactionType.INCOME, 800000, LocalDate.of(2026, 11, 1), "cat_income_allowance", null, "Allowance", null, now, now),
            TransactionEntity("tx_3", TransactionType.EXPENSE, 25050, LocalDate.of(2026, 11, 2), "cat_expense_food", null, "Food", null, now, now),
            TransactionEntity("tx_4", TransactionType.EXPENSE, 12000, LocalDate.of(2026, 11, 3), "cat_expense_transport", null, "Transport", null, now, now),
            TransactionEntity("tx_5", TransactionType.EXPENSE, 150000, LocalDate.of(2026, 11, 5), "cat_expense_bills", null, "Bills", null, now, now),
            TransactionEntity("tx_6", TransactionType.EXPENSE, 31025, LocalDate.of(2026, 11, 7), "cat_expense_food", null, "Food", null, now, now),
            TransactionEntity("tx_7", TransactionType.SAVINGS_DEPOSIT, 200000, LocalDate.of(2026, 11, 10), null, "goal_laptop", "Laptop deposit", null, now, now),
            TransactionEntity("tx_8", TransactionType.EXPENSE, 9975, LocalDate.of(2026, 11, 12), "cat_expense_food", null, "Food", null, now, now),
            TransactionEntity("tx_9", TransactionType.SAVINGS_DEPOSIT, 50000, LocalDate.of(2026, 11, 15), null, "goal_emergency", "Emergency deposit", null, now, now),
            TransactionEntity("tx_10", TransactionType.SAVINGS_WITHDRAWAL, 30000, LocalDate.of(2026, 11, 18), null, "goal_laptop", "Laptop withdrawal", null, now, now),
            TransactionEntity("tx_11", TransactionType.INCOME, 100000, LocalDate.of(2026, 11, 19), "cat_income_allowance", null, "Allowance", null, now, now),
            TransactionEntity("tx_12", TransactionType.EXPENSE, 8000, LocalDate.of(2026, 11, 20), "cat_expense_transport", null, "Transport", null, now, now)
        )
        txDao.insertAll(txs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun observeBalanceTotals_matchesFixture() = runBlocking {
        val totals = db.transactionDao().observeBalanceTotals().first()
        assertEquals(1400000L, totals.incomeMinor)
        assertEquals(236050L, totals.expenseMinor)
        assertEquals(250000L, totals.depositMinor)
        assertEquals(30000L, totals.withdrawalMinor)
    }

    @Test
    fun observePeriodTotals_november_matchesFixture() = runBlocking {
        val totals = db.transactionDao().observePeriodTotals(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        ).first()
        assertEquals(900000L, totals.incomeMinor)
        assertEquals(236050L, totals.expenseMinor)
        assertEquals(250000L, totals.depositMinor)
        assertEquals(30000L, totals.withdrawalMinor)
    }

    @Test
    fun observeDailyExpenseTotals_november_matchesFixture() = runBlocking {
        val daily = db.transactionDao().observeDailyExpenseTotals(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        ).first()
        assertEquals(6, daily.size)
        assertEquals(LocalDate.of(2026, 11, 2), daily[0].date)
        assertEquals(25050L, daily[0].amountMinor)
        assertEquals(8000L, daily[5].amountMinor)
    }

    @Test
    fun observeExpenseByCategory_november_matchesFixture() = runBlocking {
        val byCat = db.transactionDao().observeExpenseByCategory(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        ).first()
        assertEquals(3, byCat.size)
        assertEquals(150000L, byCat[0].amountMinor)
        assertEquals(66050L, byCat[1].amountMinor)
        assertEquals(20000L, byCat[2].amountMinor)
    }

    @Test
    fun observeSavedByGoal_matchesFixture() = runBlocking {
        val saved = db.transactionDao().observeSavedByGoal().first()
        val map = saved.associate { it.goalId to it.savedMinor }
        assertEquals(170000L, map["goal_laptop"])
        assertEquals(50000L, map["goal_emergency"])
    }

    @Test
    fun observeExpenseTotal_matchesFixture() = runBlocking {
        val totalNov = db.transactionDao().observeExpenseTotal(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30),
            null
        ).first()
        assertEquals(236050L, totalNov)

        val totalFood = db.transactionDao().observeExpenseTotal(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30),
            "cat_expense_food"
        ).first()
        assertEquals(66050L, totalFood)
    }

    @Test
    fun expense_2025_12_06_excluded_from_december_2026_totals() = runBlocking {
        val txDao = db.transactionDao()
        val now = clock.millis()
        txDao.insert(
            TransactionEntity(
                id = "tx_2025_dec_6",
                type = TransactionType.EXPENSE,
                amountMinor = 50000L,
                occurredOn = LocalDate.of(2025, 12, 6),
                categoryId = "cat_expense_food",
                goalId = null,
                description = "Old expense",
                note = null,
                createdAt = now,
                updatedAt = now
            )
        )

        val totalsDec2026 = txDao.observePeriodTotals(
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 31)
        ).first()
        assertEquals(0L, totalsDec2026.expenseMinor)

        val expenseTotalDec2026 = txDao.observeExpenseTotal(
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 31),
            null
        ).first()
        assertEquals(0L, expenseTotalDec2026)
    }
}
