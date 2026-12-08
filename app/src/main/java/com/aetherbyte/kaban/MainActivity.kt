package com.aetherbyte.kaban

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.feature.main.LockScreen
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
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var snackbarController: SnackbarController

    private val viewModel: MainViewModel by viewModels()
    private val shortcutDataState = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition {
            viewModel.uiState.value is MainUiState.Loading
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        shortcutDataState.value = intent?.dataString

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val shortcutData by shortcutDataState.collectAsStateWithLifecycle()
            var isUnlocked by remember { mutableStateOf(false) }

            when (val state = uiState) {
                is MainUiState.Loading -> {
                    // Splash screen keeps on screen while Loading
                }
                is MainUiState.Ready -> {
                    val requiresBiometric = state.biometricEnabled && !isUnlocked

                    LaunchedEffect(state.biometricEnabled) {
                        if (state.biometricEnabled && !isUnlocked) {
                            promptBiometric(onSuccess = { isUnlocked = true })
                        }
                    }

                    KabanTheme(themeMode = state.themeMode) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ) {
                            if (requiresBiometric) {
                                LockScreen(
                                    onUnlockClick = {
                                        promptBiometric(onSuccess = { isUnlocked = true })
                                    }
                                )
                            } else if (!state.onboardingCompleted) {
                                OnboardingScreen()
                            } else {
                                AppContent(
                                    snackbarMessages = snackbarController.messages,
                                    shortcutData = shortcutData,
                                    onShortcutHandled = { shortcutDataState.value = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun promptBiometric(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setSubtitle(getString(R.string.lock_desc))
            .setNegativeButtonText(getString(R.string.action_cancel))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()

        prompt.authenticate(promptInfo)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shortcutDataState.value = intent.dataString
    }
}

@Composable
private fun AppContent(
    snackbarMessages: Flow<SnackbarMessage>,
    shortcutData: String? = null,
    onShortcutHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(shortcutData) {
        when (shortcutData) {
            "kaban://add_expense" -> {
                navController.navigate(Route.TransactionEditor(type = TransactionType.EXPENSE.name))
                onShortcutHandled()
            }
            "kaban://view_budgets" -> {
                navController.navigateToTab(TopLevelDestination.BUDGETS)
                onShortcutHandled()
            }
        }
    }

    val currentTab = remember(currentDestination) {
        TopLevelDestination.entries.firstOrNull { top ->
            currentDestination?.hierarchy?.any { entry ->
                entry.hasRoute(top.route::class)
            } == true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onKeyEvent { event ->
                if (event.isCtrlPressed && event.key == Key.N) {
                    navController.navigate(Route.TransactionEditor())
                    true
                } else {
                    false
                }
            }
    ) {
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
}
