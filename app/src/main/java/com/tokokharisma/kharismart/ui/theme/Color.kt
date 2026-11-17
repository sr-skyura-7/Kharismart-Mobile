package com.tokokharisma.kharismart.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val OceanBluePrimary = Color(0xFF0284C7)     // Primary Action (Sky/Ocean Blue)
val OceanBlueDark = Color(0xFF0369A1)        // Pressed / Dark Accent
val SkyBlueLight = Color(0xFF0EA5E9)         // Secondary Accent
val SkyBlueVibrant = Color(0xFF38BDF8)       // Sky 400 - Vibrant radiant sky
val SkyBlueSoft = Color(0xFF7DD3FC)          // Sky 300 - Soft crystal azure
val SkyBluePale = Color(0xFFBAE6FD)          // Sky 200 - Pale ethereal ice blue
val SkyBlueContainer = Color(0xFFE0F2FE)     // Soft Sky Blue Container
val SkyBlueWhisper = Color(0xFFF0F9FF)       // Sky 50 - Dewdrop whisper tint
val SkyBlueText = Color(0xFF0369A1)          // On Container

val BackgroundWhite = Color(0xFFFFFFFF)      // Primary White background
val BackgroundOffWhite = Color(0xFFF8FAFC)   // Subtle background contrast
val SurfaceWhite = Color(0xFFFFFFFF)         // Cards, Dialogs, Surfaces
val SurfaceVariant = Color(0xFFF1F5F9)       // Subtle Surface (Numpad buttons, search fields)

val BorderStroke = Color(0xFFE2E8F0)         // Border line
val DividerColor = Color(0xFFEEF2F6)

val TextPrimary = Color(0xFF0F172A)          // High emphasis text
val TextSecondary = Color(0xFF64748B)        // Medium emphasis text
val TextTertiary = Color(0xFF94A3B8)         // Disabled / subtle text

// Stock Status Pills & Semantic Colors
val StatusSafe = Color(0xFF10B981)           // Green - Aman (Safe)
val StatusSafeContainer = Color(0xFFD1FAE5)
val StatusWarning = Color(0xFFF59E0B)        // Yellow/Amber - Menipis (Running Low)
val StatusWarningContainer = Color(0xFFFEF3C7)
val StatusDanger = Color(0xFFEF4444)         // Red - Habis (Out of Stock)
val StatusDangerContainer = Color(0xFFFEE2E2)

/**
 * Creates a smooth, luminous vertical gradient from deep ocean blue to pure white.
 * Uses perceptual chromatic intermediate stops (Sky 700 -> Sky 600 -> Sky 500 -> Sky 400 ->
 * Sky 300 -> Sky 200 -> Sky 100 -> Sky 50 -> White) to eliminate the gray "dead zone"
 * commonly seen in linear sRGB interpolation, resulting in a seamless, magical dissolve into white.
 */
fun oceanicToWhiteGradient(): Brush {
    return Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to OceanBlueDark,
            0.18f to OceanBluePrimary,
            0.38f to SkyBlueLight,
            0.54f to SkyBlueVibrant,
            0.68f to SkyBlueSoft,
            0.80f to SkyBluePale,
            0.90f to SkyBlueContainer,
            0.96f to SkyBlueWhisper,
            1.00f to BackgroundWhite
        )
    )
}
