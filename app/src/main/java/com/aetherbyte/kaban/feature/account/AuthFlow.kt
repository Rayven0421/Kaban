package com.aetherbyte.kaban.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun AuthFlow(
    onFlowComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentScreen by remember { mutableStateOf<AuthFlowScreen>(AuthFlowScreen.Welcome) }

    when (currentScreen) {
        AuthFlowScreen.Welcome -> {
            AuthWelcomeScreen(
                onNavigateToEmailAuth = { mode ->
                    currentScreen = AuthFlowScreen.EmailAuth(mode)
                },
                modifier = modifier,
            )
        }
        is AuthFlowScreen.EmailAuth -> {
            EmailAuthScreen(
                onBack = {
                    currentScreen = AuthFlowScreen.Welcome
                },
                onSuccess = onFlowComplete,
                onGoogleClick = {
                    // Handled internally in screen
                },
                modifier = modifier,
            )
        }
    }
}

private sealed interface AuthFlowScreen {
    data object Welcome : AuthFlowScreen
    data class EmailAuth(val mode: String?) : AuthFlowScreen
}
