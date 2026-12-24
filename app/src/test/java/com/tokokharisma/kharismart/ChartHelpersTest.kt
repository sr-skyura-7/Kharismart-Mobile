package com.tokokharisma.kharismart

import androidx.compose.ui.graphics.Color
import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.domain.model.PaymentMethodSummary
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.screens.analytics.components.buildCategoryDonutSlices
import com.tokokharisma.kharismart.ui.screens.dashboard.components.buildPaymentMethodSlices
import com.tokokharisma.kharismart.ui.screens.debts.components.buildDebtStatusSlices
import com.tokokharisma.kharismart.ui.screens.finance.components.buildFinanceCategorySlices
import com.tokokharisma.kharismart.ui.screens.inventory.components.buildCategoryStockCapital
import com.tokokharisma.kharismart.ui.screens.inventory.components.buildStockHealthSlices
import com.tokokharisma.kharismart.ui.screens.inventory.components.countStockHealth
import com.tokokharisma.kharismart.ui.screens.inventory.restock.components.buildRestockDonutSlices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartHelpersTest {

    private val testPalette = listOf(
        Color(0xFF0284C7),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFF8B5CF6),
        Color(0xFFEF4444),
        Color(0xFF64748B)
    )

    @Test
    fun toCompactRupiah_formatsRangesCorrectly() {
        assertEquals("0", 0L.toCompactRupiah())
        assertEquals("750", 750L.toCompactRupiah())
        assertEquals("50 rb", 50_000L.toCompactRupiah())
        assertEquals("1,5 jt", 1_500_000L.toCompactRupiah())
        assertEquals("2 jt", 2_000_000L.toCompactRupiah())
        assertEquals("Rp 2,5 M", 2_500_000_000L.toCompactRupiah(includePrefix = true))
        assertEquals("-1,2 jt", (-1_200_000L).toCompactRupiah())
    }

    @Test
    fun buildCategoryDonutSlices_groupsOverflowIntoOthers() {
        val categories = (1..7).map { i ->
            CategoryRevenueAnalytics(
                categoryId = i.toLong(),
                categoryName = "Kategori $i",
                totalQuantitySold = i * 2,
                totalRevenue = (10 - i) * 100_000L,
                totalGrossProfit = (10 - i) * 20_000L,
                transactionCount = i,
                revenueContributionPercentage = 10f,
                profitMarginPercentage = 20f
            )
        }

        val slices = buildCategoryDonutSlices(categories, testPalette, maxSlices = 5)
        assertEquals(6, slices.size)
        assertEquals("Kategori 1", slices[0].label)
        assertEquals("Lainnya (2 kategori)", slices[5].label)
        assertEquals(700_000f, slices[5].value, 0.01f) // 400_000 + 300_000
    }

    @Test
    fun buildCategoryDonutSlices_filtersZeroRevenueAndHandlesEmpty() {
        assertTrue(buildCategoryDonutSlices(emptyList(), testPalette).isEmpty())

        val categories = listOf(
            CategoryRevenueAnalytics(1, "A", 0, 0L, 0L, 0, 0f, 0f),
            CategoryRevenueAnalytics(2, "B", 3, 150_000L, 30_000L, 2, 100f, 20f)
        )
        val slices = buildCategoryDonutSlices(categories, testPalette)
        assertEquals(1, slices.size)
        assertEquals("B", slices[0].label)
    }

    @Test
    fun buildPaymentMethodSlices_filtersZeroAndPreservesLabels() {
        val methods = listOf(
            PaymentMethodSummary("cash", "Tunai", 12, 450_000L),
            PaymentMethodSummary("qris", "QRIS", 5, 250_000L),
            PaymentMethodSummary("prive", "Prive", 0, 0L)
        )
        val slices = buildPaymentMethodSlices(methods, testPalette)
        assertEquals(2, slices.size)
        assertEquals("Tunai", slices[0].label)
        assertEquals("12 transaksi", slices[0].subtitle)
        assertEquals("QRIS", slices[1].label)
    }

    @Test
    fun buildFinanceCategorySlices_filtersByTypeAndGroupsOverflow() {
        val summaries = (1..7).map { i ->
            FinanceCategorySummary(
                category = "Biaya $i",
                type = "expense",
                totalAmount = (8 - i) * 50_000L,
                recordCount = i
            )
        } + FinanceCategorySummary(
            category = "Pendapatan Lain",
            type = "income",
            totalAmount = 200_000L,
            recordCount = 2
        )

        val expenseSlices = buildFinanceCategorySlices(summaries, type = "expense", palette = testPalette, maxSlices = 5)
        assertEquals(6, expenseSlices.size)
        assertEquals("Biaya 1", expenseSlices[0].label)
        assertEquals("Lainnya (2 kategori)", expenseSlices[5].label)
        assertEquals(150_000f, expenseSlices[5].value, 0.01f) // 100_000 + 50_000

        val incomeSlices = buildFinanceCategorySlices(summaries, type = "income", palette = testPalette, maxSlices = 5)
        assertEquals(1, incomeSlices.size)
        assertEquals("Pendapatan Lain", incomeSlices[0].label)
    }

    @Test
    fun buildRestockDonutSlices_sortsAndGroupsOverflow() {
        val items = (1..6).map { i ->
            CategoryRestockAnalysis(
                categoryId = i.toLong(),
                categoryName = "Kat $i",
                itemCount = i,
                totalQuantity = i * 5,
                totalCost = i * 100_000L,
                costSharePercentage = 15f,
                salesRevenue30Days = 200_000L,
                salesSharePercentage = 15f,
                isFastMoving = false,
                isOverbudgetRisk = false
            )
        }
        val slices = buildRestockDonutSlices(items, testPalette, maxSlices = 5)
        assertEquals(6, slices.size)
        assertEquals("Kat 6", slices[0].label)
        assertEquals("Lainnya (1 kategori)", slices[5].label)
        assertEquals(100_000f, slices[5].value, 0.01f)
    }

    @Test
    fun buildDebtStatusSlices_handlesPartialAndZero() {
        val slices = buildDebtStatusSlices(
            totalCollected = 300_000L,
            totalRemaining = 700_000L,
            paidColor = Color.Green,
            unpaidColor = Color.Yellow
        )
        assertEquals(2, slices.size)
        assertEquals("Sudah Terbayar", slices[0].label)
        assertEquals("Sisa Belum Lunas", slices[1].label)

        val paidOnly = buildDebtStatusSlices(500_000L, 0L, Color.Green, Color.Yellow)
        assertEquals(1, paidOnly.size)
        assertEquals("Sudah Terbayar", paidOnly[0].label)
    }

    @Test
    fun stockHealthAndCapital_calculatesAccurately() {
        val products = listOf(
            Product(1, null, "A", 1, "Minuman", 5000, 3000, stock = 20, minStock = 5),
            Product(2, null, "B", 1, "Minuman", 6000, 4000, stock = 5, minStock = 5),
            Product(3, null, "C", 2, "Makanan", 10000, 7000, stock = 0, minStock = 3),
            Product(4, null, "D", 2, "Makanan", 12000, 8000, stock = 12, minStock = 2)
        )
        val counts = countStockHealth(products)
        assertEquals(2, counts.safe)
        assertEquals(1, counts.low)
        assertEquals(1, counts.out)

        val slices = buildStockHealthSlices(counts, Color.Green, Color.Yellow, Color.Red)
        assertEquals(3, slices.size)

        val capital = buildCategoryStockCapital(products)
        assertEquals(2, capital.size)
        assertEquals("Makanan" to 96_000L, capital[0])
        assertEquals("Minuman" to 80_000L, capital[1])
    }
}
