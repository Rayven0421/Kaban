package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PasswordFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun testPasswordFieldToggleVisibility() {
        var password by mutableStateOf("secret123")

        composeRule.setContent {
            KabanTheme {
                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password"
                )
            }
        }

        composeRule.onNodeWithContentDescription("Show password")
            .assertIsDisplayed()
            .performClick()

        composeRule.onNodeWithContentDescription("Hide password")
            .assertIsDisplayed()
            .performClick()

        composeRule.onNodeWithContentDescription("Show password")
            .assertIsDisplayed()
    }
}
