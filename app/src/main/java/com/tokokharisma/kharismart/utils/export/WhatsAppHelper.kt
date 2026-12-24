package com.tokokharisma.kharismart.utils.export

import android.content.Context
import android.content.Intent
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.ClosingDifferenceStatus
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

        shareViaWhatsApp(context, message, "Kirim Rincian Piutang")
    }

    fun sendDailyClosingSummary(context: Context, closing: BookClosing, storeName: String = "Toko Kharisma") {
        val isMonthly = closing.periodType == "monthly"
        val title = if (isMonthly) "REKAP TUTUP BUKU BULANAN" else "REKAP TUTUP BUKU HARIAN"
        val periodLine = if (isMonthly) "• Bulan Buku: *${closing.periodDate}*" else "• Tanggal Buku: *${closing.periodDate.toFormattedDate()}*"
        val statusLock = if (closing.isLocked) "🔒 TERKUNCI" else "🔓 DIBUKA ULANG"
        val statusText = when (closing.differenceStatus) {
            ClosingDifferenceStatus.MATCH -> "✅ *SESUAI*"
            ClosingDifferenceStatus.SHORTAGE -> "⚠️ *KURANG ${kotlin.math.abs(closing.cashDifference).toRupiah()}*"
            ClosingDifferenceStatus.SURPLUS -> "ℹ️ *LEBIH ${closing.cashDifference.toRupiah()}*"
        }
        val debitLine = if (closing.debitSales > 0L) "\n• Penjualan Debit: ${closing.debitSales.toRupiah()}" else ""
        val receivablesLine = if (isMonthly) "\n• Total Piutang Beredar: ${closing.receivablesSnapshot.toRupiah()}" else ""
        val priveLine = if (closing.priveTotal > 0L) "\n• Prive (Non-Kas): ${closing.priveTotal.toRupiah()}" else ""
        val notesLine = if (!closing.notes.isNullOrBlank()) "\n\n*Catatan:* ${closing.notes}" else ""
        val reopenedLine = if (!closing.reopenedReason.isNullOrBlank()) "\n*Alasan Buka Kunci:* ${closing.reopenedReason}" else ""

        val message = """
📒 *$title*
*$storeName*

$periodLine
• Status Arsip: $statusLock
• Ditutup Oleh: ${closing.closedByName}
• Waktu Tutup: ${closing.closedAt.toFormattedDate()}
• Total Transaksi: ${closing.transactionCount} transaksi

*Arus Kas Tunai (Laci)*
• Modal Awal: ${closing.openingCash.toRupiah()}
• (+) Penjualan Tunai/DP: ${closing.cashSales.toRupiah()}
• (+) Bayar Utang Tunai: ${closing.cashDebtPayments.toRupiah()}
• (+) Pemasukan Lain: ${closing.incomeTotal.toRupiah()}
• (−) Pengeluaran Kas: ${closing.expenseTotal.toRupiah()}
• (−) Biaya Restok: ${closing.restockTotal.toRupiah()}

*Rekonsiliasi Laci*
• Uang Seharusnya: *${closing.expectedCash.toRupiah()}*
• Uang Fisik Laci: *${closing.actualCash.toRupiah()}*
• Status Selisih: $statusText

*Non-Tunai & Lainnya*
• Penjualan QRIS: ${closing.qrisSales.toRupiah()}
• Bayar Utang QRIS: ${closing.qrisDebtPayments.toRupiah()}$debitLine
• Kasbon/Kredit Baru: ${closing.creditSales.toRupiah()}$receivablesLine$priveLine

*Ringkasan Laba*
• Laba Kotor: ${closing.grossProfit.toRupiah()}
• Laba Bersih: *${closing.netProfit.toRupiah()}*$notesLine$reopenedLine

_Dikirim dari Kharismart POS_
        """.trimIndent()

        shareViaWhatsApp(context, message, "Kirim Rekap Tutup Buku")
    }

    private fun shareViaWhatsApp(context: Context, text: String, chooserTitle: String = "Kirim Pesan") {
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
                    chooserTitle
                )
                context.startActivity(chooserIntent)
            } catch (e: Exception) {
                KharismartNotificationManager.showError("Tidak dapat membuka aplikasi pesan: ${e.message}")
            }
        }
    }
}
