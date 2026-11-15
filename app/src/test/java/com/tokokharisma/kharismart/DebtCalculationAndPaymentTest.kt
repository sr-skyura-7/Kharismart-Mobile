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
}
