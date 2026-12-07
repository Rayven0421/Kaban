package com.aetherbyte.kaban.feature.budgets.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.domain.money.MoneyParseResult
import com.aetherbyte.kaban.domain.money.MoneyParser
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.validation.BudgetValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class BudgetEditorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val preferencesRepository: PreferencesRepository,
    private val budgetValidator: BudgetValidator,
    private val snackbarController: SnackbarController,
    private val clock: Clock
) : ViewModel() {

    private val budgetId: String? = savedStateHandle["budgetId"]
    private val monthString: String? = savedStateHandle["month"]

    private val initialMonth: YearMonth = monthString?.let {
        try { YearMonth.parse(it) } catch (e: Exception) { YearMonth.now(clock) }
    } ?: YearMonth.now(clock)

    private val _uiState = MutableStateFlow(
        BudgetEditorUiState(
            isEditMode = budgetId != null,
            budgetId = budgetId,
            month = initialMonth,
            applyFromMonth = initialMonth,
            budgetStartMonth = initialMonth
        )
    )
    val uiState: StateFlow<BudgetEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.observeByKind(CategoryKind.EXPENSE, includeArchived = false).collect { cats ->
                _uiState.value = _uiState.value.copy(categories = cats)
            }
        }

        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val currency = SupportedCurrencies.byCode(prefs.currencyCode)
                _uiState.value = _uiState.value.copy(currency = currency)
            }
        }

        if (budgetId != null) {
            loadBudget(budgetId)
        }
    }

    private fun loadBudget(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val budget = budgetRepository.getById(id)
            if (budget == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generalError = UiText.Resource(R.string.error_not_found)
                )
            } else {
                val startMonth = YearMonth.from(budget.startDate)
                val applyFrom = if (initialMonth.isBefore(startMonth)) startMonth else initialMonth
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isOverall = budget.categoryId == null,
                    selectedCategoryId = budget.categoryId,
                    amountText = MoneyFormatter.toInputText(budget.amountMinor, _uiState.value.currency),
                    budgetStartMonth = startMonth,
                    applyFromMonth = applyFrom
                )
            }
        }
    }

    fun onScopeChange(isOverall: Boolean) {
        val selectedCat = if (!isOverall && _uiState.value.selectedCategoryId == null && _uiState.value.categories.isNotEmpty()) {
            _uiState.value.categories.first().id
        } else {
            _uiState.value.selectedCategoryId
        }
        _uiState.value = _uiState.value.copy(
            isOverall = isOverall,
            selectedCategoryId = selectedCat,
            showOverlapBanner = false,
            generalError = null
        )
    }

    fun onCategoryChange(categoryId: String) {
        _uiState.value = _uiState.value.copy(
            selectedCategoryId = categoryId,
            showOverlapBanner = false,
            generalError = null
        )
    }

    fun onAmountChange(amountText: String) {
        _uiState.value = _uiState.value.copy(
            amountText = amountText,
            amountIssue = null,
            generalError = null,
            showOverlapBanner = false
        )
    }

    fun onApplyFromMonthChange(month: YearMonth) {
        if (!month.isBefore(_uiState.value.budgetStartMonth)) {
            _uiState.value = _uiState.value.copy(applyFromMonth = month)
        }
    }

    fun onPreviousApplyFromMonth() {
        val prev = _uiState.value.applyFromMonth.minusMonths(1)
        if (!prev.isBefore(_uiState.value.budgetStartMonth)) {
            _uiState.value = _uiState.value.copy(applyFromMonth = prev)
        }
    }

    fun onNextApplyFromMonth() {
        val next = _uiState.value.applyFromMonth.plusMonths(1)
        _uiState.value = _uiState.value.copy(applyFromMonth = next)
    }

    fun onSave() {
        val state = _uiState.value
        val parseResult = MoneyParser.parse(state.amountText, state.currency)
        if (parseResult is MoneyParseResult.Failure) {
            _uiState.value = state.copy(amountIssue = parseResult.error.toUiText())
            return
        }

        val amountMinor = (parseResult as MoneyParseResult.Success).amountMinor
        val input = BudgetInput(
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = if (state.isOverall) null else state.selectedCategoryId,
            amountMinor = amountMinor,
            startDate = state.month.atDay(1),
            endDate = null
        )

        val validationIssues = budgetValidator.validate(input, state.currency)
        if (validationIssues.isNotEmpty()) {
            val amountIssue = validationIssues.firstOrNull { it.field == ValidationField.AMOUNT }?.toUiText()
            _uiState.value = state.copy(amountIssue = amountIssue)
            return
        }

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            if (!state.isEditMode) {
                when (val result = budgetRepository.create(input)) {
                    is AppResult.Success -> {
                        snackbarController.show(SnackbarMessage(UiText.Plain("Budget saved")))
                        _uiState.value = _uiState.value.copy(isSaving = false, dismissed = true)
                    }
                    is AppResult.Failure -> {
                        if (result.error is AppError.Conflict && (result.error as AppError.Conflict).reason == ConflictReason.BUDGET_OVERLAP) {
                            _uiState.value = _uiState.value.copy(isSaving = false, showOverlapBanner = true)
                        } else {
                            _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.error.toUiText())
                        }
                    }
                }
            } else {
                when (val result = budgetRepository.changeMonthlyAmount(state.budgetId!!, amountMinor, state.applyFromMonth)) {
                    is AppResult.Success -> {
                        snackbarController.show(SnackbarMessage(UiText.Plain("Budget updated")))
                        _uiState.value = _uiState.value.copy(isSaving = false, dismissed = true)
                    }
                    is AppResult.Failure -> {
                        _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.error.toUiText())
                    }
                }
            }
        }
    }

    fun onEndBudget(fromMonth: YearMonth) {
        val state = _uiState.value
        if (state.budgetId == null) return

        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            when (val result = budgetRepository.endMonthly(state.budgetId, fromMonth)) {
                is AppResult.Success -> {
                    snackbarController.show(SnackbarMessage(UiText.Plain("Budget ended")))
                    _uiState.value = _uiState.value.copy(isSaving = false, dismissed = true)
                }
                is AppResult.Failure -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.error.toUiText())
                }
            }
        }
    }

    fun onDeleteClick() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmDialog = true)
    }

    fun onDismissDeleteConfirm() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmDialog = false)
    }

    fun onConfirmDelete() {
        val state = _uiState.value
        if (state.budgetId == null) return

        _uiState.value = state.copy(showDeleteConfirmDialog = false, isSaving = true)
        viewModelScope.launch {
            when (val result = budgetRepository.delete(state.budgetId)) {
                is AppResult.Success -> {
                    snackbarController.show(SnackbarMessage(UiText.Plain("Budget deleted")))
                    _uiState.value = _uiState.value.copy(isSaving = false, dismissed = true)
                }
                is AppResult.Failure -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.error.toUiText())
                }
            }
        }
    }
}
