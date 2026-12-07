package com.aetherbyte.kaban.feature.dashboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.usecase.ObserveDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val observeDashboardUseCase: ObserveDashboardUseCase,
    private val clock: Clock
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val selectedMonthString: StateFlow<String> = savedStateHandle.getStateFlow(
        KEY_SELECTED_MONTH,
        YearMonth.now(clock).toString()
    )

    val uiState: StateFlow<DashboardUiState> = combine(
        selectedMonthString,
        retryTrigger
    ) { monthStr, _ -> YearMonth.parse(monthStr) }
        .flatMapLatest { month ->
            val currentMonth = YearMonth.now(clock)
            val canGoNext = month.isBefore(currentMonth)
            val greeting = calculateGreeting(clock)

            observeDashboardUseCase(month)
                .map<DashboardSummary, UiState<DashboardSummary>> { UiState.Content(it) }
                .catch { emit(UiState.Error(UiText.Resource(R.string.error_unknown))) }
                .onStart { emit(UiState.Loading) }
                .map { summaryState ->
                    DashboardUiState(
                        greeting = greeting,
                        month = month,
                        canGoNext = canGoNext,
                        summary = summaryState
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState(
                greeting = calculateGreeting(clock),
                month = YearMonth.now(clock),
                canGoNext = false,
                summary = UiState.Loading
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

        private fun calculateGreeting(clock: Clock): Greeting {
            val hour = LocalTime.now(clock).hour
            return when (hour) {
                in 5..11 -> Greeting.MORNING
                in 12..17 -> Greeting.AFTERNOON
                else -> Greeting.EVENING
            }
        }
    }
}
