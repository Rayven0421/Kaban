package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R

@Composable
fun KabanFloatingNavBar(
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
    val fontScale = LocalConfiguration.current.fontScale
    val showLabels = fontScale <= 1.3f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 6.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Item 1: Home
                items.getOrNull(0)?.let { dest ->
                    NavBarSlot(
                        destination = dest,
                        isSelected = selected == dest,
                        showLabel = showLabels,
                        onClick = { onSelect(dest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_home")
                    )
                }

                // Item 2: Transactions
                items.getOrNull(1)?.let { dest ->
                    NavBarSlot(
                        destination = dest,
                        isSelected = selected == dest,
                        showLabel = showLabels,
                        onClick = { onSelect(dest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_transactions")
                    )
                }

                // Middle slot (Empty for FAB)
                Spacer(modifier = Modifier.weight(1f))

                // Item 3: Budgets
                items.getOrNull(2)?.let { dest ->
                    NavBarSlot(
                        destination = dest,
                        isSelected = selected == dest,
                        showLabel = showLabels,
                        onClick = { onSelect(dest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_budgets")
                    )
                }

                // Item 4: Savings
                items.getOrNull(3)?.let { dest ->
                    NavBarSlot(
                        destination = dest,
                        isSelected = selected == dest,
                        showLabel = showLabels,
                        onClick = { onSelect(dest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_savings")
                    )
                }
            }
        }

        // Raised Add FAB in the middle, overlapping top by 12 dp
        FloatingActionButton(
            onClick = onAdd,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .size(56.dp)
                .align(Alignment.TopCenter)
                .testTag("nav_add")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.nav_add)
            )
        }
    }
}

@Composable
private fun NavBarSlot(
    destination: TopLevelDestination,
    isSelected: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelText = stringResource(destination.labelRes)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .height(32.dp)
                .then(
                    if (isSelected) {
                        Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 16.dp)
                    } else {
                        Modifier.padding(horizontal = 16.dp)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) destination.selectedIcon else destination.icon,
                contentDescription = labelText,
                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
