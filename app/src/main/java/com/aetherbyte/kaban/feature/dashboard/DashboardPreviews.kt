package com.aetherbyte.kaban.feature.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.PaceState
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TypeTotals
import java.time.LocalDate
import java.time.YearMonth

private val mockMonth = YearMonth.of(2026, 11)
private val mockSummary = DashboardSummary(
    month = mockMonth,
    currencyCode = "PHP",
    availableBalanceMinor = 943950L,
    totalSavingsMinor = 220000L,
    monthTotals = TypeTotals(
        incomeMinor = 900000L,
        expenseMinor = 236050L,
        depositMinor = 250000L,
        withdrawalMinor = 30000L
    ),
    previousMonthExpenseMinor = 200000L,
    overallBudget = BudgetProgress(
        budget = Budget(
            id = "overall",
            periodType = BudgetPeriodType.MONTHLY,
            categoryId = null,
            amountMinor = 500000L,
            startDate = LocalDate.of(2026, 11, 1),
            createdAt = 1000L,
            updatedAt = 1000L
        ),
        categoryName = "Overall",
        periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        spentMinor = 236050L,
        remainingMinor = 263950L,
        fractionUsed = 0.4721,
        elapsedFraction = 0.66,
        paceState = PaceState.UNDER_PACE
    ),
    topCategoryBudgets = listOf(
        BudgetProgress(
            budget = Budget(
                id = "food_b",
                periodType = BudgetPeriodType.MONTHLY,
                categoryId = "cat_food",
                amountMinor = 100000L,
                startDate = LocalDate.of(2026, 11, 1),
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            categoryName = "Food & Dining",
            periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
            spentMinor = 66050L,
            remainingMinor = 33950L,
            fractionUsed = 0.6605,
            elapsedFraction = 0.66,
            paceState = PaceState.ON_PACE
        )
    ),
    safeDailySpendMinor = 23995L,
    recent = emptyList(),
    daily = listOf(
        DailyTotal(LocalDate.of(2026, 11, 2), 25050L),
        DailyTotal(LocalDate.of(2026, 11, 3), 12000L),
        DailyTotal(LocalDate.of(2026, 11, 5), 150000L),
        DailyTotal(LocalDate.of(2026, 11, 7), 31025L),
        DailyTotal(LocalDate.of(2026, 11, 12), 9975L),
        DailyTotal(LocalDate.of(2026, 11, 20), 8000L)
    ),
    categoryBreakdown = listOf(
        CategoryTotal("cat_bills", "Bills & Utilities", -1, "bills", 150000L, 1),
        CategoryTotal("cat_food", "Food & Dining", -1, "food", 66050L, 3),
        CategoryTotal("cat_transport", "Transport", -1, "transport", 20000L, 2)
    )
)

private val mockChartState = SpendingChartState(
    mode = ChartMode.WEEK,
    range = DateRange(LocalDate.of(2026, 11, 14), LocalDate.of(2026, 11, 20)),
    bars = listOf(
        DailyBar(LocalDate.of(2026, 11, 14), 0L),
        DailyBar(LocalDate.of(2026, 11, 15), 150000L),
        DailyBar(LocalDate.of(2026, 11, 16), 0L),
        DailyBar(LocalDate.of(2026, 11, 17), 31025L),
        DailyBar(LocalDate.of(2026, 11, 18), 0L),
        DailyBar(LocalDate.of(2026, 11, 19), 9975L),
        DailyBar(LocalDate.of(2026, 11, 20), 8000L)
    ),
    summary = ChartSummary(total = 199000L, average = 28428L, peak = PeakDay(LocalDate.of(2026, 11, 15), 150000L)),
    selectedDate = null,
    canGoNext = false
)

private val mockState = DashboardUiState(
    greeting = Greeting.MORNING,
    month = mockMonth,
    canGoNext = false,
    summary = UiState.Content(mockSummary),
    chartState = mockChartState
)

@Preview(name = "Dashboard Compact Light (360x800)", widthDp = 360, heightDp = 800)
@Composable
private fun DashboardPreviewCompactLight() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Compact Dark (360x800)", widthDp = 360, heightDp = 800)
@Composable
private fun DashboardPreviewCompactDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Medium Light (700x900)", widthDp = 700, heightDp = 900)
@Composable
private fun DashboardPreviewMediumLight() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Medium Dark (700x900)", widthDp = 700, heightDp = 900)
@Composable
private fun DashboardPreviewMediumDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Expanded Light (1280x800)", widthDp = 1280, heightDp = 800)
@Composable
private fun DashboardPreviewExpandedLight() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Expanded Dark (1280x800)", widthDp = 1280, heightDp = 800)
@Composable
private fun DashboardPreviewExpandedDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Landscape Light (800x360)", widthDp = 800, heightDp = 360)
@Composable
private fun DashboardPreviewLandscapeLight() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}

@Preview(name = "Dashboard Landscape Dark (800x360)", widthDp = 800, heightDp = 360)
@Composable
private fun DashboardPreviewLandscapeDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
            DashboardContent(
                uiState = mockState,
                onPreviousMonth = {},
                onNextMonth = {},
                onRetry = {},
                onTransactionClick = {},
                onViewAllTransactions = {},
                onOpenBudgets = {}
            )
        }
    }
}
