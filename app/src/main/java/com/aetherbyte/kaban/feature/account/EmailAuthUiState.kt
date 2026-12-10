package com.aetherbyte.kaban.feature.account

import com.aetherbyte.kaban.core.common.UiText

enum class EmailAuthTab {
    SIGN_IN,
    REGISTER,
}

data class EmailAuthUiState(
    val selectedTab: EmailAuthTab = EmailAuthTab.SIGN_IN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val generalError: UiText? = null,
    val isLoading: Boolean = false,
    val showForgotPasswordDialog: Boolean = false,
    val forgotPasswordEmail: String = "",
    val isSuccess: Boolean = false,
)
