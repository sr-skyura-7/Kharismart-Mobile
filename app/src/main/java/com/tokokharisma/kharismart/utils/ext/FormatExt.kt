package com.tokokharisma.kharismart.utils.ext

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indonesiaLocale = Locale("id", "ID")

/**
 * VisualTransformation for currency/number input fields in Kharismart.
 * Automatically inserts Indonesian thousand separators (dots, e.g. 1000000 -> 1.000.000)
 * while preserving clean digit-only underlying state and precise bidirectional cursor offset mapping.
 */
class RupiahAmountVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawText = text.text
        if (rawText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = StringBuilder()
        val dotIndices = mutableListOf<Int>()
        val len = rawText.length
        for (i in 0 until len) {
            formatted.append(rawText[i])
            val remaining = len - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                formatted.append('.')
                dotIndices.add(formatted.length - 1)
            }
        }

        val transformedString = formatted.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val clamped = offset.coerceIn(0, len)
                val dotsBefore = (0 until clamped).count { i ->
                    val remaining = len - 1 - i
                    remaining > 0 && remaining % 3 == 0
                }
                return (clamped + dotsBefore).coerceIn(0, transformedString.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                val clamped = offset.coerceIn(0, transformedString.length)
                val dotsBefore = dotIndices.count { it < clamped }
                return (clamped - dotsBefore).coerceIn(0, len)
            }
        }

        return TransformedText(AnnotatedString(transformedString), offsetMapping)
    }
}

fun Long.toRupiah(): String {
    val formatter = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
        maximumFractionDigits = 0
    }
    return formatter.format(this).replace("Rp", "Rp ")
}

fun Date.toIsoDateString(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", indonesiaLocale)
    return sdf.format(this)
}

fun Date.toHumanReceiptDate(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", indonesiaLocale)
    return sdf.format(this)
}

fun Date.toReceiptDatePrefix(): String {
    val sdf = SimpleDateFormat("yyyyMMdd", indonesiaLocale)
    return sdf.format(this)
}

fun String.toFormattedDate(): String {
    return try {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", indonesiaLocale)
        val date = isoFormat.parse(this) ?: return this
        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale)
        outputFormat.format(date)
    } catch (_: Exception) {
        try {
            val simpleIso = SimpleDateFormat("yyyy-MM-dd", indonesiaLocale)
            val date = simpleIso.parse(this) ?: return this
            SimpleDateFormat("dd MMM yyyy", indonesiaLocale).format(date)
        } catch (_: Exception) {
            this
        }
    }
}
