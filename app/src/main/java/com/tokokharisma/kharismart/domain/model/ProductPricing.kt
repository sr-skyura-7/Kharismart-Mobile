package com.tokokharisma.kharismart.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ProductUnit(
    val unitId: Long = 0,
    val productId: Long = 0,
    val unitName: String,
    val conversionQty: Int, // number of base units per this unit (> 1)
    val sellingPrice: Long,
    val costPrice: Long? = null, // optional override; null = product.costPrice * conversionQty
    val barcode: String? = null
)

data class ProductPriceTier(
    val tierId: Long = 0,
    val productId: Long = 0,
    val minQty: Int, // minimum quantity in base unit
    val unitPrice: Long // price per base unit
)

enum class ExpiryStatus(val label: String) {
    SAFE("Aman"),
    EXPIRING_SOON("Segera Exp"),
    EXPIRED("Kedaluwarsa")
}

data class ProductBatch(
    val batchId: Long = 0,
    val productId: Long,
    val productName: String = "",
    val baseUnit: String = "pcs",
    val remainingQty: Int,
    val expiryDate: String, // YYYY-MM-DD
    val receivedAt: String,
    val notes: String? = null
) {
    fun daysUntilExpiry(todayDateStr: String = defaultTodayDate()): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val today = sdf.parse(todayDateStr) ?: return Long.MAX_VALUE
            val exp = sdf.parse(expiryDate.take(10)) ?: return Long.MAX_VALUE
            TimeUnit.MILLISECONDS.toDays(exp.time - today.time)
        } catch (_: Exception) {
            Long.MAX_VALUE
        }
    }

    fun status(warningDays: Int = 30, todayDateStr: String = defaultTodayDate()): ExpiryStatus {
        val days = daysUntilExpiry(todayDateStr)
        return when {
            days < 0 -> ExpiryStatus.EXPIRED
            days <= warningDays -> ExpiryStatus.EXPIRING_SOON
            else -> ExpiryStatus.SAFE
        }
    }

    companion object {
        fun defaultTodayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
