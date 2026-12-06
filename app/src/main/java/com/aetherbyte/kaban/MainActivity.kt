package com.aetherbyte.kaban

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.feature.main.MainUiState
import com.aetherbyte.kaban.feature.main.MainViewModel
import com.aetherbyte.kaban.feature.onboarding.OnboardingScreen
import com.aetherbyte.kaban.navigation.KabanNavHost
import com.aetherbyte.kaban.navigation.KabanScaffold
import com.aetherbyte.kaban.navigation.Route
import com.aetherbyte.kaban.navigation.TopLevelDestination
import com.aetherbyte.kaban.navigation.navigateToTab
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var snackbarController: SnackbarController

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition {
            viewModel.uiState.value is MainUiState.Loading
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            when (val state = uiState) {
                is MainUiState.Loading -> {
                    // Splash screen keeps on screen while Loading
                }
                is MainUiState.Ready -> {
                    KabanTheme(themeMode = state.themeMode) {
                        if (!state.onboardingCompleted) {
                            OnboardingScreen()
                        } else {
                            AppContent(snackbarMessages = snackbarController.messages)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppContent(snackbarMessages: Flow<SnackbarMessage>) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val currentTab = remember(currentDestination) {
        TopLevelDestination.entries.firstOrNull { top ->
            currentDestination?.hierarchy?.any { entry ->
                entry.hasRoute(top.route::class)
            } == true
        }
    }

    KabanScaffold(
        currentTab = currentTab,
        onSelectTab = { dest -> navController.navigateToTab(dest) },
        onAdd = { navController.navigate(Route.TransactionEditor()) },
        onOpenMore = { navController.navigateToTab(TopLevelDestination.MORE) },
        snackbarMessages = snackbarMessages
    ) {
        KabanNavHost(navController = navController)
    }
}
