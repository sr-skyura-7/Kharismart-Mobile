package com.tokokharisma.kharismart.domain.model

data class DailyRevenuePoint(
    val isoDate: String,
    val shortLabel: String,
    val fullLabel: String,
    val totalRevenue: Long,
    val totalGrossProfit: Long,
    val transactionCount: Int
)

data class PaymentMethodSummary(
    val method: String,
    val label: String,
    val transactionCount: Int,
    val totalRevenue: Long
)

data class FinanceCategorySummary(
    val category: String,
    val type: String, // "income" or "expense"
    val totalAmount: Long,
    val recordCount: Int
)

data class CashierPerformanceSummary(
    val userId: Long,
    val userName: String,
    val transactionCount: Int,
    val totalRevenue: Long
)
