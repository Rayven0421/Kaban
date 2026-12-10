package com.aetherbyte.kaban.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val syncRepository: SyncRepository,
    private val dataManagementRepository: DataManagementRepository,
    private val snackbarController: SnackbarController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                authRepository.currentUser,
                preferencesRepository.preferences,
                syncRepository.status
            ) { user, prefs, syncStatus ->
                val name = prefs.displayName ?: user?.displayName ?: ""
                _uiState.update {
                    it.copy(
                        user = user,
                        displayName = name,
                        syncStatus = syncStatus,
                        isInitializing = false,
                    )
                }
            }.collect({})
        }
    }

    fun onSyncNowClick() {
        viewModelScope.launch {
            syncRepository.syncNow()
        }
    }

    fun onSignOutClick() {
        _uiState.update { it.copy(showSignOutDialog = true) }
    }

    fun onConfirmSignOut(removeLocalData: Boolean) {
        _uiState.update { it.copy(showSignOutDialog = false, isLoading = true) }
        viewModelScope.launch {
            if (removeLocalData) {
                dataManagementRepository.deleteAllData()
            }
            when (val result = authRepository.signOut()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, user = null) }
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.error.toUiText()) }
                    snackbarController.show(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }

    fun onDismissSignOutDialog() {
        _uiState.update { it.copy(showSignOutDialog = false) }
    }

    fun onDeleteAccountClick() {
        _uiState.update { it.copy(showDeleteAccountDialog = true, deleteAccountTypedText = "") }
    }

    fun onDeleteAccountTypedTextChange(text: String) {
        _uiState.update { it.copy(deleteAccountTypedText = text) }
    }

    fun onConfirmDeleteAccount() {
        if (_uiState.value.deleteAccountTypedText != "DELETE") return

        _uiState.update { it.copy(showDeleteAccountDialog = false, isLoading = true) }
        viewModelScope.launch {
            val deleteCloudResult = syncRepository.deleteCloudData()
            if (deleteCloudResult is AppResult.Failure) {
                val err = deleteCloudResult.error.toUiText()
                _uiState.update { it.copy(isLoading = false, error = err) }
                snackbarController.show(SnackbarMessage(err))
                return@launch
            }

            val deleteAuthResult = authRepository.deleteAccount()
            when (deleteAuthResult) {
                is AppResult.Success -> {
                    authRepository.signOut()
                    _uiState.update { it.copy(isLoading = false, user = null) }
                }
                is AppResult.Failure -> {
                    val err = deleteAuthResult.error.toUiText()
                    _uiState.update { it.copy(isLoading = false, error = err) }
                    snackbarController.show(SnackbarMessage(err))
                }
            }
        }
    }

    fun onDismissDeleteAccountDialog() {
        _uiState.update { it.copy(showDeleteAccountDialog = false, deleteAccountTypedText = "") }
    }

    fun onEditNameClick() {
        _uiState.update {
            it.copy(
                showEditNameDialog = true,
                editNameValue = it.displayName,
            )
        }
    }

    fun onEditNameChange(value: String) {
        _uiState.update { it.copy(editNameValue = value) }
    }

    fun onSaveName() {
        val newName = _uiState.value.editNameValue.trim()
        _uiState.update { it.copy(showEditNameDialog = false, isLoading = true) }
        viewModelScope.launch {
            preferencesRepository.setDisplayName(newName)
            if (_uiState.value.user != null) {
                authRepository.updateDisplayName(newName)
            }
            _uiState.update { it.copy(isLoading = false, displayName = newName) }
        }
    }

    fun onDismissEditNameDialog() {
        _uiState.update { it.copy(showEditNameDialog = false) }
    }

    fun onDismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
