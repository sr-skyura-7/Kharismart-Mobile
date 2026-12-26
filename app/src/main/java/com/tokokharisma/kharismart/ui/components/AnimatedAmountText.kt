package com.tokokharisma.kharismart.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.tokokharisma.kharismart.ui.theme.TABULAR_NUMS_FEATURE
import com.tokokharisma.kharismart.ui.theme.rememberPrefersReducedMotion
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Menganimasikan nilai numerik Long secara halus menggunakan kurva ease-out cubic
 * (terinspirasi dari `useAnimatedNumber` di AkasaVrata & SkyFlow).
 * Otomatis melompat ke nilai akhir saat reduced motion perangkat aktif.
 */
@Composable
fun rememberAnimatedLong(
    target: Long,
    durationMs: Int = 420,
    disabled: Boolean = false
): Long {
    val reducedMotion = rememberPrefersReducedMotion()
    var display by remember { mutableLongStateOf(target) }

    LaunchedEffect(target, durationMs, disabled, reducedMotion) {
        if (disabled || reducedMotion || durationMs <= 0 || display == target) {
            display = target
            return@LaunchedEffect
        }

        val from = display
        val startNanos = withFrameNanos { it }
        val durationNanos = durationMs * 1_000_000L

        while (true) {
            val nowNanos = withFrameNanos { it }
            val progress = ((nowNanos - startNanos).toFloat() / durationNanos.toFloat()).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress).pow(3)
            display = (from + (target - from) * eased).roundToLong()
            if (progress >= 1f) {
                display = target
                break
            }
        }
    }

    return if (disabled || reducedMotion) target else display
}

/**
 * Teks nominal rupiah beranimasi dengan angka tabular (`tnum`) agar tidak bergeser.
 */
@Composable
fun AnimatedAmountText(
    amount: Long,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    durationMs: Int = 420,
    masked: Boolean = false,
    maskedText: String = "Rp •••••••",
    formatter: (Long) -> String = { it.toRupiah() }
) {
    val animated = rememberAnimatedLong(
        target = amount,
        durationMs = durationMs,
        disabled = masked
    )
    Text(
        text = if (masked) maskedText else formatter(animated),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        style = style.copy(fontFeatureSettings = TABULAR_NUMS_FEATURE),
        maxLines = maxLines,
        overflow = overflow
    )
}
