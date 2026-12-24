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
    val status: String = "completed", // "completed", "voided", "partial_return", "returned"
    val voidReason: String? = null,
    val voidedAt: String? = null,
    val voidedBy: Long? = null,
    val items: List<TransactionItemRecord> = emptyList()
) {
    val isVoided: Boolean get() = status == "voided"
    val hasReturn: Boolean get() = status == "partial_return" || status == "returned"
}

data class TransactionItemRecord(
    val itemId: Long = 0,
    val transactionId: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val price: Long,
    val costPrice: Long,
    val subtotal: Long,
    val unitName: String = "pcs",
    val conversionQty: Int = 1,
    val isWholesale: Boolean = false
) {
    val baseQuantity: Int get() = quantity * conversionQty.coerceAtLeast(1)
}
