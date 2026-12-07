package com.aetherbyte.kaban.feature.budgets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val budgetRepository: BudgetRepository,
    private val clock: Clock,
    private val preferencesRepository: PreferencesRepository? = null
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val selectedMonthString: StateFlow<String> = savedStateHandle.getStateFlow(
        KEY_SELECTED_MONTH,
        YearMonth.now(clock).toString()
    )

    private val preferencesFlow = preferencesRepository?.preferences
        ?.map { SupportedCurrencies.byCode(it.currencyCode) }
        ?: flowOf(SupportedCurrencies.default)

    val uiState: StateFlow<BudgetsUiState> = combine(
        selectedMonthString,
        preferencesFlow,
        retryTrigger
    ) { monthStr, currency, _ ->
        Pair(YearMonth.parse(monthStr), currency)
    }
        .flatMapLatest { (month, currency) ->
            val currentMonth = YearMonth.now(clock)
            val canGoNext = month.isBefore(currentMonth)

            budgetRepository.observeProgress(month)
                .map<List<BudgetProgress>, UiState<BudgetsContent>> { progressList ->
                    val overall = progressList.firstOrNull { it.budget.categoryId == null }
                    val categoryBudgets = progressList.filter { it.budget.categoryId != null }
                    UiState.Content(BudgetsContent(overall = overall, categoryBudgets = categoryBudgets))
                }
                .catch { emit(UiState.Error(UiText.Resource(R.string.error_unknown))) }
                .onStart { emit(UiState.Loading) }
                .map { contentState ->
                    BudgetsUiState(
                        month = month,
                        canGoNext = canGoNext,
                        currency = currency,
                        content = contentState
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BudgetsUiState(
                month = YearMonth.now(clock),
                canGoNext = false,
                content = UiState.Loading
            )
        )

    fun onPreviousMonth() {
        val current = YearMonth.parse(selectedMonthString.value)
        savedStateHandle[KEY_SELECTED_MONTH] = current.minusMonths(1).toString()
    }

    fun onNextMonth() {
        val current = YearMonth.parse(selectedMonthString.value)
        val currentMonth = YearMonth.now(clock)
        if (current.isBefore(currentMonth)) {
            savedStateHandle[KEY_SELECTED_MONTH] = current.plusMonths(1).toString()
        }
    }

    fun retry() {
        retryTrigger.value += 1
    }

    companion object {
        private const val KEY_SELECTED_MONTH = "selectedMonth"
    }
}
