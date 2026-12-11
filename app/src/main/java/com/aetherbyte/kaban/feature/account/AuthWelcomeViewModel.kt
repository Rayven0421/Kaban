package com.aetherbyte.kaban.feature.account

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.AuthErrorReason
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.data.cloud.CloudAvailability
import com.aetherbyte.kaban.data.cloud.FacebookSignInProvider
import com.aetherbyte.kaban.data.cloud.GoogleSignInProvider
import com.aetherbyte.kaban.domain.model.AuthUser
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthWelcomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val syncRepository: SyncRepository,
    private val googleSignInProvider: GoogleSignInProvider,
    private val facebookSignInProvider: FacebookSignInProvider,
    availability: CloudAvailability,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthWelcomeUiState(cloudAvailable = availability.isAvailable))
    val uiState: StateFlow<AuthWelcomeUiState> = _uiState.asStateFlow()

    fun onGoogleClick(activityContext: Context) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val tokenResult = googleSignInProvider.getIdToken(activityContext)) {
                is AppResult.Success -> {
                    handleAuthResult(authRepository.signInWithGoogleToken(tokenResult.value))
                }
                is AppResult.Failure -> {
                    handleFailure(tokenResult.error)
                }
            }
        }
    }

    fun onFacebookClick(activityContext: Context) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val tokenResult = facebookSignInProvider.getAccessToken(activityContext)) {
                is AppResult.Success -> {
                    handleAuthResult(authRepository.signInWithFacebookToken(tokenResult.value))
                }
                is AppResult.Failure -> {
                    handleFailure(tokenResult.error)
                }
            }
        }
    }

    fun onContinueWithoutAccount() {
        viewModelScope.launch {
            preferencesRepository.setWelcomeSeen()
        }
    }

    fun onDismissError() {
        _uiState.update { it.copy(error = null) }
    }

    private suspend fun handleAuthResult(result: AppResult<AuthUser>) {
        when (result) {
            is AppResult.Success -> {
                val user = result.value
                if (!user.displayName.isNullOrBlank()) {
                    preferencesRepository.setDisplayName(user.displayName)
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
                _uiState.update { it.copy(isLoading = false) }
            }
            is AppResult.Failure -> {
                handleFailure(result.error)
            }
        }
    }

    private fun handleFailure(error: AppError) {
        if (error is AppError.Auth && error.reason == AuthErrorReason.CANCELLED) {
            _uiState.update { it.copy(isLoading = false, error = null) }
        } else {
            _uiState.update { it.copy(isLoading = false, error = error.toUiText()) }
        }
    }
}
