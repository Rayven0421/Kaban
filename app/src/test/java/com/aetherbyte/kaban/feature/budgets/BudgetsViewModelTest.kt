package com.aetherbyte.kaban.feature.budgets

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.fakes.FakeBudgetRepository
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeTxRepo: FakeTransactionRepository
    private lateinit var fakeBudgetRepo: FakeBudgetRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeTxRepo = FakeTransactionRepository(TestFixtures.fixtureItems, fakeCategoryRepo)
        fakeBudgetRepo = FakeBudgetRepository(TestFixtures.budgets, clock, fakeTxRepo, fakeCategoryRepo)
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun init_loadsProgressForCurrentMonth_hasOverallAndFoodBudgets() = runTest {
        val viewModel = BudgetsViewModel(savedStateHandle, fakeBudgetRepo, clock)

        viewModel.uiState.test {
            val state = awaitItem()
            val contentState = if (state.content is UiState.Loading) awaitItem() else state
            val content = (contentState.content as UiState.Content).data

            assertNotNull(content.overall)
            assertEquals(500000L, content.overall!!.budget.amountMinor)
            assertEquals(1, content.categoryBudgets.size)
            assertEquals("Food & Dining", content.categoryBudgets[0].categoryName)
        }
    }

    @Test
    fun onPreviousMonth_changesMonthAndUpdatesState() = runTest {
        val viewModel = BudgetsViewModel(savedStateHandle, fakeBudgetRepo, clock)

        viewModel.uiState.test {
            val state = awaitItem()
            if (state.content is UiState.Loading) awaitItem()

            viewModel.onPreviousMonth()

            val loadingState = awaitItem()
            val prevState = if (loadingState.content is UiState.Loading) awaitItem() else loadingState
            assertEquals(YearMonth.of(2026, 10), prevState.month)
            assertTrue(prevState.canGoNext)
        }
    }

    @Test
    fun repoError_emitsErrorState_retryRecovers() = runTest {
        fakeBudgetRepo.failNext = com.aetherbyte.kaban.core.common.AppError.Storage

        val viewModel = BudgetsViewModel(savedStateHandle, fakeBudgetRepo, clock)

        viewModel.uiState.test {
            val state = awaitItem()
            val errorState = if (state.content is UiState.Loading) awaitItem() else state
            assertTrue(errorState.content is UiState.Error)

            viewModel.retry()
            val loadingState = awaitItem()
            assertTrue(loadingState.content is UiState.Loading)
            val contentState = awaitItem()
            assertTrue(contentState.content is UiState.Content)
        }
    }
}
