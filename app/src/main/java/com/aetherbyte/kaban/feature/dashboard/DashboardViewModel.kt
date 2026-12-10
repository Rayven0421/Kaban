package com.aetherbyte.kaban.feature.dashboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.format.NameFormatter
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.domain.usecase.ObserveDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val observeDashboardUseCase: ObserveDashboardUseCase,
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val selectedMonthString: StateFlow<String> = savedStateHandle.getStateFlow(
        KEY_SELECTED_MONTH,
        YearMonth.now(clock).toString(),
    )

    private val dashboardFlow: Flow<DashboardUiState> = combine(
        selectedMonthString,
        preferencesRepository.preferences,
        retryTrigger,
    ) { monthStr, prefs, _ ->
        Pair(YearMonth.parse(monthStr), NameFormatter.firstName(prefs.displayName))
    }
        .flatMapLatest { (month, userName) ->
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
                        summary = summaryState,
                        userName = userName,
                    )
                }
        }

    private val chartStateFlow: Flow<SpendingChartState> = combine(
        selectedMonthString,
        savedStateHandle.getStateFlow(KEY_CHART_MODE, ChartMode.WEEK.name),
        savedStateHandle.getStateFlow<String?>(KEY_CHART_WINDOW_END, null),
        savedStateHandle.getStateFlow<String?>(KEY_CHART_SELECTED_DATE, null)
    ) { monthStr, modeStr, windowEndStr, selectedDateStr ->
        val month = YearMonth.parse(monthStr)
        val mode = ChartMode.valueOf(modeStr)
        val windowEnd = windowEndStr?.let { LocalDate.parse(it) }
        val selectedDate = selectedDateStr?.let { LocalDate.parse(it) }
        val today = LocalDate.now(clock)

        val range = chartRange(mode, month, windowEnd, today)
        val limit = defaultWindowEnd(month, today)
        val canGoNext = if (mode == ChartMode.WEEK) range.end.isBefore(limit) else false

        ChartParams(mode, month, range, selectedDate, canGoNext, today)
    }.flatMapLatest { params ->
        transactionRepository.observeDailyExpenseTotals(params.range)
            .map { totals ->
                val bars = buildDailyBars(params.range, totals)
                val summary = summarize(bars, params.today)
                SpendingChartState(
                    mode = params.mode,
                    range = params.range,
                    bars = bars,
                    summary = summary,
                    selectedDate = params.selectedDate,
                    canGoNext = params.canGoNext
                )
            }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        dashboardFlow,
        chartStateFlow
    ) { dashboardState, chartState ->
        dashboardState.copy(chartState = chartState)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(
            greeting = calculateGreeting(clock),
            month = YearMonth.now(clock),
            canGoNext = false,
            summary = UiState.Loading,
            userName = null,
            chartState = SpendingChartState()
        ),
    )

    fun onPreviousMonth() {
        val current = YearMonth.parse(selectedMonthString.value)
        savedStateHandle[KEY_SELECTED_MONTH] = current.minusMonths(1).toString()
        savedStateHandle[KEY_CHART_WINDOW_END] = null
        savedStateHandle[KEY_CHART_SELECTED_DATE] = null
    }

    fun onNextMonth() {
        val current = YearMonth.parse(selectedMonthString.value)
        val currentMonth = YearMonth.now(clock)
        if (current.isBefore(currentMonth)) {
            savedStateHandle[KEY_SELECTED_MONTH] = current.plusMonths(1).toString()
            savedStateHandle[KEY_CHART_WINDOW_END] = null
            savedStateHandle[KEY_CHART_SELECTED_DATE] = null
        }
    }

    fun onChartModeChange(mode: ChartMode) {
        savedStateHandle[KEY_CHART_MODE] = mode.name
        savedStateHandle[KEY_CHART_WINDOW_END] = null
        savedStateHandle[KEY_CHART_SELECTED_DATE] = null
    }

    fun onPreviousChartWindow() {
        val month = YearMonth.parse(selectedMonthString.value)
        val today = LocalDate.now(clock)
        val currentEndStr = savedStateHandle.get<String>(KEY_CHART_WINDOW_END)
        val currentEnd = currentEndStr?.let { LocalDate.parse(it) } ?: defaultWindowEnd(month, today)
        val limit = defaultWindowEnd(month, today)

        val shifted = shiftWindow(currentEnd, -1, limit)
        savedStateHandle[KEY_CHART_WINDOW_END] = shifted.toString()
        savedStateHandle[KEY_CHART_SELECTED_DATE] = null
    }

    fun onNextChartWindow() {
        val month = YearMonth.parse(selectedMonthString.value)
        val today = LocalDate.now(clock)
        val currentEndStr = savedStateHandle.get<String>(KEY_CHART_WINDOW_END)
        val currentEnd = currentEndStr?.let { LocalDate.parse(it) } ?: defaultWindowEnd(month, today)
        val limit = defaultWindowEnd(month, today)

        val shifted = shiftWindow(currentEnd, 1, limit)
        savedStateHandle[KEY_CHART_WINDOW_END] = shifted.toString()
        savedStateHandle[KEY_CHART_SELECTED_DATE] = null
    }

    fun onSelectChartDate(date: LocalDate?) {
        val currentSelected = savedStateHandle.get<String>(KEY_CHART_SELECTED_DATE)
        if (currentSelected == date?.toString()) {
            savedStateHandle[KEY_CHART_SELECTED_DATE] = null
        } else {
            savedStateHandle[KEY_CHART_SELECTED_DATE] = date?.toString()
        }
    }

    fun retry() {
        retryTrigger.value += 1
    }

    private data class ChartParams(
        val mode: ChartMode,
        val month: YearMonth,
        val range: com.aetherbyte.kaban.domain.model.DateRange,
        val selectedDate: LocalDate?,
        val canGoNext: Boolean,
        val today: LocalDate
    )

    companion object {
        private const val KEY_SELECTED_MONTH = "selectedMonth"
        private const val KEY_CHART_MODE = "chartMode"
        private const val KEY_CHART_WINDOW_END = "chartWindowEnd"
        private const val KEY_CHART_SELECTED_DATE = "chartSelectedDate"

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
