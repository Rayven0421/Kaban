package com.aetherbyte.kaban.feature.dashboard

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.LocalKabanLayoutOverride
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.PaceState
import com.aetherbyte.kaban.domain.model.TypeTotals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class DashboardContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockMonth = YearMonth.of(2026, 11)
    private val fixtureSummary = DashboardSummary(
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
            budget = Budget("b1", BudgetPeriodType.MONTHLY, null, 500000L, LocalDate.of(2026, 11, 1), createdAt = 1, updatedAt = 1),
            categoryName = "Overall",
            periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
            spentMinor = 236050L,
            remainingMinor = 263950L,
            fractionUsed = 0.4721,
            elapsedFraction = 0.66,
            paceState = PaceState.UNDER_PACE
        ),
        topCategoryBudgets = emptyList(),
        safeDailySpendMinor = 23995L,
        recent = emptyList(),
        daily = listOf(DailyTotal(LocalDate.of(2026, 11, 2), 25050L)),
        categoryBreakdown = listOf(CategoryTotal("cat_bills", "Bills & Utilities", -1, "bills", 150000L, 1))
    )

    private val fixtureUiState = DashboardUiState(
        greeting = Greeting.MORNING,
        month = mockMonth,
        canGoNext = false,
        summary = UiState.Content(fixtureSummary)
    )

    @Test
    fun dashboardContent_fixtureData_displaysExpectedAmounts() {
        composeTestRule.setContent {
            KabanTheme {
                DashboardContent(
                    uiState = fixtureUiState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onRetry = {},
                    onTransactionClick = {},
                    onViewAllTransactions = {},
                    onOpenBudgets = {}
                )
            }
        }

        composeTestRule.onNodeWithText("₱9,439.50").assertIsDisplayed()
        composeTestRule.onNodeWithText("₱9,000.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("₱2,360.50").assertIsDisplayed()
        composeTestRule.onNodeWithText("₱2,200.00").assertIsDisplayed()
    }

    @Test
    fun dashboardContent_compactLayout_noSideColumn() {
        composeTestRule.setContent {
            KabanTheme {
                CompositionLocalProvider(
                    LocalKabanLayoutOverride provides KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
                ) {
                    DashboardContent(
                        uiState = fixtureUiState,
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

        composeTestRule.onNodeWithTag("dashboard_side_column").assertDoesNotExist()
    }

    @Test
    fun dashboardContent_expandedLayout_hasSideColumn() {
        composeTestRule.setContent {
            KabanTheme {
                CompositionLocalProvider(
                    LocalKabanLayoutOverride provides KabanLayout(LayoutWidth.EXPANDED, LayoutHeight.MEDIUM)
                ) {
                    DashboardContent(
                        uiState = fixtureUiState,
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

        composeTestRule.onNodeWithTag("dashboard_side_column").assertIsDisplayed()
    }

    @Test
    fun dashboardContent_balanceNegative_showsBelowZeroWarning() {
        val negativeSummary = fixtureSummary.copy(availableBalanceMinor = -50000L)
        val negativeState = fixtureUiState.copy(summary = UiState.Content(negativeSummary))

        composeTestRule.setContent {
            KabanTheme {
                DashboardContent(
                    uiState = negativeState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onRetry = {},
                    onTransactionClick = {},
                    onViewAllTransactions = {},
                    onOpenBudgets = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Your balance is below zero").assertIsDisplayed()
    }
}
