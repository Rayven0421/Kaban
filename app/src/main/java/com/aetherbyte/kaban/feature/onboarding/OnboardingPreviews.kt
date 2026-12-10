package com.aetherbyte.kaban.feature.onboarding

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.LocalKabanLayoutOverride
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.money.SupportedCurrencies

@Preview(name = "Onboarding Compact Dark", widthDp = 360, heightDp = 800)
@Composable
private fun OnboardingCompactDarkPreview() {
    val layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                OnboardingContent(
                    uiState = OnboardingUiState(
                        currency = SupportedCurrencies.default,
                        amountText = "5000.00"
                    ),
                    onNameChange = {},
                    onCurrencyChange = {},
                    onAmountChange = {},
                    onGetStarted = {},
                    onSkip = {}
                )
            }
        }
    }
}

@Preview(name = "Onboarding Medium Light", widthDp = 700, heightDp = 900)
@Composable
private fun OnboardingMediumLightPreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.LIGHT) {
            Surface {
                OnboardingContent(
                    uiState = OnboardingUiState(
                        currency = SupportedCurrencies.default,
                        amountText = "1e5",
                        issue = ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_INVALID_FORMAT)
                    ),
                    onNameChange = {},
                    onCurrencyChange = {},
                    onAmountChange = {},
                    onGetStarted = {},
                    onSkip = {}
                )
            }
        }
    }
}
