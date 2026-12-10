package com.aetherbyte.kaban.feature.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            combine(authRepository.currentUser, preferencesRepository.preferences) { user, prefs ->
                if (user != null && !user.displayName.isNullOrBlank() && prefs.displayName.isNullOrBlank()) {
                    preferencesRepository.setDisplayName(user.displayName)
                }
            }.catch { e ->
                Log.e("MainViewModel", "Error syncing display name in init", e)
            }.collect()
        }
    }

    val uiState: StateFlow<MainUiState> = preferencesRepository.preferences
        .map { prefs ->
            MainUiState.Ready(
                themeMode = prefs.themeMode,
                onboardingCompleted = prefs.onboardingCompleted,
                welcomeSeen = prefs.welcomeSeen,
                biometricEnabled = prefs.biometricEnabled,
            ) as MainUiState
        }
        .catch { throwable ->
            Log.e("Kaban", "Error collecting preferences", throwable)
            emit(MainUiState.Ready(themeMode = ThemeMode.SYSTEM, onboardingCompleted = false, welcomeSeen = false, biometricEnabled = false))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MainUiState.Loading,
        )
}
