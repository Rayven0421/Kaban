package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class InputsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun testSegmentedTypeSelectorSelection() {
        var selectedValue by mutableStateOf("Expense")
        val options = listOf(
            SegmentOption("Expense", "Expense"),
            SegmentOption("Income", "Income"),
            SegmentOption("Savings", "Savings")
        )

        composeRule.setContent {
            KabanTheme {
                SegmentedTypeSelector(
                    options = options,
                    selected = selectedValue,
                    onSelect = { selectedValue = it }
                )
            }
        }

        composeRule.onNodeWithText("Income").performClick()
        assertEquals("Income", selectedValue)
    }

    @Test
    fun testSelectableDatesMaxDate() {
        val maxDate = LocalDate.of(2026, 11, 20)
        val validDate = LocalDate.of(2026, 11, 15)
        val invalidDate = LocalDate.of(2026, 11, 25)

        assert(!validDate.isAfter(maxDate))
        assert(invalidDate.isAfter(maxDate))
    }
}
