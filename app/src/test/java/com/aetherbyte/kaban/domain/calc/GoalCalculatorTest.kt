package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.SavingsGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoalCalculatorTest {

    private val calculator = GoalCalculator()
    private val today = LocalDate.of(2026, 11, 20)

    @Test
    fun `CALC-08 to 11 Laptop goal progress`() {
        val goal = SavingsGoal(
            id = "goal_laptop",
            name = "Laptop",
            targetAmountMinor = 4000000L,
            targetDate = LocalDate.of(2027, 6, 30),
            colorArgb = 0,
            iconKey = "laptop",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(goal, savedMinor = 170000L, today = today)
        assertEquals(170000L, progress.savedMinor)
        assertEquals(3830000L, progress.remainingMinor)
        assertEquals(0.0425, progress.fraction, 0.0001)
        assertFalse(progress.isComplete)
    }

    @Test
    fun `CALC-11 saved equals target`() {
        val goal = SavingsGoal(
            id = "goal_1",
            name = "Goal",
            targetAmountMinor = 100000L,
            colorArgb = 0,
            iconKey = "goal",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(goal, savedMinor = 100000L, today = today)
        assertTrue(progress.isComplete)
        assertEquals(0L, progress.remainingMinor)
    }

    @Test
    fun `CALC-09 saved greater than target`() {
        val goal = SavingsGoal(
            id = "goal_1",
            name = "Goal",
            targetAmountMinor = 100000L,
            colorArgb = 0,
            iconKey = "goal",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(goal, savedMinor = 150000L, today = today)
        assertTrue(progress.isComplete)
        assertTrue(progress.fraction > 1.0)
    }

    @Test
    fun `CALC-12 Laptop with target date 2027-06-30 and today 2026-11-20 returns suggested 547143`() {
        val goal = SavingsGoal(
            id = "goal_laptop",
            name = "Laptop",
            targetAmountMinor = 4000000L,
            targetDate = LocalDate.of(2027, 6, 30),
            colorArgb = 0,
            iconKey = "laptop",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(goal, savedMinor = 170000L, today = today)
        // remaining = 3830000, months = 7 -> ceil(3830000 / 7) = 547143
        assertEquals(547143L, progress.suggestedMonthlyMinor)
    }

    @Test
    fun `CALC-12 no target date or complete returns null suggested monthly`() {
        val goalNoDate = SavingsGoal(
            id = "goal_emergency",
            name = "Emergency",
            targetAmountMinor = 1000000L,
            targetDate = null,
            colorArgb = 0,
            iconKey = "shield",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progressNoDate = calculator.progress(goalNoDate, savedMinor = 50000L, today = today)
        assertNull(progressNoDate.suggestedMonthlyMinor)

        val goalComplete = SavingsGoal(
            id = "goal_complete",
            name = "Done",
            targetAmountMinor = 100000L,
            targetDate = LocalDate.of(2027, 6, 30),
            colorArgb = 0,
            iconKey = "done",
            createdAt = 0L,
            updatedAt = 0L
        )
        val progressComplete = calculator.progress(goalComplete, savedMinor = 100000L, today = today)
        assertNull(progressComplete.suggestedMonthlyMinor)
    }
}
