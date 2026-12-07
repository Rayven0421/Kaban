package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.max

class GoalCalculator @Inject constructor() {

    fun progress(goal: SavingsGoal, savedMinor: Long, today: LocalDate): GoalProgress {
        val remainingMinor = max(0L, goal.targetAmountMinor - savedMinor)
        val fraction = if (goal.targetAmountMinor <= 0L) 0.0 else savedMinor.toDouble() / goal.targetAmountMinor.toDouble()
        val isComplete = savedMinor >= goal.targetAmountMinor

        val suggestedMonthlyMinor = if (goal.targetDate != null && !isComplete) {
            val monthsLeft = PeriodResolver.monthsUntil(today, goal.targetDate)
            (remainingMinor + monthsLeft - 1L) / monthsLeft
        } else {
            null
        }

        return GoalProgress(
            goal = goal,
            savedMinor = savedMinor,
            remainingMinor = remainingMinor,
            fraction = fraction,
            isComplete = isComplete,
            suggestedMonthlyMinor = suggestedMonthlyMinor
        )
    }
}
