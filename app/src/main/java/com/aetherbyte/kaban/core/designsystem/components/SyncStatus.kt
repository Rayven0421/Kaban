package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.SyncState
import com.aetherbyte.kaban.domain.model.SyncStatus

import com.aetherbyte.kaban.core.designsystem.theme.PillShape

@Composable
fun SyncStatusChip(
    status: SyncStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, text) = syncStatusDetails(status)

    Surface(
        onClick = onClick,
        shape = PillShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = KabanTheme.spacing.m, vertical = KabanTheme.spacing.s)
        ) {
            val rotationModifier = if (status.state == SyncState.SYNCING) {
                val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
                val rotation by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing)
                    ),
                    label = "rotation"
                )
                Modifier.rotate(rotation)
            } else {
                Modifier
            }

            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier
                    .size(18.dp)
                    .then(rotationModifier)
            )
            Spacer(modifier = Modifier.width(KabanTheme.spacing.s))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun SyncStatusIcon(
    status: SyncStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, text) = syncStatusDetails(status)

    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        val rotationModifier = if (status.state == SyncState.SYNCING) {
            val infiniteTransition = rememberInfiniteTransition(label = "sync_spin_icon")
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearEasing)
                ),
                label = "rotation"
            )
            Modifier.rotate(rotation)
        } else {
            Modifier
        }

        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = when (status.state) {
                SyncState.ERROR -> MaterialTheme.colorScheme.error
                SyncState.SYNCING -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.then(rotationModifier)
        )
    }
}

@Composable
private fun syncStatusDetails(status: SyncStatus): Pair<ImageVector, String> {
    return when (status.state) {
        SyncState.IDLE -> {
            if (status.pendingCount > 0) {
                Icons.Outlined.CloudQueue to stringResource(R.string.sync_status_pending, status.pendingCount)
            } else {
                Icons.Outlined.CloudDone to stringResource(R.string.sync_status_synced)
            }
        }
        SyncState.SYNCING -> Icons.Outlined.CloudSync to stringResource(R.string.sync_status_syncing)
        SyncState.OFFLINE -> {
            if (status.pendingCount > 0) {
                Icons.Outlined.CloudOff to stringResource(R.string.sync_status_offline_pending, status.pendingCount)
            } else {
                Icons.Outlined.CloudOff to stringResource(R.string.sync_status_offline)
            }
        }
        SyncState.ERROR -> Icons.Outlined.SyncProblem to stringResource(R.string.sync_status_error)
        SyncState.SIGNED_OUT -> Icons.Outlined.CloudOff to stringResource(R.string.sync_status_signed_out)
        SyncState.UNAVAILABLE -> Icons.Outlined.CloudOff to stringResource(R.string.sync_status_unavailable)
    }
}
