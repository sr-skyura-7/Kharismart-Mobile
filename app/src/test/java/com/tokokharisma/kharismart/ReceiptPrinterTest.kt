package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiptPrinterTest {

    private val dummyTransaction = TransactionRecord(
        transactionId = 1L,
        userId = 1L,
        cashierName = "Siti",
        receiptNo = "TRX-20261115-001",
        date = "2026-11-15T10:30:00Z",
        method = "cash",
        total = 31_000L,
        paid = 50_000L,
        changeDue = 19_000L,
        totalCost = 30_000L,
        grossProfit = 1_000L,
        items = listOf(
            TransactionItemRecord(
                itemId = 1L,
                transactionId = 1L,
                productId = 10L,
                productName = "Beras Ramos 5kg",
                quantity = 2,
                price = 15_500L,
                costPrice = 15_000L,
                subtotal = 31_000L
            )
        )
    )

    @Test
    fun `generateReceiptHtml produces valid html containing transaction data`() {
        val html = ReceiptPrinter.generateReceiptHtml(
            transaction = dummyTransaction,
            isReprint = false
        )

        assertTrue(html.contains("TOKO KHARISMA"))
        assertTrue(html.contains("TRX-20261115-001"))
        assertTrue(html.contains("Beras Ramos 5kg"))
        assertTrue(html.contains("TUNAI"))
        assertFalse(html.contains("SALINAN STRUK / REPRINT"))
    }

    @Test
    fun `generateReceiptHtml formats debit method properly`() {
        val debitTx = dummyTransaction.copy(method = "debit")
        val html = ReceiptPrinter.generateReceiptHtml(transaction = debitTx)
        assertTrue(html.contains("DEBIT"))

        val plain = ReceiptPrinter.generateReceiptPlainText(transaction = debitTx)
        assertTrue(plain.contains("DEBIT"))
    }

    @Test
    fun `generateReceiptHtml includes reprint watermark when isReprint is true`() {
        val html = ReceiptPrinter.generateReceiptHtml(
            transaction = dummyTransaction,
            isReprint = true
        )

        assertTrue(html.contains("SALINAN STRUK / REPRINT"))
    }

    @Test
    fun `generateReceiptHtml formats prive method properly`() {
        val priveTx = dummyTransaction.copy(
            method = "prive",
            total = 0L,
            paid = 0L,
            changeDue = 0L,
            notes = "Prive: Anak Admin (Denis)"
        )
        val html = ReceiptPrinter.generateReceiptHtml(transaction = priveTx)
        assertTrue(html.contains("PRIVE"))
        assertTrue(html.contains("Anak Admin (Denis)"))

        val plain = ReceiptPrinter.generateReceiptPlainText(transaction = priveTx)
        assertTrue(plain.contains("PRIVE"))
        assertTrue(plain.contains("Anak Admin (Denis)"))
    }

    @Test
    fun `generateReceiptPlainText produces readable monospaced receipt`() {
        val plainText = ReceiptPrinter.generateReceiptPlainText(
            transaction = dummyTransaction,
            isReprint = false
        )

        assertTrue(plainText.contains("TOKO KHARISMA"))
        assertTrue(plainText.contains("TRX-20261115-001"))
        assertTrue(plainText.contains("Beras Ramos 5kg"))
        assertTrue(plainText.contains("TOTAL:"))
    }
}
