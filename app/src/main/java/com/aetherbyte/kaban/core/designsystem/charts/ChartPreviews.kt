package com.aetherbyte.kaban.core.designsystem.charts

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.feature.dashboard.ChartMode
import com.aetherbyte.kaban.feature.dashboard.ChartSummary
import com.aetherbyte.kaban.feature.dashboard.DailyBar
import com.aetherbyte.kaban.feature.dashboard.PeakDay
import com.aetherbyte.kaban.feature.dashboard.SpendingChartState
import com.aetherbyte.kaban.feature.dashboard.components.SpendingBarChartCard
import java.time.LocalDate

private val today = LocalDate.of(2026, 12, 3)

private val weekBars = listOf(
    DailyBar(LocalDate.of(2026, 11, 27), 25000L),
    DailyBar(LocalDate.of(2026, 11, 28), 0L),
    DailyBar(LocalDate.of(2026, 11, 29), 120000L),
    DailyBar(LocalDate.of(2026, 11, 30), 45000L),
    DailyBar(LocalDate.of(2026, 12, 1), 66000L),
    DailyBar(LocalDate.of(2026, 12, 2), 0L),
    DailyBar(LocalDate.of(2026, 12, 3), 50000L)
)

private val weekState = SpendingChartState(
    mode = ChartMode.WEEK,
    range = DateRange(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 12, 3)),
    bars = weekBars,
    summary = ChartSummary(total = 306000L, average = 43714L, peak = PeakDay(LocalDate.of(2026, 11, 29), 120000L)),
    selectedDate = null,
    canGoNext = false
)

private val weekSelectedState = weekState.copy(selectedDate = LocalDate.of(2026, 12, 3))

private val emptyState = SpendingChartState(
    mode = ChartMode.WEEK,
    range = DateRange(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 12, 3)),
    bars = (0..6).map { DailyBar(LocalDate.of(2026, 11, 27).plusDays(it.toLong()), 0L) },
    summary = ChartSummary(0L, 0L, null),
    selectedDate = null,
    canGoNext = false
)

@Preview(name = "BarChart 7-Day Light", widthDp = 360, heightDp = 320)
@Composable
private fun BarChartWeekLightPreview() {
    KabanTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SpendingBarChartCard(
                chartState = weekState,
                currency = SupportedCurrencies.default,
                today = today,
                onChartModeChange = {},
                onPreviousWindow = {},
                onNextWindow = {},
                onSelectDate = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "BarChart 7-Day Selected Dark", widthDp = 360, heightDp = 320)
@Composable
private fun BarChartWeekSelectedDarkPreview() {
    KabanTheme(themeMode = com.aetherbyte.kaban.domain.model.ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SpendingBarChartCard(
                chartState = weekSelectedState,
                currency = SupportedCurrencies.default,
                today = today,
                onChartModeChange = {},
                onPreviousWindow = {},
                onNextWindow = {},
                onSelectDate = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "BarChart Month Mode Light", widthDp = 360, heightDp = 320)
@Composable
private fun BarChartMonthLightPreview() {
    val monthBars = (1..30).map { day ->
        DailyBar(LocalDate.of(2026, 11, day), if (day % 3 == 0) day * 10000L else 0L)
    }
    val monthState = SpendingChartState(
        mode = ChartMode.MONTH,
        range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        bars = monthBars,
        summary = ChartSummary(total = 1650000L, average = 55000L, peak = PeakDay(LocalDate.of(2026, 11, 30), 300000L)),
        selectedDate = null,
        canGoNext = false
    )

    KabanTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SpendingBarChartCard(
                chartState = monthState,
                currency = SupportedCurrencies.default,
                today = today,
                onChartModeChange = {},
                onPreviousWindow = {},
                onNextWindow = {},
                onSelectDate = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "BarChart Empty State Dark", widthDp = 360, heightDp = 320)
@Composable
private fun BarChartEmptyDarkPreview() {
    KabanTheme(themeMode = com.aetherbyte.kaban.domain.model.ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SpendingBarChartCard(
                chartState = emptyState,
                currency = SupportedCurrencies.default,
                today = today,
                onChartModeChange = {},
                onPreviousWindow = {},
                onNextWindow = {},
                onSelectDate = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
