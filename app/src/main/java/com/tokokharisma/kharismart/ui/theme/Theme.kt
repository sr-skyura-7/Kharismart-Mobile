package com.tokokharisma.kharismart.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = OceanBluePrimary,
    onPrimary = BackgroundWhite,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = SkyBlueText,

    secondary = SkyBlueLight,
    onSecondary = BackgroundWhite,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = SkyBlueText,

    tertiary = OceanBlueDark,
    onTertiary = BackgroundWhite,

    background = BackgroundWhite,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,

    outline = BorderStroke,
    outlineVariant = DividerColor,

    error = StatusDanger,
    onError = BackgroundWhite,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

@Composable
fun KharismartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Kharismart UI Guidelines dictate a clean white & sky blue aesthetic for POS clarity
    val colorScheme = LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = BackgroundWhite.toArgb()
                window.navigationBarColor = BackgroundWhite.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
