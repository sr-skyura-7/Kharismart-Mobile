package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductPriceTier
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiUnitAndWholesaleTest {

    private val indomie = Product(
        productId = 1L,
        barcode = "8991234567890",
        name = "Indomie Goreng",
        categoryId = 1L,
        price = 3_500L,
        costPrice = 2_800L,
        stock = 100,
        baseUnit = "pcs",
        units = listOf(
            ProductUnit(
                unitId = 10L,
                productId = 1L,
                unitName = "Dus",
                conversionQty = 40,
                sellingPrice = 128_000L,
                costPrice = 110_000L,
                barcode = "8991234567899"
            )
        ),
        priceTiers = listOf(
            ProductPriceTier(tierId = 1L, productId = 1L, minQty = 5, unitPrice = 3_200L),
            ProductPriceTier(tierId = 2L, productId = 1L, minQty = 20, unitPrice = 3_000L)
        )
    )

    @Test
    fun `base unit cart item uses retail price below wholesale tier`() {
        val item = CartItem(product = indomie, quantity = 3)
        assertEquals("pcs", item.unitName)
        assertEquals(1, item.conversionQty)
        assertEquals(3, item.baseQuantity)
        assertEquals(3_500L, item.effectivePrice)
        assertEquals(10_500L, item.subtotal)
        assertEquals(8_400L, item.cogsSubtotal)
        assertFalse(item.isWholesaleApplied)
        assertNull(item.matchingTier)
    }

    @Test
    fun `wholesale tier automatically applies at min qty and picks highest matching tier`() {
        val tier1Item = CartItem(product = indomie, quantity = 5)
        assertTrue(tier1Item.isWholesaleApplied)
        assertEquals(3_200L, tier1Item.effectivePrice)
        assertEquals(16_000L, tier1Item.subtotal)

        val tier2Item = CartItem(product = indomie, quantity = 25)
        assertTrue(tier2Item.isWholesaleApplied)
        assertEquals(3_000L, tier2Item.effectivePrice)
        assertEquals(75_000L, tier2Item.subtotal)
    }

    @Test
    fun `custom price override disables wholesale badge`() {
        val item = CartItem(product = indomie, quantity = 20, customPrice = 2_900L)
        assertFalse(item.isWholesaleApplied)
        assertEquals(2_900L, item.effectivePrice)
        assertEquals(58_000L, item.subtotal)
    }

    @Test
    fun `alternate unit converts base stock and uses unit price and cost override`() {
        val dus = indomie.units.first()
        val item = CartItem(product = indomie, quantity = 2, selectedUnit = dus)
        assertEquals("Dus", item.unitName)
        assertEquals(40, item.conversionQty)
        assertEquals(80, item.baseQuantity)
        assertEquals(128_000L, item.effectivePrice)
        assertEquals(256_000L, item.subtotal)
        assertEquals(220_000L, item.cogsSubtotal)
        assertEquals("1:10", item.cartKey)
    }

    @Test
    fun `return item request calculates base quantity accurately for multi-unit item`() {
        val req = ReturnItemRequest(
            transactionItemId = 5L,
            productId = 1L,
            quantityToReturn = 1,
            conversionQty = 40,
            unitName = "Dus",
            unitPrice = 128_000L,
            restock = true
        )
        assertEquals(40, req.baseQuantityToReturn)
        assertEquals(128_000L, req.refundSubtotal)
    }
}
