package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R

@Composable
fun KabanNavigationRail(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    items: List<TopLevelDestination> = listOf(
        TopLevelDestination.HOME,
        TopLevelDestination.TRANSACTIONS,
        TopLevelDestination.BUDGETS,
        TopLevelDestination.SAVINGS
    )
) {
    NavigationRail(
        modifier = modifier,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                FloatingActionButton(
                    onClick = onAdd,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("nav_add")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.nav_add)
                    )
                }
            }
        }
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        items.forEach { dest ->
            val isSelected = selected == dest
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelect(dest) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) dest.selectedIcon else dest.icon,
                        contentDescription = stringResource(dest.labelRes)
                    )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        val moreDest = TopLevelDestination.MORE
        val isMoreSelected = selected == moreDest
        NavigationRailItem(
            selected = isMoreSelected,
            onClick = { onSelect(moreDest) },
            icon = {
                Icon(
                    imageVector = if (isMoreSelected) moreDest.selectedIcon else moreDest.icon,
                    contentDescription = stringResource(moreDest.labelRes)
                )
            },
            label = { Text(stringResource(moreDest.labelRes)) },
            colors = NavigationRailItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier
                .padding(bottom = 8.dp)
                .testTag("nav_more")
        )
    }
}
