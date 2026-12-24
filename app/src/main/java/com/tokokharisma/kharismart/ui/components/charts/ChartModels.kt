package com.tokokharisma.kharismart.ui.components.charts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme
import java.util.Locale
import kotlin.math.abs

@Immutable
data class DonutSlice(
    val id: String,
    val label: String,
    val value: Float,
    val color: Color,
    val formattedValue: String = "",
    val subtitle: String = ""
)

@Immutable
data class BarEntry(
    val value: Float,
    val color: Color,
    val seriesLabel: String,
    val formattedValue: String = ""
)

@Immutable
data class BarGroup(
    val id: String,
    val label: String,
    val entries: List<BarEntry>,
    val detailBadge: String = ""
)

@Immutable
data class BarSeriesLegend(
    val label: String,
    val color: Color
)

/**
 * Curated chart slice palette tuned for both light and dark Kharismart surfaces.
 */
object ChartPalette {
    private val LightColors = listOf(
        Color(0xFF0284C7), // Ocean Blue
        Color(0xFF10B981), // Emerald
        Color(0xFFF59E0B), // Amber
        Color(0xFF8B5CF6), // Violet
        Color(0xFFEF4444), // Coral Red
        Color(0xFF64748B)  // Slate ("Lainnya")
    )

    private val DarkColors = listOf(
        Color(0xFF38BDF8), // Luminous Sky
        Color(0xFF34D399), // Emerald 400
        Color(0xFFFBBF24), // Amber 400
        Color(0xFFA78BFA), // Violet 400
        Color(0xFFF87171), // Red 400
        Color(0xFF94A3B8)  // Slate 400 ("Lainnya")
    )

    @Composable
    @ReadOnlyComposable
    fun colors(): List<Color> = if (LocalIsDarkTheme.current) DarkColors else LightColors
}

/**
 * Formats large rupiah amounts into short chart labels (e.g. "1,2 jt", "500 rb", "2,5 M").
 */
fun Long.toCompactRupiah(includePrefix: Boolean = false): String {
    val prefix = if (includePrefix) "Rp " else ""
    val sign = if (this < 0L) "-" else ""
    val absValue = abs(this)
    val localeId = Locale("id", "ID")

    val formatted = when {
        absValue >= 1_000_000_000L -> {
            val valM = absValue / 1_000_000_000.0
            val pattern = if (valM % 1.0 == 0.0) "%.0f M" else "%.1f M"
            String.format(localeId, pattern, valM).replace(",0 ", " ")
        }
        absValue >= 1_000_000L -> {
            val valJt = absValue / 1_000_000.0
            val pattern = if (valJt % 1.0 == 0.0) "%.0f jt" else "%.1f jt"
            String.format(localeId, pattern, valJt).replace(",0 ", " ")
        }
        absValue >= 1_000L -> {
            val valRb = absValue / 1_000.0
            val pattern = if (valRb >= 100.0 || valRb % 1.0 == 0.0) "%.0f rb" else "%.1f rb"
            String.format(localeId, pattern, valRb).replace(",0 ", " ")
        }
        else -> absValue.toString()
    }
    return "$sign$prefix$formatted"
}

/**
 * Formats a short percentage string with Indonesian decimal comma.
 */
fun Float.toCompactPercent(): String {
    return String.format(Locale("id", "ID"), "%.1f%%", this)
}
