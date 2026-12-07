package com.aetherbyte.kaban.feature.transactions.editor

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeSavingsRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TransactionEditorViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val transactionRepo = FakeTransactionRepository()
    private val categoryRepo = FakeCategoryRepository()
    private val savingsRepo = FakeSavingsRepository()
    private val preferencesRepo = FakePreferencesRepository()
    private val validator = TransactionValidator()
    private val snackbarController = com.aetherbyte.kaban.core.common.SnackbarController()
    private val clock = FixedClock(LocalDate.of(2026, 11, 20))

    @Test
    fun testSaveValidExpense() = runTest {
        categoryRepo.add(com.aetherbyte.kaban.domain.model.CategoryInput("Food", CategoryKind.EXPENSE, 0, "restaurant"))
        val categories = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        val catId = categories.first().id

        val savedStateHandle = SavedStateHandle(mapOf("transactionId" to null))
        val viewModel = TransactionEditorViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = transactionRepo,
            categoryRepository = categoryRepo,
            savingsRepository = savingsRepo,
            preferencesRepository = preferencesRepo,
            transactionValidator = validator,
            snackbarController = snackbarController,
            clock = clock
        )

        viewModel.onAmountChange("100.00")
        viewModel.onCategorySelect(catId)
        viewModel.onDescriptionChange("Lunch")

        viewModel.events.test {
            viewModel.onSave(addAnother = false)
            assertEquals(EditorEvent.Close, awaitItem())
        }
        assertEquals(1, transactionRepo.itemsState.value.size)
    }

    @Test
    fun testInvalidAmountFormat() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("transactionId" to null))
        val viewModel = TransactionEditorViewModel(
            savedStateHandle = savedStateHandle,
            transactionRepository = transactionRepo,
            categoryRepository = categoryRepo,
            savingsRepository = savingsRepo,
            preferencesRepository = preferencesRepo,
            transactionValidator = validator,
            snackbarController = snackbarController,
            clock = clock
        )

        viewModel.onAmountChange("1e5")
        viewModel.onSave(addAnother = false)

        val state = viewModel.uiState.value
        assertEquals(1, state.form.issues.size)
        assertEquals(ValidationError.AMOUNT_INVALID_FORMAT, state.form.issues.first().error)
        assertTrue(transactionRepo.itemsState.value.isEmpty())
    }
}
