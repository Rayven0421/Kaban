package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.LocalKabanLayoutOverride
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode
import kotlinx.coroutines.flow.emptyFlow

@Preview(name = "Scaffold Compact (Floating Bar)", widthDp = 360, heightDp = 800)
@Composable
private fun ScaffoldCompactPreview() {
    val layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                KabanScaffold(
                    currentTab = TopLevelDestination.HOME,
                    onSelectTab = {},
                    onAdd = {},
                    onOpenMore = {},
                    snackbarMessages = emptyFlow()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Dashboard Content", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Scaffold Medium (Rail)", widthDp = 700, heightDp = 900)
@Composable
private fun ScaffoldMediumPreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                KabanScaffold(
                    currentTab = TopLevelDestination.TRANSACTIONS,
                    onSelectTab = {},
                    onAdd = {},
                    onOpenMore = {},
                    snackbarMessages = emptyFlow()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Transactions Content", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Scaffold Landscape (Rail)", widthDp = 800, heightDp = 360)
@Composable
private fun ScaffoldLandscapePreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.COMPACT)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.LIGHT) {
            Surface {
                KabanScaffold(
                    currentTab = TopLevelDestination.BUDGETS,
                    onSelectTab = {},
                    onAdd = {},
                    onOpenMore = {},
                    snackbarMessages = emptyFlow()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Budgets Content", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Scaffold Expanded (Sidebar)", widthDp = 1280, heightDp = 800)
@Composable
private fun ScaffoldExpandedPreview() {
    val layout = KabanLayout(LayoutWidth.EXPANDED, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                KabanScaffold(
                    currentTab = TopLevelDestination.SAVINGS,
                    onSelectTab = {},
                    onAdd = {},
                    onOpenMore = {},
                    snackbarMessages = emptyFlow()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Savings Content", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Editor Full Screen (Compact)", widthDp = 360, heightDp = 800)
@Composable
private fun EditorFullScreenPreview() {
    val layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            EditorContainer(
                title = "New Transaction",
                onClose = {},
                footer = {
                    Button(onClick = {}, modifier = Modifier.padding(8.dp)) {
                        Text("Save")
                    }
                }
            ) {
                Text("Transaction Form Content")
            }
        }
    }
}

@Preview(name = "Editor Centered Card (Medium)", widthDp = 700, heightDp = 900)
@Composable
private fun EditorCenteredCardPreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            EditorContainer(
                title = "New Transaction",
                onClose = {},
                footer = {
                    Button(onClick = {}, modifier = Modifier.padding(8.dp)) {
                        Text("Save")
                    }
                }
            ) {
                Text("Transaction Form Content")
            }
        }
    }
}
