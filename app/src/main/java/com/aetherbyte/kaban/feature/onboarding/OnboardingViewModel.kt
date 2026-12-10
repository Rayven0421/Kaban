package com.aetherbyte.kaban.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyParseResult
import com.aetherbyte.kaban.domain.money.MoneyParser
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val transactionRepository: TransactionRepository,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            if (!prefs.displayName.isNullOrBlank()) {
                _uiState.value = _uiState.value.copy(name = prefs.displayName)
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun onCurrencyChange(currency: CurrencyInfo) {
        _uiState.value = _uiState.value.copy(currency = currency, issue = null)
    }

    fun onAmountChange(amountText: String) {
        _uiState.value = _uiState.value.copy(amountText = amountText, issue = null)
    }

    fun onGetStarted() {
        val state = _uiState.value
        val trimmedAmount = state.amountText.trim()

        var amountMinor: Long? = null
        if (trimmedAmount.isNotBlank()) {
            when (val parseResult = MoneyParser.parse(trimmedAmount, state.currency)) {
                is MoneyParseResult.Success -> {
                    amountMinor = parseResult.amountMinor
                }
                is MoneyParseResult.Failure -> {
                    _uiState.value = state.copy(
                        issue = ValidationIssue(ValidationField.AMOUNT, parseResult.error),
                    )
                    return
                }
            }
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, generalError = null)

            preferencesRepository.setDisplayName(state.name.trim())

            val setCurrencyRes = preferencesRepository.setCurrency(state.currency.code)
            if (setCurrencyRes is AppResult.Failure) {
                _uiState.value = state.copy(isSaving = false, generalError = setCurrencyRes.error.toUiText())
                return@launch
            }

            if (amountMinor != null && amountMinor > 0L) {
                val input = TransactionInput(
                    type = TransactionType.INCOME,
                    amountMinor = amountMinor,
                    date = LocalDate.now(clock),
                    categoryId = "cat_income_opening",
                    goalId = null,
                    description = "Opening balance",
                    note = null,
                    id = "tx_opening_balance",
                )
                val existing = transactionRepository.getById("tx_opening_balance")
                val txRes = if (existing != null) {
                    transactionRepository.update("tx_opening_balance", input)
                } else {
                    transactionRepository.add(input)
                }
                if (txRes is AppResult.Failure) {
                    _uiState.value = state.copy(isSaving = false, generalError = txRes.error.toUiText())
                    return@launch
                }
            }

            val setCompletedRes = preferencesRepository.setOnboardingCompleted(true)
            if (setCompletedRes is AppResult.Failure) {
                _uiState.value = state.copy(isSaving = false, generalError = setCompletedRes.error.toUiText())
            }
        }
    }

    fun onSkip() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, generalError = null)
            preferencesRepository.setDisplayName(state.name.trim())
            val setCurrencyRes = preferencesRepository.setCurrency(state.currency.code)
            if (setCurrencyRes is AppResult.Failure) {
                _uiState.value = state.copy(isSaving = false, generalError = setCurrencyRes.error.toUiText())
                return@launch
            }
            val setCompletedRes = preferencesRepository.setOnboardingCompleted(true)
            if (setCompletedRes is AppResult.Failure) {
                _uiState.value = state.copy(isSaving = false, generalError = setCompletedRes.error.toUiText())
            }
        }
    }
}
