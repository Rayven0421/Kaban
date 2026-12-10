package com.aetherbyte.kaban.feature.main

import com.aetherbyte.kaban.domain.model.ThemeMode

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(
        val themeMode: ThemeMode,
        val onboardingCompleted: Boolean,
        val welcomeSeen: Boolean,
        val biometricEnabled: Boolean = false,
    ) : MainUiState
}
