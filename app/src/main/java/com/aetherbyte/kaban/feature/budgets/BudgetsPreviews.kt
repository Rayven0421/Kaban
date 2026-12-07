package com.aetherbyte.kaban.feature.budgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.PaceState
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate
import java.time.YearMonth

private val sampleOverall = BudgetProgress(
    budget = Budget(
        id = "overall_1",
        periodType = BudgetPeriodType.MONTHLY,
        categoryId = null,
        amountMinor = 500000L,
        startDate = LocalDate.of(2026, 11, 1),
        createdAt = 0L,
        updatedAt = 0L
    ),
    categoryName = null,
    categoryColorArgb = null,
    categoryIconKey = null,
    periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
    spentMinor = 236050L,
    remainingMinor = 263950L,
    fractionUsed = 0.4721,
    elapsedFraction = 0.6667,
    paceState = PaceState.UNDER_PACE
)

private val sampleFood = BudgetProgress(
    budget = Budget(
        id = "food_1",
        periodType = BudgetPeriodType.MONTHLY,
        categoryId = "cat_food",
        amountMinor = 100000L,
        startDate = LocalDate.of(2026, 11, 1),
        createdAt = 0L,
        updatedAt = 0L
    ),
    categoryName = "Food & Dining",
    categoryColorArgb = -16737844,
    categoryIconKey = "restaurant",
    periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
    spentMinor = 66050L,
    remainingMinor = 33950L,
    fractionUsed = 0.6605,
    elapsedFraction = 0.6667,
    paceState = PaceState.ON_PACE
)

private val sampleContent = BudgetsContent(
    overall = sampleOverall,
    categoryBudgets = listOf(sampleFood)
)

private val sampleState = BudgetsUiState(
    month = YearMonth.of(2026, 11),
    canGoNext = false,
    currency = SupportedCurrencies.default,
    content = UiState.Content(sampleContent)
)

@Preview(name = "Compact", widthDp = 360, heightDp = 800)
@Composable
private fun BudgetsScreenCompactPreview() {
    KabanTheme {
        BudgetsScreenContent(
            uiState = sampleState,
            onPreviousMonth = {},
            onNextMonth = {},
            onRetry = {},
            onAddBudget = {},
            onNavigateToEditor = {},
            onNavigateToTransactions = {}
        )
    }
}

@Preview(name = "Medium", widthDp = 700, heightDp = 900)
@Composable
private fun BudgetsScreenMediumPreview() {
    KabanTheme {
        BudgetsScreenContent(
            uiState = sampleState,
            onPreviousMonth = {},
            onNextMonth = {},
            onRetry = {},
            onAddBudget = {},
            onNavigateToEditor = {},
            onNavigateToTransactions = {}
        )
    }
}

@Preview(name = "Expanded", widthDp = 1280, heightDp = 800)
@Composable
private fun BudgetsScreenExpandedPreview() {
    KabanTheme {
        BudgetsScreenContent(
            uiState = sampleState,
            onPreviousMonth = {},
            onNextMonth = {},
            onRetry = {},
            onAddBudget = {},
            onNavigateToEditor = {},
            onNavigateToTransactions = {}
        )
    }
}

@Preview(name = "Phone Landscape", widthDp = 800, heightDp = 360)
@Composable
private fun BudgetsScreenLandscapePreview() {
    KabanTheme {
        BudgetsScreenContent(
            uiState = sampleState,
            onPreviousMonth = {},
            onNextMonth = {},
            onRetry = {},
            onAddBudget = {},
            onNavigateToEditor = {},
            onNavigateToTransactions = {}
        )
    }
}
