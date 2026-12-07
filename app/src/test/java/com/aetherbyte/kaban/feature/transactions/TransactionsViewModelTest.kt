package com.aetherbyte.kaban.feature.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.model.SortOrder
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeTxRepo: FakeTransactionRepository
    private lateinit var snackbarController: SnackbarController
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeTxRepo = FakeTransactionRepository(TestFixtures.fixtureItems, fakeCategoryRepo)
        snackbarController = SnackbarController()
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun initialState_defaultValues() = runTest {
        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.first { it.summary is UiState.Content }
        assertEquals(TestFixtures.FX_MONTH, state.filterState.month)
        assertTrue(state.filterState.types.isEmpty())
        assertTrue(state.filterState.categoryIds.isEmpty())
        assertEquals("", state.filterState.query)
        assertEquals(SortOrder.DATE_DESC, state.filterState.sort)
        assertFalse(state.isFiltered)

        collectJob.cancel()
    }

    @Test
    fun typingInSearch3TimesWithin350ms_exactlyOneRepositoryQueryForFinalText() = runTest {
        var observeHistoryQueryCount = 0
        var lastQuery: String? = null

        val trackingTxRepo = object : TransactionRepository by fakeTxRepo {
            override fun observeHistory(filter: TransactionFilter): Flow<PagingData<TransactionItem>> {
                observeHistoryQueryCount++
                lastQuery = filter.query
                return fakeTxRepo.observeHistory(filter)
            }
        }

        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = trackingTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.items.collect()
        }

        val initialQueries = observeHistoryQueryCount
        assertEquals(1, initialQueries)

        viewModel.onQueryChange("f")
        advanceTimeBy(100.milliseconds)
        viewModel.onQueryChange("fo")
        advanceTimeBy(100.milliseconds)
        viewModel.onQueryChange("foo")

        // Before 350ms timer completes for "foo", no extra query should have happened
        assertEquals(initialQueries, observeHistoryQueryCount)

        advanceUntilIdle()

        // Now query for "foo" has completed
        assertEquals(initialQueries + 1, observeHistoryQueryCount)
        assertEquals("foo", lastQuery)

        collectJob.cancel()
    }

    @Test
    fun routeArguments_appliedOnce_filterReflectsThem() = runTest {
        val catId = "cat_income_salary"
        val handle = SavedStateHandle(
            mapOf(
                "initialType" to "INCOME",
                "initialCategoryId" to catId,
                "initialMonth" to "2026-10"
            )
        )

        val viewModel = TransactionsViewModel(
            savedStateHandle = handle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertEquals(setOf(TransactionType.INCOME), state.filterState.types)
        assertEquals(setOf(catId), state.filterState.categoryIds)
        assertEquals(YearMonth.of(2026, 10), state.filterState.month)
        assertTrue(handle.get<Boolean>("args_applied") == true)

        collectJob.cancel()
    }

    @Test
    fun toggleTypeCategoryAllTime_transactionFilterBuiltCorrectly() = runTest {
        val catId = "cat_expense_food"
        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJobUi = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        val collectJobApplied = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.appliedFilter.collect()
        }

        viewModel.onTypeToggle(TransactionType.EXPENSE)
        viewModel.onCategoryToggle(catId)
        viewModel.onAllTimeToggle()

        val filterState = viewModel.uiState.value.filterState
        assertEquals(setOf(TransactionType.EXPENSE), filterState.types)
        assertEquals(setOf(catId), filterState.categoryIds)
        assertNull(filterState.month)

        val applied = viewModel.appliedFilter.first()
        assertEquals(setOf(TransactionType.EXPENSE), applied.types)
        assertEquals(setOf(catId), applied.categoryIds)
        assertNull(applied.dateRange)

        collectJobUi.cancel()
        collectJobApplied.cancel()
    }

    @Test
    fun onClearFilters_resetsToDefaultFilter() = runTest {
        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onTypeToggle(TransactionType.INCOME)
        viewModel.onQueryChange("bonus")
        viewModel.onSortChange(SortOrder.AMOUNT_DESC)

        assertTrue(viewModel.uiState.value.isFiltered)

        viewModel.onClearFilters()

        val state = viewModel.uiState.value
        assertEquals(emptySet<TransactionType>(), state.filterState.types)
        assertEquals(emptySet<String>(), state.filterState.categoryIds)
        assertEquals(TestFixtures.FX_MONTH, state.filterState.month)
        assertEquals("", state.filterState.query)
        assertEquals(SortOrder.DATE_DESC, state.filterState.sort)
        assertFalse(state.isFiltered)

        collectJob.cancel()
    }

    @Test
    fun deleteThenUndo_callsDeleteAndRestore() = runTest {
        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val target = TestFixtures.fixtureItems.first().transaction
        assertNotNull(fakeTxRepo.getById(target.id))

        var message: SnackbarMessage? = null
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            snackbarController.messages.collect { message = it }
        }

        viewModel.onDelete(target.id)

        // Transaction is deleted
        assertNull(fakeTxRepo.getById(target.id))
        assertNotNull(message)

        // Undo action
        message?.onAction?.invoke()

        // Transaction is restored
        assertNotNull(fakeTxRepo.getById(target.id))

        collectJob.cancel()
    }

    @Test
    fun filterStateAfterSavedStateHandleRestore_identicalFilter() = runTest {
        val vm1 = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob1 = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm1.uiState.collect()
        }

        vm1.onTypeToggle(TransactionType.INCOME)
        vm1.onQueryChange("groceries")
        vm1.onSortChange(SortOrder.AMOUNT_DESC)

        val vm2 = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob2 = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm2.uiState.collect()
        }

        val f1 = vm1.uiState.value.filterState
        val f2 = vm2.uiState.value.filterState

        assertEquals(f1.types, f2.types)
        assertEquals(f1.categoryIds, f2.categoryIds)
        assertEquals(f1.month, f2.month)
        assertEquals(f1.query, f2.query)
        assertEquals(f1.sort, f2.sort)

        collectJob1.cancel()
        collectJob2.cancel()
    }

    @Test
    fun onSelect_updatesSelectedId() = runTest {
        val viewModel = TransactionsViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = fakeTxRepo,
            categoryRepository = fakeCategoryRepo,
            snackbarController = snackbarController,
            clock = clock
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onSelect("tx_123")
        assertEquals("tx_123", viewModel.uiState.value.selectedId)

        viewModel.onSelect(null)
        assertNull(viewModel.uiState.value.selectedId)

        collectJob.cancel()
    }
}
