package com.aetherbyte.kaban.navigation

import android.content.ContextWrapper
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.feature.account.AccountScreen
import com.aetherbyte.kaban.feature.account.EmailAuthScreen
import com.aetherbyte.kaban.feature.backup.BackupRestoreScreen
import com.aetherbyte.kaban.feature.budgets.BudgetsScreen
import com.aetherbyte.kaban.feature.budgets.editor.BudgetEditorScreen
import com.aetherbyte.kaban.feature.categories.CategoriesScreen
import com.aetherbyte.kaban.feature.categories.CategoriesViewModel
import com.aetherbyte.kaban.feature.categories.editor.CategoryEditorEvent
import com.aetherbyte.kaban.feature.categories.editor.CategoryEditorScreen
import com.aetherbyte.kaban.feature.categories.editor.CategoryEditorViewModel
import com.aetherbyte.kaban.feature.dashboard.DashboardContent
import com.aetherbyte.kaban.feature.dashboard.DashboardScreen
import com.aetherbyte.kaban.feature.dashboard.DashboardUiState
import com.aetherbyte.kaban.feature.dashboard.DashboardViewModel
import com.aetherbyte.kaban.feature.more.MoreScreen
import com.aetherbyte.kaban.feature.reports.ReportsScreen
import com.aetherbyte.kaban.feature.savings.SavingsScreen
import com.aetherbyte.kaban.feature.savings.detail.GoalDetailScreen
import com.aetherbyte.kaban.feature.savings.editor.GoalEditorScreen
import com.aetherbyte.kaban.feature.settings.AboutScreen
import com.aetherbyte.kaban.feature.settings.SettingsScreen
import com.aetherbyte.kaban.feature.settings.SettingsViewModel
import com.aetherbyte.kaban.feature.journal.JournalScreen
import com.aetherbyte.kaban.feature.journal.JournalEditorScreen
import com.aetherbyte.kaban.feature.transactions.TransactionsScreen
import com.aetherbyte.kaban.feature.transactions.editor.EditorEvent
import com.aetherbyte.kaban.feature.transactions.editor.TransactionEditorScreen
import com.aetherbyte.kaban.feature.transactions.editor.TransactionEditorViewModel

@Composable
private fun isHiltAvailable(): Boolean {
    var ctx = LocalContext.current
    while (ctx is ContextWrapper) {
        if (ctx is dagger.hilt.internal.GeneratedComponentManager<*> || ctx is dagger.hilt.internal.GeneratedComponent) {
            return true
        }
        ctx = ctx.baseContext
    }
    return false
}

