package com.tokokharisma.kharismart.ui.theme

import androidx.compose.runtime.compositionLocalOf
import kotlin.math.roundToInt

/**
 * Konfigurasi terpusat untuk skala huruf dan kerapatan UI Kharismart.
 *
 * - Rentang pilihan pengguna: 80% (0.80f) hingga 135% (1.35f) dengan langkah 5%.
 * - Batas aman gabungan (skala sistem Android × skala aplikasi): 80%–150%
 *   agar komponen navigasi dan dialog tidak terpotong di perangkat dengan font sistem besar.
 */
object AppScaleConfig {
    const val MIN_FONT_SCALE = 0.80f
    const val MAX_FONT_SCALE = 1.35f
    const val DEFAULT_FONT_SCALE = 1.00f
    const val FONT_SCALE_STEP = 0.05f
    const val FONT_SCALE_SLIDER_STEPS = 10 // 0.80, 0.85, ..., 1.35 (12 titik, 10 intermediate)

    const val MIN_EFFECTIVE_FONT_SCALE = 0.80f
    const val MAX_EFFECTIVE_FONT_SCALE = 1.50f

    fun clampFontScaleMultiplier(scale: Float): Float {
        if (!scale.isFinite()) return DEFAULT_FONT_SCALE
        val stepped = (scale / FONT_SCALE_STEP).roundToInt() * FONT_SCALE_STEP
        return stepped.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    }

    fun clampEffectiveFontScale(systemFontScale: Float, appMultiplier: Float): Float {
        val safeSystem = if (systemFontScale.isFinite() && systemFontScale > 0f) systemFontScale else 1.0f
        val safeApp = clampFontScaleMultiplier(appMultiplier)
        return (safeSystem * safeApp).coerceIn(MIN_EFFECTIVE_FONT_SCALE, MAX_EFFECTIVE_FONT_SCALE)
    }

    fun isEffectiveScaleClamped(systemFontScale: Float, appMultiplier: Float): Boolean {
        val safeSystem = if (systemFontScale.isFinite() && systemFontScale > 0f) systemFontScale else 1.0f
        val safeApp = clampFontScaleMultiplier(appMultiplier)
        val raw = safeSystem * safeApp
        return raw < MIN_EFFECTIVE_FONT_SCALE - 0.001f || raw > MAX_EFFECTIVE_FONT_SCALE + 0.001f
    }

    fun scalePresets(): List<FontScalePreset> = listOf(
        FontScalePreset(label = "Kecil", scale = 0.85f),
        FontScalePreset(label = "Normal", scale = 1.00f),
        FontScalePreset(label = "Besar", scale = 1.15f),
        FontScalePreset(label = "Ekstra", scale = 1.30f)
    )

    fun categoryLabelFor(scale: Float): String = when {
        scale <= 0.90f -> "Ringkas"
        scale <= 1.05f -> "Standar"
        scale <= 1.20f -> "Besar"
        else -> "Sangat Besar"
    }
}

data class FontScalePreset(
    val label: String,
    val scale: Float
)

/**
 * Mode kerapatan UI untuk mengatur proporsi padding/jarak/ukuran sentuh
 * secara terpisah dari ukuran huruf.
 */
enum class DisplayDensityMode(
    val key: String,
    val label: String,
    val description: String,
    val spacingFactor: Float,
    val componentScale: Float
) {
    COMPACT(
        key = "COMPACT",
        label = "Ringkas",
        description = "Lebih banyak data di layar",
        spacingFactor = 0.88f,
        componentScale = 0.94f
    ),
    STANDARD(
        key = "STANDARD",
        label = "Standar",
        description = "Proporsi seimbang bawaan",
        spacingFactor = 1.00f,
        componentScale = 1.00f
    ),
    COMFORTABLE(
        key = "COMFORTABLE",
        label = "Nyaman",
        description = "Target sentuh lebih lega",
        spacingFactor = 1.12f,
        componentScale = 1.06f
    );

    companion object {
        fun fromKey(raw: String?): DisplayDensityMode {
            return entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: STANDARD
        }
    }
}

val LocalAppFontScaleMultiplier = compositionLocalOf { AppScaleConfig.DEFAULT_FONT_SCALE }
val LocalEffectiveFontScale = compositionLocalOf { AppScaleConfig.DEFAULT_FONT_SCALE }
val LocalDisplayDensityMode = compositionLocalOf { DisplayDensityMode.STANDARD }
val LocalHideSensitiveAmounts = compositionLocalOf { false }
