package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.PaceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BudgetCalculatorTest {

    private val calculator = BudgetCalculator()
    private val nov2026 = YearMonth.of(2026, 11)
    private val today = LocalDate.of(2026, 11, 20)

    @Test
    fun `CALC-13 to 15 overall budget progress`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, spentMinor = 236050L, month = nov2026, today = today)
        assertEquals(263950L, progress.remainingMinor)
        assertEquals(0.4721, progress.fractionUsed, 0.0001)
    }

    @Test
    fun `CALC-16 elapsed fraction for today 2026-11-20`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, spentMinor = 236050L, month = nov2026, today = today)
        // 20/30 = 0.6667
        assertEquals(0.6667, progress.elapsedFraction, 0.0001)
    }

    @Test
    fun `CALC-17 overall budget pace state UNDER_PACE`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, spentMinor = 236050L, month = nov2026, today = today)
        // fractionUsed 0.4721 < 0.6667 - 0.05 (0.6167) -> UNDER_PACE
        assertEquals(PaceState.UNDER_PACE, progress.paceState)
    }

    @Test
    fun `CALC-17 Food budget pace state ON_PACE`() {
        val budget = Budget(
            id = "b_food",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = "cat_food",
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, "Food", 0, "food", spentMinor = 66050L, month = nov2026, today = today)
        // fractionUsed 0.6605, elapsed 0.6667. 0.6605 is between 0.6167 and 0.7167 -> ON_PACE
        assertEquals(0.6605, progress.fractionUsed, 0.0001)
        assertEquals(PaceState.ON_PACE, progress.paceState)
    }

    @Test
    fun `CALC-17 pace boundaries with elapsed 0_5`() {
        val budget = Budget(
            id = "b_1",
            periodType = BudgetPeriodType.MONTHLY,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        // elapsed 15/30 = 0.5
        val midToday = LocalDate.of(2026, 11, 15)

        // fraction 0.56 -> spent 56000
        val p1 = calculator.progress(budget, null, null, null, 56000L, nov2026, midToday)
        assertEquals(PaceState.OVER_PACE, p1.paceState)

        // fraction 0.54 -> spent 54000
        val p2 = calculator.progress(budget, null, null, null, 54000L, nov2026, midToday)
        assertEquals(PaceState.ON_PACE, p2.paceState)

        // fraction 0.46 -> spent 46000
        val p3 = calculator.progress(budget, null, null, null, 46000L, nov2026, midToday)
        assertEquals(PaceState.ON_PACE, p3.paceState)

        // fraction 0.44 -> spent 44000
        val p4 = calculator.progress(budget, null, null, null, 44000L, nov2026, midToday)
        assertEquals(PaceState.UNDER_PACE, p4.paceState)
    }

    @Test
    fun `CALC-17 spent equals amount at month end is ON_PACE`() {
        val budget = Budget(
            id = "b_1",
            periodType = BudgetPeriodType.MONTHLY,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val monthEndToday = LocalDate.of(2026, 11, 30)
        val progress = calculator.progress(budget, null, null, null, 100000L, nov2026, monthEndToday)
        assertEquals(PaceState.ON_PACE, progress.paceState)
    }

    @Test
    fun `CALC-17 spent equals amount plus 1 is OVER_BUDGET`() {
        val budget = Budget(
            id = "b_1",
            periodType = BudgetPeriodType.MONTHLY,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, 100001L, nov2026, today)
        assertEquals(PaceState.OVER_BUDGET, progress.paceState)
        assertEquals(-1L, progress.remainingMinor)
    }

    @Test
    fun `CALC-17 spent 0 mid month is UNDER_PACE`() {
        val budget = Budget(
            id = "b_1",
            periodType = BudgetPeriodType.MONTHLY,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, 0L, nov2026, today)
        assertEquals(PaceState.UNDER_PACE, progress.paceState)
        assertEquals(0.0, progress.fractionUsed, 0.0)
    }

    @Test
    fun `CALC-18 safe daily spend for overall budget on 2026-11-20`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, spentMinor = 236050L, month = nov2026, today = today)
        // remaining = 263950, elapsed = 20, total = 30, daysLeft = 30 - 20 + 1 = 11.
        // floor(263950 / 11) = 23995
        val safeSpend = calculator.safeDailySpendMinor(progress, today)
        assertEquals(23995L, safeSpend)
    }

    @Test
    fun `CALC-18 safe daily spend when remaining is negative returns 0`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(budget, null, null, null, spentMinor = 150000L, month = nov2026, today = today)
        val safeSpend = calculator.safeDailySpendMinor(progress, today)
        assertEquals(0L, safeSpend)
    }

    @Test
    fun `CALC-18 safe daily spend on last day of month`() {
        val budget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val lastDay = LocalDate.of(2026, 11, 30)
        val progress = calculator.progress(budget, null, null, null, spentMinor = 95000L, month = nov2026, today = lastDay)
        val safeSpend = calculator.safeDailySpendMinor(progress, lastDay)
        assertEquals(5000L, safeSpend)
    }

    @Test
    fun `CALC-18 safe daily spend for category budget or outside range returns null`() {
        val categoryBudget = Budget(
            id = "b_category",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = "cat_food",
            amountMinor = 100000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val categoryProgress = calculator.progress(categoryBudget, "Food", null, null, spentMinor = 50000L, month = nov2026, today = today)
        assertNull(calculator.safeDailySpendMinor(categoryProgress, today))

        val overallBudget = Budget(
            id = "b_overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 0L,
            updatedAt = 0L
        )
        val overallProgress = calculator.progress(overallBudget, null, null, null, spentMinor = 236050L, month = nov2026, today = today)
        val outsideToday = LocalDate.of(2026, 12, 1)
        assertNull(calculator.safeDailySpendMinor(overallProgress, outsideToday))
    }
}
