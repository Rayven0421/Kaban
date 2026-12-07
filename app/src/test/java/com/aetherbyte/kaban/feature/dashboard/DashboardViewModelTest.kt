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
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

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
        fakePrefsRepo = FakePreferencesRepository(UserPreferences(currencyCode = TestFixtures.FX_CURRENCY))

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
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, clock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.first { it.summary is UiState.Content }
        assertEquals(TestFixtures.FX_MONTH, state.month)
        assertFalse(state.canGoNext)

        collectJob.cancel()
    }

    @Test
    fun onPreviousMonth_decreasesSelectedMonth_canGoNextIsTrue() = runTest {
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, clock)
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
    fun onNextMonth_whenCanGoNext_increasesSelectedMonth() = runTest {
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, clock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onPreviousMonth()
        viewModel.onNextMonth()

        val state = viewModel.uiState.first { it.month == TestFixtures.FX_MONTH && it.summary is UiState.Content }
        assertEquals(TestFixtures.FX_MONTH, state.month)
        assertFalse(state.canGoNext)

        viewModel.onNextMonth()
        assertEquals(TestFixtures.FX_MONTH, viewModel.uiState.value.month)

        collectJob.cancel()
    }

    @Test
    fun greeting_calculatedFromClock() = runTest {
        val morningClock = FixedClock(LocalDate.of(2026, 11, 20), zone = ZoneId.of("Asia/Manila"))
        val viewModel = DashboardViewModel(savedStateHandle, observeDashboardUseCase, morningClock)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.first { it.summary is UiState.Content }
        assertEquals(Greeting.EVENING, state.greeting)

        collectJob.cancel()
    }
}
