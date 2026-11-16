package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.utils.export.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.system.measureTimeMillis

/**
 * STAGE 7: Stress & Performance Testing.
 * Tests catalog operations with 1,000 products to guarantee that filtering,
 * searching, and processing complete in < 1,000 ms according to PRD performance targets.
 */
class CatalogPerformanceStressTest {

    private fun generate1000Products(): List<Product> {
        val categories = (1L..10L).map { id ->
            Category(categoryId = id, name = "Kategori $id")
        }

        return (1..1000).map { i ->
            val catId = categories[(i % categories.size)].categoryId
            val isLowStock = (i % 20 == 0) // 5% of items are low stock
            Product(
                productId = i.toLong(),
                name = "Produk Sembako $i",
                barcode = "899%09d".format(i),
                categoryId = catId,
                price = (10_000L + (i * 100)),
                costPrice = (9_000L + (i * 80)),
                stock = if (isLowStock) 2 else 50,
                minStock = 5
            )
        }
    }

    @Test
    fun `search by name across 1000 products executes under 1000ms PRD target`() {
        val products = generate1000Products()
        assertEquals(1000, products.size)

        val query = "Produk Sembako 5"
        val timeElapsed = measureTimeMillis {
            val results = products.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                        product.barcode?.contains(query, ignoreCase = true) == true
            }
            assertTrue(results.isNotEmpty())
        }

        // Must complete in < 1000 ms per PRD requirement
        assertTrue(
            "Search across 1000 items took $timeElapsed ms, expected < 1000 ms",
            timeElapsed < 1000
        )
    }

    @Test
    fun `search by barcode across 1000 products executes under 1000ms PRD target`() {
        val products = generate1000Products()
        val targetBarcode = "899000000750"

        val timeElapsed = measureTimeMillis {
            val results = products.filter { it.barcode == targetBarcode }
            assertEquals(1, results.size)
            assertEquals("Produk Sembako 750", results.first().name)
        }

        assertTrue(
            "Barcode scan lookup took $timeElapsed ms, expected < 1000 ms",
            timeElapsed < 1000
        )
    }

    @Test
    fun `category filtering across 1000 products executes under 1000ms PRD target`() {
        val products = generate1000Products()
        val selectedCategoryId = 3L

        val timeElapsed = measureTimeMillis {
            val results = products.filter { it.categoryId == selectedCategoryId }
            assertEquals(100, results.size) // 1000 / 10 categories = 100
        }

        assertTrue(
            "Category filtering took $timeElapsed ms, expected < 1000 ms",
            timeElapsed < 1000
        )
    }

    @Test
    fun `low stock filtering across 1000 products executes under 1000ms PRD target`() {
        val products = generate1000Products()

        val timeElapsed = measureTimeMillis {
            val lowStockItems = products.filter { it.stock <= it.minStock }
            assertEquals(50, lowStockItems.size) // 1000 / 20 = 50 low stock items
        }

        assertTrue(
            "Low stock filtering took $timeElapsed ms, expected < 1000 ms",
            timeElapsed < 1000
        )
    }

    @Test
    fun `stress test exporting 1000 sales transactions to CSV executes under 1000ms`() {
        val largeTransactions = (1..1000).map { i ->
            TransactionRecord(
                transactionId = i.toLong(),
                userId = 1L,
                cashierName = "Kasir $i",
                receiptNo = "TRX-STRESS-%05d".format(i),
                date = "2026-11-16T10:00:00Z",
                method = if (i % 3 == 0) "debt" else if (i % 2 == 0) "qris" else "cash",
                total = 50_000L,
                paid = 50_000L,
                changeDue = 0L,
                totalCost = 45_000L,
                grossProfit = 5_000L,
                discount = 0L,
                notes = "Auto generated test",
                items = listOf(
                    TransactionItemRecord(
                        itemId = i.toLong(),
                        transactionId = i.toLong(),
                        productId = i.toLong(),
                        productName = "Barang $i",
                        quantity = 2,
                        price = 25_000L,
                        costPrice = 22_500L,
                        subtotal = 50_000L
                    )
                )
            )
        }

        val timeElapsed = measureTimeMillis {
            val csv = CsvExporter.buildTransactionsCsv(largeTransactions)
            assertTrue(csv.startsWith("\uFEFF"))
            assertTrue(csv.contains("TRX-STRESS-00001"))
            assertTrue(csv.contains("TRX-STRESS-01000"))
        }

        assertTrue(
            "CSV export of 1000 transactions took $timeElapsed ms, expected < 1000 ms",
            timeElapsed < 1000
        )
    }
}
