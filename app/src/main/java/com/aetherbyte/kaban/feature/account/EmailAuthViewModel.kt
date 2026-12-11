package com.aetherbyte.kaban.feature.account

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.model.AuthUser
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SyncRepository
import com.aetherbyte.kaban.domain.validation.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmailAuthViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val syncRepository: SyncRepository,
    private val authValidator: AuthValidator,
    private val snackbarController: SnackbarController,
) : ViewModel() {

    private val initialMode: String? = savedStateHandle.get<String>("mode")
    private val initialTab = if (initialMode == "register") EmailAuthTab.REGISTER else EmailAuthTab.SIGN_IN

    private val _uiState = MutableStateFlow(EmailAuthUiState(selectedTab = initialTab))
    val uiState: StateFlow<EmailAuthUiState> = _uiState.asStateFlow()

    fun onTabSelect(tab: EmailAuthTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                nameError = null,
                emailError = null,
                passwordError = null,
                generalError = null,
            )
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val email = state.email.trim()
        val password = state.password
        val name = state.name.trim()

        val issues = mutableListOf<ValidationIssue>()
        if (state.selectedTab == EmailAuthTab.REGISTER) {
            issues.addAll(authValidator.validateName(name))
        }
        issues.addAll(authValidator.validateEmail(email))
        issues.addAll(authValidator.validatePassword(password))

        if (issues.isNotEmpty()) {
            var nameErr: UiText? = null
            var emailErr: UiText? = null
            var passErr: UiText? = null
            for (issue in issues) {
                val uiText = issue.toUiText()
                when (issue.field.name) {
                    "NAME" -> if (nameErr == null) nameErr = uiText
                    "EMAIL" -> if (emailErr == null) emailErr = uiText
                    "PASSWORD" -> if (passErr == null) passErr = uiText
                }
            }
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            val result = if (state.selectedTab == EmailAuthTab.REGISTER) {
                authRepository.registerWithEmail(name, email, password)
            } else {
                authRepository.signInWithEmail(email, password)
            }
            handleAuthResult(result, name)
        }
    }

    fun onForgotPasswordClick() {
        _uiState.update {
            it.copy(
                showForgotPasswordDialog = true,
                forgotPasswordEmail = it.email,
            )
        }
    }

    fun onForgotPasswordEmailChange(value: String) {
        _uiState.update { it.copy(forgotPasswordEmail = value) }
    }

    fun onSendResetLink() {
        val targetEmail = _uiState.value.forgotPasswordEmail.trim()
        _uiState.update { it.copy(showForgotPasswordDialog = false) }
        if (targetEmail.isBlank()) return

        viewModelScope.launch {
            authRepository.sendPasswordReset(targetEmail)
            snackbarController.show(
                SnackbarMessage(UiText.Resource(R.string.auth_reset_sent)),
            )
        }
    }

    fun onDismissForgotPasswordDialog() {
        _uiState.update { it.copy(showForgotPasswordDialog = false) }
    }

    fun onDismissError() {
        _uiState.update { it.copy(generalError = null) }
    }

    private suspend fun handleAuthResult(result: AppResult<AuthUser>, submittedName: String) {
        when (result) {
            is AppResult.Success -> {
                val user = result.value
                val displayName = user.displayName ?: submittedName
                if (displayName.isNotBlank()) {
                    preferencesRepository.setDisplayName(displayName)
                }
                preferencesRepository.setWelcomeSeen()
                val inspectionRes = syncRepository.inspectAccount()
                if (inspectionRes is AppResult.Success) {
                    val inspection = inspectionRes.value
                    if (inspection.cloudHasData) {
                        preferencesRepository.setOnboardingCompleted(true)
                        inspection.cloudCurrency?.let {
                            preferencesRepository.setCurrency(it)
                        }
                    }
                }
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }
            is AppResult.Failure -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = result.error.toUiText(),
                    )
                }
            }
        }
    }
}
