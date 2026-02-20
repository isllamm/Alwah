package com.hafiz.quran.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ══════════════════════════════════════════════
//           DARK COLOR SCHEME
// ══════════════════════════════════════════════
private val DarkColorScheme = darkColorScheme(
    primary = EmeraldMuted,
    onPrimary = Color.White,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldLight,

    secondary = GoldMuted,
    onSecondary = DarkBackground,
    secondaryContainer = GoldDark.copy(alpha = 0.4f),
    onSecondaryContainer = GoldLight,

    tertiary = StatusMemorized,
    onTertiary = Color.White,
    tertiaryContainer = StatusMemorized.copy(alpha = 0.2f),
    onTertiaryContainer = StatusMemorized,

    error = ErrorRedDark,
    onError = Color.White,
    errorContainer = ErrorRed.copy(alpha = 0.15f),
    onErrorContainer = ErrorRedDark,

    background = DarkBackground,
    onBackground = TextOnDark,
    surface = DarkSurface,
    onSurface = TextOnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextOnDarkSecondary,

    outline = DarkOutline,
    outlineVariant = DarkSurfaceHigh,
    inverseSurface = LightSurface,
    inverseOnSurface = TextOnLight,
    inversePrimary = EmeraldDark,
    scrim = Color.Black
)

// ══════════════════════════════════════════════
//           LIGHT COLOR SCHEME
// ══════════════════════════════════════════════
private val LightColorScheme = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldLight.copy(alpha = 0.2f),
    onPrimaryContainer = EmeraldDark,

    secondary = Gold,
    onSecondary = Color.White,
    secondaryContainer = GoldLight.copy(alpha = 0.5f),
    onSecondaryContainer = GoldDark,

    tertiary = StatusMemorized,
    onTertiary = Color.White,
    tertiaryContainer = StatusMemorized.copy(alpha = 0.12f),
    onTertiaryContainer = StatusMemorized,

    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRed.copy(alpha = 0.08f),
    onErrorContainer = ErrorRed,

    background = LightBackground,
    onBackground = TextOnLight,
    surface = LightSurface,
    onSurface = TextOnLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextOnLightSecondary,

    outline = LightOutline,
    outlineVariant = LightSurfaceHigh,
    inverseSurface = DarkSurface,
    inverseOnSurface = TextOnDark,
    inversePrimary = EmeraldLight,
    scrim = Color.Black
)

// ══════════════════════════════════════════════
//              THEME COMPOSABLE
// ══════════════════════════════════════════════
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
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
