package com.aetherbyte.kaban.feature.backup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode

@Preview(name = "Compact - Light", widthDp = 360, heightDp = 800)
@Composable
fun BackupRestoreCompactPreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        BackupRestoreContent(
            uiState = BackupRestoreUiState(
                lastBackupFormatted = UiText.Plain("Last backup: 15 Nov 2026")
            ),
            onBack = {},
            onExportClick = {},
            onImportClick = {},
            onDeleteClick = {},
            onSelectImportMode = {},
            onConfirmReplaceAll = {},
            onDeleteTypedTextChange = {},
            onConfirmDeleteAll = {},
            onDismissDialogs = {}
        )
    }
}

@Preview(name = "Medium - Dark", widthDp = 700, heightDp = 900)
@Composable
fun BackupRestoreMediumPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        BackupRestoreContent(
            uiState = BackupRestoreUiState(
                lastBackupFormatted = UiText.Plain("Last backup: 20 Nov 2026")
            ),
            onBack = {},
            onExportClick = {},
            onImportClick = {},
            onDeleteClick = {},
            onSelectImportMode = {},
            onConfirmReplaceAll = {},
            onDeleteTypedTextChange = {},
            onConfirmDeleteAll = {},
            onDismissDialogs = {}
        )
    }
}

@Preview(name = "Expanded", widthDp = 1280, heightDp = 800)
@Composable
fun BackupRestoreExpandedPreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        BackupRestoreContent(
            uiState = BackupRestoreUiState(
                lastBackupFormatted = UiText.Plain("Last backup: Never")
            ),
            onBack = {},
            onExportClick = {},
            onImportClick = {},
            onDeleteClick = {},
            onSelectImportMode = {},
            onConfirmReplaceAll = {},
            onDeleteTypedTextChange = {},
            onConfirmDeleteAll = {},
            onDismissDialogs = {}
        )
    }
}
