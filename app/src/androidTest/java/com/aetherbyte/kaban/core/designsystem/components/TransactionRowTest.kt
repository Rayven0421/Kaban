package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TransactionRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun testTransactionRowDisplayAndContentDescription() {
        val item = TransactionItem(
            transaction = Transaction(
                id = "t1",
                type = TransactionType.EXPENSE,
                amountMinor = 25050L,
                occurredOn = LocalDate.of(2026, 11, 5),
                categoryId = "c1",
                description = "Lunch",
                createdAt = 0L,
                updatedAt = 0L
            ),
            categoryName = "Food & Dining",
            categoryColorArgb = ColorPalette.colors[0],
            categoryIconKey = "restaurant"
        )

        composeRule.setContent {
            KabanTheme {
                TransactionRow(
                    item = item,
                    currency = SupportedCurrencies.PHP,
                    onClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Lunch").assertExists()
        composeRule.onNodeWithText("−₱250.50").assertExists()
    }
}
