package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.designsystem.adaptive.NavigationStyle
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.LocalOnOpenMore
import kotlinx.coroutines.flow.Flow

@Composable
fun KabanScaffold(
    currentTab: TopLevelDestination?,
    onSelectTab: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    onOpenMore: () -> Unit,
    snackbarMessages: Flow<SnackbarMessage>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val layout = rememberKabanLayout()
    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(snackbarMessages) {
        snackbarMessages.collect { message ->
            val textStr = message.text.asString(context)
            val actionStr = message.actionLabel?.asString(context)
            val result = snackbarHostState.showSnackbar(
                message = textStr,
                actionLabel = actionStr,
                duration = SnackbarDuration.Indefinite
            )
            if (result == SnackbarResult.ActionPerformed) {
                message.onAction?.invoke()
            }
        }
    }

    CompositionLocalProvider(LocalOnOpenMore provides onOpenMore) {
        Box(modifier = modifier.fillMaxSize()) {
            when (layout.navigationStyle) {
                NavigationStyle.FLOATING_BAR -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 88.dp)
                        ) {
                            content()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        KabanFloatingNavBar(
                            selected = currentTab,
                            onSelect = onSelectTab,
                            onAdd = onAdd
                        )
                    }
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 88.dp)
                    )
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
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 96.dp, bottom = 16.dp)
                    )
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
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 256.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }
}
