package com.aetherbyte.kaban.feature.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.InputStream
import java.io.OutputStream
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    private val dataManagementRepository: DataManagementRepository,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: com.aetherbyte.kaban.domain.repository.AuthRepository,
    private val snackbarController: SnackbarController,
    private val clock: Clock
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupRestoreUiState())
    val uiState: StateFlow<BackupRestoreUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val lastBackupMs = prefs.lastBackupAtEpochMs
                val formatted = if (lastBackupMs != null) {
                    val date = Instant.ofEpochMilli(lastBackupMs)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    UiText.Resource(R.string.backup_last_backup, listOf(DateFormatter.formatFull(date)))
                } else {
                    UiText.Resource(R.string.backup_last_backup_never)
                }
                _uiState.update { it.copy(lastBackupFormatted = formatted) }
            }
        }
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.update { it.copy(isSignedIn = user != null) }
            }
        }
    }

    fun onExport(outStream: OutputStream?) {
        if (outStream == null) {
            val err = UiText.Resource(R.string.error_storage)
            _uiState.update { it.copy(error = err) }
            viewModelScope.launch { snackbarController.show(SnackbarMessage(err)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null) }
            try {
                val result = dataManagementRepository.exportBackup(outStream)
                when (result) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(isWorking = false) }
                        val msg = UiText.Resource(R.string.backup_export_success)
                        snackbarController.show(SnackbarMessage(msg))
                    }
                    is AppResult.Failure -> {
                        val errText = result.error.toUiText()
                        _uiState.update { it.copy(isWorking = false, error = errText) }
                        snackbarController.show(SnackbarMessage(errText))
                    }
                }
            } finally {
                outStream.close()
            }
        }
    }

    fun onFilePicked(uriString: String) {
        _uiState.update {
            it.copy(
                pendingImportUriString = uriString,
                showImportOptionsDialog = true,
                error = null
            )
        }
    }

    fun onSelectImportMode(mode: ImportMode, openStream: () -> InputStream?) {
        if (mode == ImportMode.REPLACE_ALL) {
            _uiState.update {
                it.copy(
                    showImportOptionsDialog = false,
                    showReplaceConfirmDialog = true
                )
            }
        } else {
            _uiState.update { it.copy(showImportOptionsDialog = false) }
            performImport(ImportMode.MERGE, openStream)
        }
    }

    fun onConfirmReplaceAll(openStream: () -> InputStream?) {
        _uiState.update { it.copy(showReplaceConfirmDialog = false) }
        performImport(ImportMode.REPLACE_ALL, openStream)
    }

    private fun performImport(mode: ImportMode, openStream: () -> InputStream?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null) }
            val stream = openStream()
            if (stream == null) {
                val err = UiText.Resource(R.string.error_storage)
                _uiState.update { it.copy(isWorking = false, error = err) }
                snackbarController.show(SnackbarMessage(err))
                return@launch
            }

            try {
                val result = dataManagementRepository.importBackup(stream, mode)
                when (result) {
                    is AppResult.Success -> {
                        val summary = result.value
                        _uiState.update { it.copy(isWorking = false, importSummary = summary) }
                        val msg = UiText.Resource(
                            R.string.backup_import_success,
                            listOf(summary.categories, summary.transactions, summary.budgets, summary.goals)
                        )
                        snackbarController.show(SnackbarMessage(msg))
                    }
                    is AppResult.Failure -> {
                        val errText = result.error.toUiText()
                        _uiState.update { it.copy(isWorking = false, error = errText) }
                        snackbarController.show(SnackbarMessage(errText))
                    }
                }
            } finally {
                stream.close()
            }
        }
    }

    fun onOpenDeleteDialog() {
        _uiState.update {
            it.copy(
                showDeleteConfirmDialog = true,
                deleteTypedText = "",
                error = null
            )
        }
    }

    fun onDeleteTypedTextChange(text: String) {
        _uiState.update { it.copy(deleteTypedText = text) }
    }

    fun onConfirmDeleteAll() {
        if (_uiState.value.deleteTypedText != "DELETE") return

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, showDeleteConfirmDialog = false) }
            val result = dataManagementRepository.deleteAllData()
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isWorking = false) }
                    val msg = UiText.Resource(R.string.backup_delete_success)
                    snackbarController.show(SnackbarMessage(msg))
                }
                is AppResult.Failure -> {
                    val errText = result.error.toUiText()
                    _uiState.update { it.copy(isWorking = false, error = errText) }
                    snackbarController.show(SnackbarMessage(errText))
                }
            }
        }
    }

    fun onDismissDialogs() {
        _uiState.update {
            it.copy(
                showImportOptionsDialog = false,
                showReplaceConfirmDialog = false,
                showDeleteConfirmDialog = false,
                deleteTypedText = ""
            )
        }
    }
}
