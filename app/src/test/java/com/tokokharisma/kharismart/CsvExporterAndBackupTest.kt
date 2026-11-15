package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.utils.backup.BackupRestoreManager
import com.tokokharisma.kharismart.utils.export.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CsvExporterAndBackupTest {

    @Test
    fun `buildTransactionsCsv produces valid CSV with BOM and correct columns`() {
        val dummyTx = TransactionRecord(
            transactionId = 1L,
            userId = 2L,
            cashierName = "Budi Kasir",
            receiptNo = "TRX-20261116-0001",
            date = "2026-11-16T08:30:00Z",
            method = "cash",
            total = 31_000L,
            paid = 50_000L,
            changeDue = 19_000L,
            totalCost = 30_000L,
            grossProfit = 1_000L,
            discount = 0L,
            notes = "Pelanggan langganan",
            items = listOf(
                TransactionItemRecord(
                    itemId = 101L,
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

        val csv = CsvExporter.buildTransactionsCsv(listOf(dummyTx))

        // Must start with UTF-8 BOM
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("No. Struk,Tanggal,Kasir,Metode,Total Tagihan,Nominal Bayar,Kembalian/Sisa,Total Modal,Laba Kotor,Diskon,Catatan,Rincian Barang"))
        assertTrue(csv.contains("TRX-20261116-0001"))
        assertTrue(csv.contains("Budi Kasir"))
        assertTrue(csv.contains("CASH"))
        assertTrue(csv.contains("31000"))
        assertTrue(csv.contains("50000"))
        assertTrue(csv.contains("19000"))
        assertTrue(csv.contains("Pelanggan langganan"))
        assertTrue(csv.contains("Beras Ramos 5kg (2x15500)"))
    }

    @Test
    fun `buildFinanceCsv produces valid CSV with correct types and amounts`() {
        val dummyFinance = listOf(
            FinanceRecord(
                financeId = 1L,
                type = "expense",
                category = "Listrik Toko",
                amount = 250_000L,
                date = "2026-11-16 09:00",
                notes = "Token PLN bulanan"
            ),
            FinanceRecord(
                financeId = 2L,
                type = "income",
                category = "Sponsor Banner",
                amount = 100_000L,
                date = "2026-11-16 11:00",
                notes = "Sponsor produk"
            )
        )

        val csv = CsvExporter.buildFinanceCsv(dummyFinance)

        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("Tanggal,Tipe,Kategori,Nominal,Catatan"))
        assertTrue(csv.contains("PENGELUARAN"))
        assertTrue(csv.contains("Listrik Toko"))
        assertTrue(csv.contains("250000"))
        assertTrue(csv.contains("Token PLN bulanan"))
        assertTrue(csv.contains("PEMASUKAN"))
        assertTrue(csv.contains("Sponsor Banner"))
        assertTrue(csv.contains("100000"))
    }

    @Test
    fun `buildDebtsCsv produces valid CSV with paid and unpaid records`() {
        val dummyDebts = listOf(
            Debt(
                debtId = 1L,
                transactionId = 10L,
                customerName = "Pak Haji Syarif",
                totalAmount = 100_000L,
                paidAmount = 40_000L,
                status = "unpaid",
                createdAt = "2026-11-15T10:00:00Z",
                dueDate = "2026-11-20T00:00:00Z"
            ),
            Debt(
                debtId = 2L,
                transactionId = null,
                customerName = "Bu Siti",
                totalAmount = 50_000L,
                paidAmount = 50_000L,
                status = "paid",
                createdAt = "2026-11-14T09:00:00Z",
                dueDate = null
            )
        )

        val csv = CsvExporter.buildDebtsCsv(dummyDebts)

        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("Nama Pelanggan,Asal,Total Tagihan,Terbayar,Sisa Piutang,Status,Jatuh Tempo,Tanggal Dibuat"))
        assertTrue(csv.contains("Pak Haji Syarif"))
        assertTrue(csv.contains("Kasir (POS)"))
        assertTrue(csv.contains("\"100000\",\"40000\",\"60000\""))
        assertTrue(csv.contains("BELUM LUNAS"))
        assertTrue(csv.contains("Bu Siti"))
        assertTrue(csv.contains("Manual"))
        assertTrue(csv.contains("\"50000\",\"50000\",\"0\""))
        assertTrue(csv.contains("LUNAS"))
    }

    @Test
    fun `extractAndValidateZip succeeds for valid backup zip with database`() {
        val tempDir = Files.createTempDirectory("backup_test").toFile()
        try {
            // Create in-memory zip containing kharismart.db
            val bos = ByteArrayOutputStream()
            ZipOutputStream(bos).use { zos ->
                val dbEntry = ZipEntry("kharismart.db")
                zos.putNextEntry(dbEntry)
                zos.write("SQLite format 3 dummy header content".toByteArray())
                zos.closeEntry()

                val photoEntry = ZipEntry("product_photos/test_photo.jpg")
                zos.putNextEntry(photoEntry)
                zos.write("dummy photo data".toByteArray())
                zos.closeEntry()
            }

            val zipBytes = bos.toByteArray()
            val result = BackupRestoreManager.extractAndValidateZip(
                inputStream = ByteArrayInputStream(zipBytes),
                targetDir = tempDir,
                requiredDbName = "kharismart.db"
            )

            assertTrue(result.isSuccess)
            val extractedDb = result.getOrThrow()
            assertTrue(extractedDb.exists())
            assertEquals("kharismart.db", extractedDb.name)

            val extractedPhoto = File(tempDir, "product_photos/test_photo.jpg")
            assertTrue(extractedPhoto.exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `extractAndValidateZip fails when required db file is missing in archive`() {
        val tempDir = Files.createTempDirectory("backup_test_nodb").toFile()
        try {
            val bos = ByteArrayOutputStream()
            ZipOutputStream(bos).use { zos ->
                val entry = ZipEntry("random_file.txt")
                zos.putNextEntry(entry)
                zos.write("some content".toByteArray())
                zos.closeEntry()
            }

            val result = BackupRestoreManager.extractAndValidateZip(
                inputStream = ByteArrayInputStream(bos.toByteArray()),
                targetDir = tempDir,
                requiredDbName = "kharismart.db"
            )

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `extractAndValidateZip throws SecurityException on Zip Slip traversal attack`() {
        val tempDir = Files.createTempDirectory("backup_test_zipslip").toFile()
        try {
            val bos = ByteArrayOutputStream()
            ZipOutputStream(bos).use { zos ->
                val dbEntry = ZipEntry("kharismart.db")
                zos.putNextEntry(dbEntry)
                zos.write("sqlite".toByteArray())
                zos.closeEntry()

                // Malicious path attempting to escape destination directory
                val maliciousEntry = ZipEntry("../../malicious.txt")
                zos.putNextEntry(maliciousEntry)
                zos.write("hacked".toByteArray())
                zos.closeEntry()
            }

            val result = BackupRestoreManager.extractAndValidateZip(
                inputStream = ByteArrayInputStream(bos.toByteArray()),
                targetDir = tempDir,
                requiredDbName = "kharismart.db"
            )

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is SecurityException)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
