package com.aetherbyte.kaban.feature.savings.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.money.MoneyParseResult
import com.aetherbyte.kaban.domain.money.MoneyParser
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.validation.GoalValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class GoalEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val savingsRepository: SavingsRepository,
    private val goalValidator: GoalValidator,
    private val clock: Clock,
    preferencesRepository: PreferencesRepository? = null,
) : ViewModel() {

    val goalId: String? = savedStateHandle.get<String>("goalId")

    private val _uiState = MutableStateFlow(
        GoalEditorUiState(
            isEditMode = goalId != null,
            isLoading = goalId != null,
        )
    )
    val uiState: StateFlow<GoalEditorUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<GoalEditorEvent>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository?.preferences?.first()
            val currency = SupportedCurrencies.byCode(prefs?.currencyCode ?: "PHP")
            _uiState.update { it.copy(currency = currency) }

            if (goalId != null) {
                val existing = savingsRepository.getGoal(goalId)
                if (existing != null) {
                    val amountStr = MoneyFormatter.toInputText(existing.targetAmountMinor, currency)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = existing.name,
                            targetAmountText = amountStr,
                            targetDate = existing.targetDate,
                            description = existing.description ?: "",
                            colorArgb = existing.colorArgb,
                            iconColorArgb = existing.iconColorArgb,
                            isSeparateColors = existing.iconColorArgb != null,
                            iconKey = existing.iconKey,
                            hasUnsavedChanges = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, notFound = true) }
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                issues = it.issues.filterNot { issue -> issue.field == ValidationField.NAME },
                hasUnsavedChanges = true,
            )
        }
    }

    fun onTargetAmountChange(amount: String) {
        _uiState.update {
            it.copy(
                targetAmountText = amount,
                issues = it.issues.filterNot { issue -> issue.field == ValidationField.TARGET_AMOUNT },
                hasUnsavedChanges = true,
            )
        }
    }

    fun onTargetDateChange(date: LocalDate?) {
        _uiState.update {
            it.copy(
                targetDate = date,
                issues = it.issues.filterNot { issue -> issue.field == ValidationField.TARGET_DATE },
                hasUnsavedChanges = true,
            )
        }
    }

    fun onDescriptionChange(desc: String) {
        _uiState.update {
            it.copy(
                description = desc,
                issues = it.issues.filterNot { issue -> issue.field == ValidationField.DESCRIPTION },
                hasUnsavedChanges = true,
            )
        }
    }

    fun onColorSelect(colorArgb: Int) {
        _uiState.update {
            it.copy(
                colorArgb = colorArgb,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onIconColorSelect(colorArgb: Int) {
        _uiState.update {
            it.copy(
                iconColorArgb = colorArgb,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onSeparateColorsToggle(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isSeparateColors = enabled,
                iconColorArgb = if (enabled) it.iconColorArgb ?: it.colorArgb else null,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onIconSelect(iconKey: String) {
        _uiState.update {
            it.copy(
                iconKey = iconKey,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onSave() {
        val currentState = _uiState.value
        val parseResult = MoneyParser.parse(currentState.targetAmountText, currentState.currency)
        val amountMinor = when (parseResult) {
            is MoneyParseResult.Success -> parseResult.amountMinor
            is MoneyParseResult.Failure -> null
        }

        val input = GoalInput(
            name = currentState.name,
            targetAmountMinor = amountMinor,
            targetDate = currentState.targetDate,
            description = currentState.description.ifBlank { null },
            colorArgb = currentState.colorArgb,
            iconColorArgb = if (currentState.isSeparateColors) currentState.iconColorArgb else null,
            iconKey = currentState.iconKey,
        )

        val today = LocalDate.now(clock)
        val issues = mutableListOf<ValidationIssue>()
        if (parseResult is MoneyParseResult.Failure) {
            issues.add(ValidationIssue(ValidationField.TARGET_AMOUNT, ValidationError.AMOUNT_INVALID_FORMAT))
        }
        issues.addAll(goalValidator.validate(input, today, currentState.currency))

        if (issues.isNotEmpty()) {
            _uiState.update { it.copy(issues = issues) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val result = if (goalId != null) {
                savingsRepository.update(goalId, input)
            } else {
                savingsRepository.create(input)
            }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _eventChannel.send(GoalEditorEvent.Close)
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            generalError = result.error.toUiText(),
                        )
                    }
                }
            }
        }
    }
}
