package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.PaceState
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlin.math.max

class BudgetCalculator @Inject constructor() {

    fun progress(
        budget: Budget,
        categoryName: String?,
        categoryColorArgb: Int?,
        categoryIconKey: String?,
        spentMinor: Long,
        month: YearMonth,
        today: LocalDate,
        categoryIconColorArgb: Int? = null
    ): BudgetProgress {
        val periodRange = when (budget.periodType) {
            BudgetPeriodType.MONTHLY -> PeriodResolver.monthRange(month)
            BudgetPeriodType.CUSTOM -> DateRange(budget.startDate, requireNotNull(budget.endDate) { "Custom budget must have end date" })
        }

        val remainingMinor = budget.amountMinor - spentMinor
        val fractionUsed = if (budget.amountMinor <= 0L) 0.0 else spentMinor.toDouble() / budget.amountMinor.toDouble()

        val totalDays = PeriodResolver.totalDays(periodRange)
        val elapsedDays = PeriodResolver.elapsedDays(periodRange, today)
        val elapsedFraction = if (totalDays <= 0) 0.0 else elapsedDays.toDouble() / totalDays.toDouble()

        val paceState = when {
            spentMinor > budget.amountMinor -> PaceState.OVER_BUDGET
            fractionUsed > elapsedFraction + 0.05 -> PaceState.OVER_PACE
            fractionUsed < elapsedFraction - 0.05 -> PaceState.UNDER_PACE
            else -> PaceState.ON_PACE
        }

        return BudgetProgress(
            budget = budget,
            categoryName = categoryName,
            categoryColorArgb = categoryColorArgb,
            categoryIconKey = categoryIconKey,
            categoryIconColorArgb = categoryIconColorArgb,
            periodRange = periodRange,
            spentMinor = spentMinor,
            remainingMinor = remainingMinor,
            fractionUsed = fractionUsed,
            elapsedFraction = elapsedFraction,
            paceState = paceState
        )
    }

    fun safeDailySpendMinor(progress: BudgetProgress, today: LocalDate): Long? {
        if (progress.budget.categoryId != null) return null
        if (progress.budget.periodType != BudgetPeriodType.MONTHLY) return null
        if (today.isBefore(progress.periodRange.start) || today.isAfter(progress.periodRange.end)) return null

        val elapsedDays = PeriodResolver.elapsedDays(progress.periodRange, today)
        val totalDays = PeriodResolver.totalDays(progress.periodRange)
        val daysLeft = max(1, totalDays - elapsedDays + 1)
        return max(0L, progress.remainingMinor) / daysLeft
    }
}
