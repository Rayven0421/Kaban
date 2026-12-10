package com.aetherbyte.kaban.feature.dashboard

import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DateRange
import java.time.LocalDate
import java.time.YearMonth

enum class ChartMode {
    WEEK,
    MONTH
}

data class DailyBar(
    val date: LocalDate,
    val amountMinor: Long
)

data class PeakDay(
    val date: LocalDate,
    val amountMinor: Long
)

data class ChartSummary(
    val total: Long,
    val average: Long,
    val peak: PeakDay?
)

data class SpendingChartState(
    val mode: ChartMode = ChartMode.WEEK,
    val range: DateRange = DateRange(LocalDate.now(), LocalDate.now()),
    val bars: List<DailyBar> = emptyList(),
    val summary: ChartSummary = ChartSummary(0L, 0L, null),
    val selectedDate: LocalDate? = null,
    val canGoNext: Boolean = false
)

fun defaultWindowEnd(selectedMonth: YearMonth, today: LocalDate): LocalDate {
    val isCurrentMonth = selectedMonth == YearMonth.from(today)
    return if (isCurrentMonth) today else selectedMonth.atEndOfMonth()
}

fun chartRange(
    mode: ChartMode,
    selectedMonth: YearMonth,
    windowEnd: LocalDate?,
    today: LocalDate
): DateRange {
    return when (mode) {
        ChartMode.MONTH -> DateRange(selectedMonth.atDay(1), selectedMonth.atEndOfMonth())
        ChartMode.WEEK -> {
            val limit = defaultWindowEnd(selectedMonth, today)
            val end = if (windowEnd == null || windowEnd > limit) limit else windowEnd
            DateRange(end.minusDays(6), end)
        }
    }
}

fun shiftWindow(windowEnd: LocalDate, direction: Int, limit: LocalDate): LocalDate {
    val shifted = windowEnd.plusDays(7L * direction)
    return if (direction > 0 && shifted > limit) limit else shifted
}

fun buildDailyBars(range: DateRange, totals: List<DailyTotal>): List<DailyBar> {
    val totalsMap = totals.associateBy { it.date }
    val bars = mutableListOf<DailyBar>()
    var curr = range.start
    while (!curr.isAfter(range.end)) {
        val amount = totalsMap[curr]?.amountMinor ?: 0L
        bars.add(DailyBar(curr, amount))
        curr = curr.plusDays(1)
    }
    return bars
}

fun summarize(bars: List<DailyBar>, today: LocalDate): ChartSummary {
    if (bars.isEmpty()) return ChartSummary(0L, 0L, null)

    val total = bars.sumOf { it.amountMinor }

    val daysForAverage = if (bars.size > 7 && YearMonth.from(bars.first().date) == YearMonth.from(today)) {
        today.dayOfMonth.coerceIn(1, bars.size)
    } else {
        bars.size.coerceAtLeast(1)
    }

    val average = total / daysForAverage

    val peakBar = bars.sortedWith(compareBy<DailyBar> { it.amountMinor }.thenBy { it.date }).lastOrNull()
    val peak = peakBar?.let { PeakDay(it.date, it.amountMinor) }

    return ChartSummary(
        total = total,
        average = average,
        peak = peak
    )
}
