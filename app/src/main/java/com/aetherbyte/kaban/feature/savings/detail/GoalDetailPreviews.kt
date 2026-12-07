package com.aetherbyte.kaban.feature.savings.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

private val sampleProgress = GoalProgress(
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
)

@Preview(name = "Compact", widthDp = 360, heightDp = 800)
@Composable
private fun GoalDetailCompactPreview() {
    KabanTheme {
        GoalDetailContent(
            uiState = GoalDetailUiState(
                isLoading = false,
                goalProgress = sampleProgress,
                currency = SupportedCurrencies.default,
            ),
            onBack = {},
            onEditGoal = {},
            onToggleArchive = {},
            onRequestDelete = {},
            onDeposit = {},
            onWithdraw = {},
            onTransactionClick = {},
            onRetry = {},
        )
    }
}

@Preview(name = "Medium", widthDp = 700, heightDp = 900)
@Composable
private fun GoalDetailMediumPreview() {
    KabanTheme {
        GoalDetailContent(
            uiState = GoalDetailUiState(
                isLoading = false,
                goalProgress = sampleProgress,
                currency = SupportedCurrencies.default,
            ),
            onBack = {},
            onEditGoal = {},
            onToggleArchive = {},
            onRequestDelete = {},
            onDeposit = {},
            onWithdraw = {},
            onTransactionClick = {},
            onRetry = {},
        )
    }
}

@Preview(name = "Expanded", widthDp = 1280, heightDp = 800)
@Composable
private fun GoalDetailExpandedPreview() {
    KabanTheme {
        GoalDetailContent(
            uiState = GoalDetailUiState(
                isLoading = false,
                goalProgress = sampleProgress,
                currency = SupportedCurrencies.default,
            ),
            onBack = {},
            onEditGoal = {},
            onToggleArchive = {},
            onRequestDelete = {},
            onDeposit = {},
            onWithdraw = {},
            onTransactionClick = {},
            onRetry = {},
        )
    }
}
