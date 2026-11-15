package com.tokokharisma.kharismart.domain.model

data class FinanceRecord(
    val financeId: Long = 0,
    val type: String, // "income" or "expense"
    val category: String,
    val amount: Long,
    val date: String,
    val notes: String? = null
) {
    val isExpense: Boolean get() = type == "expense"
    val isIncome: Boolean get() = type == "income"
}
