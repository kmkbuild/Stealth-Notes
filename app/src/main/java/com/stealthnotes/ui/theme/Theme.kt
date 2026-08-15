package com.stealthnotes.ui.theme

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
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ─────────────────────────────────────────────────────────────────────────────
// LIGHT COLOR SCHEME
// Primary   = Deep trustworthy blue  (#1D4ED8)
// Secondary = Calm teal              (#0F766E)
// Tertiary  = Warm amber             (#B45309)
// ─────────────────────────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary                = LightPrimary,
    onPrimary              = LightOnPrimary,
    primaryContainer       = LightPrimaryContainer,
    onPrimaryContainer     = LightOnPrimaryContainer,

    secondary              = LightSecondary,
    onSecondary            = LightOnSecondary,
    secondaryContainer     = LightSecondaryContainer,
    onSecondaryContainer   = LightOnSecondaryContainer,

    tertiary               = LightTertiary,
    onTertiary             = LightOnTertiary,
    tertiaryContainer      = LightTertiaryContainer,
    onTertiaryContainer    = LightOnTertiaryContainer,

    background             = LightBackground,
    onBackground           = LightOnBackground,

    surface                = LightSurface,
    onSurface              = LightOnSurface,
    surfaceVariant         = LightSurfaceVariant,
    onSurfaceVariant       = LightOnSurfaceVariant,

    error                  = LightError,
    onError                = LightOnError,
    errorContainer         = LightErrorContainer,
    onErrorContainer       = Color(0xFF7F1D1D),

    outline                = LightOutline,
    outlineVariant         = LightOutlineVariant
)

// ─────────────────────────────────────────────────────────────────────────────
// DARK COLOR SCHEME
// Primary   = Calm sky-blue          (#60A5FA)
// Secondary = Teal-400               (#2DD4BF)
// Tertiary  = Amber-400              (#FBBF24)
// ─────────────────────────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary                = DarkPrimary,
    onPrimary              = DarkOnPrimary,
    primaryContainer       = DarkPrimaryContainer,
    onPrimaryContainer     = DarkOnPrimaryContainer,

    secondary              = DarkSecondary,
    onSecondary            = DarkOnSecondary,
    secondaryContainer     = DarkSecondaryContainer,
    onSecondaryContainer   = DarkOnSecondaryContainer,

    tertiary               = DarkTertiary,
    onTertiary             = DarkOnTertiary,
    tertiaryContainer      = DarkTertiaryContainer,
    onTertiaryContainer    = DarkOnTertiaryContainer,

    background             = DarkBackground,
    onBackground           = DarkOnBackground,

    surface                = DarkSurface,
    onSurface              = DarkOnSurface,
    surfaceVariant         = DarkSurfaceVariant,
    onSurfaceVariant       = DarkOnSurfaceVariant,

    error                  = DarkError,
    onError                = DarkOnError,
    errorContainer         = DarkErrorContainer,
    onErrorContainer       = Color(0xFFFECACA),

    outline                = DarkOutline,
    outlineVariant         = DarkOutlineVariant
)

@Composable
fun StealthNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textSizeSetting: Int = 1,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val sizeOffset = when (textSizeSetting) {
        0 -> -2
        2 -> 2
        else -> 0
    }
    
    val dynamicTypography = Typography.copy(
        bodyLarge = Typography.bodyLarge.copy(
            fontSize = (16 + sizeOffset).sp,
            lineHeight = (24 + sizeOffset).sp
        ),
        bodyMedium = Typography.bodyMedium.copy(
            fontSize = (14 + sizeOffset).sp,
            lineHeight = (20 + sizeOffset).sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = dynamicTypography,
        content = content
    )
}
