package com.aetherbyte.kaban.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dark theme tokens
val DarkBackground = Color(0xFF121116)
val DarkSurface = Color(0xFF1A1922)
val DarkSurfaceRaised = Color(0xFF232130)
val DarkOutline = Color(0xFF312E3F)
val DarkOutlineStrong = Color(0xFF8A859C)
val DarkOnSurface = Color(0xFFEAE7F1)
val DarkOnSurfaceMuted = Color(0xFFA39FB4)
val DarkPrimary = Color(0xFFA58BFF)
val DarkOnPrimary = Color(0xFF121116)
val DarkPrimaryContainer = Color(0xFF3A2A80)
val DarkOnPrimaryContainer = Color(0xFFE4DCFF)
val DarkError = Color(0xFFE9795A)
val DarkOnError = Color(0xFF121116)

val DarkIncome = Color(0xFF4ADE9A)
val DarkSavings = Color(0xFF4CC9D6)
val DarkWarning = Color(0xFFE8B04A)
val DarkEmber = Color(0xFF875FFF)
val DarkHeroGlow = Color(0x2E875FFF)

// Light theme tokens
val LightBackground = Color(0xFFF6F4F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceRaised = Color(0xFFEFECF4)
val LightOutline = Color(0xFFDAD5E3)
val LightOutlineStrong = Color(0xFF6F698A)
val LightOnSurface = Color(0xFF1C1A23)
val LightOnSurfaceMuted = Color(0xFF5E5970)
val LightPrimary = Color(0xFF6A3FE8)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE7DFFF)
val LightOnPrimaryContainer = Color(0xFF2A1670)
val LightError = Color(0xFFB53C20)
val LightOnError = Color(0xFFFFFFFF)

// Provider colors (SocialSignInButton)
val GoogleDarkContainer = Color(0xFF131314)
val GoogleDarkBorder = Color(0xFF8E918F)
val GoogleDarkLabel = Color(0xFFE3E3E3)

val GoogleLightContainer = Color(0xFFFFFFFF)
val GoogleLightBorder = Color(0xFF747775)
val GoogleLightLabel = Color(0xFF1F1F1F)

val LightIncome = Color(0xFF0B7A4B)
val LightSavings = Color(0xFF08707A)
val LightWarning = Color(0xFF8A5A00)
val LightEmber = Color(0xFF875FFF)
val LightHeroGlow = Color(0x1A875FFF)

data class KabanColors(
    val income: Color,
    val savings: Color,
    val warning: Color,
    val ember: Color,
    val heroGlow: Color
)

val DarkKabanColors = KabanColors(
    income = DarkIncome,
    savings = DarkSavings,
    warning = DarkWarning,
    ember = DarkEmber,
    heroGlow = DarkHeroGlow
)

val LightKabanColors = KabanColors(
    income = LightIncome,
    savings = LightSavings,
    warning = LightWarning,
    ember = LightEmber,
    heroGlow = LightHeroGlow
)

val LocalKabanColors = staticCompositionLocalOf { DarkKabanColors }

val CategoryPalette = listOf(
    Color(0xFFE69F00),
    Color(0xFF56B4E9),
    Color(0xFF009E73),
    Color(0xFFF0E442),
    Color(0xFF0072B2),
    Color(0xFFD55E00),
    Color(0xFFCC79A7),
    Color(0xFF999999),
    Color(0xFF8E7CC3),
    Color(0xFF4DB6AC)
)
