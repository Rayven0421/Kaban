package com.aetherbyte.kaban.feature.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.ConfirmDialog
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanDestructiveButton
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.domain.model.ImportMode
import java.io.InputStream
import java.time.LocalDate

@Composable
fun BackupRestoreScreen(
    viewModel: BackupRestoreViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedImportUri by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val stream = context.contentResolver.openOutputStream(uri)
            viewModel.onExport(stream)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedImportUri = uri
            viewModel.onFilePicked(uri.toString())
        }
    }

    val openImportStream: () -> InputStream? = {
        selectedImportUri?.let { context.contentResolver.openInputStream(it) }
    }

    BackupRestoreContent(
        uiState = uiState,
        onBack = onBack,
        onExportClick = {
            val dateStr = LocalDate.now().toString()
            exportLauncher.launch("kaban-backup_$dateStr.json")
        },
        onImportClick = {
            importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*"))
        },
        onDeleteClick = { viewModel.onOpenDeleteDialog() },
        onSelectImportMode = { mode -> viewModel.onSelectImportMode(mode, openImportStream) },
        onConfirmReplaceAll = { viewModel.onConfirmReplaceAll(openImportStream) },
        onDeleteTypedTextChange = { text -> viewModel.onDeleteTypedTextChange(text) },
        onConfirmDeleteAll = { viewModel.onConfirmDeleteAll() },
        onDismissDialogs = { viewModel.onDismissDialogs() }
    )
}

@Composable
fun BackupRestoreContent(
    uiState: BackupRestoreUiState,
    onBack: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onSelectImportMode: (ImportMode) -> Unit,
    onConfirmReplaceAll: () -> Unit,
    onDeleteTypedTextChange: (String) -> Unit,
    onConfirmDeleteAll: () -> Unit,
    onDismissDialogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()

    Scaffold(
        topBar = {
            KabanTopBar(
                title = stringResource(R.string.backup_title),
                onBack = onBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        ContentContainer(
            layout = layout,
            modifier = Modifier.padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.backup_advice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Export Card
                KabanCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.backup_export_card_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = uiState.lastBackupFormatted.asString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        KabanPrimaryButton(
                            text = stringResource(R.string.backup_export_button),
                            loading = uiState.isWorking,
                            onClick = onExportClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Import Card
                KabanCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.backup_import_card_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (uiState.isSignedIn) stringResource(R.string.backup_blocked_signed_in) else stringResource(R.string.backup_import_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (uiState.isSignedIn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        KabanSecondaryButton(
                            text = stringResource(R.string.backup_import_button),
                            loading = uiState.isWorking,
                            enabled = !uiState.isSignedIn,
                            onClick = onImportClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Delete All Card
                KabanCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.backup_delete_card_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (uiState.isSignedIn) stringResource(R.string.backup_blocked_signed_in) else stringResource(R.string.backup_delete_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        KabanDestructiveButton(
                            text = stringResource(R.string.backup_delete_button),
                            loading = uiState.isWorking,
                            enabled = !uiState.isSignedIn,
                            onClick = onDeleteClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    // Dialog 1: Import Options
    if (uiState.showImportOptionsDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialogs,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = 560.dp),
            title = {
                Text(
                    text = stringResource(R.string.backup_import_dialog_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.backup_import_dialog_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KabanSecondaryButton(
                        text = stringResource(R.string.backup_import_merge),
                        onClick = { onSelectImportMode(ImportMode.MERGE) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    KabanDestructiveButton(
                        text = stringResource(R.string.backup_import_replace),
                        onClick = { onSelectImportMode(ImportMode.REPLACE_ALL) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissDialogs
                )
            }
        )
    }

    // Dialog 2: Replace Confirm
    if (uiState.showReplaceConfirmDialog) {
        ConfirmDialog(
            title = stringResource(R.string.backup_replace_confirm_title),
            message = stringResource(R.string.backup_replace_confirm_msg),
            confirmLabel = stringResource(R.string.backup_import_replace),
            destructive = true,
            onConfirm = onConfirmReplaceAll,
            onDismiss = onDismissDialogs
        )
    }

    // Dialog 3: Delete Confirm
    if (uiState.showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialogs,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = 560.dp),
            title = {
                Text(
                    text = stringResource(R.string.backup_delete_dialog_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.backup_delete_dialog_msg),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = uiState.deleteTypedText,
                        onValueChange = onDeleteTypedTextChange,
                        label = { Text(stringResource(R.string.backup_delete_confirm_keyword)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                KabanDestructiveButton(
                    text = stringResource(R.string.action_delete),
                    onClick = onConfirmDeleteAll,
                    enabled = uiState.deleteTypedText == "DELETE"
                )
            },
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissDialogs
                )
            }
        )
    }
}
