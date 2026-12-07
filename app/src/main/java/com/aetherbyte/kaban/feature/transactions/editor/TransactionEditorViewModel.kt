package com.aetherbyte.kaban.feature.transactions.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.domain.money.MoneyParser
import com.aetherbyte.kaban.domain.money.MoneyParseResult
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import com.aetherbyte.kaban.navigation.Route
import com.aetherbyte.kaban.navigation.typeOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TransactionEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val savingsRepository: SavingsRepository,
    private val preferencesRepository: PreferencesRepository,
    private val transactionValidator: TransactionValidator,
    private val snackbarController: SnackbarController,
    private val clock: Clock
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.TransactionEditor>()
    val transactionId = route.transactionId ?: savedStateHandle.get<String>("transactionId")
    val typeArg = route.typeOrNull() ?: savedStateHandle.get<String>("type")?.let { text -> TransactionType.entries.firstOrNull { it.name == text } }
    val goalArg = route.goalId ?: savedStateHandle.get<String>("goalId")

    private val _uiState = MutableStateFlow(TransactionEditorUiState())
    val uiState: StateFlow<TransactionEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<EditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var initialTransaction: Transaction? = null

    init {
        val initialDate = LocalDate.now(clock)
        val initialType = typeArg ?: TransactionType.EXPENSE

        _uiState.value = _uiState.value.copy(
            form = _uiState.value.form.copy(
                type = initialType,
                date = initialDate,
                goalId = goalArg
            )
        )

        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.value = _uiState.value.copy(currency = SupportedCurrencies.byCode(prefs.currencyCode))
            }
        }

        viewModelScope.launch {
            savingsRepository.observeGoals(includeArchived = false).collect { goalProgresses ->
                val goals = goalProgresses.map { it.goal }
                _uiState.value = _uiState.value.copy(goals = goals)
                updateSavedInGoal(_uiState.value.form.goalId)
            }
        }

        viewModelScope.launch {
            val kind = kindForType(_uiState.value.form.type)
            if (kind != null) {
                categoryRepository.observeByKind(kind, includeArchived = false).collect { cats ->
                    _uiState.value = _uiState.value.copy(categories = cats)
                }
            }
        }

        if (transactionId != null) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val tx = transactionRepository.getById(transactionId)
                if (tx == null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, notFound = true)
                } else {
                    initialTransaction = tx
                    val kind = kindForType(tx.type)
                    val cats = if (kind != null) categoryRepository.observeByKind(kind, includeArchived = true).first() else emptyList()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isEditMode = true,
                        categories = cats,
                        form = TransactionFormState(
                            type = tx.type,
                            amountText = MoneyFormatter.toInputText(tx.amountMinor, _uiState.value.currency),
                            categoryId = tx.categoryId,
                            goalId = tx.goalId,
                            date = tx.occurredOn,
                            description = tx.description,
                            note = tx.note ?: ""
                        )
                    )
                    updateSavedInGoal(tx.goalId)
                }
            }
        }
    }

    private fun kindForType(type: TransactionType): CategoryKind? = when (type) {
        TransactionType.EXPENSE -> CategoryKind.EXPENSE
        TransactionType.INCOME -> CategoryKind.INCOME
        TransactionType.SAVINGS_DEPOSIT, TransactionType.SAVINGS_WITHDRAWAL -> null
    }

    private suspend fun updateSavedInGoal(goalId: String?) {
        if (goalId != null) {
            val progress = savingsRepository.observeGoal(goalId).first()
            _uiState.value = _uiState.value.copy(savedInSelectedGoalMinor = progress?.savedMinor ?: 0L)
        } else {
            _uiState.value = _uiState.value.copy(savedInSelectedGoalMinor = 0L)
        }
    }

    fun onTypeChange(newType: TransactionType) {
        val currentForm = _uiState.value.form
        val oldKind = kindForType(currentForm.type)
        val newKind = kindForType(newType)

        val newCategoryId = if (oldKind != newKind) null else currentForm.categoryId
        val newGoalId = if (newType == TransactionType.SAVINGS_DEPOSIT || newType == TransactionType.SAVINGS_WITHDRAWAL) {
            currentForm.goalId ?: _uiState.value.goals.firstOrNull()?.id
        } else {
            null
        }

        _uiState.value = _uiState.value.copy(
            form = currentForm.copy(
                type = newType,
                categoryId = newCategoryId,
                goalId = newGoalId
            )
        )
        updateCategoriesForType(newType)
        viewModelScope.launch { updateSavedInGoal(newGoalId) }
    }

    private fun updateCategoriesForType(type: TransactionType) {
        val kind = kindForType(type)
        if (kind != null) {
            viewModelScope.launch {
                val cats = categoryRepository.observeByKind(kind, includeArchived = false).first()
                _uiState.value = _uiState.value.copy(categories = cats)
            }
        } else {
            _uiState.value = _uiState.value.copy(categories = emptyList())
        }
    }

    fun onAmountChange(amountText: String) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(amountText = amountText, issues = _uiState.value.form.issues.filter { it.field != ValidationField.AMOUNT }))
    }

    fun onCategorySelect(categoryId: String) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(categoryId = categoryId, issues = _uiState.value.form.issues.filter { it.field != ValidationField.CATEGORY }))
    }

    fun onGoalSelect(goalId: String) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(goalId = goalId, issues = _uiState.value.form.issues.filter { it.field != ValidationField.GOAL }))
        viewModelScope.launch { updateSavedInGoal(goalId) }
    }

    fun onDateChange(date: LocalDate) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(date = date, issues = _uiState.value.form.issues.filter { it.field != ValidationField.DATE }))
    }

    fun onDescriptionChange(description: String) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(description = description, issues = _uiState.value.form.issues.filter { it.field != ValidationField.DESCRIPTION }))
    }

    fun onNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(note = note, issues = _uiState.value.form.issues.filter { it.field != ValidationField.NOTE }))
    }

    fun onDismissError() {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.copy(generalError = null))
    }

    fun onSave(addAnother: Boolean) {
        val state = _uiState.value
        val form = state.form

        val parseResult = MoneyParser.parse(form.amountText, state.currency)
        val amountMinor = when (parseResult) {
            is MoneyParseResult.Success -> parseResult.amountMinor
            is MoneyParseResult.Failure -> {
                val issue = ValidationIssue(ValidationField.AMOUNT, parseResult.error)
                _uiState.value = state.copy(form = form.copy(issues = listOf(issue)))
                return
            }
        }

        val input = TransactionInput(
            type = form.type,
            amountMinor = amountMinor,
            date = form.date,
            categoryId = form.categoryId,
            goalId = form.goalId,
            description = form.description.trim(),
            note = form.note?.trim()?.takeIf { it.isNotBlank() }
        )

        val categoryKind = kindForType(form.type)
        val issues = transactionValidator.validate(input, LocalDate.now(clock), state.currency, categoryKind)
        if (issues.isNotEmpty()) {
            _uiState.value = state.copy(form = form.copy(issues = issues))
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(form = form.copy(isSaving = true))
            val result = if (state.isEditMode && transactionId != null) {
                transactionRepository.update(transactionId, input)
            } else {
                transactionRepository.add(input)
            }

            when (result) {
                is AppResult.Success -> {
                    if (state.isEditMode) {
                        _events.send(EditorEvent.Close)
                    } else {
                        if (addAnother) {
                            _uiState.value = state.copy(
                                form = TransactionFormState(
                                    type = form.type,
                                    date = form.date,
                                    categoryId = form.categoryId,
                                    goalId = form.goalId
                                ),
                                addedCount = state.addedCount + 1
                            )
                        } else {
                            _events.send(EditorEvent.Close)
                        }
                    }
                }
                is AppResult.Failure -> {
                    _uiState.value = state.copy(
                        form = form.copy(isSaving = false, generalError = result.error.toUiText())
                    )
                    snackbarController.show(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }

    fun onDelete() {
        val state = _uiState.value
        if (!state.isEditMode || transactionId == null) return

        viewModelScope.launch {
            when (val delResult = transactionRepository.delete(transactionId)) {
                is AppResult.Success -> {
                    val deleted = delResult.value
                    snackbarController.show(
                        SnackbarMessage(
                            text = UiText.Plain("Transaction deleted"),
                            actionLabel = UiText.Resource(R.string.action_undo),
                            onAction = {
                                transactionRepository.restore(deleted)
                            }
                        )
                    )
                    _events.send(EditorEvent.Close)
                }
                is AppResult.Failure -> {
                    _uiState.value = state.copy(
                        form = state.form.copy(generalError = delResult.error.toUiText())
                    )
                    snackbarController.show(SnackbarMessage(delResult.error.toUiText()))
                }
            }
        }
    }
}
