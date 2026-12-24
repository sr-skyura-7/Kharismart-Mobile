package com.tokokharisma.kharismart.utils.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private fun escapeCsv(value: Any?): String {
        if (value == null) return "\"\""
        val str = value.toString()
        return if (str.indexOf('"') >= 0) {
            "\"${str.replace("\"", "\"\"")}\""
        } else {
            "\"$str\""
        }
    }

    private fun appendEscapedCsv(sb: StringBuilder, value: Any?): StringBuilder {
        sb.append('"')
        if (value != null) {
            val str = value.toString()
            if (str.indexOf('"') >= 0) {
                sb.append(str.replace("\"", "\"\""))
            } else {
                sb.append(str)
            }
        }
        sb.append('"')
        return sb
    }

    private fun getExportDir(context: Context): File {
        val dir = File(context.cacheDir, "export")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun buildTransactionsCsv(transactions: List<TransactionRecord>): String {
        val sb = StringBuilder(transactions.size * 128)
        // Write UTF-8 BOM for Excel compatibility
        sb.append("\uFEFF")
        sb.append("No. Struk,Tanggal,Kasir,Metode,Total Tagihan,Nominal Bayar,Kembalian/Sisa,Total Modal,Laba Kotor,Diskon,Catatan,Rincian Barang\n")

        for (tx in transactions) {
            val itemsSummary = if (tx.items.size == 1) {
                val itm = tx.items[0]
                "${itm.productName} (${itm.quantity}x${itm.price})"
            } else {
                tx.items.joinToString(" ; ") { item ->
                    "${item.productName} (${item.quantity}x${item.price})"
                }
            }

            appendEscapedCsv(sb, tx.receiptNo).append(',')
            appendEscapedCsv(sb, tx.date.toFormattedDate()).append(',')
            appendEscapedCsv(sb, tx.cashierName.ifBlank { "Kasir" }).append(',')
            appendEscapedCsv(sb, tx.method.uppercase()).append(',')
            sb.append(tx.total).append(',')
            sb.append(tx.paid).append(',')
            sb.append(if (tx.method.lowercase() == "cash") tx.changeDue else (tx.total - tx.paid)).append(',')
            sb.append(tx.totalCost).append(',')
            sb.append(tx.grossProfit).append(',')
            sb.append(tx.discount).append(',')
            appendEscapedCsv(sb, tx.notes ?: "").append(',')
            appendEscapedCsv(sb, itemsSummary).append('\n')
        }
        return sb.toString()
    }

    fun exportTransactionsToCsv(
        context: Context,
        transactions: List<TransactionRecord>
    ): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(getExportDir(context), "laporan_penjualan_$timeStamp.csv")

        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(buildTransactionsCsv(transactions))
            }
        }
        return file
    }

    fun buildFinanceCsv(finances: List<FinanceRecord>): String {
        val sb = StringBuilder()
        sb.append("\uFEFF")
        sb.append("Tanggal,Tipe,Kategori,Nominal,Catatan\n")

        for (f in finances) {
            val row = listOf(
                escapeCsv(f.date),
                escapeCsv(if (f.type == "income") "PEMASUKAN" else "PENGELUARAN"),
                escapeCsv(f.category),
                escapeCsv(f.amount),
                escapeCsv(f.notes ?: "")
            ).joinToString(",")

            sb.append(row).append("\n")
        }
        return sb.toString()
    }

    fun exportFinanceToCsv(
        context: Context,
        finances: List<FinanceRecord>
    ): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(getExportDir(context), "laporan_buku_kas_$timeStamp.csv")

        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(buildFinanceCsv(finances))
            }
        }
        return file
    }

    fun buildDebtsCsv(debts: List<Debt>): String {
        val sb = StringBuilder()
        sb.append("\uFEFF")
        sb.append("Nama Pelanggan,Asal,Total Tagihan,Terbayar,Sisa Piutang,Status,Jatuh Tempo,Tanggal Dibuat\n")

        for (d in debts) {
            val row = listOf(
                escapeCsv(d.customerName),
                escapeCsv(if (d.isFromPos) "Kasir (POS)" else "Manual"),
                escapeCsv(d.totalAmount),
                escapeCsv(d.paidAmount),
                escapeCsv(d.remainingAmount),
                escapeCsv(if (d.isPaid) "LUNAS" else "BELUM LUNAS"),
                escapeCsv(d.dueDate?.toFormattedDate() ?: "-"),
                escapeCsv(d.createdAt.toFormattedDate())
            ).joinToString(",")

            sb.append(row).append("\n")
        }
        return sb.toString()
    }

    fun exportDebtsToCsv(
        context: Context,
        debts: List<Debt>
    ): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(getExportDir(context), "laporan_buku_piutang_$timeStamp.csv")

        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(buildDebtsCsv(debts))
            }
        }
        return file
    }

    fun buildBookClosingsCsv(closings: List<BookClosing>): String {
        val sb = StringBuilder()
        sb.append("\uFEFF")
        sb.append("Tipe,Periode,Status,Admin Penutup,Waktu Tutup,Jumlah Transaksi,Modal Awal,Penjualan Tunai/DP,Penjualan QRIS,Penjualan Debit,Kasbon Baru,Prive,Bayar Utang Tunai,Bayar Utang QRIS,Pemasukan Lain,Pengeluaran Kas,Biaya Restok,Uang Seharusnya,Uang Fisik,Selisih Kas,Piutang Beredar,Laba Kotor,Laba Bersih,Catatan,Alasan Buka Kunci\n")

        for (c in closings) {
            val row = listOf(
                escapeCsv(if (c.isMonthly) "BULANAN" else "HARIAN"),
                escapeCsv(c.periodDate),
                escapeCsv(if (c.isLocked) "TERKUNCI" else "DIBUKA ULANG"),
                escapeCsv(c.closedByName),
                escapeCsv(c.closedAt.toFormattedDate()),
                c.transactionCount.toString(),
                c.openingCash.toString(),
                c.cashSales.toString(),
                c.qrisSales.toString(),
                c.debitSales.toString(),
                c.creditSales.toString(),
                c.priveTotal.toString(),
                c.cashDebtPayments.toString(),
                c.qrisDebtPayments.toString(),
                c.incomeTotal.toString(),
                c.expenseTotal.toString(),
                c.restockTotal.toString(),
                c.expectedCash.toString(),
                c.actualCash.toString(),
                c.cashDifference.toString(),
                c.receivablesSnapshot.toString(),
                c.grossProfit.toString(),
                c.netProfit.toString(),
                escapeCsv(c.notes ?: ""),
                escapeCsv(c.reopenedReason ?: "")
            ).joinToString(",")
            sb.append(row).append("\n")
        }
        return sb.toString()
    }

    fun exportBookClosingsToCsv(
        context: Context,
        closings: List<BookClosing>
    ): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(getExportDir(context), "laporan_tutup_buku_$timeStamp.csv")

        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(buildBookClosingsCsv(closings))
            }
        }
        return file
    }

    fun shareCsvFile(
        context: Context,
        file: File,
        title: String = "Bagikan Laporan CSV"
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, title))
    }
}
