package com.tokokharisma.kharismart.utils.export

import android.content.Context
import android.content.Intent
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.DebtPayment
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah

object WhatsAppHelper {

    fun sendDebtReminder(context: Context, debt: Debt, payments: List<DebtPayment>) {
        val statusText = if (debt.isPaid) "✅ *LUNAS*" else "⚠️ *BELUM LUNAS*"
        val dueText = if (!debt.dueDate.isNullOrBlank()) "\n• Jatuh Tempo: *${debt.dueDate.toFormattedDate()}*" else ""

        val historyText = if (payments.isNotEmpty()) {
            val list = payments.joinToString("\n") { p ->
                "  - ${p.date.toFormattedDate()}: ${p.amount.toRupiah()} (${p.method.uppercase()})${if (!p.notes.isNullOrBlank()) " - ${p.notes}" else ""}"
            }
            "\n\n*Riwayat Pembayaran:* \n$list"
        } else {
            ""
        }

        val message = """
Halo Kak *${debt.customerName}*,

Berikut adalah rincian catatan kasbon / piutang belanja dari *Toko Kharisma*:
• Status: $statusText
• Total Tagihan: *${debt.totalAmount.toRupiah()}*
• Sudah Dibayar: *${debt.paidAmount.toRupiah()}*
• Sisa Piutang: *${debt.remainingAmount.toRupiah()}*$dueText$historyText

Terima kasih atas kerjasamanya! 🙏
*Toko Kharisma*
        """.trimIndent()

        shareViaWhatsApp(context, message)
    }

    private fun shareViaWhatsApp(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val chooserIntent = Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    },
                    "Kirim Rincian Piutang"
                )
                context.startActivity(chooserIntent)
            } catch (e: Exception) {
                KharismartNotificationManager.showError("Tidak dapat membuka aplikasi pesan: ${e.message}")
            }
        }
    }
}
