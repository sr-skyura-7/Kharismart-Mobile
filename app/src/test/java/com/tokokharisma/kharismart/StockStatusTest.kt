package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.ui.components.StockStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class StockStatusTest {

    @Test
    fun `stock zero or negative returns OUT_OF_STOCK`() {
        assertEquals(StockStatus.OUT_OF_STOCK, StockStatus.fromStock(0, 5))
        assertEquals(StockStatus.OUT_OF_STOCK, StockStatus.fromStock(-1, 5))
        assertEquals(StockStatus.OUT_OF_STOCK, StockStatus.fromStock(-100, 10))
    }

    @Test
    fun `stock less than or equal to minStock returns RUNNING_LOW`() {
        assertEquals(StockStatus.RUNNING_LOW, StockStatus.fromStock(1, 5))
        assertEquals(StockStatus.RUNNING_LOW, StockStatus.fromStock(3, 5))
        assertEquals(StockStatus.RUNNING_LOW, StockStatus.fromStock(5, 5)) // exactly at threshold
    }

    @Test
    fun `stock greater than minStock returns SAFE`() {
        assertEquals(StockStatus.SAFE, StockStatus.fromStock(6, 5))
        assertEquals(StockStatus.SAFE, StockStatus.fromStock(50, 5))
        assertEquals(StockStatus.SAFE, StockStatus.fromStock(1000, 10))
    }
}
