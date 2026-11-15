package com.tokokharisma.kharismart.ui.screens.inventory

import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product

data class InventoryUiState(
    val isLoading: Boolean = true,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null, // null = Semua Kategori
    val searchQuery: String = "",
    val filterLowStockOnly: Boolean = false,

    // Dialog & Action States
    val selectedProductForAction: Product? = null,
    val showRestockDialog: Boolean = false,
    val showOpnameDialog: Boolean = false,
    val showCategoryDialog: Boolean = false,

    val message: String? = null,
    val errorMessage: String? = null
)
