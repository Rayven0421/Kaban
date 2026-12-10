package com.aetherbyte.kaban.feature.settings

import com.aetherbyte.kaban.domain.model.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currencyCode: String = "PHP",
    val currencySymbol: String = "₱",
    val biometricEnabled: Boolean = false,
    val signedInUserEmail: String? = null
)
