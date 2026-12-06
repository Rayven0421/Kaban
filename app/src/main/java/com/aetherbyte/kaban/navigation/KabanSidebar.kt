package com.aetherbyte.kaban.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R

@Composable
fun KabanSidebar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
    items: List<TopLevelDestination> = listOf(
        TopLevelDestination.HOME,
        TopLevelDestination.TRANSACTIONS,
        TopLevelDestination.BUDGETS,
        TopLevelDestination.SAVINGS
    )
) {
    val animatedWidth by animateDpAsState(
        targetValue = if (expanded) 240.dp else 80.dp,
        label = "sidebarWidth"
    )

    Surface(
        modifier = modifier
            .width(animatedWidth)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(32.dp)
                        .padding(start = 4.dp)
                )
                if (expanded) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                IconButton(onClick = onToggleExpanded) {
                    Icon(
                        imageVector = if (expanded) {
                            Icons.AutoMirrored.Filled.ArrowBack
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = stringResource(
                            if (expanded) R.string.top_bar_collapse else R.string.top_bar_expand
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (expanded) {
                ExtendedFloatingActionButton(
                    onClick = onAdd,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                    },
                    text = { Text(stringResource(R.string.nav_add)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .testTag("nav_add")
                )
            } else {
                FloatingActionButton(
                    onClick = onAdd,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(56.dp)
                        .testTag("nav_add")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.nav_add)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            items.forEach { dest ->
                val isSelected = selected == dest
                NavigationDrawerItem(
                    label = {
                        if (expanded) {
                            Text(stringResource(dest.labelRes))
                        }
                    },
                    selected = isSelected,
                    onClick = { onSelect(dest) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) dest.selectedIcon else dest.icon,
                            contentDescription = stringResource(dest.labelRes)
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .testTag("nav_${dest.name.lowercase()}")
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val moreDest = TopLevelDestination.MORE
            val isMoreSelected = selected == moreDest
            NavigationDrawerItem(
                label = {
                    if (expanded) {
                        Text(stringResource(moreDest.labelRes))
                    }
                },
                selected = isMoreSelected,
                onClick = { onSelect(moreDest) },
                icon = {
                    Icon(
                        imageVector = if (isMoreSelected) moreDest.selectedIcon else moreDest.icon,
                        contentDescription = stringResource(moreDest.labelRes)
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .testTag("nav_more")
            )
        }
    }
}
