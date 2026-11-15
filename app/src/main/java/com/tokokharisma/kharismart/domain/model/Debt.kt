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
    val remainingAmount: Long get() = totalAmount - paidAmount
    val isPaid: Boolean get() = status == "paid" || remainingAmount <= 0
}
