package com.tokokharisma.kharismart.ui.screens.inventory

import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductBatch
import com.tokokharisma.kharismart.domain.model.StockMovement

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val product: Product? = null,
    val stockMovements: List<StockMovement> = emptyList(),
    val batches: List<ProductBatch> = emptyList(),
    val showRestockDialog: Boolean = false,
    val restockQuantity: String = "",
    val restockCostPrice: String = "",
    val restockNotes: String = "",
    val restockExpiryDate: String = "",
    val isRestocking: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val profitPerUnit: Long get() = if (product != null) product.price - product.costPrice else 0L
    val profitMarginPercent: Double get() = if (product != null && product.costPrice > 0) {
        ((product.price - product.costPrice).toDouble() / product.costPrice) * 100
    } else 0.0
    val totalStockCostValue: Long get() = if (product != null) product.stock * product.costPrice else 0L
    val totalStockSellingValue: Long get() = if (product != null) product.stock * product.price else 0L
    val totalPotentialProfit: Long get() = if (product != null) product.stock * profitPerUnit else 0L
}
