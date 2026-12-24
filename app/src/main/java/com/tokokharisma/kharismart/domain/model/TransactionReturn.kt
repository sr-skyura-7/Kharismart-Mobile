package com.tokokharisma.kharismart.domain.model

data class ReturnItemRequest(
    val transactionItemId: Long,
    val productId: Long,
    val quantityToReturn: Int,
    val conversionQty: Int = 1,
    val unitName: String = "pcs",
    val unitPrice: Long,
    val restock: Boolean = true
) {
    val baseQuantityToReturn: Int get() = quantityToReturn * conversionQty.coerceAtLeast(1)
    val refundSubtotal: Long get() = quantityToReturn * unitPrice
}

data class TransactionReturn(
    val returnId: Long = 0,
    val transactionId: Long,
    val userId: Long,
    val date: String,
    val refundAmount: Long,
    val refundMethod: String, // "cash", "qris", "debt_adjustment"
    val reason: String,
    val notes: String? = null,
    val items: List<TransactionReturnItem> = emptyList()
)

data class TransactionReturnItem(
    val returnItemId: Long = 0,
    val returnId: Long = 0,
    val transactionItemId: Long,
    val productId: Long,
    val quantityReturned: Int,
    val quantityBase: Int = 1,
    val unitName: String = "pcs",
    val refundSubtotal: Long,
    val restock: Boolean
)
