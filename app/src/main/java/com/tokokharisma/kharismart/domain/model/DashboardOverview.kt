package com.tokokharisma.kharismart.domain.model

data class DashboardOverview(
    val physicalCashBalance: Long = 0L,         // Saldo Kas Fisik di Laci (BR-14)
    val totalRevenue: Long = 0L,                // Omset Penjualan (Cash + QRIS + Credit)
    val grossProfit: Long = 0L,                 // Laba Kotor (Revenue - HPP)
    val netProfit: Long = 0L,                   // Laba Bersih (Gross Profit + Misc Income - Operational Expenses)
    val totalReceivables: Long = 0L,            // Total Piutang Pelanggan Belum Lunas
    val totalIncome: Long = 0L,                 // Total Pemasukan Lain-lain Manual
    val totalExpense: Long = 0L,                // Total Biaya Operasional Manual
    val totalRestockCost: Long = 0L,            // Total Pengeluaran Pembelian Stok (Restock)
    val totalCashFromSales: Long = 0L,          // Uang Masuk dari Penjualan Tunai/QRIS
    val totalDebtPayments: Long = 0L,           // Uang Masuk dari Pelunasan Hutang
    val monthlyRevenueTarget: Long = 10_000_000L, // Target Omset Bulanan
    val targetProgressPercentage: Float = 0f,   // Persentase capaian target (0f .. 100f+)
    val topSellingProducts: List<TopSellingProduct> = emptyList(),
    val topCategories: List<CategoryRevenueAnalytics> = emptyList(),
    val lowStockCount: Int = 0
)

data class TopSellingProduct(
    val productId: Long,
    val productName: String,
    val totalQuantitySold: Int,
    val totalRevenue: Long
)
