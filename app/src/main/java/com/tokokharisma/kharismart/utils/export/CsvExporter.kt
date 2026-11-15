package com.tokokharisma.kharismart.utils.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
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
        val str = value.toString().replace("\"", "\"\"")
        return "\"$str\""
    }

    private fun getExportDir(context: Context): File {
        val dir = File(context.cacheDir, "export")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun buildTransactionsCsv(transactions: List<TransactionRecord>): String {
        val sb = StringBuilder()
        // Write UTF-8 BOM for Excel compatibility
        sb.append("\uFEFF")
        sb.append("No. Struk,Tanggal,Kasir,Metode,Total Tagihan,Nominal Bayar,Kembalian/Sisa,Total Modal,Laba Kotor,Diskon,Catatan,Rincian Barang\n")

        for (tx in transactions) {
            val itemsSummary = tx.items.joinToString(" ; ") { item ->
                "${item.productName} (${item.quantity}x${item.price})"
            }

            val row = listOf(
                escapeCsv(tx.receiptNo),
                escapeCsv(tx.date.toFormattedDate()),
                escapeCsv(tx.cashierName.ifBlank { "Kasir" }),
                escapeCsv(tx.method.uppercase()),
                escapeCsv(tx.total),
                escapeCsv(tx.paid),
                escapeCsv(if (tx.method.lowercase() == "cash") tx.changeDue else (tx.total - tx.paid)),
                escapeCsv(tx.totalCost),
                escapeCsv(tx.grossProfit),
                escapeCsv(tx.discount),
                escapeCsv(tx.notes ?: ""),
                escapeCsv(itemsSummary)
            ).joinToString(",")

            sb.append(row).append("\n")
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
