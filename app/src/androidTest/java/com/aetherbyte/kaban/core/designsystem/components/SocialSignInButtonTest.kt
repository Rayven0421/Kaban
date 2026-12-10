package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SocialSignInButtonTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun testSocialSignInButtonShowsLabelAndIsClickable() {
        var clicked = false

        composeRule.setContent {
            KabanTheme {
                SocialSignInButton(
                    provider = SocialProvider.GOOGLE,
                    onClick = { clicked = true },
                    loading = false
                )
            }
        }

        composeRule.onNodeWithText("Continue with Google")
            .assertHasClickAction()
            .performClick()

        assertTrue(clicked)
    }

    @Test
    fun testSocialSignInButtonLoadingDisabled() {
        composeRule.setContent {
            KabanTheme {
                SocialSignInButton(
                    provider = SocialProvider.GOOGLE,
                    onClick = {},
                    loading = true
                )
            }
        }

        composeRule.onNodeWithText("Continue with Google")
            .assertIsNotEnabled()
    }
}
