package com.aetherbyte.kaban.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository,
    private val snackbarController: SnackbarController,
) : ViewModel() {

    private val _dialogState = MutableStateFlow(Pair(false, ""))

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferences,
        authRepository.currentUser,
        _dialogState,
    ) { prefs, user, dialog ->
        val currency = SupportedCurrencies.byCode(prefs.currencyCode)
        val name = prefs.displayName ?: user?.displayName ?: ""
        SettingsUiState(
            themeMode = prefs.themeMode,
            currencyCode = currency.code,
            currencySymbol = currency.symbol,
            biometricEnabled = prefs.biometricEnabled,
            displayName = name,
            signedInUserEmail = user?.email,
            showEditNameDialog = dialog.first,
            editNameValue = dialog.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState(),
    )

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch {
            val result = preferencesRepository.setThemeMode(mode)
            if (result is AppResult.Failure) {
                snackbarController.show(
                    SnackbarMessage(text = UiText.Resource(R.string.error_storage)),
                )
            }
        }
    }

    fun onBiometricToggled(enabled: Boolean) {
        viewModelScope.launch {
            val result = preferencesRepository.setBiometricEnabled(enabled)
            if (result is AppResult.Failure) {
                snackbarController.show(
                    SnackbarMessage(text = UiText.Resource(R.string.error_storage)),
                )
            }
        }
    }

    fun onEditNameClick() {
        _dialogState.update { Pair(true, uiState.value.displayName) }
    }

    fun onEditNameChange(value: String) {
        _dialogState.update { Pair(it.first, value) }
    }

    fun onSaveName() {
        val newName = _dialogState.value.second.trim()
        _dialogState.update { Pair(false, "") }
        viewModelScope.launch {
            preferencesRepository.setDisplayName(newName)
            if (uiState.value.signedInUserEmail != null) {
                authRepository.updateDisplayName(newName)
            }
        }
    }

    fun onDismissEditNameDialog() {
        _dialogState.update { Pair(false, "") }
    }
}
