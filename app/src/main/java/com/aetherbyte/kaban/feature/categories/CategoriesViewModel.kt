package com.aetherbyte.kaban.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val snackbarController: SnackbarController
) : ViewModel() {

    private val _selectedKind = MutableStateFlow(CategoryKind.EXPENSE)
    private val _deleteRequest = MutableStateFlow<DeleteRequest?>(null)

    val uiState: StateFlow<UiState<CategoriesUiState>> = combine(
        _selectedKind,
        categoryRepository.observeAll(includeArchived = true),
        _deleteRequest
    ) { kind, allCategories, deleteReq ->
        val filtered = allCategories.filter { it.kind == kind }
        val state = CategoriesUiState(
            selectedKind = kind,
            categories = filtered,
            deleteRequest = deleteReq
        )
        if (filtered.isEmpty()) {
            UiState.Empty
        } else {
            UiState.Content(state)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    fun onSelectKind(kind: CategoryKind) {
        _selectedKind.value = kind
    }

    fun onArchive(category: Category) {
        viewModelScope.launch {
            val result = categoryRepository.setArchived(category.id, !category.isArchived)
            if (result is AppResult.Failure) {
                snackbarController.show(SnackbarMessage(result.error.toUiText()))
            }
        }
    }

    fun onDeleteRequested(id: String) {
        viewModelScope.launch {
            val category = categoryRepository.getById(id) ?: return@launch
            if (category.systemKey != null) return@launch
            val usage = categoryRepository.getUsage(id)
            if (usage.transactionCount == 0 && usage.budgetCount == 0) {
                _deleteRequest.value = DeleteRequest.Simple(category)
            } else {
                val allCategories = categoryRepository.observeByKind(category.kind, includeArchived = false).first()
                val targets = allCategories.filter { it.id != id }
                _deleteRequest.value = DeleteRequest.NeedsReassign(category, usage, targets)
            }
        }
    }

    fun onDeleteConfirmed(id: String, reassignToId: String?) {
        viewModelScope.launch {
            val result = categoryRepository.delete(id, reassignToId)
            _deleteRequest.value = null
            if (result is AppResult.Failure) {
                snackbarController.show(SnackbarMessage(result.error.toUiText()))
            }
        }
    }

    fun onDeleteDismissed() {
        _deleteRequest.value = null
    }

    fun retry() {}
}
