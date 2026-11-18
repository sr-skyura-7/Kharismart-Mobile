package com.tokokharisma.kharismart.utils.camera

import com.google.mlkit.vision.barcode.common.Barcode

/**
 * Barcode integrity, length, and checksum validator.
 *
 * Excludes Code 39 because Code 39 has no mandatory checksum and causes ML Kit
 * to misread small printed text, ingredients, dates, or product typography as barcodes.
 * Only validates formats with robust checksums (EAN-13, EAN-8, UPC-A, UPC-E, Code 128)
 * or 2D error correction (QR Code).
 */
object BarcodeValidator {

    /**
     * Allowed barcode formats for retail inventory and POS operations.
     * FORMAT_CODE_39 is intentionally omitted.
     */
    val ALLOWED_FORMATS: Set<Int> = setOf(
        Barcode.FORMAT_EAN_13,
        Barcode.FORMAT_EAN_8,
        Barcode.FORMAT_UPC_A,
        Barcode.FORMAT_UPC_E,
        Barcode.FORMAT_CODE_128,
        Barcode.FORMAT_QR_CODE
    )

    /**
     * Validates whether a barcode candidate has a permissible format, valid length,
     * printable character set, and passes its specification checksum.
     */
    fun isValidBarcode(raw: String?, format: Int): Boolean {
        if (raw.isNullOrBlank()) return false
        val trimmed = raw.trim()

        // Optical noise filter: barcodes shorter than 3 characters are optical artifacts
        if (trimmed.length < 3) return false

        // Unsafe format rejection (e.g. Code 39)
        if (format !in ALLOWED_FORMATS) return false

        return when (format) {
            Barcode.FORMAT_EAN_13 -> isValidEan13(trimmed)
            Barcode.FORMAT_EAN_8 -> isValidEan8(trimmed)
            Barcode.FORMAT_UPC_A -> isValidUpcA(trimmed)
            Barcode.FORMAT_UPC_E -> isValidUpcE(trimmed)
            Barcode.FORMAT_CODE_128 -> isValidCode128(trimmed)
            Barcode.FORMAT_QR_CODE -> isValidQrCode(trimmed)
            else -> false
        }
    }

    /**
     * EAN-13: exactly 13 decimal digits, verified by GS1 Modulo-10 checksum.
     */
    fun isValidEan13(code: String): Boolean {
        if (code.length != 13 || !code.all { it.isDigit() }) return false
        return validateMod10Checksum(code, weightEvenIndex = 1, weightOddIndex = 3)
    }

    /**
     * EAN-8: exactly 8 decimal digits, verified by GS1 Modulo-10 checksum.
     */
    fun isValidEan8(code: String): Boolean {
        if (code.length != 8 || !code.all { it.isDigit() }) return false
        return validateMod10Checksum(code, weightEvenIndex = 3, weightOddIndex = 1)
    }

    /**
     * UPC-A: exactly 12 decimal digits, verified by GS1 Modulo-10 checksum.
     */
    fun isValidUpcA(code: String): Boolean {
        if (code.length != 12 || !code.all { it.isDigit() }) return false
        return validateMod10Checksum(code, weightEvenIndex = 3, weightOddIndex = 1)
    }

    /**
     * UPC-E: 6 to 8 decimal digits.
     */
    fun isValidUpcE(code: String): Boolean {
        return (code.length in 6..8) && code.all { it.isDigit() }
    }

    /**
     * Code 128: minimum 3 characters, all characters must be printable ASCII (32..126).
     */
    fun isValidCode128(code: String): Boolean {
        if (code.length < 3) return false
        return code.all { it.code in 32..126 }
    }

    /**
     * QR Code: non-empty string.
     */
    fun isValidQrCode(code: String): Boolean {
        return code.isNotEmpty()
    }

    /**
     * Standard Modulo 10 checksum verification (GS1 standard algorithm).
     * Alternating weights are applied to data digits (0-based indices 0 until length - 1),
     * and the check digit (final character) must match `(10 - (sum % 10)) % 10`.
     */
    fun validateMod10Checksum(digits: String, weightEvenIndex: Int, weightOddIndex: Int): Boolean {
        if (digits.length < 2) return false
        val checkDigit = digits.last().digitToIntOrNull() ?: return false
        val dataDigits = digits.substring(0, digits.length - 1)

        var sum = 0
        for (i in dataDigits.indices) {
            val digit = dataDigits[i].digitToIntOrNull() ?: return false
            val weight = if (i % 2 == 0) weightEvenIndex else weightOddIndex
            sum += digit * weight
        }

        val calculatedCheckDigit = (10 - (sum % 10)) % 10
        return calculatedCheckDigit == checkDigit
    }
}
