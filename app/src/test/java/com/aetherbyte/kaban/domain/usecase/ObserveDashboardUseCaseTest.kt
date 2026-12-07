package com.aetherbyte.kaban.domain.usecase

import com.aetherbyte.kaban.domain.calc.BalanceCalculator
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.fakes.FakeBudgetRepository
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.YearMonth

class ObserveDashboardUseCaseTest {

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeTxRepo: FakeTransactionRepository
    private lateinit var fakeBudgetRepo: FakeBudgetRepository
    private lateinit var fakePrefsRepo: FakePreferencesRepository
    private val balanceCalculator = BalanceCalculator()
    private val budgetCalculator = BudgetCalculator()

    private lateinit var useCase: ObserveDashboardUseCase

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeTxRepo = FakeTransactionRepository(TestFixtures.fixtureItems, fakeCategoryRepo)
        fakeBudgetRepo = FakeBudgetRepository(TestFixtures.budgets, clock, fakeTxRepo, fakeCategoryRepo)
        fakePrefsRepo = FakePreferencesRepository(UserPreferences(currencyCode = TestFixtures.FX_CURRENCY))

        useCase = ObserveDashboardUseCase(
            transactionRepository = fakeTxRepo,
            budgetRepository = fakeBudgetRepo,
            preferencesRepository = fakePrefsRepo,
            balanceCalculator = balanceCalculator,
            budgetCalculator = budgetCalculator,
            clock = clock
        )
    }

    @Test
    fun invoke_novemberFixture_returnsExpectedDashboardSummary() = runBlocking {
        val summary = useCase(TestFixtures.FX_MONTH).first()

        assertEquals(TestFixtures.FX_MONTH, summary.month)
        assertEquals("PHP", summary.currencyCode)
        assertEquals(943950L, summary.availableBalanceMinor)
        assertEquals(220000L, summary.totalSavingsMinor)

        assertEquals(900000L, summary.monthTotals.incomeMinor)
        assertEquals(236050L, summary.monthTotals.expenseMinor)
        assertEquals(250000L, summary.monthTotals.depositMinor)
        assertEquals(30000L, summary.monthTotals.withdrawalMinor)
        assertEquals(220000L, summary.monthTotals.netSavingsMinor)

        assertEquals(0L, summary.previousMonthExpenseMinor)

        val overall = summary.overallBudget
        assertNotNull(overall)
        assertEquals(500000L, overall!!.budget.amountMinor)
        assertEquals(236050L, overall.spentMinor)
        assertEquals(263950L, overall.remainingMinor)

        val topBudgets = summary.topCategoryBudgets
        assertEquals(1, topBudgets.size)
        assertEquals("Food & Dining", topBudgets[0].categoryName)
        assertEquals(66050L, topBudgets[0].spentMinor)

        assertEquals(23995L, summary.safeDailySpendMinor)

        assertEquals(5, summary.recent.size)
        assertTrue(summary.recent[0].transaction.occurredOn >= summary.recent[1].transaction.occurredOn)

        assertEquals(6, summary.daily.size)
        assertEquals(3, summary.categoryBreakdown.size)
    }

    @Test
    fun invoke_octoberView_hasZeroMonthTotalsButSameAvailableBalance() = runBlocking {
        val octMonth = YearMonth.of(2026, 10)
        val summary = useCase(octMonth).first()

        assertEquals(octMonth, summary.month)
        assertEquals(943950L, summary.availableBalanceMinor)
        assertEquals(220000L, summary.totalSavingsMinor)

        assertEquals(0L, summary.monthTotals.incomeMinor)
        assertEquals(0L, summary.monthTotals.expenseMinor)
        assertEquals(0L, summary.monthTotals.depositMinor)
        assertEquals(0L, summary.monthTotals.withdrawalMinor)
        assertEquals(0L, summary.monthTotals.netSavingsMinor)

        assertNull(summary.safeDailySpendMinor)
    }

    @Test
    fun invoke_emptyFakes_returnsZerosAndNullBudget() = runBlocking {
        val emptyTxRepo = FakeTransactionRepository()
        val emptyBudgetRepo = FakeBudgetRepository()
        val emptyUseCase = ObserveDashboardUseCase(
            transactionRepository = emptyTxRepo,
            budgetRepository = emptyBudgetRepo,
            preferencesRepository = fakePrefsRepo,
            balanceCalculator = balanceCalculator,
            budgetCalculator = budgetCalculator,
            clock = clock
        )

        val summary = emptyUseCase(TestFixtures.FX_MONTH).first()

        assertEquals(0L, summary.availableBalanceMinor)
        assertEquals(0L, summary.totalSavingsMinor)
        assertEquals(0L, summary.monthTotals.incomeMinor)
        assertEquals(0L, summary.monthTotals.expenseMinor)
        assertEquals(0L, summary.previousMonthExpenseMinor)
        assertNull(summary.overallBudget)
        assertTrue(summary.topCategoryBudgets.isEmpty())
        assertNull(summary.safeDailySpendMinor)
        assertTrue(summary.recent.isEmpty())
        assertTrue(summary.daily.isEmpty())
        assertTrue(summary.categoryBreakdown.isEmpty())
    }
}
