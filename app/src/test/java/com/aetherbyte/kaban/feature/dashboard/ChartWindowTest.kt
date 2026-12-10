package com.aetherbyte.kaban.feature.dashboard

import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DateRange
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ChartWindowTest {

    private val today = LocalDate.of(2026, 12, 3)
    private val currentMonth = YearMonth.of(2026, 12)
    private val pastMonth = YearMonth.of(2026, 11)

    @Test
    fun chartRange_currentMonth_weekMode_defaultEndsToday() {
        val range = chartRange(ChartMode.WEEK, currentMonth, null, today)
        assertEquals(LocalDate.of(2026, 11, 27), range.start)
        assertEquals(LocalDate.of(2026, 12, 3), range.end)
    }

    @Test
    fun chartRange_pastMonth_weekMode_defaultEndsLastDayOfMonth() {
        val range = chartRange(ChartMode.WEEK, pastMonth, null, today)
        assertEquals(LocalDate.of(2026, 11, 24), range.start)
        assertEquals(LocalDate.of(2026, 11, 30), range.end)
    }

    @Test
    fun chartRange_monthMode_returnsFullMonth() {
        val range = chartRange(ChartMode.MONTH, pastMonth, null, today)
        assertEquals(LocalDate.of(2026, 11, 1), range.start)
        assertEquals(LocalDate.of(2026, 11, 30), range.end)
    }

    @Test
    fun chartRange_crossingMonthBoundary_30NovTo3Dec() {
        val customEnd = LocalDate.of(2026, 12, 3)
        val range = chartRange(ChartMode.WEEK, currentMonth, customEnd, today)
        assertEquals(LocalDate.of(2026, 11, 27), range.start)
        assertEquals(LocalDate.of(2026, 12, 3), range.end)
    }

    @Test
    fun shiftWindow_limitsShift() {
        val limit = LocalDate.of(2026, 12, 3)
        val end = LocalDate.of(2026, 11, 28)

        val shiftedNext = shiftWindow(end, 1, limit)
        assertEquals(LocalDate.of(2026, 12, 3), shiftedNext)

        val shiftedPrev = shiftWindow(end, -1, limit)
        assertEquals(LocalDate.of(2026, 11, 21), shiftedPrev)
    }

    @Test
    fun buildDailyBars_zeroFill_order_length7AndMonthLength() {
        val range7 = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 7))
        val totals = listOf(
            DailyTotal(LocalDate.of(2026, 11, 3), 500L),
            DailyTotal(LocalDate.of(2026, 11, 5), 1000L)
        )
        val bars7 = buildDailyBars(range7, totals)

        assertEquals(7, bars7.size)
        assertEquals(0L, bars7[0].amountMinor)
        assertEquals(500L, bars7[2].amountMinor)
        assertEquals(1000L, bars7[4].amountMinor)
        assertEquals(0L, bars7[6].amountMinor)
        assertEquals(LocalDate.of(2026, 11, 1), bars7.first().date)
        assertEquals(LocalDate.of(2026, 11, 7), bars7.last().date)

        // Leap February 2028
        val leapFeb = DateRange(LocalDate.of(2028, 2, 1), LocalDate.of(2028, 2, 29))
        val barsFeb = buildDailyBars(leapFeb, emptyList())
        assertEquals(29, barsFeb.size)
    }

    @Test
    fun summarize_7Days_computesTotalAverageAndPeak() {
        val bars = listOf(
            DailyBar(LocalDate.of(2026, 11, 27), 1000L),
            DailyBar(LocalDate.of(2026, 11, 28), 0L),
            DailyBar(LocalDate.of(2026, 11, 29), 2000L),
            DailyBar(LocalDate.of(2026, 11, 30), 500L),
            DailyBar(LocalDate.of(2026, 12, 1), 0L),
            DailyBar(LocalDate.of(2026, 12, 2), 0L),
            DailyBar(LocalDate.of(2026, 12, 3), 0L)
        )
        val summary = summarize(bars, today)

        assertEquals(3500L, summary.total)
        assertEquals(500L, summary.average) // 3500 / 7
        assertEquals(LocalDate.of(2026, 11, 29), summary.peak?.date)
        assertEquals(2000L, summary.peak?.amountMinor)
    }

    @Test
    fun summarize_partialCurrentMonth_computesAverageFromDaysElapsedSoFar() {
        // Today is Dec 3, 2026 (day 3 of current month Dec 2026)
        val decBars = (1..31).map { day ->
            DailyBar(LocalDate.of(2026, 12, day), if (day <= 3) 300L else 0L)
        }
        val summary = summarize(decBars, today)

        assertEquals(900L, summary.total)
        // Elapsed days so far in Dec = 3 days, so average = 900 / 3 = 300
        assertEquals(300L, summary.average)
    }

    @Test
    fun summarize_peakTieRule_picksMostRecentDay() {
        val bars = listOf(
            DailyBar(LocalDate.of(2026, 11, 1), 1000L),
            DailyBar(LocalDate.of(2026, 11, 2), 2000L),
            DailyBar(LocalDate.of(2026, 11, 3), 2000L) // Tie with Nov 2
        )
        val summary = summarize(bars, today)
        assertEquals(LocalDate.of(2026, 11, 3), summary.peak?.date)
    }

    @Test
    fun summarize_allZero_returnsZeroes() {
        val bars = (1..7).map { DailyBar(LocalDate.of(2026, 11, it), 0L) }
        val summary = summarize(bars, today)

        assertEquals(0L, summary.total)
        assertEquals(0L, summary.average)
    }
}
