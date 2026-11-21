package com.tokokharisma.kharismart.domain.model

data class CategoryRevenueAnalytics(
    val categoryId: Long,
    val categoryName: String,
    val totalQuantitySold: Int,
    val totalRevenue: Long,
    val totalGrossProfit: Long,
    val transactionCount: Int,
    val revenueContributionPercentage: Float = 0f, // % dari total omzet periode ini
    val profitMarginPercentage: Float = 0f // (grossProfit / revenue) * 100%
)

enum class AnalyticsPeriod(val label: String) {
    TODAY("Hari Ini"),
    WEEK("7 Hari"),
    MONTH("Bulan Ini"),
    ALL("Semua Waktu")
}
