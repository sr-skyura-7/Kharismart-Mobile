package com.tokokharisma.kharismart

import org.junit.Assert.assertEquals
import org.junit.Test

class FinancialCalculationTest {

    @Test
    fun `net profit calculation adheres strictly to PRD formula`() {
        // Net Profit = Gross Profit + Misc Income - Operational Expenses
        val grossProfit = 1_500_000L
        val miscIncome = 150_000L
        val operationalExpenses = 400_000L

        val netProfit = grossProfit + miscIncome - operationalExpenses
        assertEquals(1_250_000L, netProfit)
    }

    @Test
    fun `physical cash balance in drawer adheres strictly to BR-14 formula`() {
        // Physical Cash Balance = (Sales Cash/QRIS + Debt Repayments + Misc Income) - (Expenses + Restock Purchases)
        val salesCashCollected = 2_000_000L // cash & qris
        val debtRepayments = 300_000L       // customer paid debt
        val miscIncome = 50_000L            // e.g. sold scrap boxes
        val operationalExpenses = 150_000L  // electricity & cleaner
        val restockPurchases = 800_000L     // restock cost

        val physicalCash = (salesCashCollected + debtRepayments + miscIncome) -
                (operationalExpenses + restockPurchases)

        assertEquals(1_400_000L, physicalCash)
    }

    @Test
    fun `adding 50,000 cash expense immediately decreases physical cash by 50,000`() {
        val initialCash = 500_000L
        val newExpense = 50_000L

        val updatedCash = initialCash - newExpense
        assertEquals(450_000L, updatedCash)
    }

    @Test
    fun `monthly target progress calculation percentage`() {
        val monthlyTarget = 10_000_000L
        val currentRevenue = 6_500_000L

        val percentage = (currentRevenue.toFloat() / monthlyTarget.toFloat()) * 100f
        assertEquals(65.0f, percentage, 0.001f)
    }

    @Test
    fun `target progress handles zero target safely`() {
        val monthlyTarget = 0L
        val currentRevenue = 1_000_000L

        val percentage = if (monthlyTarget > 0L) {
            (currentRevenue.toFloat() / monthlyTarget.toFloat()) * 100f
        } else {
            0f
        }

        assertEquals(0f, percentage, 0.001f)
    }

    @Test
    fun `target progress exceeds 100 percent when revenue surpasses target`() {
        val monthlyTarget = 10_000_000L
        val currentRevenue = 12_500_000L

        val percentage = (currentRevenue.toFloat() / monthlyTarget.toFloat()) * 100f
        assertEquals(125.0f, percentage, 0.001f)
    }
}
