package com.tokokharisma.kharismart.utils.ext

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indonesiaLocale = Locale("id", "ID")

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
