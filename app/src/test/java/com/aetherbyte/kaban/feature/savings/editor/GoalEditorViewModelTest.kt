package com.aetherbyte.kaban.feature.savings.editor

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.fakes.FakeSavingsRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import com.aetherbyte.kaban.domain.validation.GoalValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class GoalEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeSavingsRepo: FakeSavingsRepository
    private lateinit var validator: GoalValidator
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        fakeSavingsRepo = FakeSavingsRepository(emptyList(), clock)
        validator = GoalValidator()
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun save_emptyNameOrInvalidAmount_showsValidationIssues() = runTest {
        val viewModel = GoalEditorViewModel(savedStateHandle, fakeSavingsRepo, validator, clock)

        viewModel.onNameChange("")
        viewModel.onTargetAmountChange("-100")
        viewModel.onSave()

        viewModel.uiState.test {
            val state = awaitItem()
            val nameIssue = state.issues.firstOrNull { it.field == ValidationField.NAME }
            val amountIssue = state.issues.firstOrNull { it.field == ValidationField.TARGET_AMOUNT }

            assertEquals(ValidationError.NAME_REQUIRED, nameIssue?.error)
            assertEquals(ValidationError.AMOUNT_INVALID_FORMAT, amountIssue?.error)
        }
    }

    @Test
    fun save_targetDateInPastOrToday_rejected() = runTest {
        val viewModel = GoalEditorViewModel(savedStateHandle, fakeSavingsRepo, validator, clock)

        viewModel.onNameChange("Valid Name")
        viewModel.onTargetAmountChange("5000")
        viewModel.onTargetDateChange(LocalDate.of(2026, 11, 20)) // today according to FixedClock
        viewModel.onSave()

        viewModel.uiState.test {
            val state = awaitItem()
            val dateIssue = state.issues.firstOrNull { it.field == ValidationField.TARGET_DATE }
            assertEquals(ValidationError.TARGET_DATE_NOT_FUTURE, dateIssue?.error)
        }
    }

    @Test
    fun save_validInput_createsGoalAndCloses() = runTest {
        val viewModel = GoalEditorViewModel(savedStateHandle, fakeSavingsRepo, validator, clock)

        viewModel.onNameChange("New Goal")
        viewModel.onTargetAmountChange("10000")
        viewModel.onTargetDateChange(LocalDate.of(2027, 1, 1))

        viewModel.events.test {
            viewModel.onSave()
            assertEquals(GoalEditorEvent.Close, awaitItem())
            assertEquals(1, fakeSavingsRepo.goalsState.value.size)
        }
    }
}
