package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoidAndReturnTest {

    @Test
    fun `return item request computes refund subtotal accurately`() {
        val req = ReturnItemRequest(
            transactionItemId = 10L,
            productId = 3L,
            quantityToReturn = 2,
            unitPrice = 15_000L,
            restock = true
        )
        assertEquals(30_000L, req.refundSubtotal)
    }

    @Test
    fun `transaction status helpers reflect completed, voided, partial_return, and returned`() {
        val completed = TransactionRecord(
            transactionId = 1L,
            userId = 1L,
            receiptNo = "TRX-20261224-001",
            date = "2026-12-24T10:00:00",
            method = "cash",
            total = 25_000L,
            paid = 50_000L,
            changeDue = 25_000L,
            totalCost = 18_000L,
            grossProfit = 7_000L
        )
        assertFalse(completed.isVoided)
        assertFalse(completed.hasReturn)

        val voided = completed.copy(status = "voided", voidReason = "Salah input qty")
        assertTrue(voided.isVoided)
        assertFalse(voided.hasReturn)

        val partial = completed.copy(status = "partial_return")
        assertFalse(partial.isVoided)
        assertTrue(partial.hasReturn)

        val fullReturn = completed.copy(status = "returned")
        assertFalse(fullReturn.isVoided)
        assertTrue(fullReturn.hasReturn)
    }
}
