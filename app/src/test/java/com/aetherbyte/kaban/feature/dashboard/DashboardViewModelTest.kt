package com.aetherbyte.kaban.feature.dashboard

import androidx.lifecycle.SavedStateHandle
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.calc.BalanceCalculator
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.usecase.ObserveDashboardUseCase
import com.aetherbyte.kaban.fakes.FakeBudgetRepository
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeTxRepo: FakeTransactionRepository
    private lateinit var fakeBudgetRepo: FakeBudgetRepository
    private lateinit var fakePrefsRepo: FakePreferencesRepository
    private lateinit var observeDashboardUseCase: ObserveDashboardUseCase
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeTxRepo = FakeTransactionRepository(TestFixtures.fixtureItems, fakeCategoryRepo)
        fakeBudgetRepo = FakeBudgetRepository(TestFixtures.budgets, clock, fakeTxRepo, fakeCategoryRepo)
        fakePrefsRepo = FakePreferencesRepository(UserPreferences(currencyCode = TestFixtures.FX_CURRENCY, displayName = "Alex Reyes"))

        observeDashboardUseCase = ObserveDashboardUseCase(
            transactionRepository = fakeTxRepo,
            budgetRepository = fakeBudgetRepo,
            preferencesRepository = fakePrefsRepo,
            balanceCalculator = BalanceCalculator(),
            budgetCalculator = BudgetCalculator(),
            clock = clock
        )
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun init_defaultCurrentMonth_canGoNextIsFalse() = runTest {
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, fakeTxRepo, fakePrefsRepo, clock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.first { it.summary is UiState.Content }
        assertEquals(TestFixtures.FX_MONTH, state.month)
        assertEquals("Alex", state.userName)
        assertFalse(state.canGoNext)
        assertEquals(ChartMode.WEEK, state.chartState.mode)

        collectJob.cancel()
    }

    @Test
    fun onPreviousMonth_decreasesSelectedMonth_canGoNextIsTrue() = runTest {
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, fakeTxRepo, fakePrefsRepo, clock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onPreviousMonth()

        val state = viewModel.uiState.first { it.month == YearMonth.of(2026, 10) && it.summary is UiState.Content }
        assertEquals(YearMonth.of(2026, 10), state.month)
        assertTrue(state.canGoNext)

        collectJob.cancel()
    }

    @Test
    fun onSelectChartDate_and_onChartModeChange_clearsSelection() = runTest {
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, fakeTxRepo, fakePrefsRepo, clock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val testDate = TestFixtures.FX_TODAY
        viewModel.onSelectChartDate(testDate)

        val selectedState = viewModel.uiState.first { it.chartState.selectedDate == testDate }
        assertEquals(testDate, selectedState.chartState.selectedDate)

        // Switching mode clears selection
        viewModel.onChartModeChange(ChartMode.MONTH)
        val monthModeState = viewModel.uiState.first { it.chartState.mode == ChartMode.MONTH }
        assertEquals(null, monthModeState.chartState.selectedDate)

        collectJob.cancel()
    }
}
