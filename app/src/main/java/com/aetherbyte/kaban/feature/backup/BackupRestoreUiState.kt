package com.aetherbyte.kaban.feature.backup

import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.ImportSummary

data class BackupRestoreUiState(
    val isWorking: Boolean = false,
    val lastBackupFormatted: UiText = UiText.Resource(R.string.backup_last_backup_never),
    val importSummary: ImportSummary? = null,
    val pendingImportUriString: String? = null,
    val showImportOptionsDialog: Boolean = false,
    val showReplaceConfirmDialog: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val deleteTypedText: String = "",
    val isSignedIn: Boolean = false,
    val error: UiText? = null
)
