package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.TypeTotals
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

    private val calculator = BalanceCalculator()

    @Test
    fun `CALC-05 available balance for fixture all-time totals`() {
        // All-time: income 1400000, expense 236050, deposits 250000, withdrawals 30000
        val totals = TypeTotals(
            incomeMinor = 1400000L,
            expenseMinor = 236050L,
            depositMinor = 250000L,
            withdrawalMinor = 30000L
        )
        // 1400000 - 236050 - 250000 + 30000 = 943950
        assertEquals(943950L, calculator.availableBalance(totals))
    }

    @Test
    fun `CALC-06 total savings`() {
        val totals = TypeTotals(
            depositMinor = 250000L,
            withdrawalMinor = 30000L
        )
        assertEquals(220000L, calculator.totalSavings(totals))
    }

    @Test
    fun `CALC-07 total funds`() {
        val totals = TypeTotals(
            incomeMinor = 1400000L,
            expenseMinor = 236050L,
            depositMinor = 250000L,
            withdrawalMinor = 30000L
        )
        // 943950 + 220000 = 1163950 (1400000 - 236050)
        assertEquals(1163950L, calculator.totalFunds(totals))
    }

    @Test
    fun `all zero totals`() {
        val totals = TypeTotals()
        assertEquals(0L, calculator.availableBalance(totals))
        assertEquals(0L, calculator.totalSavings(totals))
        assertEquals(0L, calculator.totalFunds(totals))
    }

    @Test
    fun `income 100000, expense 300000, no savings returns negative available balance`() {
        val totals = TypeTotals(
            incomeMinor = 100000L,
            expenseMinor = 300000L
        )
        assertEquals(-200000L, calculator.availableBalance(totals))
    }
}
