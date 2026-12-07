package com.aetherbyte.kaban.feature.budgets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.PaceState
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.feature.budgets.components.BudgetCard
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class BudgetCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val currency = SupportedCurrencies.default

    @Test
    fun budgetCard_overBudget_showsOverBudgetText() {
        val progress = BudgetProgress(
            budget = Budget("b1", BudgetPeriodType.MONTHLY, null, 100000L, LocalDate.of(2026, 11, 1), createdAt = 1, updatedAt = 1),
            categoryName = "Overall",
            periodRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
            spentMinor = 120000L,
            remainingMinor = -20000L,
            fractionUsed = 1.2,
            elapsedFraction = 0.66,
            paceState = PaceState.OVER_BUDGET
        )

        composeTestRule.setContent {
            KabanTheme {
                BudgetCard(
                    progress = progress,
                    currency = currency,
                    onClick = {},
                    onSpentClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Over budget by ₱200.00").assertIsDisplayed()
    }
}
