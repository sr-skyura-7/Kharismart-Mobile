package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.ExpiryStatus
import com.tokokharisma.kharismart.domain.model.ProductBatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpiryBatchFefoTest {

    @Test
    fun `batch status classifies expired, expiring soon, and safe dates accurately`() {
        val today = "2026-12-24"
        val expired = ProductBatch(
            productId = 1L,
            remainingQty = 4,
            expiryDate = "2026-12-20",
            receivedAt = "2026-09-01T08:00:00"
        )
        val dueToday = ProductBatch(
            productId = 1L,
            remainingQty = 3,
            expiryDate = "2026-12-24",
            receivedAt = "2026-10-01T08:00:00"
        )
        val soon = ProductBatch(
            productId = 1L,
            remainingQty = 10,
            expiryDate = "2027-01-10",
            receivedAt = "2026-11-01T08:00:00"
        )
        val safe = ProductBatch(
            productId = 1L,
            remainingQty = 20,
            expiryDate = "2027-06-01",
            receivedAt = "2026-12-01T08:00:00"
        )

        assertEquals(ExpiryStatus.EXPIRED, expired.status(warningDays = 30, todayDateStr = today))
        assertEquals(ExpiryStatus.EXPIRING_SOON, dueToday.status(warningDays = 30, todayDateStr = today))
        assertEquals(ExpiryStatus.EXPIRING_SOON, soon.status(warningDays = 30, todayDateStr = today))
        assertEquals(ExpiryStatus.SAFE, safe.status(warningDays = 30, todayDateStr = today))
        assertTrue(expired.daysUntilExpiry(today) < 0)
        assertEquals(0L, dueToday.daysUntilExpiry(today))
    }

    @Test
    fun `invalid expiry date falls back safely to SAFE status`() {
        val malformed = ProductBatch(
            productId = 1L,
            remainingQty = 5,
            expiryDate = "invalid-date",
            receivedAt = "2026-12-01T08:00:00"
        )
        assertEquals(ExpiryStatus.SAFE, malformed.status(warningDays = 30, todayDateStr = "2026-12-24"))
    }
}
