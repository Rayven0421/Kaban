package com.aetherbyte.kaban.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.LocalKabanLayoutOverride
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testCompactLayoutChromeAndNavigation() {
        val compactLayout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalKabanLayoutOverride provides compactLayout) {
                KabanTheme(themeMode = ThemeMode.DARK) {
                    val navController = rememberNavController()
                    KabanScaffold(
                        currentTab = TopLevelDestination.HOME,
                        onSelectTab = { dest -> navController.navigateToTab(dest) },
                        onAdd = { navController.navigate(Route.TransactionEditor()) },
                        onOpenMore = { navController.navigateToTab(TopLevelDestination.MORE) },
                        snackbarMessages = emptyFlow()
                    ) {
                        KabanNavHost(navController = navController)
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_transactions").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_add").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_budgets").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_savings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_more").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_transactions").performClick()
        composeTestRule.onNodeWithTag("nav_transactions").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_add").performClick()
    }

    @Test
    fun testMediumLayoutRail() {
        val mediumLayout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalKabanLayoutOverride provides mediumLayout) {
                KabanTheme(themeMode = ThemeMode.LIGHT) {
                    val navController = rememberNavController()
                    KabanScaffold(
                        currentTab = TopLevelDestination.BUDGETS,
                        onSelectTab = { dest -> navController.navigateToTab(dest) },
                        onAdd = { navController.navigate(Route.TransactionEditor()) },
                        onOpenMore = {},
                        snackbarMessages = emptyFlow()
                    ) {
                        KabanNavHost(navController = navController)
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("nav_budgets").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_more").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_add").assertIsDisplayed()
    }
}
