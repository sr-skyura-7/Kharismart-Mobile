package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartCalculationTest {

    private val sampleProduct = Product(
        productId = 1L,
        barcode = "8999999123456",
        name = "Minyak Goreng 2L",
        categoryId = 1L,
        categoryName = "Sembako",
        price = 34_000L,
        costPrice = 30_000L,
        stock = 15,
        minStock = 3
    )

    @Test
    fun `cart item calculates effective price and subtotal using default price`() {
        val item = CartItem(product = sampleProduct, quantity = 3)
        assertEquals(34_000L, item.effectivePrice)
        assertEquals(102_000L, item.subtotal)
        assertEquals(90_000L, item.cogsSubtotal)
    }

    @Test
    fun `cart item price override recalculates subtotal properly`() {
        // Cashier gives special wholesale price of 32,000
        val item = CartItem(product = sampleProduct, quantity = 5, customPrice = 32_000L)
        assertEquals(32_000L, item.effectivePrice)
        assertEquals(160_000L, item.subtotal)
        assertEquals(150_000L, item.cogsSubtotal) // COGS remains unchanged
    }

    @Test
    fun `cart total calculation with discount subtraction`() {
        val item1 = CartItem(product = sampleProduct, quantity = 2) // 68,000
        val product2 = sampleProduct.copy(productId = 2L, price = 12_000L, costPrice = 10_000L)
        val item2 = CartItem(product = product2, quantity = 3) // 36,000

        val cart = listOf(item1, item2)
        val grossTotal = cart.sumOf { it.subtotal }
        assertEquals(104_000L, grossTotal)

        val discount = 4_000L
        val finalTotal = (grossTotal - discount).coerceAtLeast(0L)
        assertEquals(100_000L, finalTotal)

        val totalCost = cart.sumOf { it.cogsSubtotal } // (30k*2) + (10k*3) = 60k + 30k = 90k
        assertEquals(90_000L, totalCost)

        val grossProfit = finalTotal - totalCost
        assertEquals(10_000L, grossProfit)
    }

    @Test
    fun `prive personal consumption calculation zeroes final bill and retains cogs loss`() {
        val item1 = CartItem(product = sampleProduct, quantity = 2) // 34k * 2 = 68k, cost = 30k * 2 = 60k
        val cart = listOf(item1)
        val grossTotal = cart.sumOf { it.subtotal }
        assertEquals(68_000L, grossTotal)

        // Prive zeroes out the bill via 100% discount
        val validDiscount = grossTotal
        val finalTotal = grossTotal - validDiscount
        assertEquals(0L, finalTotal)

        val totalCost = cart.sumOf { it.cogsSubtotal }
        assertEquals(60_000L, totalCost)

        // Store margin drops by COGS because no revenue was received
        val grossProfit = finalTotal - totalCost
        assertEquals(-60_000L, grossProfit)
    }

    @Test
    fun `discount cannot exceed gross subtotal`() {
        val item = CartItem(product = sampleProduct, quantity = 1) // 34,000
        val grossTotal = item.subtotal
        val discount = 50_000L // excessive discount

        val validDiscount = discount.coerceIn(0L, grossTotal)
        assertEquals(34_000L, validDiscount)

        val finalTotal = grossTotal - validDiscount
        assertEquals(0L, finalTotal)
    }

    @Test
    fun `cash change calculation`() {
        val finalTotal = 75_000L
        val cashPaid = 100_000L
        val changeDue = cashPaid - finalTotal

        assertEquals(25_000L, changeDue)
        assertTrue(changeDue >= 0)
    }

    @Test
    fun `cash payment insufficient returns negative difference`() {
        val finalTotal = 120_000L
        val cashPaid = 100_000L
        val changeDue = cashPaid - finalTotal

        assertEquals(-20_000L, changeDue)
        assertTrue(changeDue < 0)
    }

    @Test
    fun `debt remaining calculation and paid status`() {
        val debtUnpaid = Debt(
            debtId = 1L,
            customerName = "Bu Ani",
            totalAmount = 150_000L,
            paidAmount = 50_000L, // paid 50k upfront (split payment)
            status = "unpaid",
            createdAt = "2026-11-15T10:00:00+07:00"
        )
        assertEquals(100_000L, debtUnpaid.remainingAmount)
        assertFalse(debtUnpaid.isPaid)

        val debtFullyPaid = debtUnpaid.copy(paidAmount = 150_000L, status = "paid")
        assertEquals(0L, debtFullyPaid.remainingAmount)
        assertTrue(debtFullyPaid.isPaid)
    }
}
