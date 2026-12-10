package com.aetherbyte.kaban.feature.journal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.JournalInput
import com.aetherbyte.kaban.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class JournalEditorViewModel @Inject constructor(
    private val journalRepository: JournalRepository,
    private val snackbarController: SnackbarController,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val entryId: String? = savedStateHandle.get<String>("entryId")

    private val _uiState = MutableStateFlow(JournalEditorUiState(entryId = entryId))
    val uiState: StateFlow<JournalEditorUiState> = _uiState.asStateFlow()

    init {
        if (entryId != null) {
            viewModelScope.launch {
                val existing = journalRepository.getById(entryId)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            title = existing.title,
                            body = existing.body,
                            entryDate = existing.entryDate,
                            linkedGoalId = existing.linkedGoalId,
                            linkedTransactionId = existing.linkedTransactionId
                        )
                    }
                }
            }
        }
    }

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title, issues = emptyList()) }
    }

    fun onBodyChanged(body: String) {
        _uiState.update { it.copy(body = body, issues = emptyList()) }
    }

    fun onDateChanged(date: LocalDate) {
        _uiState.update { it.copy(entryDate = date) }
    }

    fun save() {
        val current = _uiState.value
        val input = JournalInput(
            id = entryId,
            title = current.title,
            body = current.body,
            entryDate = current.entryDate,
            linkedGoalId = current.linkedGoalId,
            linkedTransactionId = current.linkedTransactionId
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = if (entryId == null) {
                journalRepository.add(input)
            } else {
                journalRepository.update(entryId, input)
            }
            _uiState.update { it.copy(isSaving = false) }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaved = true) }
                }
                is AppResult.Failure -> {
                    if (result.error is AppError.Validation) {
                        _uiState.update { it.copy(issues = result.error.issues) }
                    } else {
                        snackbarController.show(SnackbarMessage(result.error.toUiText()))
                    }
                }
            }
        }
    }

    fun delete() {
        if (entryId == null) return
        viewModelScope.launch {
            val result = journalRepository.delete(entryId)
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isDeleted = true) }
                }
                is AppResult.Failure -> {
                    snackbarController.show(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }
}
