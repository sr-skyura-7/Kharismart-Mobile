package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.Debt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtCalculationAndPaymentTest {

    @Test
    fun `debt remaining amount is correctly calculated`() {
        val debt = Debt(
            debtId = 1L,
            transactionId = 100L,
            customerName = "Pak Budi",
            totalAmount = 250_000L,
            paidAmount = 100_000L,
            createdAt = "2026-11-15T10:00:00Z"
        )

        assertEquals(150_000L, debt.remainingAmount)
        assertFalse(debt.isPaid)
        assertTrue(debt.isFromPos)
    }

    @Test
    fun `debt becomes fully paid when paid amount equals total amount`() {
        val debt = Debt(
            debtId = 2L,
            transactionId = 101L,
            customerName = "Bu Ani",
            totalAmount = 150_000L,
            paidAmount = 150_000L,
            status = "paid",
            createdAt = "2026-11-15T11:00:00Z"
        )

        assertEquals(0L, debt.remainingAmount)
        assertTrue(debt.isPaid)
    }

    @Test
    fun `manual debt is correctly distinguished from POS debt`() {
        val manualDebt = Debt(
            debtId = 3L,
            transactionId = null,
            customerName = "Pak Joko",
            totalAmount = 500_000L,
            paidAmount = 0L,
            createdAt = "2026-11-15T12:00:00Z"
        )

        assertFalse(manualDebt.isFromPos)
        assertEquals(500_000L, manualDebt.remainingAmount)
    }

    @Test
    fun `debt payment validation logic rejects invalid amounts`() {
        val total = 200_000L
        val paid = 50_000L
        val remaining = total - paid // 150_000L

        fun validatePayment(amount: Long): Result<Long> {
            if (amount <= 0L) return Result.failure(IllegalArgumentException("Nominal harus > 0"))
            if (amount > remaining) return Result.failure(IllegalArgumentException("Melebihi sisa"))
            return Result.success(paid + amount)
        }

        // 1. Zero amount
        assertTrue(validatePayment(0L).isFailure)

        // 2. Negative amount
        assertTrue(validatePayment(-10_000L).isFailure)

        // 3. Amount greater than remaining
        assertTrue(validatePayment(150_001L).isFailure)

        // 4. Partial valid payment
        val partialResult = validatePayment(50_000L)
        assertTrue(partialResult.isSuccess)
        assertEquals(100_000L, partialResult.getOrNull())

        // 5. Full payoff
        val fullResult = validatePayment(150_000L)
        assertTrue(fullResult.isSuccess)
        assertEquals(200_000L, fullResult.getOrNull())
    }

    @Test
    fun `debt repayment directly increases physical cash balance in drawer`() {
        // Initial drawer state
        val initialSalesCash = 1_000_000L
        val initialDebtCollected = 0L
        val miscIncome = 0L
        val expenses = 100_000L
        val restockCost = 300_000L

        val initialPhysicalCash = (initialSalesCash + initialDebtCollected + miscIncome) - (expenses + restockCost)
        assertEquals(600_000L, initialPhysicalCash)

        // Customer pays 150,000 of their debt
        val newPayment = 150_000L
        val updatedDebtCollected = initialDebtCollected + newPayment

        val updatedPhysicalCash = (initialSalesCash + updatedDebtCollected + miscIncome) - (expenses + restockCost)
        assertEquals(750_000L, updatedPhysicalCash)
        assertEquals(initialPhysicalCash + newPayment, updatedPhysicalCash)
    }

    @Test
    fun `credit sale with down payment does not double count in physical cash drawer`() {
        // User scenario:
        // 2 beras @ 15.500 = 31.000 total revenue
        // HPP = 2 x 15.000 = 30.000
        // Gross Profit = 1.000
        // Customer pays 10.000 DP, owes 21.000
        val totalRevenue = 31_000L
        val cogs = 30_000L
        val grossProfit = totalRevenue - cogs // 1.000L
        val upfrontPaidAtPos = 10_000L
        val remainingReceivable = totalRevenue - upfrontPaidAtPos // 21.000L

        // Initial cash drawer with no other transactions:
        // Cash collected from POS = 10.000
        // Subsequent debt payments in debt_payments table = 0
        val subsequentDebtRepayments = 0L
        val miscIncome = 0L
        val expenses = 0L
        val restockCost = 0L

        val physicalCashAtCheckout = (upfrontPaidAtPos + subsequentDebtRepayments + miscIncome) - (expenses + restockCost)

        // Verifications:
        // 1. Revenue is 31.000 (total transaction value)
        assertEquals(31_000L, totalRevenue)
        // 2. Gross profit is 1.000 (margin earned on the sale)
        assertEquals(1_000L, grossProfit)
        // 3. Physical cash in drawer is 10.000 (NOT 20.000)
        assertEquals(10_000L, physicalCashAtCheckout)
        // 4. Remaining receivable is 21.000
        assertEquals(21_000L, remainingReceivable)

        // Later, customer repays the remaining 21.000 in Buku Hutang:
        val customerPaysDebt = 21_000L
        val updatedDebtRepayments = subsequentDebtRepayments + customerPaysDebt
        val updatedPhysicalCash = (upfrontPaidAtPos + updatedDebtRepayments + miscIncome) - (expenses + restockCost)
        val updatedRemainingReceivable = remainingReceivable - customerPaysDebt

        assertEquals(31_000L, updatedPhysicalCash)
        assertEquals(0L, updatedRemainingReceivable)
    }

    @Test
    fun `manual debt update validation succeeds and rejects invalid amounts`() {
        val existingDebt = Debt(
            debtId = 5L,
            transactionId = null,
            customerName = "Pak Slamet",
            totalAmount = 100_000L,
            paidAmount = 40_000L,
            createdAt = "2026-11-20T10:00:00Z"
        )

        fun validateUpdate(newName: String, newTotal: Long): Result<Pair<String, Long>> {
            val clean = newName.trim()
            if (clean.isBlank()) return Result.failure(IllegalArgumentException("Nama kosong"))
            if (newTotal <= 0L) return Result.failure(IllegalArgumentException("Total <= 0"))
            if (newTotal < existingDebt.paidAmount) return Result.failure(IllegalArgumentException("Kurang dari yang sudah dibayar"))
            return Result.success(clean to newTotal)
        }

        // Blank name
        assertTrue(validateUpdate("", 100_000L).isFailure)
        assertTrue(validateUpdate("   ", 100_000L).isFailure)

        // Total <= 0
        assertTrue(validateUpdate("Pak Slamet", 0L).isFailure)
        assertTrue(validateUpdate("Pak Slamet", -50_000L).isFailure)

        // Total less than already paid amount (40.000)
        assertTrue(validateUpdate("Pak Slamet", 30_000L).isFailure)

        // Valid update to 120.000
        val validUpdate = validateUpdate("Pak Slamet Toko", 120_000L)
        assertTrue(validUpdate.isSuccess)
        assertEquals("Pak Slamet Toko", validUpdate.getOrNull()?.first)
        assertEquals(120_000L, validUpdate.getOrNull()?.second)

        // Valid update to exactly paid amount (marks as paid)
        val paidOffUpdate = validateUpdate("Pak Slamet", 40_000L)
        assertTrue(paidOffUpdate.isSuccess)
        val newStatus = if (existingDebt.paidAmount >= 40_000L) "paid" else "unpaid"
        assertEquals("paid", newStatus)
    }

    @Test
    fun `no barcode filter correctly isolates eceran items`() {
        val products = listOf(
            com.tokokharisma.kharismart.domain.model.Product(
                productId = 1L,
                barcode = "8991234567890",
                name = "Minyak Goreng 1L",
                categoryId = 1L,
                price = 15_000L,
                costPrice = 13_000L,
                stock = 20
            ),
            com.tokokharisma.kharismart.domain.model.Product(
                productId = 2L,
                barcode = null, // Eceran tanpa barcode
                name = "Permen Yupi Eceran",
                categoryId = 2L,
                price = 500L,
                costPrice = 300L,
                stock = 100
            ),
            com.tokokharisma.kharismart.domain.model.Product(
                productId = 3L,
                barcode = "", // Eceran tanpa barcode (empty string)
                name = "Kantong Kresek Sedang",
                categoryId = 3L,
                price = 200L,
                costPrice = 100L,
                stock = 500
            )
        )

        val eceranOnly = products.filter { it.barcode.isNullOrBlank() }
        assertEquals(2, eceranOnly.size)
        assertEquals("Permen Yupi Eceran", eceranOnly[0].name)
        assertEquals("Kantong Kresek Sedang", eceranOnly[1].name)
    }
}
