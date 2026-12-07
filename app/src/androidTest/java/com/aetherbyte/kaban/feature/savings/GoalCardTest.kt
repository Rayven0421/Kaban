package com.aetherbyte.kaban.feature.savings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.calc.GoalCalculator
import com.aetherbyte.kaban.feature.savings.components.GoalCard
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class GoalCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val currency = SupportedCurrencies.default
    private val calculator = GoalCalculator()

    @Test
    fun goalCard_completeGoal_showsGoalReached() {
        val completeGoal = SavingsGoal(
            id = "g1",
            name = "Laptop",
            targetAmountMinor = 500000L,
            targetDate = LocalDate.of(2027, 6, 30),
            description = "New work computer",
            colorArgb = ColorPalette.colors[0],
            iconKey = "laptop",
            isArchived = false,
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(completeGoal, 500000L, LocalDate.of(2026, 11, 20))

        composeTestRule.setContent {
            KabanTheme {
                GoalCard(
                    progress = progress,
                    currency = currency,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Goal reached").assertIsDisplayed()
    }

    @Test
    fun goalCard_laptopFixture_showsCorrectTexts() {
        val laptopGoal = SavingsGoal(
            id = "g1",
            name = "Laptop",
            targetAmountMinor = 4_000_000L,
            targetDate = LocalDate.of(2027, 6, 30),
            description = "New work computer",
            colorArgb = ColorPalette.colors[0],
            iconKey = "laptop",
            isArchived = false,
            createdAt = 0L,
            updatedAt = 0L
        )
        val progress = calculator.progress(laptopGoal, 170000L, LocalDate.of(2026, 11, 20))

        composeTestRule.setContent {
            KabanTheme {
                GoalCard(
                    progress = progress,
                    currency = currency,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("₱1,700.00 of ₱40,000.00 · 4%").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save about ₱5,471.43 per month").assertIsDisplayed()
    }
}
