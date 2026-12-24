package com.tokokharisma.kharismart.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Palette Constants
val LightOceanBluePrimary = Color(0xFF0284C7)     // Primary Action (Sky/Ocean Blue)
val LightOceanBlueDark = Color(0xFF0369A1)        // Pressed / Dark Accent
val LightSkyBlueLight = Color(0xFF0EA5E9)         // Secondary Accent
val LightSkyBlueVibrant = Color(0xFF38BDF8)       // Sky 400 - Vibrant radiant sky
val LightSkyBlueSoft = Color(0xFF7DD3FC)          // Sky 300 - Soft crystal azure
val LightSkyBluePale = Color(0xFFBAE6FD)          // Sky 200 - Pale ethereal ice blue
val LightSkyBlueContainer = Color(0xFFE0F2FE)     // Soft Sky Blue Container
val LightSkyBlueWhisper = Color(0xFFF0F9FF)       // Sky 50 - Dewdrop whisper tint
val LightSkyBlueText = Color(0xFF0369A1)          // On Container

val LightBackgroundWhite = Color(0xFFFFFFFF)      // Primary White background
val LightBackgroundOffWhite = Color(0xFFF8FAFC)   // Subtle background contrast
val LightSurfaceWhite = Color(0xFFFFFFFF)         // Cards, Dialogs, Surfaces
val LightSurfaceVariant = Color(0xFFF1F5F9)       // Subtle Surface (Numpad buttons, search fields)

val LightBorderStroke = Color(0xFFE2E8F0)         // Border line
val LightDividerColor = Color(0xFFEEF2F6)

val LightTextPrimary = Color(0xFF0F172A)          // High emphasis text (Slate 900)
val LightTextSecondary = Color(0xFF475569)        // Medium emphasis text (Slate 600 - Inclusive Readability contrast 5.8:1)
val LightTextTertiary = Color(0xFF64748B)         // Subtle/disabled text (Slate 500 - Inclusive Readability contrast 4.6:1)

val LightStatusSafe = Color(0xFF10B981)           // Green - Aman (Safe)
val LightStatusSafeContainer = Color(0xFFD1FAE5)
val LightStatusSafeText = Color(0xFF065F46)       // Emerald 800 - High contrast text on container (6.2:1)
val LightStatusWarning = Color(0xFFF59E0B)        // Yellow/Amber - Menipis (Running Low)
val LightStatusWarningContainer = Color(0xFFFEF3C7)
val LightStatusWarningText = Color(0xFF92400E)    // Amber 800 - High contrast text on container (6.1:1)
val LightStatusDanger = Color(0xFFEF4444)         // Red - Habis (Out of Stock)
val LightStatusDangerContainer = Color(0xFFFEE2E2)
val LightStatusDangerText = Color(0xFF991B1B)     // Red 800 - High contrast text on container (6.3:1)

val LightPriveCapsuleBg = Color(0xFFF3E8FF)       // Soft purple/lavender container in light mode
val LightPriveCapsuleText = Color(0xFF6D28D9)     // Deep purple text in light mode (contrast 6.1:1)

// Dark Palette Constants (Sophisticated Midnight & Deep Ocean Slate)
val DarkOceanBluePrimary = Color(0xFF38BDF8)      // Radiant luminous sky blue on dark surfaces
val DarkOceanBlueDark = Color(0xFF0284C7)         // Deep sky blue
val DarkSkyBlueLight = Color(0xFF0EA5E9)
val DarkSkyBlueVibrant = Color(0xFF7DD3FC)
val DarkSkyBlueSoft = Color(0xFFBAE6FD)
val DarkSkyBluePale = Color(0xFFE0F2FE)
val DarkSkyBlueContainer = Color(0xFF0C4A6E)      // Deep dark cyan/sky container
val DarkSkyBlueWhisper = Color(0xFF082F49)        // Midnight whisper tint
val DarkSkyBlueText = Color(0xFFBAE6FD)           // On dark container

val DarkBackgroundWhite = Color(0xFF0F172A)       // Midnight Slate 900
val DarkBackgroundOffWhite = Color(0xFF090D1A)    // Deeper Slate 950
val DarkSurfaceWhite = Color(0xFF1E293B)          // Slate 800 - Cards, Dialogs, elevated
val DarkSurfaceVariant = Color(0xFF334155)        // Slate 700 - Buttons, inputs, search fields

val DarkBorderStroke = Color(0xFF334155)          // Slate 700
val DarkDividerColor = Color(0xFF1E293B)          // Slate 800

