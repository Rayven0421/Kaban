package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.DateRange
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.max

object PeriodResolver {

    fun monthRange(month: YearMonth): DateRange {
        return DateRange(month.atDay(1), month.atEndOfMonth())
    }

    fun totalDays(range: DateRange): Int {
        return (ChronoUnit.DAYS.between(range.start, range.end) + 1).toInt()
    }

    fun elapsedDays(range: DateRange, today: LocalDate): Int {
        if (today.isBefore(range.start)) return 0
        if (today.isAfter(range.end)) return totalDays(range)
        return (ChronoUnit.DAYS.between(range.start, today) + 1).toInt()
    }

    fun monthsUntil(today: LocalDate, target: LocalDate): Int {
        val todayMonths = today.year * 12 + today.monthValue
        val targetMonths = target.year * 12 + target.monthValue
        return max(1, targetMonths - todayMonths)
    }

    fun previousMonth(month: YearMonth): YearMonth {
        return month.minusMonths(1)
    }
}
