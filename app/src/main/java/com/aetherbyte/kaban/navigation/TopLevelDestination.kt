package com.aetherbyte.kaban.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.ui.graphics.vector.ImageVector
import com.aetherbyte.kaban.R
import kotlin.reflect.KClass

enum class TopLevelDestination(
    val route: Route,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    HOME(
        route = Route.Dashboard,
        labelRes = R.string.nav_home,
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home
    ),
    TRANSACTIONS(
        route = Route.Transactions(),
        labelRes = R.string.nav_transactions,
        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong
    ),
    BUDGETS(
        route = Route.Budgets,
        labelRes = R.string.nav_budgets,
        icon = Icons.Outlined.DonutLarge,
        selectedIcon = Icons.Filled.DonutLarge
    ),
    SAVINGS(
        route = Route.Savings,
        labelRes = R.string.nav_savings,
        icon = Icons.Outlined.Savings,
        selectedIcon = Icons.Filled.Savings
    ),
    MORE(
        route = Route.More,
        labelRes = R.string.nav_more,
        icon = Icons.Outlined.MoreHoriz,
        selectedIcon = Icons.Filled.MoreHoriz
    );

    companion object {
        fun fromRouteClass(kclass: KClass<out Route>): TopLevelDestination? = when (kclass) {
            Route.Dashboard::class -> HOME
            Route.Transactions::class -> TRANSACTIONS
            Route.Budgets::class -> BUDGETS
            Route.Savings::class, Route.GoalDetail::class -> SAVINGS
            Route.More::class, Route.Reports::class, Route.Categories::class,
            Route.BackupRestore::class, Route.Settings::class, Route.About::class,
            Route.Account::class, Route.EmailAuth::class -> MORE
            Route.TransactionEditor::class, Route.BudgetEditor::class,
            Route.GoalEditor::class, Route.CategoryEditor::class -> null
            else -> null
        }
    }
}
