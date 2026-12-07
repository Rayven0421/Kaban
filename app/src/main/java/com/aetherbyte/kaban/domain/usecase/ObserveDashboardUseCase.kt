package com.aetherbyte.kaban.domain.usecase

import com.aetherbyte.kaban.domain.calc.BalanceCalculator
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

class ObserveDashboardUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val preferencesRepository: PreferencesRepository,
    private val balanceCalculator: BalanceCalculator,
    private val budgetCalculator: BudgetCalculator,
    private val clock: Clock
) {
    operator fun invoke(month: YearMonth): Flow<DashboardSummary> {
        val monthRange = DateRange(month.atDay(1), month.atEndOfMonth())
        val prevMonth = month.minusMonths(1)
        val prevMonthRange = DateRange(prevMonth.atDay(1), prevMonth.atEndOfMonth())

        val balanceTotalsFlow = transactionRepository.observeBalanceTotals()
        val monthTotalsFlow = transactionRepository.observePeriodTotals(monthRange)
        val prevMonthTotalsFlow = transactionRepository.observePeriodTotals(prevMonthRange)
        val dailyTotalsFlow = transactionRepository.observeDailyExpenseTotals(monthRange)
        val categoryBreakdownFlow = transactionRepository.observeExpenseByCategory(monthRange)
        val recentFlow = transactionRepository.observeRecent(5)
        val budgetsFlow = budgetRepository.observeProgress(month)
        val prefsFlow = preferencesRepository.preferences

        return combine(
            listOf(
                balanceTotalsFlow,
                monthTotalsFlow,
                prevMonthTotalsFlow,
                dailyTotalsFlow,
                categoryBreakdownFlow,
                recentFlow,
                budgetsFlow,
                prefsFlow
            )
        ) { args ->
            val balanceTotals = args[0] as TypeTotals
            val monthTotals = args[1] as TypeTotals
            val prevMonthTotals = args[2] as TypeTotals
            @Suppress("UNCHECKED_CAST")
            val dailyTotals = args[3] as List<DailyTotal>
            @Suppress("UNCHECKED_CAST")
            val categoryBreakdown = args[4] as List<CategoryTotal>
            @Suppress("UNCHECKED_CAST")
            val recent = args[5] as List<TransactionItem>
            @Suppress("UNCHECKED_CAST")
            val budgets = args[6] as List<BudgetProgress>
            val prefs = args[7] as UserPreferences

            val availableBalance = balanceCalculator.availableBalance(balanceTotals)
            val totalSavings = balanceCalculator.totalSavings(balanceTotals)

            val overallBudget = budgets.firstOrNull {
                it.budget.categoryId == null && it.budget.periodType == BudgetPeriodType.MONTHLY
            }

            val topCategoryBudgets = budgets
                .filter { it.budget.categoryId != null }
                .sortedByDescending { it.fractionUsed }
                .take(3)

            val today = LocalDate.now(clock)
            val currentMonth = YearMonth.now(clock)
            val safeSpend = if (month == currentMonth && overallBudget != null) {
                budgetCalculator.safeDailySpendMinor(overallBudget, today)
            } else {
                null
            }

            DashboardSummary(
                month = month,
                currencyCode = prefs.currencyCode,
                availableBalanceMinor = availableBalance,
                totalSavingsMinor = totalSavings,
                monthTotals = monthTotals,
                previousMonthExpenseMinor = prevMonthTotals.expenseMinor,
                overallBudget = overallBudget,
                topCategoryBudgets = topCategoryBudgets,
                safeDailySpendMinor = safeSpend,
                recent = recent,
                daily = dailyTotals,
                categoryBreakdown = categoryBreakdown
            )
        }
    }
}
