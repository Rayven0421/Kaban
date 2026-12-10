package com.aetherbyte.kaban.feature.categories.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import com.aetherbyte.kaban.navigation.Route
import com.aetherbyte.kaban.navigation.kindOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val categoryRepository: CategoryRepository,
    private val categoryValidator: CategoryValidator,
    private val snackbarController: SnackbarController
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CategoryEditor>()
    val categoryId = route.categoryId ?: savedStateHandle.get<String>("categoryId")
    val kindArg = route.kindOrNull() ?: savedStateHandle.get<String>("kind")?.let { text -> CategoryKind.entries.firstOrNull { it.name == text } }

    private val _uiState = MutableStateFlow(CategoryEditorUiState())
    val uiState: StateFlow<CategoryEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<CategoryEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (categoryId != null) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val category = categoryRepository.getById(categoryId)
                if (category == null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, notFound = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isEditMode = true,
                        name = category.name,
                        colorArgb = category.colorArgb,
                        iconColorArgb = category.iconColorArgb,
                        isSeparateColors = category.iconColorArgb != null,
                        iconKey = category.iconKey
                    )
                }
            }
        } else {
            if (kindArg == null) {
                viewModelScope.launch { _events.send(CategoryEditorEvent.Close) }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name, issue = null, generalError = null)
    }

    fun onColorSelect(colorArgb: Int) {
        _uiState.value = _uiState.value.copy(colorArgb = colorArgb)
    }

    fun onIconColorSelect(iconColorArgb: Int) {
        _uiState.value = _uiState.value.copy(iconColorArgb = iconColorArgb)
    }

    fun onSeparateColorsToggle(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            isSeparateColors = enabled,
            iconColorArgb = if (enabled) (_uiState.value.iconColorArgb ?: _uiState.value.colorArgb) else null
        )
    }

    fun onIconSelect(iconKey: String) {
        _uiState.value = _uiState.value.copy(iconKey = iconKey)
    }

    fun onSave() {
        val state = _uiState.value
        val nameTrimmed = state.name.trim()
        val targetKind = kindArg ?: CategoryKind.EXPENSE
        val targetIconColor = if (state.isSeparateColors) (state.iconColorArgb ?: state.colorArgb) else null

        viewModelScope.launch {
            if (state.isEditMode && categoryId != null) {
                val existing = categoryRepository.getById(categoryId) ?: return@launch
                val input = CategoryInput(
                    name = nameTrimmed,
                    kind = existing.kind,
                    colorArgb = state.colorArgb,
                    iconColorArgb = targetIconColor,
                    iconKey = state.iconKey
                )
                val issues = categoryValidator.validate(input)
                if (issues.isNotEmpty()) {
                    _uiState.value = state.copy(issue = issues.first())
                    return@launch
                }
                _uiState.value = state.copy(isSaving = true)
                when (val result = categoryRepository.update(categoryId, input)) {
                    is AppResult.Success -> {
                        _events.send(CategoryEditorEvent.Close)
                    }
                    is AppResult.Failure -> {
                        val validationIssue = (result.error as? AppError.Validation)?.issues?.firstOrNull()
                        _uiState.value = state.copy(
                            isSaving = false,
                            issue = validationIssue ?: state.issue,
                            generalError = if (validationIssue == null) result.error.toUiText() else null
                        )
                        snackbarController.show(SnackbarMessage(result.error.toUiText()))
                    }
                }
            } else {
                val input = CategoryInput(
                    name = nameTrimmed,
                    kind = targetKind,
                    colorArgb = state.colorArgb,
                    iconColorArgb = targetIconColor,
                    iconKey = state.iconKey
                )
                val issues = categoryValidator.validate(input)
                if (issues.isNotEmpty()) {
                    _uiState.value = state.copy(issue = issues.first())
                    return@launch
                }
                _uiState.value = state.copy(isSaving = true)
                when (val result = categoryRepository.add(input)) {
                    is AppResult.Success -> {
                        _events.send(CategoryEditorEvent.Close)
                    }
                    is AppResult.Failure -> {
                        val validationIssue = (result.error as? AppError.Validation)?.issues?.firstOrNull()
                        _uiState.value = state.copy(
                            isSaving = false,
                            issue = validationIssue ?: state.issue,
                            generalError = if (validationIssue == null) result.error.toUiText() else null
                        )
                        snackbarController.show(SnackbarMessage(result.error.toUiText()))
                    }
                }
            }
        }
    }
}
