package com.tokokharisma.kharismart.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalIsDarkTheme = compositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = LightOceanBluePrimary,
    onPrimary = LightBackgroundWhite,
    primaryContainer = LightSkyBlueContainer,
    onPrimaryContainer = LightSkyBlueText,

    secondary = LightSkyBlueLight,
    onSecondary = LightBackgroundWhite,
    secondaryContainer = LightSkyBlueContainer,
    onSecondaryContainer = LightSkyBlueText,

    tertiary = LightOceanBlueDark,
    onTertiary = LightBackgroundWhite,

    background = LightBackgroundWhite,
    onBackground = LightTextPrimary,

    surface = LightSurfaceWhite,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,

    outline = LightBorderStroke,
    outlineVariant = LightDividerColor,

    error = LightStatusDanger,
    onError = LightBackgroundWhite,
    errorContainer = LightStatusDangerContainer,
    onErrorContainer = LightStatusDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkOceanBluePrimary,
    onPrimary = DarkBackgroundWhite,
    primaryContainer = DarkSkyBlueContainer,
    onPrimaryContainer = DarkSkyBlueText,

    secondary = DarkSkyBlueLight,
    onSecondary = DarkBackgroundWhite,
    secondaryContainer = DarkSkyBlueContainer,
    onSecondaryContainer = DarkSkyBlueText,

    tertiary = DarkOceanBlueDark,
    onTertiary = DarkBackgroundWhite,

    background = DarkBackgroundWhite,
    onBackground = DarkTextPrimary,

    surface = DarkSurfaceWhite,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    outline = DarkBorderStroke,
    outlineVariant = DarkDividerColor,

    error = DarkStatusDanger,
    onError = DarkBackgroundWhite,
    errorContainer = DarkStatusDangerContainer,
    onErrorContainer = DarkStatusDanger
)

@Composable
fun KharismartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val statusBarColor = if (darkTheme) DarkBackgroundWhite.toArgb() else LightBackgroundWhite.toArgb()
                val navBarColor = if (darkTheme) DarkBackgroundWhite.toArgb() else LightBackgroundWhite.toArgb()
                window.setBackgroundDrawable(ColorDrawable(statusBarColor))
                window.statusBarColor = statusBarColor
                window.navigationBarColor = navBarColor
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
