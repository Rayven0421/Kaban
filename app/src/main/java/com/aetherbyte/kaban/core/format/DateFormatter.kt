package com.aetherbyte.kaban.core.format

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {
    private val dayFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)
    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
    private val fullFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val weekdayShortFormatter = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
    private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    fun formatDay(date: LocalDate): String = date.format(dayFormatter)

    fun formatMonth(yearMonth: YearMonth): String = yearMonth.format(monthFormatter)

    fun formatFull(date: LocalDate): String = date.format(fullFormatter)

    fun formatWeekdayShort(date: LocalDate): String = date.format(weekdayShortFormatter)

    fun formatDayMonth(date: LocalDate): String = date.format(dayMonthFormatter)
}