@Composable
fun KabanNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.Dashboard,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable<Route.Dashboard> {
            if (isHiltAvailable()) {
                val viewModel: DashboardViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    uiState = uiState,
                    onPreviousMonth = viewModel::onPreviousMonth,
                    onNextMonth = viewModel::onNextMonth,
                    onRetry = viewModel::retry,
                    onTransactionClick = { txId ->
                        navController.navigate(Route.TransactionEditor(transactionId = txId))
                    },
                    onViewAllTransactions = {
                        navController.navigateToTab(TopLevelDestination.TRANSACTIONS)
                    },
                    onOpenBudgets = {
                        navController.navigateToTab(TopLevelDestination.BUDGETS)
                    },
                    onCategoryClick = { categoryId, month ->
                        navController.navigate(
                            Route.Transactions(
                                initialType = TransactionType.EXPENSE.name,
                                initialCategoryId = categoryId,
                                initialMonth = month.toString()
                            )
                        )
                    },
                    onChartModeChange = viewModel::onChartModeChange,
                    onPreviousChartWindow = viewModel::onPreviousChartWindow,
                    onNextChartWindow = viewModel::onNextChartWindow,
                    onSelectChartDate = viewModel::onSelectChartDate
                )
            } else {
                DashboardContent(
                    uiState = DashboardUiState(),
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onRetry = {},
                    onTransactionClick = { txId ->
                        navController.navigate(Route.TransactionEditor(transactionId = txId))
                    },
                    onViewAllTransactions = {
                        navController.navigateToTab(TopLevelDestination.TRANSACTIONS)
                    },
                    onOpenBudgets = {
                        navController.navigateToTab(TopLevelDestination.BUDGETS)
                    },
                    onCategoryClick = { categoryId, month ->
                        navController.navigate(
                            Route.Transactions(
                                initialType = TransactionType.EXPENSE.name,
                                initialCategoryId = categoryId,
                                initialMonth = month.toString()
                            )
                        )
                    }
                )
            }
        }
        composable<Route.Transactions> {
            if (isHiltAvailable()) {
                TransactionsScreen(
                    onNavigateToEditor = { txId ->
                        navController.navigate(Route.TransactionEditor(transactionId = txId))
                    },
                    onAddTransaction = {
                        navController.navigate(Route.TransactionEditor())
                    }
                )
            } else {
                PlaceholderScreen("Transactions")
            }
        }
        composable<Route.Budgets> {
            BudgetsScreen(
                onNavigateToEditor = { budgetId, month ->
                    navController.navigate(Route.BudgetEditor(budgetId = budgetId, month = month.toString()))
                },
                onNavigateToTransactions = { categoryId, month ->
                    navController.navigate(
                        Route.Transactions(
                            initialType = TransactionType.EXPENSE.name,
                            initialCategoryId = categoryId,
                            initialMonth = month.toString()
                        )
                    )
                }
            )
        }
        composable<Route.Savings> {
            SavingsScreen(
                onAddGoal = { navController.navigate(Route.GoalEditor()) },
                onGoalClick = { goalId -> navController.navigate(Route.GoalDetail(goalId = goalId)) }
            )
        }
        composable<Route.GoalDetail> {
            GoalDetailScreen(
                onBack = { navController.popBackStack() },
                onEditGoal = { goalId -> navController.navigate(Route.GoalEditor(goalId = goalId)) },
                onDeposit = { goalId ->
                    navController.navigate(
                        Route.TransactionEditor(type = TransactionType.SAVINGS_DEPOSIT.name, goalId = goalId)
                    )
                },
                onWithdraw = { goalId ->
                    navController.navigate(
                        Route.TransactionEditor(type = TransactionType.SAVINGS_WITHDRAWAL.name, goalId = goalId)
                    )
                },
                onTransactionClick = { txId ->
                    navController.navigate(Route.TransactionEditor(transactionId = txId))
                }
            )
        }
        composable<Route.More> {
            MoreScreen(
                onNavigateToAccount = { navController.navigate(Route.Account) },
                onNavigateToCategories = { navController.navigate(Route.Categories) },
                onNavigateToReports = { navController.navigate(Route.Reports) },
                onNavigateToBackupRestore = { navController.navigate(Route.BackupRestore) },
                onNavigateToSettings = { navController.navigate(Route.Settings) },
                onNavigateToAbout = { navController.navigate(Route.About) },
                onNavigateToJournal = { navController.navigate(Route.Journal) }
            )
        }
        composable<Route.Journal> {
            if (isHiltAvailable()) {
                JournalScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToAdd = { navController.navigate(Route.JournalEditor()) },
                    onNavigateToEdit = { entryId -> navController.navigate(Route.JournalEditor(entryId = entryId)) }
                )
            } else {
                PlaceholderScreen("Journal", onBack = { navController.popBackStack() })
            }
        }
        dialog<Route.JournalEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            if (isHiltAvailable()) {
                JournalEditorScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                EditorContainer(
                    title = "Journal Editor",
                    onClose = { navController.popBackStack() }
                ) {
                    Text("Journal Editor Placeholder")
                }
            }
        }
        composable<Route.Reports> {
            ReportsScreen(onBack = { navController.popBackStack() })
        }
        composable<Route.Categories> {
            if (isHiltAvailable()) {
                val viewModel: CategoriesViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                CategoriesScreen(
                    uiState = uiState,
                    onSelectKind = viewModel::onSelectKind,
                    onAddCategory = { kind -> navController.navigate(Route.CategoryEditor(kind = kind.name)) },
                    onEditCategory = { id -> navController.navigate(Route.CategoryEditor(categoryId = id)) },
                    onArchive = viewModel::onArchive,
                    onDeleteRequested = viewModel::onDeleteRequested,
                    onDeleteConfirmed = viewModel::onDeleteConfirmed,
                    onDeleteDismissed = viewModel::onDeleteDismissed,
                    onRetry = viewModel::retry,
                    onBack = { navController.popBackStack() }
                )
            } else {
                PlaceholderScreen("Categories", onBack = { navController.popBackStack() })
            }
        }
        composable<Route.BackupRestore> {
            if (isHiltAvailable()) {
                BackupRestoreScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                PlaceholderScreen("Backup & Restore", onBack = { navController.popBackStack() })
            }
        }
        composable<Route.Settings> {
            if (isHiltAvailable()) {
                val viewModel: SettingsViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                SettingsScreen(
                    uiState = uiState,
                    onThemeSelected = viewModel::onThemeSelected,
                    onBiometricToggled = viewModel::onBiometricToggled,
                    onNavigateToAccount = { navController.navigate(Route.Account) },
                    onEditNameClick = viewModel::onEditNameClick,
                    onEditNameChange = viewModel::onEditNameChange,
                    onSaveName = viewModel::onSaveName,
                    onDismissEditNameDialog = viewModel::onDismissEditNameDialog,
                    onBack = { navController.popBackStack() }
                )
            } else {
                PlaceholderScreen("Settings", onBack = { navController.popBackStack() })
            }
        }
        composable<Route.Account> {
            if (isHiltAvailable()) {
                AccountScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToEmailAuth = { mode -> navController.navigate(Route.EmailAuth(mode = mode)) }
                )
            } else {
                PlaceholderScreen("Account", onBack = { navController.popBackStack() })
            }
        }
        composable<Route.EmailAuth> {
            if (isHiltAvailable()) {
                EmailAuthScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() },
                    onGoogleClick = {}
                )
            } else {
                PlaceholderScreen("Email Auth", onBack = { navController.popBackStack() })
            }
        }
        composable<Route.About> {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        dialog<Route.TransactionEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            if (isHiltAvailable()) {
                val viewModel: TransactionEditorViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            EditorEvent.Close -> navController.popBackStack()
                        }
                    }
                }

                TransactionEditorScreen(
                    uiState = uiState,
                    onTypeChange = viewModel::onTypeChange,
                    onAmountChange = viewModel::onAmountChange,
                    onCategorySelect = viewModel::onCategorySelect,
                    onGoalSelect = viewModel::onGoalSelect,
                    onDateChange = viewModel::onDateChange,
                    onDescriptionChange = viewModel::onDescriptionChange,
                    onNoteChange = viewModel::onNoteChange,
                    onSave = viewModel::onSave,
                    onDelete = viewModel::onDelete,
                    onDismissError = viewModel::onDismissError,
                    onCreateGoal = { navController.navigate(Route.GoalEditor()) },
                    onClose = { navController.popBackStack() }
                )
            } else {
                EditorContainer(
                    title = "Transaction Editor",
                    onClose = { navController.popBackStack() }
                ) {
                    Text("Transaction Editor Placeholder")
                }
            }
        }
        dialog<Route.BudgetEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BudgetEditorScreen(
                onClose = { navController.popBackStack() }
            )
        }
        dialog<Route.GoalEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            GoalEditorScreen(
                onDismiss = { navController.popBackStack() }
            )
        }
        dialog<Route.CategoryEditor>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            if (isHiltAvailable()) {
                val viewModel: CategoryEditorViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            CategoryEditorEvent.Close -> navController.popBackStack()
                        }
                    }
                }
                CategoryEditorScreen(
                    uiState = uiState,
                    onNameChange = viewModel::onNameChange,
                    onColorSelect = viewModel::onColorSelect,
                    onIconSelect = viewModel::onIconSelect,
                    onSave = viewModel::onSave,
                    onClose = { navController.popBackStack() }
                )
            } else {
                EditorContainer(
                    title = "Category Editor",
                    onClose = { navController.popBackStack() }
                ) {
                    Text("Category Editor Placeholder")
                }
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
