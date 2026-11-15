package com.tokokharisma.kharismart.domain.model

data class TransactionRecord(
    val transactionId: Long = 0,
    val userId: Long,
    val cashierName: String = "",
    val receiptNo: String,
    val date: String,
    val method: String, // "cash", "qris", "credit"
    val total: Long,
    val paid: Long,
    val changeDue: Long,
    val totalCost: Long,
    val grossProfit: Long,
    val discount: Long = 0,
    val notes: String? = null,
    val items: List<TransactionItemRecord> = emptyList()
)

data class TransactionItemRecord(
    val itemId: Long = 0,
    val transactionId: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val price: Long,
    val costPrice: Long,
    val subtotal: Long
)
