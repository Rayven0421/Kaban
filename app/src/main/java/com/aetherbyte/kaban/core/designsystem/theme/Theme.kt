package com.aetherbyte.kaban.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.aetherbyte.kaban.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    background = DarkBackground,
    surface = DarkSurface,
    surfaceContainerHigh = DarkSurfaceRaised,
    outlineVariant = DarkOutline,
    outline = DarkOutlineStrong,
    onSurface = DarkOnSurface,
    onBackground = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceMuted,
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    error = DarkError,
    onError = DarkOnError
)

private val LightColorScheme = lightColorScheme(
    background = LightBackground,
    surface = LightSurface,
    surfaceContainerHigh = LightSurfaceRaised,
    outlineVariant = LightOutline,
    outline = LightOutlineStrong,
    onSurface = LightOnSurface,
    onBackground = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceMuted,
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    error = LightError,
    onError = LightOnError
)

@Composable
fun KabanTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkKabanColors else LightKabanColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalKabanColors provides extendedColors,
        LocalKabanSpacing provides KabanSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KabanTypography,
            shapes = KabanShapes,
            content = content
        )
    }
}

object KabanTheme {
    val colors: KabanColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKabanColors.current

    val spacing: KabanSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalKabanSpacing.current
}
