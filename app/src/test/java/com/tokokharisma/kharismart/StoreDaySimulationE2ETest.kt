package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.DebtPayment
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.utils.backup.BackupRestoreManager
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * STAGE 7: Comprehensive End-to-End (E2E) Simulation Test.
 * Simulates an entire day of store operations at Toko Kharisma:
 * 1. Admin setup & authentication.
 * 2. Cashier staff creation & login.
 * 3. Inventory catalog initialization (stock, cost, selling prices).
 * 4. Morning Cash Sale with change calculation.
 * 5. Midday QRIS Sale with exact payment.
 * 6. Afternoon Credit / Debt Sale with down payment.
 * 7. Evening Partial Debt Repayment.
 * 8. Operational Expenses logged in Cash Book.
 * 9. End-of-Day Financial Reconciliation (Revenue, Cash Drawer, Gross/Net Profit, Receivables).
 * 10. Thermal Receipt printing & Monospace Text formatting.
 * 11. Multi-module CSV Export (Sales, Finance, Debts).
 * 12. Disaster Recovery standalone ZIP Backup & Restore.
 */
class StoreDaySimulationE2ETest {

    @Test
    fun `simulate full day store operations end to end`() {
        // --- 1. Admin Setup & Authentication ---
        val adminPin = "123456"
        val recoveryCode = PasswordHasher.generateRecoveryCode()
        val adminUser = User(
            userId = 1L,
            username = "admin",
            name = "Haji Kharisma",
            pinHash = PasswordHasher.hashPin(adminPin),
            role = Role.ADMIN,
            recoveryHash = PasswordHasher.hashRecoveryCode(recoveryCode),
            status = 1
        )
        assertTrue(PasswordHasher.verifyPin(adminPin, adminUser.pinHash))
        assertTrue(PasswordHasher.verifyRecoveryCode(recoveryCode, adminUser.recoveryHash ?: ""))

        // --- 2. Cashier Staff Creation ---
        val cashierPin = "654321"
        val cashierUser = User(
            userId = 2L,
            username = "siti",
            name = "Siti Kasir",
            pinHash = PasswordHasher.hashPin(cashierPin),
            role = Role.CASHIER,
            status = 1
        )
        assertTrue(PasswordHasher.verifyPin(cashierPin, cashierUser.pinHash))

        // --- 3. Inventory Setup ---
        var berasProduct = Product(
            productId = 101L,
            name = "Beras Ramos 5kg",
            barcode = "8991001",
            categoryId = 1L,
            price = 15_500L,
            costPrice = 15_000L,
            stock = 100,
            minStock = 10
        )
        var minyakProduct = Product(
            productId = 102L,
            name = "Minyak Goreng Sania 2L",
            barcode = "8991002",
            categoryId = 2L,
            price = 32_000L,
            costPrice = 28_000L,
            stock = 50,
            minStock = 5
        )
        var gulaProduct = Product(
            productId = 103L,
            name = "Gulaku Murni 1kg",
            barcode = "8991003",
            categoryId = 3L,
            price = 16_000L,
            costPrice = 14_000L,
            stock = 80,
            minStock = 10
        )

        val transactions = mutableListOf<TransactionRecord>()
        val debts = mutableListOf<Debt>()
        val debtPayments = mutableListOf<DebtPayment>()
        val finances = mutableListOf<FinanceRecord>()

        // --- 4. Morning Transaction: CASH SALE ---
        // Customer buys 2 Beras Ramos (Rp 31.000), pays with Rp 50.000 cash
        val tx1BerasQty = 2
        val tx1Total = berasProduct.price * tx1BerasQty // 31.000
        val tx1Cost = berasProduct.costPrice * tx1BerasQty // 30.000
        val tx1Paid = 50_000L
        val tx1Change = tx1Paid - tx1Total // 19.000
        val tx1GrossProfit = tx1Total - tx1Cost // 1.000

        berasProduct = berasProduct.copy(stock = berasProduct.stock - tx1BerasQty)
        assertEquals(98, berasProduct.stock)

        val tx1 = TransactionRecord(
            transactionId = 1001L,
            userId = cashierUser.userId,
            cashierName = cashierUser.name,
            receiptNo = "TRX-20261116-0001",
            date = "2026-11-16T08:30:00Z",
            method = "cash",
            total = tx1Total,
            paid = tx1Paid,
            changeDue = tx1Change,
            totalCost = tx1Cost,
            grossProfit = tx1GrossProfit,
            items = listOf(
                TransactionItemRecord(
                    itemId = 1L,
                    transactionId = 1001L,
                    productId = berasProduct.productId,
                    productName = berasProduct.name,
                    quantity = tx1BerasQty,
                    price = berasProduct.price,
                    costPrice = berasProduct.costPrice,
                    subtotal = tx1Total
                )
            )
        )
        transactions.add(tx1)

        // --- 5. Midday Transaction: QRIS SALE ---
        // Customer buys 1 Minyak Goreng (Rp 32.000), pays via QRIS exact
        val tx2MinyakQty = 1
        val tx2Total = minyakProduct.price * tx2MinyakQty // 32.000
        val tx2Cost = minyakProduct.costPrice * tx2MinyakQty // 28.000
        val tx2Paid = tx2Total // 32.000
        val tx2GrossProfit = tx2Total - tx2Cost // 4.000

        minyakProduct = minyakProduct.copy(stock = minyakProduct.stock - tx2MinyakQty)
        assertEquals(49, minyakProduct.stock)

        val tx2 = TransactionRecord(
            transactionId = 1002L,
            userId = cashierUser.userId,
            cashierName = cashierUser.name,
            receiptNo = "TRX-20261116-0002",
            date = "2026-11-16T12:15:00Z",
            method = "qris",
            total = tx2Total,
            paid = tx2Paid,
            changeDue = 0L,
            totalCost = tx2Cost,
            grossProfit = tx2GrossProfit,
            items = listOf(
                TransactionItemRecord(
                    itemId = 2L,
                    transactionId = 1002L,
                    productId = minyakProduct.productId,
                    productName = minyakProduct.name,
                    quantity = tx2MinyakQty,
                    price = minyakProduct.price,
                    costPrice = minyakProduct.costPrice,
                    subtotal = tx2Total
                )
            )
        )
        transactions.add(tx2)

        // --- 6. Afternoon Transaction: CREDIT / DEBT SALE (Kasbon) ---
        // Customer "Pak Haji Syarif" buys 2 Beras + 1 Gula
        // Total = 2x15.500 + 1x16.000 = 47.000
        // Cost = 2x15.000 + 1x14.000 = 44.000
        // Customer pays DP = 10.000 in cash, Remaining debt = 37.000
        val tx3BerasQty = 2
        val tx3GulaQty = 1
        val tx3Total = (berasProduct.price * tx3BerasQty) + (gulaProduct.price * tx3GulaQty) // 47.000
        val tx3Cost = (berasProduct.costPrice * tx3BerasQty) + (gulaProduct.costPrice * tx3GulaQty) // 44.000
        val tx3Paid = 10_000L // Down Payment
        val tx3DebtRemaining = tx3Total - tx3Paid // 37.000
        val tx3GrossProfit = tx3Total - tx3Cost // 3.000

        berasProduct = berasProduct.copy(stock = berasProduct.stock - tx3BerasQty)
        gulaProduct = gulaProduct.copy(stock = gulaProduct.stock - tx3GulaQty)
        assertEquals(96, berasProduct.stock)
        assertEquals(79, gulaProduct.stock)

        val tx3 = TransactionRecord(
            transactionId = 1003L,
            userId = cashierUser.userId,
            cashierName = cashierUser.name,
            receiptNo = "TRX-20261116-0003",
            date = "2026-11-16T15:45:00Z",
            method = "debt",
            total = tx3Total,
            paid = tx3Paid,
            changeDue = 0L,
            totalCost = tx3Cost,
            grossProfit = tx3GrossProfit,
            items = listOf(
                TransactionItemRecord(
                    itemId = 3L,
                    transactionId = 1003L,
                    productId = berasProduct.productId,
                    productName = berasProduct.name,
                    quantity = tx3BerasQty,
                    price = berasProduct.price,
                    costPrice = berasProduct.costPrice,
                    subtotal = berasProduct.price * tx3BerasQty
                ),
                TransactionItemRecord(
                    itemId = 4L,
                    transactionId = 1003L,
                    productId = gulaProduct.productId,
                    productName = gulaProduct.name,
                    quantity = tx3GulaQty,
                    price = gulaProduct.price,
                    costPrice = gulaProduct.costPrice,
                    subtotal = gulaProduct.price * tx3GulaQty
                )
            )
        )
        transactions.add(tx3)

        var debt1 = Debt(
            debtId = 501L,
            transactionId = tx3.transactionId,
            customerName = "Pak Haji Syarif",
            totalAmount = tx3Total,
            paidAmount = tx3Paid, // DP recorded
            status = "unpaid",
            createdAt = tx3.date,
            dueDate = "2026-11-20T00:00:00Z"
        )
        debts.add(debt1)
        assertEquals(37_000L, debt1.remainingAmount)
        assertFalse(debt1.isPaid)

        // --- 7. Evening: Partial Debt Repayment in Debt Ledger ---
        // Pak Haji Syarif repays Rp 20.000 in cash
        val repaymentAmount = 20_000L
        debtPayments.add(
            DebtPayment(
                paymentId = 701L,
                debtId = debt1.debtId,
                amount = repaymentAmount,
                method = "cash",
                date = "2026-11-16T18:00:00Z",
                notes = "Cicilan bon ke-1"
            )
        )
        debt1 = debt1.copy(paidAmount = debt1.paidAmount + repaymentAmount)
        debts[0] = debt1
        assertEquals(17_000L, debt1.remainingAmount)
        assertFalse(debt1.isPaid)

        // --- 8. Operational Expenses in Cash Book ---
        // Store pays operational expense for electricity & trash fee
        val expenseAmount = 25_000L
        finances.add(
            FinanceRecord(
                financeId = 801L,
                type = "expense",
                category = "Operasional Toko",
                amount = expenseAmount,
                date = "2026-11-16 19:00",
                notes = "Listrik dan iuran kebersihan"
            )
        )

        // --- 9. End-of-Day Financial Reconciliation ---
        // A. Total Accrual Revenue (Omset): Sum of sales product values
        val totalRevenue = transactions.sumOf { it.total }
        assertEquals(110_000L, totalRevenue) // 31.000 + 32.000 + 47.000

        // B. Total Gross Profit (Laba Kotor): Revenue - HPP
        val totalGrossProfit = transactions.sumOf { it.grossProfit }
        assertEquals(8_000L, totalGrossProfit) // 1.000 + 4.000 + 3.000

        // C. Net Profit: Gross Profit - Operational Expenses
        val totalExpenses = finances.filter { it.isExpense }.sumOf { it.amount }
        val netProfit = totalGrossProfit - totalExpenses
        assertEquals(-17_000L, netProfit) // 8.000 - 25.000 = -17.000

        // D. Physical Cash in Drawer (Cash Basis):
        // Cash collected from POS sales + Debt down payments:
        // Cash sale tx1: 31.000
        // QRIS sale tx2: 32.000
        // Debt sale tx3 DP: 10.000
        // Total collected from POS sales = 73.000
        val posCashCollected = transactions.sumOf { it.paid.coerceAtMost(it.total) }
        assertEquals(73_000L, posCashCollected)

        // Debt repayment collected in drawer:
        val debtRepaymentsCollected = debtPayments.sumOf { it.amount }
        assertEquals(20_000L, debtRepaymentsCollected)

        // Cash drawer formula: (POS Cash/QRIS + Debt Repayments) - Expenses
        val physicalCashDrawer = (posCashCollected + debtRepaymentsCollected) - totalExpenses
        assertEquals(68_000L, physicalCashDrawer) // (73.000 + 20.000) - 25.000 = 68.000

        // E. Outstanding Receivables:
        val totalReceivables = debts.filter { !it.isPaid }.sumOf { it.remainingAmount }
        assertEquals(17_000L, totalReceivables)

        // --- 10. Thermal Receipt Printing Verification ---
        val receiptHtml = ReceiptPrinter.generateReceiptHtml(
            transaction = tx3,
            isReprint = false,
            storeName = "TOKO KHARISMA",
            storeAddress = "Jl. Pasar Lama",
            footerText = "Terima kasih atas kunjungan Anda"
        )
        assertTrue(receiptHtml.contains("TOKO KHARISMA"))
        assertTrue(receiptHtml.contains("TRX-20261116-0003"))
        assertTrue(receiptHtml.contains("HUTANG"))
        assertTrue(receiptHtml.contains("Sisa Hutang:"))
        assertTrue(receiptHtml.contains("Rp 37.000"))

        val plainTextReceipt = ReceiptPrinter.generateReceiptPlainText(
            transaction = tx3,
            isReprint = true
        )
        assertTrue(plainTextReceipt.contains("SALINAN STRUK"))
        assertTrue(plainTextReceipt.contains("TRX-20261116-0003"))

        // --- 11. Multi-Module CSV Export Verification ---
        val salesCsv = CsvExporter.buildTransactionsCsv(transactions)
        assertTrue(salesCsv.startsWith("\uFEFF"))
        assertTrue(salesCsv.contains("TRX-20261116-0001"))
        assertTrue(salesCsv.contains("TRX-20261116-0002"))
        assertTrue(salesCsv.contains("TRX-20261116-0003"))

        val financeCsv = CsvExporter.buildFinanceCsv(finances)
        assertTrue(financeCsv.startsWith("\uFEFF"))
        assertTrue(financeCsv.contains("PENGELUARAN"))
        assertTrue(financeCsv.contains("25000"))
        assertTrue(financeCsv.contains("Listrik dan iuran kebersihan"))

        val debtsCsv = CsvExporter.buildDebtsCsv(debts)
        assertTrue(debtsCsv.startsWith("\uFEFF"))
        assertTrue(debtsCsv.contains("Pak Haji Syarif"))
        assertTrue(debtsCsv.contains("BELUM LUNAS"))
        assertTrue(debtsCsv.contains("\"47000\",\"30000\",\"17000\""))

        // --- 12. Disaster Recovery ZIP Backup & Restore Verification ---
        val tempRestoreDir = Files.createTempDirectory("e2e_backup_restore").toFile()
        try {
            val bos = ByteArrayOutputStream()
            ZipOutputStream(bos).use { zos ->
                val dbEntry = ZipEntry("kharismart.db")
                zos.putNextEntry(dbEntry)
                zos.write("SQLite format 3 Kharismart E2E Backup Verified".toByteArray())
                zos.closeEntry()

                val photoEntry = ZipEntry("product_photos/beras_ramos.jpg")
                zos.putNextEntry(photoEntry)
                zos.write("dummy photo data".toByteArray())
                zos.closeEntry()
            }

            val extractResult = BackupRestoreManager.extractAndValidateZip(
                inputStream = ByteArrayInputStream(bos.toByteArray()),
                targetDir = tempRestoreDir,
                requiredDbName = "kharismart.db"
            )
            assertTrue(extractResult.isSuccess)
            val extractedDb = extractResult.getOrThrow()
            assertTrue(extractedDb.exists())
            assertTrue(extractedDb.length() > 0)

            val extractedPhoto = tempRestoreDir.resolve("product_photos/beras_ramos.jpg")
            assertTrue(extractedPhoto.exists())
        } finally {
            tempRestoreDir.deleteRecursively()
        }
    }
}
