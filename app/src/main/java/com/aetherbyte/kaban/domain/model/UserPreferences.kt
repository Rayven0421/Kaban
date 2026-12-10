package com.aetherbyte.kaban.domain.model

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currencyCode: String = "PHP",
    val onboardingCompleted: Boolean = false,
    val lastBackupAtEpochMs: Long? = null,
    val biometricEnabled: Boolean = false,
    val displayName: String? = null,
    val welcomeSeen: Boolean = false
)
