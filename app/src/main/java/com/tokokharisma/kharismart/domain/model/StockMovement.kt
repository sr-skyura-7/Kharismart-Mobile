package com.tokokharisma.kharismart.domain.model

data class StockMovement(
    val movementId: Long = 0,
    val productId: Long,
    val transactionId: Long? = null,
    val type: String, // "initial", "restock", "sale", "adjustment"
    val quantityChange: Int,
    val stockAfter: Int,
    val totalCost: Long? = null,
    val notes: String? = null,
    val createdAt: String
)
