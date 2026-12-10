package com.aetherbyte.kaban.feature.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.FeatureFlags
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun MoreScreen(
    onNavigateToAccount: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToBackupRestore: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(title = stringResource(R.string.more_title))
        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = bottomPadding)
            ) {
                MoreRow(
                    icon = Icons.Default.CloudSync,
                    title = stringResource(R.string.account_title),
                    onClick = onNavigateToAccount
                )
                HorizontalDivider()

                if (FeatureFlags.JOURNAL) {
                    MoreRow(
                        icon = Icons.Default.Book,
                        title = stringResource(R.string.journal_title),
                        onClick = onNavigateToJournal
                    )
                    HorizontalDivider()
                }

                MoreRow(
                    icon = Icons.Default.Category,
                    title = stringResource(R.string.more_categories),
                    onClick = onNavigateToCategories
                )
                HorizontalDivider()

                MoreRow(
                    icon = Icons.Default.Assessment,
                    title = stringResource(R.string.more_reports),
                    onClick = onNavigateToReports
                )
                HorizontalDivider()

                MoreRow(
                    icon = Icons.Default.Backup,
                    title = stringResource(R.string.more_backup_restore),
                    onClick = onNavigateToBackupRestore
                )
                HorizontalDivider()

                MoreRow(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.more_settings),
                    onClick = onNavigateToSettings
                )
                HorizontalDivider()

                MoreRow(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.more_about),
                    onClick = onNavigateToAbout
                )
            }
        }
    }
}

@Composable
private fun MoreRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
