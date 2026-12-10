package com.aetherbyte.kaban.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val journalRepository: JournalRepository,
    private val snackbarController: SnackbarController
) : ViewModel() {

    private val _query = MutableStateFlow("")

    val uiState: StateFlow<UiState<JournalUiState>> = combine(
        _query,
        journalRepository.observeAll(_query.value)
    ) { query, entries ->
        val state = JournalUiState(
            query = query,
            entries = entries
        )
        if (entries.isEmpty() && query.isEmpty()) {
            UiState.Empty
        } else {
            UiState.Content(state)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    fun onQueryChanged(query: String) {
        _query.value = query
    }

    fun onDelete(id: String) {
        viewModelScope.launch {
            val result = journalRepository.delete(id)
            if (result is AppResult.Failure) {
                snackbarController.show(SnackbarMessage(result.error.toUiText()))
            }
        }
    }

    fun retry() {}
}
