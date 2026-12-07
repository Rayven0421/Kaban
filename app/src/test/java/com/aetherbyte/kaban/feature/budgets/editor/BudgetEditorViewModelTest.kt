package com.aetherbyte.kaban.feature.budgets.editor

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.domain.validation.BudgetValidator
import com.aetherbyte.kaban.fakes.FakeBudgetRepository
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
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
class BudgetEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeBudgetRepo: FakeBudgetRepository
    private lateinit var fakePrefsRepo: FakePreferencesRepository
    private lateinit var snackbarController: SnackbarController
    private val validator = BudgetValidator()

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeBudgetRepo = FakeBudgetRepository(TestFixtures.budgets, clock, null, fakeCategoryRepo)
        fakePrefsRepo = FakePreferencesRepository()
        snackbarController = SnackbarController()
    }

    @Test
    fun create_validInput_createsBudgetAndDismisses() = runTest {
        val handle = SavedStateHandle(mapOf("month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            awaitItem()
            viewModel.onScopeChange(false)
            awaitItem()
            viewModel.onCategoryChange("cat_transport")
            val catState = awaitItem()
            assertEquals("cat_transport", catState.selectedCategoryId)

            viewModel.onAmountChange("1000.00")
            val amountState = awaitItem()
            assertEquals("1000.00", amountState.amountText)

            viewModel.onSave()
            skipItems(1) // saving
            val finalState = awaitItem()
            assertTrue(finalState.dismissed)
        }
    }

    @Test
    fun create_overlapError_showsOverlapBanner() = runTest {
        val handle = SavedStateHandle(mapOf("month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            awaitItem()
            viewModel.onAmountChange("5000.00")
            awaitItem()

            viewModel.onSave()
            skipItems(1) // saving
            val finalState = awaitItem()
            assertTrue(finalState.showOverlapBanner)
        }
    }

    @Test
    fun edit_validInput_callsChangeMonthlyAmountWithApplyFromMonth() = runTest {
        val existing = TestFixtures.budgets.first()
        val handle = SavedStateHandle(mapOf("budgetId" to existing.id, "month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            var state = awaitItem()
            if (state.isLoading) state = awaitItem()

            viewModel.onAmountChange("6000.00")
            awaitItem()

            viewModel.onSave()
            skipItems(1)
            val finalState = awaitItem()
            assertTrue(finalState.dismissed)

            val updated = fakeBudgetRepo.getById(existing.id)
            assertNotNull(updated)
            assertEquals(600000L, updated!!.amountMinor)
        }
    }

    @Test
    fun invalidAmount_showsAmountIssue() = runTest {
        val handle = SavedStateHandle(mapOf("month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            awaitItem()
            viewModel.onAmountChange("-100")
            awaitItem()

            viewModel.onSave()
            val finalState = awaitItem()
            assertNotNull(finalState.amountIssue)
        }
    }

    @Test
    fun endBudget_callsEndMonthlyAndDismisses() = runTest {
        val existing = TestFixtures.budgets.first()
        val handle = SavedStateHandle(mapOf("budgetId" to existing.id, "month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            var state = awaitItem()
            if (state.isLoading) state = awaitItem()

            viewModel.onEndBudget(YearMonth.of(2026, 11))
            skipItems(1)
            val finalState = awaitItem()
            assertTrue(finalState.dismissed)
        }
    }

    @Test
    fun deleteBudget_callsDeleteAndDismisses() = runTest {
        val existing = TestFixtures.budgets.first()
        val handle = SavedStateHandle(mapOf("budgetId" to existing.id, "month" to "2026-11"))
        val viewModel = BudgetEditorViewModel(
            handle, fakeBudgetRepo, fakeCategoryRepo, fakePrefsRepo, validator, snackbarController, clock
        )

        viewModel.uiState.test {
            var state = awaitItem()
            if (state.isLoading) state = awaitItem()

            viewModel.onDeleteClick()
            val dialogState = awaitItem()
            assertTrue(dialogState.showDeleteConfirmDialog)

            viewModel.onConfirmDelete()
            skipItems(1)
            val finalState = awaitItem()
            assertTrue(finalState.dismissed)
        }
    }
}
