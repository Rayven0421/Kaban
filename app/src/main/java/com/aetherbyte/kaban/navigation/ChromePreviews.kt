package com.aetherbyte.kaban.navigation

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode

@Preview(name = "Floating Nav Bar Light", group = "FloatingBar")
@Composable
private fun FloatingNavBarLightPreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            KabanFloatingNavBar(
                selected = TopLevelDestination.HOME,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}

@Preview(name = "Floating Nav Bar Dark", group = "FloatingBar")
@Composable
private fun FloatingNavBarDarkPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface {
            KabanFloatingNavBar(
                selected = TopLevelDestination.TRANSACTIONS,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}

@Preview(name = "Navigation Rail Light", group = "Rail")
@Composable
private fun NavigationRailLightPreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            KabanNavigationRail(
                selected = TopLevelDestination.BUDGETS,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}

@Preview(name = "Navigation Rail Dark", group = "Rail")
@Composable
private fun NavigationRailDarkPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface {
            KabanNavigationRail(
                selected = TopLevelDestination.MORE,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}

@Preview(name = "Sidebar Collapsed Light", group = "Sidebar")
@Composable
private fun SidebarCollapsedLightPreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            KabanSidebar(
                selected = TopLevelDestination.HOME,
                onSelect = {},
                onAdd = {},
                expanded = false,
                onToggleExpanded = {}
            )
        }
    }
}

@Preview(name = "Sidebar Expanded Dark", group = "Sidebar")
@Composable
private fun SidebarExpandedDarkPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface {
            KabanSidebar(
                selected = TopLevelDestination.SAVINGS,
                onSelect = {},
                onAdd = {},
                expanded = true,
                onToggleExpanded = {}
            )
        }
    }
}
