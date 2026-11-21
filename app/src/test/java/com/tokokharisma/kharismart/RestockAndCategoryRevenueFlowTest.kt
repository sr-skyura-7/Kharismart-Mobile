package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.RestockPlan
import com.tokokharisma.kharismart.domain.model.RestockPlanItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestockAndCategoryRevenueFlowTest {

    @Test
    fun `full restock workflow from low stock detection to execution adheres to accounting standards`() {
        // Step 1: Initialize initial store products
        val categorySembako = Category(categoryId = 1, name = "Sembako")
        val categoryMinuman = Category(categoryId = 2, name = "Minuman")

        var productMinyak = Product(
            productId = 1,
            name = "Minyak Goreng 2L",
            categoryId = categorySembako.categoryId,
            categoryName = categorySembako.name,
            price = 34_000L,
            costPrice = 30_000L,
            stock = 2,
            minStock = 10
        )

        var productKopi = Product(
            productId = 2,
            name = "Kopi Botol Dingin",
            categoryId = categoryMinuman.categoryId,
            categoryName = categoryMinuman.name,
            price = 8_000L,
            costPrice = 6_000L,
            stock = 1,
            minStock = 8
        )

        val products = listOf(productMinyak, productKopi)

        // Step 2: Auto-populate items running low on stock
        val lowStockProducts = products.filter { it.stock <= it.minStock }
        assertEquals(2, lowStockProducts.size)

        val restockPlanItems = mutableListOf<RestockPlanItem>()
        for (prod in lowStockProducts) {
            val neededQty = maxOf(1, (prod.minStock * 2) - prod.stock)
            restockPlanItems.add(
                RestockPlanItem(
                    itemId = prod.productId,
                    planId = 1,
                    productId = prod.productId,
                    productName = prod.name,
                    categoryId = prod.categoryId,
                    categoryName = prod.categoryName,
                    currentStock = prod.stock,
                    minStock = prod.minStock,
                    quantityPlanned = neededQty,
                    costPrice = prod.costPrice,
                    sellingPrice = prod.price
                )
            )
        }

        // Minyak: (10 * 2) - 2 = 18 unit @ 30,000 = 540,000
        // Kopi: (8 * 2) - 1 = 15 unit @ 6,000 = 90,000
        assertEquals(18, restockPlanItems[0].quantityPlanned)
        assertEquals(540_000L, restockPlanItems[0].subtotal)
        assertEquals(15, restockPlanItems[1].quantityPlanned)
        assertEquals(90_000L, restockPlanItems[1].subtotal)

        val plan = RestockPlan(
            planId = 1,
            title = "Rencana Restok 21 Nov 2026",
            createdAt = "2026-11-21T09:00:00+07:00",
            items = restockPlanItems
        )

        val totalRestockCost = plan.totalCost
        assertEquals(630_000L, totalRestockCost)

        // Step 3: Cash drawer check before purchase
        val initialCashCollected = 2_000_000L
        val debtPayments = 200_000L
        val miscIncome = 50_000L
        val operationalExpenses = 300_000L
        val previousRestock = 0L

        val physicalCashBefore = (initialCashCollected + debtPayments + miscIncome) -
                (operationalExpenses + previousRestock)
        assertEquals(1_950_000L, physicalCashBefore)

        // Safety check: Is cash sufficient?
        assertTrue(totalRestockCost <= physicalCashBefore)

        // Step 4: Execute restock - Stock increases
        productMinyak = productMinyak.copy(stock = productMinyak.stock + restockPlanItems[0].quantityPlanned)
        productKopi = productKopi.copy(stock = productKopi.stock + restockPlanItems[1].quantityPlanned)

        assertEquals(20, productMinyak.stock)
        assertEquals(16, productKopi.stock)

        // Step 5: Physical cash updated by restock purchase
        val updatedRestockTotal = previousRestock + totalRestockCost
        val physicalCashAfter = (initialCashCollected + debtPayments + miscIncome) -
                (operationalExpenses + updatedRestockTotal)
        assertEquals(1_320_000L, physicalCashAfter)
    }

    @Test
    fun `category revenue analytics ranking and margin simulation`() {
        // Simulating sales aggregation across 3 categories
        val sembakoRevenue = 5_000_000L
        val sembakoCost = 4_000_000L
        val sembakoGrossProfit = sembakoRevenue - sembakoCost // 1,000,000

        val minumanRevenue = 3_000_000L
        val minumanCost = 2_100_000L
        val minumanGrossProfit = minumanRevenue - minumanCost // 900,000

        val snackRevenue = 2_000_000L
        val snackCost = 1_500_000L
        val snackGrossProfit = snackRevenue - snackCost // 500,000

        val totalStoreRevenue = sembakoRevenue + minumanRevenue + snackRevenue // 10,000,000
        val totalStoreGrossProfit = sembakoGrossProfit + minumanGrossProfit + snackGrossProfit // 2,400,000

        val categoryReport = listOf(
            CategoryRevenueAnalytics(
                categoryId = 1,
                categoryName = "Sembako",
                totalQuantitySold = 120,
                totalRevenue = sembakoRevenue,
                totalGrossProfit = sembakoGrossProfit,
                transactionCount = 40,
                revenueContributionPercentage = (sembakoRevenue.toFloat() / totalStoreRevenue.toFloat()) * 100f,
                profitMarginPercentage = (sembakoGrossProfit.toFloat() / sembakoRevenue.toFloat()) * 100f
            ),
            CategoryRevenueAnalytics(
                categoryId = 2,
                categoryName = "Minuman",
                totalQuantitySold = 300,
                totalRevenue = minumanRevenue,
                totalGrossProfit = minumanGrossProfit,
                transactionCount = 95,
                revenueContributionPercentage = (minumanRevenue.toFloat() / totalStoreRevenue.toFloat()) * 100f,
                profitMarginPercentage = (minumanGrossProfit.toFloat() / minumanRevenue.toFloat()) * 100f
            ),
            CategoryRevenueAnalytics(
                categoryId = 3,
                categoryName = "Snack",
                totalQuantitySold = 200,
                totalRevenue = snackRevenue,
                totalGrossProfit = snackGrossProfit,
                transactionCount = 60,
                revenueContributionPercentage = (snackRevenue.toFloat() / totalStoreRevenue.toFloat()) * 100f,
                profitMarginPercentage = (snackGrossProfit.toFloat() / snackRevenue.toFloat()) * 100f
            )
        ).sortedByDescending { it.totalRevenue }

        // Rank 1: Sembako (50% omzet)
        assertEquals("Sembako", categoryReport[0].categoryName)
        assertEquals(50.0f, categoryReport[0].revenueContributionPercentage, 0.01f)
        assertEquals(20.0f, categoryReport[0].profitMarginPercentage, 0.01f)

        // Rank 2: Minuman (30% omzet, margin 30%)
        assertEquals("Minuman", categoryReport[1].categoryName)
        assertEquals(30.0f, categoryReport[1].revenueContributionPercentage, 0.01f)
        assertEquals(30.0f, categoryReport[1].profitMarginPercentage, 0.01f)

        // Rank 3: Snack (20% omzet, margin 25%)
        assertEquals("Snack", categoryReport[2].categoryName)
        assertEquals(20.0f, categoryReport[2].revenueContributionPercentage, 0.01f)
        assertEquals(25.0f, categoryReport[2].profitMarginPercentage, 0.01f)

        // Overall store average margin
        val storeMargin = (totalStoreGrossProfit.toFloat() / totalStoreRevenue.toFloat()) * 100f
        assertEquals(24.0f, storeMargin, 0.01f)
    }

    @Test
    fun `date period filtering partitions transactions accurately by date range`() {
        data class SampleTx(val receiptNo: String, val date: String, val category: String, val amount: Long)

        val transactions = listOf(
            SampleTx("TRX-001", "2026-11-21T10:00:00+07:00", "Sembako", 50_000L),  // Today
            SampleTx("TRX-002", "2026-11-20T14:30:00+07:00", "Minuman", 25_000L),  // Yesterday (within 7 days and month)
            SampleTx("TRX-003", "2026-11-16T09:15:00+07:00", "Snack", 30_000L),    // 5 days ago (within 7 days and month)
            SampleTx("TRX-004", "2026-11-02T11:00:00+07:00", "Sembako", 100_000L), // 19 days ago (outside 7 days, within month)
            SampleTx("TRX-005", "2026-10-25T16:00:00+07:00", "Minuman", 40_000L)   // Last month (outside month)
        )

        // Filter: TODAY ("2026-11-21")
        val todayTx = transactions.filter {
            val d = it.date.substring(0, 10)
            d >= "2026-11-21" && d <= "2026-11-21"
        }
        assertEquals(1, todayTx.size)
        assertEquals(50_000L, todayTx.sumOf { it.amount })

        // Filter: WEEK (last 7 days: "2026-11-15" to "2026-11-21")
        val weekTx = transactions.filter {
            val d = it.date.substring(0, 10)
            d >= "2026-11-15" && d <= "2026-11-21"
        }
        assertEquals(3, weekTx.size)
        assertEquals(105_000L, weekTx.sumOf { it.amount })

        // Filter: MONTH ("2026-11-01" to "2026-11-30")
        val monthTx = transactions.filter {
            val d = it.date.substring(0, 10)
            d >= "2026-11-01" && d <= "2026-11-30"
        }
        assertEquals(4, monthTx.size)
        assertEquals(205_000L, monthTx.sumOf { it.amount })

        // Filter: ALL
        assertEquals(5, transactions.size)
        assertEquals(245_000L, transactions.sumOf { it.amount })
    }
}
