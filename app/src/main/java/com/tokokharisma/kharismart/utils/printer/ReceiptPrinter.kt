package com.tokokharisma.kharismart.utils.printer

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah

object ReceiptPrinter {

    /**
     * Prints the receipt using Android's native PrintManager and an off-screen WebView.
     * This opens the system print dialog where the user can choose a physical thermal printer
     * or save as a PDF document locally.
     */
    fun printReceipt(
        context: Context,
        transaction: TransactionRecord,
        isReprint: Boolean = false,
        storeName: String = "TOKO KHARISMA",
        storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
        footerText: String = "Terima kasih atas kunjungan Anda"
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            KharismartNotificationManager.showError("Layanan cetak tidak didukung di perangkat ini")
            return
        }

        Handler(Looper.getMainLooper()).post {
            try {
                val htmlContent = generateReceiptHtml(
                    transaction = transaction,
                    isReprint = isReprint,
                    storeName = storeName,
                    storeAddress = storeAddress,
                    footerText = footerText
                )

                val webView = WebView(context.applicationContext)
                webView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        val jobName = "Struk_${transaction.receiptNo}"
                        val printAdapter = webView.createPrintDocumentAdapter(jobName)

                        val printAttributes = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(PrintAttributes.Resolution("thermal_print", "Thermal", 203, 203))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()

                        printManager.print(jobName, printAdapter, printAttributes)
                    }
                }

                webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            } catch (e: Exception) {
                KharismartNotificationManager.showError("Gagal memulai pencetakan: ${e.message}")
            }
        }
    }

    /**
     * Shares receipt as monospaced plain text to WhatsApp, Telegram, Notes, etc.
     */
    fun shareReceiptText(
        context: Context,
        transaction: TransactionRecord,
        isReprint: Boolean = false,
        storeName: String = "TOKO KHARISMA",
        storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
        footerText: String = "Terima kasih atas kunjungan Anda"
    ) {
        val text = generateReceiptPlainText(
            transaction = transaction,
            isReprint = isReprint,
            storeName = storeName,
            storeAddress = storeAddress,
            footerText = footerText
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Struk Belanja - ${transaction.receiptNo}")
            putExtra(Intent.EXTRA_TEXT, text)
        }

        context.startActivity(Intent.createChooser(intent, "Bagikan Struk Belanja"))
    }

    /**
     * Generates a clean, monospaced thermal receipt HTML layout.
     */
    fun generateReceiptHtml(
        transaction: TransactionRecord,
        isReprint: Boolean = false,
        storeName: String = "TOKO KHARISMA",
        storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
        footerText: String = "Terima kasih atas kunjungan Anda"
    ): String {
        val methodLabel = when (transaction.method.lowercase()) {
            "cash" -> "TUNAI"
            "debit" -> "DEBIT"
            "qris" -> "QRIS"
            "credit", "debt" -> "KREDIT / HUTANG"
            "prive" -> "PRIVE / KONSUMSI PRIBADI"
            else -> transaction.method.uppercase()
        }

        val itemsHtml = buildString {
            for (item in transaction.items) {
                append(
                    """
                    <tr>
                        <td colspan="2" style="padding-top: 4px; font-weight: bold;">${item.productName}</td>
                    </tr>
                    <tr>
                        <td style="color: #444;">${item.quantity} x ${item.price.toRupiah()}</td>
                        <td style="text-align: right; font-weight: bold;">${item.subtotal.toRupiah()}</td>
                    </tr>
                    """.trimIndent()
                )
            }
        }

        val reprintBanner = if (isReprint) {
            """
            <div style="border: 1px dashed #d32f2f; background-color: #ffebee; color: #d32f2f; text-align: center; padding: 4px; font-weight: bold; margin-bottom: 8px; font-size: 11px;">
                *** SALINAN STRUK / REPRINT ***
            </div>
            """.trimIndent()
        } else ""

        val discountRow = if (transaction.discount > 0) {
            """
            <tr>
                <td>Diskon:</td>
                <td style="text-align: right; color: #d32f2f;">- ${transaction.discount.toRupiah()}</td>
            </tr>
            """.trimIndent()
        } else ""

        val paymentDetails = when (transaction.method.lowercase()) {
            "cash" -> """
                <tr>
                    <td>Kembalian:</td>
                    <td style="text-align: right; font-weight: bold;">${transaction.changeDue.toRupiah()}</td>
                </tr>
            """.trimIndent()
            "credit", "debt" -> {
                val remaining = transaction.total - transaction.paid
                """
                <tr>
                    <td style="color: #d32f2f; font-weight: bold;">Sisa Hutang:</td>
                    <td style="text-align: right; color: #d32f2f; font-weight: bold;">${remaining.toRupiah()}</td>
                </tr>
                """.trimIndent()
            }
            "prive" -> """
                <tr>
                    <td style="color: #6750A4; font-weight: bold;">Status:</td>
                    <td style="text-align: right; color: #6750A4; font-weight: bold;">PRIVE (Non-Kas)</td>
                </tr>
                <tr>
                    <td style="color: #666;">Modal (HPP):</td>
                    <td style="text-align: right; color: #666; font-weight: bold;">${transaction.totalCost.toRupiah()}</td>
                </tr>
            """.trimIndent()
            else -> ""
        }

        val notesSection = if (!transaction.notes.isNullOrBlank()) {
            """
            <div style="margin-top: 6px; font-style: italic; font-size: 11px; color: #555; text-align: center;">
                Catatan: ${transaction.notes}
            </div>
            """.trimIndent()
        } else ""

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body {
                    font-family: 'Courier New', Courier, monospace;
                    font-size: 12px;
                    color: #000;
                    margin: 0;
                    padding: 8px;
                    background-color: #fff;
                    width: 100%;
                    max-width: 380px;
                    box-sizing: border-box;
                }
                .header {
                    text-align: center;
                    margin-bottom: 8px;
                }
                .store-name {
                    font-size: 16px;
                    font-weight: bold;
                    letter-spacing: 1px;
                }
                .store-sub {
                    font-size: 11px;
                    color: #333;
                }
                .divider {
                    border-top: 1px dashed #000;
                    margin: 6px 0;
                }
                .double-divider {
                    border-top: 1px solid #000;
                    margin: 6px 0;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                }
                td {
                    padding: 1px 0;
                }
                .total-row {
                    font-size: 14px;
                    font-weight: bold;
                }
                .footer {
                    text-align: center;
                    margin-top: 10px;
                    font-size: 11px;
                    color: #333;
                }
            </style>
        </head>
        <body>
            $reprintBanner
            <div class="header">
                <div class="store-name">$storeName</div>
                <div class="store-sub">$storeAddress</div>
            </div>
            
            <div class="divider"></div>
            
            <table>
                <tr><td>No. Struk</td><td style="text-align: right; font-weight: bold;">${transaction.receiptNo}</td></tr>
                <tr><td>Waktu</td><td style="text-align: right;">${transaction.date.toFormattedDate()}</td></tr>
                <tr><td>Kasir</td><td style="text-align: right;">${transaction.cashierName.ifBlank { "Staff" }}</td></tr>
                <tr><td>Pembayaran</td><td style="text-align: right; font-weight: bold;">$methodLabel</td></tr>
            </table>
            
            <div class="divider"></div>
            
            <table>
                $itemsHtml
            </table>
            
            <div class="divider"></div>
            
            <table>
                $discountRow
                <tr class="total-row">
                    <td>TOTAL:</td>
                    <td style="text-align: right;">${transaction.total.toRupiah()}</td>
                </tr>
                <tr>
                    <td>Bayar:</td>
                    <td style="text-align: right;">${transaction.paid.toRupiah()}</td>
                </tr>
                $paymentDetails
            </table>
            
            $notesSection
            
            <div class="divider"></div>
            
            <div class="footer">
                <div>$footerText</div>
                <div style="font-size: 9px; margin-top: 4px; color: #777;">Powered by Kharismart POS</div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    /**
     * Generates monospaced plain text format for direct thermal printing or text sharing.
     */
    fun generateReceiptPlainText(
        transaction: TransactionRecord,
        isReprint: Boolean = false,
        storeName: String = "TOKO KHARISMA",
        storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
        footerText: String = "Terima kasih atas kunjungan Anda"
    ): String {
        val width = 32
        fun padLine(left: String, right: String): String {
            val spaceCount = (width - left.length - right.length).coerceAtLeast(1)
            return left + " ".repeat(spaceCount) + right
        }

        val divider = "-".repeat(width)
        val methodLabel = when (transaction.method.lowercase()) {
            "cash" -> "TUNAI"
            "debit" -> "DEBIT"
            "qris" -> "QRIS"
            "credit", "debt" -> "KREDIT / HUTANG"
            "prive" -> "PRIVE / KONSUMSI PRIBADI"
            else -> transaction.method.uppercase()
        }

        return buildString {
            if (isReprint) {
                appendLine("*** SALINAN STRUK / REPRINT ***")
            }
            appendLine(storeName)
            appendLine(storeAddress)
            appendLine(divider)
            appendLine(padLine("No. Struk:", transaction.receiptNo))
            appendLine(padLine("Waktu:", transaction.date.toFormattedDate()))
            appendLine(padLine("Kasir:", transaction.cashierName.ifBlank { "Staff" }))
            appendLine(padLine("Metode:", methodLabel))
            appendLine(divider)

            for (item in transaction.items) {
                appendLine(item.productName)
                appendLine(padLine("  ${item.quantity} x ${item.price.toRupiah()}", item.subtotal.toRupiah()))
            }

            appendLine(divider)
            if (transaction.discount > 0) {
                appendLine(padLine("Diskon:", "-${transaction.discount.toRupiah()}"))
            }
            appendLine(padLine("TOTAL:", transaction.total.toRupiah()))
            appendLine(padLine("Bayar:", transaction.paid.toRupiah()))

            when (transaction.method.lowercase()) {
                "cash" -> appendLine(padLine("Kembalian:", transaction.changeDue.toRupiah()))
                "credit", "debt" -> {
                    val remaining = transaction.total - transaction.paid
                    appendLine(padLine("Sisa Hutang:", remaining.toRupiah()))
                }
                "prive" -> {
                    appendLine(padLine("Status:", "PRIVE (Non-Kas)"))
                    appendLine(padLine("Modal HPP:", transaction.totalCost.toRupiah()))
                }
            }

            if (!transaction.notes.isNullOrBlank()) {
                appendLine("Catatan: ${transaction.notes}")
            }

            appendLine(divider)
            appendLine(footerText)
            appendLine("Kharismart POS")
        }
    }
}
