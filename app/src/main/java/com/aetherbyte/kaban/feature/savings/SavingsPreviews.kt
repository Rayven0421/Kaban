package com.aetherbyte.kaban.feature.savings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

private val sampleGoals = listOf(
    GoalProgress(
        goal = SavingsGoal(
            id = "g1",
            name = "Laptop",
            targetAmountMinor = 4_000_000L,
            targetDate = LocalDate.of(2027, 6, 30),
            description = "New work computer",
            colorArgb = ColorPalette.colors[0],
            iconKey = "laptop",
            isArchived = false,
            createdAt = 0L,
            updatedAt = 0L,
        ),
        savedMinor = 170_000L,
        remainingMinor = 3_830_000L,
        fraction = 0.0425,
        isComplete = false,
        suggestedMonthlyMinor = 547_143L,
    ),
    GoalProgress(
        goal = SavingsGoal(
            id = "g2",
            name = "Emergency fund",
            targetAmountMinor = 1_000_000L,
            targetDate = null,
            description = "3 months of expenses",
            colorArgb = ColorPalette.colors[1],
            iconKey = "savings",
            isArchived = false,
            createdAt = 0L,
            updatedAt = 0L,
        ),
        savedMinor = 50_000L,
        remainingMinor = 950_000L,
        fraction = 0.05,
        isComplete = false,
        suggestedMonthlyMinor = null,
    ),
    GoalProgress(
        goal = SavingsGoal(
            id = "g3",
            name = "Vacation Trip",
            targetAmountMinor = 500_000L,
            targetDate = LocalDate.of(2026, 12, 25),
            description = "Year-end vacation",
            colorArgb = ColorPalette.colors[2],
            iconKey = "flight",
            isArchived = false,
            createdAt = 0L,
            updatedAt = 0L,
        ),
        savedMinor = 500_000L,
        remainingMinor = 0L,
        fraction = 1.0,
        isComplete = true,
        suggestedMonthlyMinor = null,
    ),
)

@Preview(name = "Compact", widthDp = 360, heightDp = 800)
@Composable
private fun SavingsScreenCompactPreview() {
    KabanTheme {
        SavingsScreenContent(
            uiState = SavingsUiState(
                showArchived = false,
                currency = SupportedCurrencies.default,
                goals = UiState.Content(sampleGoals),
            ),
            onToggleArchived = {},
            onRetry = {},
            onAddGoal = {},
            onGoalClick = {},
        )
    }
}

@Preview(name = "Medium", widthDp = 700, heightDp = 900)
@Composable
private fun SavingsScreenMediumPreview() {
    KabanTheme {
        SavingsScreenContent(
            uiState = SavingsUiState(
                showArchived = false,
                currency = SupportedCurrencies.default,
                goals = UiState.Content(sampleGoals),
            ),
            onToggleArchived = {},
            onRetry = {},
            onAddGoal = {},
            onGoalClick = {},
        )
    }
}

@Preview(name = "Expanded", widthDp = 1280, heightDp = 800)
@Composable
private fun SavingsScreenExpandedPreview() {
    KabanTheme {
        SavingsScreenContent(
            uiState = SavingsUiState(
                showArchived = false,
                currency = SupportedCurrencies.default,
                goals = UiState.Content(sampleGoals),
            ),
            onToggleArchived = {},
            onRetry = {},
            onAddGoal = {},
            onGoalClick = {},
        )
    }
}

@Preview(name = "Landscape", widthDp = 800, heightDp = 360)
@Composable
private fun SavingsScreenLandscapePreview() {
    KabanTheme {
        SavingsScreenContent(
            uiState = SavingsUiState(
                showArchived = false,
                currency = SupportedCurrencies.default,
                goals = UiState.Content(sampleGoals),
            ),
            onToggleArchived = {},
            onRetry = {},
            onAddGoal = {},
            onGoalClick = {},
        )
    }
}

@Preview(name = "Empty State", widthDp = 360, heightDp = 800)
@Composable
private fun SavingsScreenEmptyPreview() {
    KabanTheme {
        SavingsScreenContent(
            uiState = SavingsUiState(
                showArchived = false,
                currency = SupportedCurrencies.default,
                goals = UiState.Content(emptyList()),
            ),
            onToggleArchived = {},
            onRetry = {},
            onAddGoal = {},
            onGoalClick = {},
        )
    }
}
