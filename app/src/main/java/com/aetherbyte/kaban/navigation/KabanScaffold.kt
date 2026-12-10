package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.designsystem.adaptive.NavigationStyle
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.LocalOnOpenMore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

val LocalChromeBottomPadding = staticCompositionLocalOf<Dp> { 0.dp }

@Composable
fun KabanScaffold(
    currentTab: TopLevelDestination?,
    onSelectTab: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    onOpenMore: () -> Unit,
    snackbarMessages: Flow<SnackbarMessage>,
    modifier: Modifier = Modifier,
    showNavigation: Boolean = true,
    content: @Composable () -> Unit
) {
    val layout = rememberKabanLayout()
    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomChromePadding = if (showNavigation && layout.navigationStyle == NavigationStyle.FLOATING_BAR) {
        88.dp + navBarInset
    } else {
        16.dp + navBarInset
    }

    LaunchedEffect(snackbarMessages) {
        snackbarMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val textStr = message.text.asString(context)
            val actionStr = message.actionLabel?.asString(context)

            val job = launch {
                val result = snackbarHostState.showSnackbar(
                    message = textStr,
                    actionLabel = actionStr,
                    duration = SnackbarDuration.Indefinite
                )
                if (result == SnackbarResult.ActionPerformed) {
                    message.onAction?.invoke()
                }
            }
            delay(6000L)
            snackbarHostState.currentSnackbarData?.dismiss()
            job.cancel()
        }
    }

    CompositionLocalProvider(
        LocalOnOpenMore provides onOpenMore,
        LocalChromeBottomPadding provides bottomChromePadding
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            if (!showNavigation) {
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            } else {
                when (layout.navigationStyle) {
                    NavigationStyle.FLOATING_BAR -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            content()
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp + navBarInset)
                                .padding(horizontal = layout.screenMarginDp.dp)
                        ) {
                            KabanFloatingNavBar(
                                selected = currentTab,
                                onSelect = onSelectTab,
                                onAdd = onAdd
                            )
                        }
                    }
                    NavigationStyle.RAIL -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            KabanNavigationRail(
                                selected = currentTab,
                                onSelect = onSelectTab,
                                onAdd = onAdd
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                content()
                            }
                        }
                    }
                    NavigationStyle.SIDEBAR -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            KabanSidebar(
                                selected = currentTab,
                                onSelect = onSelectTab,
                                onAdd = onAdd,
                                expanded = sidebarExpanded,
                                onToggleExpanded = { sidebarExpanded = !sidebarExpanded }
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                content()
                            }
                        }
                    }
                }
            }

            val snackbarModifier = when {
                !showNavigation -> Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomChromePadding)
                    .padding(horizontal = layout.screenMarginDp.dp)
                layout.navigationStyle == NavigationStyle.FLOATING_BAR -> Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomChromePadding)
                    .padding(horizontal = layout.screenMarginDp.dp)
                layout.navigationStyle == NavigationStyle.RAIL -> Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 96.dp, bottom = 16.dp + navBarInset)
                    .padding(horizontal = layout.screenMarginDp.dp)
                else -> Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = if (sidebarExpanded) 256.dp else 96.dp, bottom = 16.dp + navBarInset)
                    .padding(horizontal = layout.screenMarginDp.dp)
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = snackbarModifier,
                snackbar = { snackbarData ->
                    KabanSnackbar(snackbarData = snackbarData)
                }
            )
        }
    }
}

@Composable
fun KabanSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = snackbarData.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            snackbarData.visuals.actionLabel?.let { actionLabel ->
                TextButton(
                    onClick = { snackbarData.performAction() },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
