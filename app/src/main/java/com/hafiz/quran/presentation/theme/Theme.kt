package com.hafiz.quran.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Teal,
    onPrimary = TextOnDark,
    primaryContainer = TealDark,
    onPrimaryContainer = TealLight,
    secondary = Gold,
    onSecondary = DarkBackground,
    secondaryContainer = GoldDark,
    onSecondaryContainer = GoldLight,
    tertiary = StatusMemorized,
    background = DarkBackground,
    onBackground = TextOnDark,
    surface = DarkSurface,
    onSurface = TextOnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextOnDarkSecondary,
    outline = DarkSurfaceVariant,
    inverseSurface = LightSurface,
    inverseOnSurface = TextOnLight,
    inversePrimary = TealDark
)

private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = TextOnDark,
    primaryContainer = TealLight,
    onPrimaryContainer = TealDark,
    secondary = Gold,
    onSecondary = TextOnLight,
    secondaryContainer = GoldLight,
    onSecondaryContainer = GoldDark,
    tertiary = StatusMemorized,
    background = LightBackground,
    onBackground = TextOnLight,
    surface = LightSurface,
    onSurface = TextOnLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextOnLightSecondary,
    outline = LightSurfaceVariant,
    inverseSurface = DarkSurface,
    inverseOnSurface = TextOnDark,
    inversePrimary = TealLight
)

@Composable
fun HafizQuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
