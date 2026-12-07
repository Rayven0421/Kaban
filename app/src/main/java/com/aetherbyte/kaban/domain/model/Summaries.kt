package com.aetherbyte.kaban.domain.model

import java.time.LocalDate
import java.time.YearMonth

data class DateRange(
    val start: LocalDate,
    val end: LocalDate
) {
    init {
        require(!start.isAfter(end)) { "DateRange start date ($start) cannot be after end date ($end)" }
    }
}

data class TypeTotals(
    val incomeMinor: Long = 0L,
    val expenseMinor: Long = 0L,
    val depositMinor: Long = 0L,
    val withdrawalMinor: Long = 0L
) {
    val netSavingsMinor: Long
        get() = depositMinor - withdrawalMinor
}

data class DailyTotal(
    val date: LocalDate,
    val amountMinor: Long
)

data class CategoryTotal(
    val categoryId: String,
    val name: String,
    val colorArgb: Int,
    val iconKey: String,
    val amountMinor: Long,
    val transactionCount: Int
)

data class HistorySummary(
    val count: Int,
    val incomeMinor: Long,
    val expenseMinor: Long
)

data class DashboardSummary(
    val month: YearMonth,
    val currencyCode: String,
    val availableBalanceMinor: Long,
    val totalSavingsMinor: Long,
    val monthTotals: TypeTotals,
    val previousMonthExpenseMinor: Long,
    val overallBudget: BudgetProgress? = null,
    val topCategoryBudgets: List<BudgetProgress> = emptyList(),
    val safeDailySpendMinor: Long? = null,
    val recent: List<TransactionItem> = emptyList(),
    val daily: List<DailyTotal> = emptyList(),
    val categoryBreakdown: List<CategoryTotal> = emptyList()
)

data class Report(
    val range: DateRange,
    val currencyCode: String,
    val generatedOn: LocalDate,
    val totals: TypeTotals,
    val categoryBreakdown: List<CategoryTotal>,
    val rows: List<TransactionItem>
)

data class ImportSummary(
    val categories: Int,
    val transactions: Int,
    val budgets: Int,
    val goals: Int
)
