package com.aetherbyte.kaban.feature.account

import com.aetherbyte.kaban.core.common.UiText

data class AuthWelcomeUiState(
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val cloudAvailable: Boolean = true,
)
