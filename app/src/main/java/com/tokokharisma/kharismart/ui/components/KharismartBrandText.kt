package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.R
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.TextPrimary

/**
 * Dedicated serif font for "mart" to guarantee identical italic serif
 * styling across all Android OEM devices, ROMs, and screen environments.
 */
val BrandSerifFontFamily = FontFamily(
    Font(resId = R.font.pt_serif_bold_italic, weight = FontWeight.Bold, style = FontStyle.Italic),
    Font(resId = R.font.pt_serif_bold_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
    Font(resId = R.font.pt_serif_bold_italic, weight = FontWeight.Bold, style = FontStyle.Normal),
    Font(resId = R.font.pt_serif_bold_italic, weight = FontWeight.Normal, style = FontStyle.Normal)
)

/**
 * Minimalist, aesthetic, 2-character brand logotype for "Kharismart".
 * Contrasts "kharis" (modern clean sans-serif: proporsional, tegas, rapi)
 * and "mart" (dynamic stylized italic serif: PT Serif Bold Italic)
 * inspired by the Alfamart 2-word logotype design.
 */
@Composable
fun KharismartBrandText(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 28.sp,
    textColor: Color = TextPrimary,
    accentColor: Color = OceanBluePrimary,
    capitalize: Boolean = true
) {
    val kharisText = if (capitalize) "Kharis" else "kharis"
    val martText = "mart"
    // Optical size compensation for PT Serif Bold Italic:
    // Serif italic has a naturally smaller x-height (~46% em) than Roboto Sans-Serif (~53% em)
    // and narrower stroke weight. Scaling by 1.18x balances the optical weight and height
    // so "mart" aligns cleanly with "kharis".
    val martFontSize = (fontSize.value * 1.18f).sp

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // First word: "Kharis" - Versi font sebelumnya (Sans-Serif Bold bersih & proporsional, tidak terlalu tebal)
        Text(
            text = kharisText,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = textColor,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.alignByBaseline()
        )

        // Second word: "mart" - Stylized, dynamic italic serif (PT Serif Bold Italic)
        Text(
            text = martText,
            fontSize = martFontSize,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontFamily = BrandSerifFontFamily,
            color = accentColor,
            letterSpacing = 0.5.sp,
            modifier = Modifier.alignByBaseline()
        )
    }
}
