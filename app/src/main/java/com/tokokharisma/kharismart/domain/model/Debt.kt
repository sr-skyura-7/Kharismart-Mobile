package com.tokokharisma.kharismart.domain.model

data class Debt(
    val debtId: Long = 0,
    val transactionId: Long? = null,
    val customerName: String,
    val totalAmount: Long,
    val paidAmount: Long = 0L,
    val status: String = "unpaid",
    val createdAt: String,
    val dueDate: String? = null
) {
    val remainingAmount: Long get() = (totalAmount - paidAmount).coerceAtLeast(0L)
    val isPaid: Boolean get() = status == "paid" || remainingAmount <= 0L
    val isFromPos: Boolean get() = transactionId != null
}

data class DebtPayment(
    val paymentId: Long = 0,
    val debtId: Long,
    val amount: Long,
    val method: String, // "cash" or "qris"
    val date: String,
    val notes: String? = null
)
