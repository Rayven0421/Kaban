package com.aetherbyte.kaban.core.format

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class DateFormatterTest {

    @Test
    fun formatDay_returnsFormattedString() {
        val date = LocalDate.of(2026, 11, 5) // 2026-11-05 is a Thursday
        val result = DateFormatter.formatDay(date)
        assertEquals("Thu, 5 Nov", result)
    }

    @Test
    fun formatMonth_returnsFormattedString() {
        val yearMonth = YearMonth.of(2026, 11)
        val result = DateFormatter.formatMonth(yearMonth)
        assertEquals("November 2026", result)
    }

    @Test
    fun formatFull_returnsFormattedString() {
        val date = LocalDate.of(2026, 11, 5)
        val result = DateFormatter.formatFull(date)
        assertEquals("5 Nov 2026", result)
    }

    @Test
    fun formatFull_2025_dec_6_returnsFormattedString() {
        val date = LocalDate.of(2025, 12, 6)
        val result = DateFormatter.formatFull(date)
        assertEquals("6 Dec 2025", result)
    }

    @Test
    fun formatWeekdayShort_returnsShortWeekday() {
        val tuesday = LocalDate.of(2026, 12, 1) // 2026-12-01 is a Tuesday
        assertEquals("Tue", DateFormatter.formatWeekdayShort(tuesday))
    }
}
