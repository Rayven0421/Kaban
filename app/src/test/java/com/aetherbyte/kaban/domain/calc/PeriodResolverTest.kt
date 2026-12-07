package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.DateRange
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PeriodResolverTest {

    @Test
    fun `monthRange for 2026-11`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2026, 11))
        assertEquals(DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)), range)
    }

    @Test
    fun `totalDays for leap year Feb 2028`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2028, 2))
        assertEquals(29, PeriodResolver.totalDays(range))
    }

    @Test
    fun `totalDays for Feb 2027`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2027, 2))
        assertEquals(28, PeriodResolver.totalDays(range))
    }

    @Test
    fun `elapsedDays for Nov 2026 on 20th`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2026, 11))
        val today = LocalDate.of(2026, 11, 20)
        assertEquals(20, PeriodResolver.elapsedDays(range, today))
    }

    @Test
    fun `elapsedDays when today before range start`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2026, 11))
        val today = LocalDate.of(2026, 10, 31)
        assertEquals(0, PeriodResolver.elapsedDays(range, today))
    }

    @Test
    fun `elapsedDays when today after range end`() {
        val range = PeriodResolver.monthRange(YearMonth.of(2026, 11))
        val today = LocalDate.of(2026, 12, 1)
        assertEquals(30, PeriodResolver.elapsedDays(range, today))
    }

    @Test
    fun `monthsUntil for 2026-11-20 to 2027-06-30 is 7`() {
        val today = LocalDate.of(2026, 11, 20)
        val target = LocalDate.of(2027, 6, 30)
        assertEquals(7, PeriodResolver.monthsUntil(today, target))
    }

    @Test
    fun `monthsUntil for 2026-11-20 to 2026-11-30 is 1 minimum`() {
        val today = LocalDate.of(2026, 11, 20)
        val target = LocalDate.of(2026, 11, 30)
        assertEquals(1, PeriodResolver.monthsUntil(today, target))
    }

    @Test
    fun `monthsUntil when target earlier than today returns 1`() {
        val today = LocalDate.of(2026, 11, 20)
        val target = LocalDate.of(2026, 10, 15)
        assertEquals(1, PeriodResolver.monthsUntil(today, target))
    }
}
