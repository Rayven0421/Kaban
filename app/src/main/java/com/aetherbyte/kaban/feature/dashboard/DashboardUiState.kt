package com.aetherbyte.kaban.feature.dashboard

import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.model.DashboardSummary
import java.time.YearMonth

enum class Greeting {
    MORNING,
    AFTERNOON,
    EVENING
}

data class DashboardUiState(
    val greeting: Greeting = Greeting.MORNING,
    val month: YearMonth = YearMonth.now(),
    val canGoNext: Boolean = false,
    val summary: UiState<DashboardSummary> = UiState.Loading,
    val userName: String? = null,
    val chartState: SpendingChartState = SpendingChartState()
)