val DarkTextPrimary = Color(0xFFF8FAFC)           // Slate 50
val DarkTextSecondary = Color(0xFFCBD5E1)         // Slate 300 - Inclusive Readability contrast 8.2:1 on dark cards
val DarkTextTertiary = Color(0xFF94A3B8)          // Slate 400 - Inclusive Readability contrast 4.8:1

val DarkStatusSafe = Color(0xFF34D399)            // Emerald 400
val DarkStatusSafeContainer = Color(0xFF064E3B)   // Emerald 900
val DarkStatusSafeText = Color(0xFF6EE7B7)        // Emerald 300 - High contrast text on dark container (6.5:1)
val DarkStatusWarning = Color(0xFFFBBF24)         // Amber 400
val DarkStatusWarningContainer = Color(0xFF78350F)// Amber 900
val DarkStatusWarningText = Color(0xFFFDE68A)     // Amber 200 - High contrast text on dark container (7.2:1)
val DarkStatusDanger = Color(0xFFF87171)          // Red 400
val DarkStatusDangerContainer = Color(0xFF7F1D1D) // Red 900
val DarkStatusDangerText = Color(0xFFFCA5A5)      // Red 300 - High contrast text on dark container (6.4:1)

val DarkPriveCapsuleBg = Color(0xFF4C1D95).copy(alpha = 0.40f) // Deep purple container in dark mode
val DarkPriveCapsuleText = Color(0xFFDDD6FE)                    // Radiant lavender text in dark mode (contrast 8.5:1)

// Dynamic Theme-Aware Properties
val OceanBluePrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkOceanBluePrimary else LightOceanBluePrimary

val OceanBlueDark: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkOceanBlueDark else LightOceanBlueDark

val SkyBlueLight: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueLight else LightSkyBlueLight

val SkyBlueVibrant: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueVibrant else LightSkyBlueVibrant

val SkyBlueSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueSoft else LightSkyBlueSoft

val SkyBluePale: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBluePale else LightSkyBluePale

val SkyBlueContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueContainer else LightSkyBlueContainer

val SkyBlueWhisper: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueWhisper else LightSkyBlueWhisper

val SkyBlueText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSkyBlueText else LightSkyBlueText

val BackgroundWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkBackgroundWhite else LightBackgroundWhite

val BackgroundOffWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkBackgroundOffWhite else LightBackgroundOffWhite

val SurfaceWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSurfaceWhite else LightSurfaceWhite

val SurfaceVariant: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkSurfaceVariant else LightSurfaceVariant

val BorderStroke: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkBorderStroke else LightBorderStroke

val DividerColor: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkDividerColor else LightDividerColor

val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkTextPrimary else LightTextPrimary

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkTextSecondary else LightTextSecondary

val TextTertiary: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkTextTertiary else LightTextTertiary

val StatusSafe: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusSafe else LightStatusSafe

val StatusSafeContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusSafeContainer else LightStatusSafeContainer

val StatusSafeText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusSafeText else LightStatusSafeText

val StatusWarning: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusWarning else LightStatusWarning

val StatusWarningContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusWarningContainer else LightStatusWarningContainer

val StatusWarningText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusWarningText else LightStatusWarningText

val StatusDanger: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusDanger else LightStatusDanger

val StatusDangerContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusDangerContainer else LightStatusDangerContainer

val StatusDangerText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkStatusDangerText else LightStatusDangerText

val PriveCapsuleBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkPriveCapsuleBg else LightPriveCapsuleBg

val PriveCapsuleText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalIsDarkTheme.current) DarkPriveCapsuleText else LightPriveCapsuleText

/**
 * Creates a smooth, luminous vertical gradient.
 * In Light Mode: deep ocean blue down into pure white.
 * In Dark Mode: luminous cyan/azure down into deep midnight slate.
 */
@Composable
fun oceanicToWhiteGradient(): Brush {
    val isDark = LocalIsDarkTheme.current
    return if (isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF0369A1),
                0.20f to Color(0xFF075985),
                0.45f to Color(0xFF0C4A6E),
                0.70f to Color(0xFF0F172A),
                1.00f to Color(0xFF0F172A)
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to LightOceanBlueDark,
                0.18f to LightOceanBluePrimary,
                0.38f to LightSkyBlueLight,
                0.54f to LightSkyBlueVibrant,
                0.68f to LightSkyBlueSoft,
                0.80f to LightSkyBluePale,
                0.90f to LightSkyBlueContainer,
                0.96f to LightSkyBlueWhisper,
                1.00f to LightBackgroundWhite
            )
        )
    }
}
