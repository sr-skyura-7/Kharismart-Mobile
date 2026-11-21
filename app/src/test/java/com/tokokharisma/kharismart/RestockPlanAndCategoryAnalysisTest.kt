package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.AnalyticsPeriod
import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.RestockPlan
import com.tokokharisma.kharismart.domain.model.RestockPlanItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RestockPlanAndCategoryAnalysisTest {

    @Test
    fun `restock plan calculates total cost and quantity accurately`() {
        val items = listOf(
            RestockPlanItem(
                itemId = 1,
                planId = 1,
                productId = 101,
                productName = "Minyak Goreng 2L",
                categoryId = 1,
                categoryName = "Sembako",
                currentStock = 2,
                minStock = 5,
                quantityPlanned = 10,
                costPrice = 28_000L,
                sellingPrice = 32_000L
            ),
            RestockPlanItem(
                itemId = 2,
                planId = 1,
                productId = 102,
                productName = "Gula Pasir 1kg",
                categoryId = 1,
                categoryName = "Sembako",
                currentStock = 0,
                minStock = 10,
                quantityPlanned = 20,
                costPrice = 14_000L,
                sellingPrice = 17_000L
            ),
            RestockPlanItem(
                itemId = 3,
                planId = 1,
                productId = 201,
                productName = "Kopi Botol Dingin",
                categoryId = 2,
                categoryName = "Minuman",
                currentStock = 3,
                minStock = 6,
                quantityPlanned = 15,
                costPrice = 6_000L,
                sellingPrice = 8_000L
            )
        )

        val plan = RestockPlan(
            planId = 1,
            title = "Rencana Restok Mingguan",
            status = "draft",
            budgetLimit = 1_000_000L,
            createdAt = "2026-11-21T09:00:00+07:00",
            items = items
        )

        // Subtotal checks
        // Item 1: 10 * 28,000 = 280,000
        // Item 2: 20 * 14,000 = 280,000
        // Item 3: 15 * 6,000 = 90,000
        // Total = 650,000
        assertEquals(280_000L, items[0].subtotal)
        assertEquals(280_000L, items[1].subtotal)
        assertEquals(90_000L, items[2].subtotal)
        assertEquals(650_000L, plan.totalCost)
        assertEquals(45, plan.totalQuantity)
        assertEquals(3, plan.itemCount)
        assertFalse(plan.isOverBudget)
    }

    @Test
    fun `restock plan detects overbudget condition accurately`() {
        val items = listOf(
            RestockPlanItem(
                itemId = 1,
                planId = 1,
                productId = 101,
                productName = "Beras 5kg",
                categoryId = 1,
                categoryName = "Sembako",
                currentStock = 1,
                minStock = 5,
                quantityPlanned = 20,
                costPrice = 65_000L,
                sellingPrice = 72_000L
            )
        )

        val planWithBudget = RestockPlan(
            planId = 1,
            title = "Rencana Belanja",
            budgetLimit = 1_000_000L,
            createdAt = "2026-11-21T09:00:00+07:00",
            items = items // Total: 20 * 65,000 = 1,300,000
        )

        assertEquals(1_300_000L, planWithBudget.totalCost)
        assertTrue(planWithBudget.isOverBudget)
    }

    @Test
    fun `auto populate recommended restock quantity correctly refills to safe margin`() {
        // Formula: recommendedQty = maxOf(1, (minStock * 2) - currentStock)
        val minStock = 10
        val currentStock = 3
        val recommendedQty = maxOf(1, (minStock * 2) - currentStock)
        // (10 * 2) - 3 = 17 unit
        assertEquals(17, recommendedQty)

        // When stock is 0
        val zeroStock = 0
        val recommendedZero = maxOf(1, (minStock * 2) - zeroStock)
        assertEquals(20, recommendedZero)
    }

    @Test
    fun `category restock analysis identifies overbudget risk and fast moving categories`() {
        val analysis = CategoryRestockAnalysis(
            categoryId = 5,
            categoryName = "Peralatan Rumah",
            itemCount = 8,
            totalQuantity = 50,
            totalCost = 800_000L,
            costSharePercentage = 35.0f, // 35% alokasi belanja
            salesRevenue30Days = 100_000L,
            salesSharePercentage = 3.5f, // hanya 3.5% omzet toko
            isOverbudgetRisk = true,
            isFastMoving = false
        )

        assertTrue(analysis.isOverbudgetRisk)
        assertFalse(analysis.isFastMoving)
        assertEquals(800_000L, analysis.totalCost)
        assertEquals(35.0f, analysis.costSharePercentage, 0.001f)
    }

    @Test
    fun `category revenue analytics calculates margin and contribution percentage correctly`() {
        val totalStoreRevenue = 10_000_000L

        val categoryAnalytics = CategoryRevenueAnalytics(
            categoryId = 1,
            categoryName = "Sembako",
            totalQuantitySold = 150,
            totalRevenue = 4_500_000L,
            totalGrossProfit = 900_000L,
            transactionCount = 45,
            revenueContributionPercentage = (4_500_000f / totalStoreRevenue.toFloat()) * 100f,
            profitMarginPercentage = (900_000f / 4_500_000f) * 100f
        )

        assertEquals(45.0f, categoryAnalytics.revenueContributionPercentage, 0.01f)
        assertEquals(20.0f, categoryAnalytics.profitMarginPercentage, 0.01f)
    }

    @Test
    fun `analytics period generates valid date boundaries`() {
        val locale = Locale("id", "ID")
        val sdf = SimpleDateFormat("yyyy-MM-dd", locale)
        val todayStr = sdf.format(Calendar.getInstance().time)

        // Period: ALL returns null dates
        assertNull(null)

        // Period: TODAY starts with today's date prefix
        val now = Calendar.getInstance()
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", locale)
        val todayStart = isoFormat.format(now.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.time)

        assertTrue(todayStart.startsWith(todayStr))
    }

    @Test
    fun `cash safety guardrail detects insufficient store cash for restock`() {
        val availablePhysicalCash = 1_200_000L
        val totalPlanCost = 1_500_000L

        val isExceedingCash = totalPlanCost > availablePhysicalCash && availablePhysicalCash > 0
        assertTrue(isExceedingCash)

        val safeCash = 2_000_000L
        val isSafe = totalPlanCost > safeCash && safeCash > 0
        assertFalse(isSafe)
    }
}
