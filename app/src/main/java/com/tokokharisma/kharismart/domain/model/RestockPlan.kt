package com.tokokharisma.kharismart.domain.model

data class RestockPlan(
    val planId: Long = 0,
    val title: String,
    val status: String = "draft", // "draft", "completed", "cancelled"
    val budgetLimit: Long? = null,
    val notes: String? = null,
    val createdAt: String = "",
    val completedAt: String? = null,
    val items: List<RestockPlanItem> = emptyList()
) {
    val totalCost: Long get() = items.sumOf { it.subtotal }
    val totalQuantity: Int get() = items.sumOf { it.quantityPlanned }
    val itemCount: Int get() = items.size
    val isOverBudget: Boolean get() = budgetLimit != null && budgetLimit > 0 && totalCost > budgetLimit
}

data class RestockPlanItem(
    val itemId: Long = 0,
    val planId: Long,
    val productId: Long,
    val productName: String,
    val barcode: String? = null,
    val categoryId: Long,
    val categoryName: String,
    val currentStock: Int,
    val minStock: Int,
    val quantityPlanned: Int,
    val costPrice: Long,
    val sellingPrice: Long,
    val isReceived: Boolean = false,
    val notes: String? = null
) {
    val subtotal: Long get() = quantityPlanned.toLong() * costPrice
    val isLowStock: Boolean get() = currentStock <= minStock
}

data class CategoryRestockAnalysis(
    val categoryId: Long,
    val categoryName: String,
    val itemCount: Int,
    val totalQuantity: Int,
    val totalCost: Long,
    val costSharePercentage: Float, // Persentase dari total biaya restok saat ini
    val salesRevenue30Days: Long, // Omzet kategori dalam 30 hari terakhir
    val salesSharePercentage: Float, // Persentase omzet kategori dari total omzet toko
    val isOverbudgetRisk: Boolean, // Peringatan jika alokasi belanja jauh melebihi kontribusi omzet
    val isFastMoving: Boolean // True jika penjualan aktif / berkontribusi signifikan
)
