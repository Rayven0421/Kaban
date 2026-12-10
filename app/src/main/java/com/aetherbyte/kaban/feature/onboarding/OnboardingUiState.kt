package com.aetherbyte.kaban.feature.onboarding

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies

data class OnboardingUiState(
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val amountText: String = "",
    val name: String = "",
    val issue: ValidationIssue? = null,
    val isSaving: Boolean = false,
    val generalError: UiText? = null,
)
