package com.aetherbyte.kaban.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.feature.more.MoreScreen
import com.aetherbyte.kaban.feature.settings.AboutScreen
import com.aetherbyte.kaban.feature.settings.SettingsScreen
import com.aetherbyte.kaban.feature.settings.SettingsViewModel

@Composable
fun KabanNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.Dashboard,
        modifier = modifier
    ) {
        composable<Route.Dashboard> {
            PlaceholderScreen("Dashboard")
        }
        composable<Route.Transactions> {
            PlaceholderScreen("Transactions")
        }
        composable<Route.Budgets> {
            PlaceholderScreen("Budgets")
        }
        composable<Route.Savings> {
            PlaceholderScreen("Savings")
        }
        composable<Route.GoalDetail> {
            PlaceholderScreen("Goal Detail", onBack = { navController.popBackStack() })
        }
        composable<Route.More> {
            MoreScreen(
                onNavigateToCategories = { navController.navigate(Route.Categories) },
                onNavigateToReports = { navController.navigate(Route.Reports) },
                onNavigateToBackupRestore = { navController.navigate(Route.BackupRestore) },
                onNavigateToSettings = { navController.navigate(Route.Settings) },
                onNavigateToAbout = { navController.navigate(Route.About) }
            )
        }
        composable<Route.Reports> {
            PlaceholderScreen("Reports", onBack = { navController.popBackStack() })
        }
        composable<Route.Categories> {
            PlaceholderScreen("Categories", onBack = { navController.popBackStack() })
        }
        composable<Route.BackupRestore> {
            PlaceholderScreen("Backup & Restore", onBack = { navController.popBackStack() })
        }
        composable<Route.Settings> {
            val viewModel: SettingsViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                uiState = uiState,
                onThemeSelected = viewModel::onThemeSelected,
                onBack = { navController.popBackStack() }
            )
        }
        composable<Route.About> {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        dialog<Route.TransactionEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            EditorContainer(
                title = "Transaction Editor",
                onClose = { navController.popBackStack() }
            ) {
                Text("Transaction editor content")
            }
        }
        dialog<Route.BudgetEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            EditorContainer(
                title = "Budget Editor",
                onClose = { navController.popBackStack() }
            ) {
                Text("Budget editor content")
            }
        }
        dialog<Route.GoalEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            EditorContainer(
                title = "Goal Editor",
                onClose = { navController.popBackStack() }
            ) {
                Text("Goal editor content")
            }
        }
        dialog<Route.CategoryEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            EditorContainer(
                title = "Category Editor",
                onClose = { navController.popBackStack() }
            ) {
                Text("Category editor content")
            }
        }
    }
}

fun NavController.navigateToTab(dest: TopLevelDestination) {
    navigate(dest.route) {
        popUpTo(Route.Dashboard) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
