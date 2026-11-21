package com.tokokharisma.kharismart.ui.screens.pos

import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.TransactionRecord

data class PosUiState(
    val cartItems: List<CartItem> = emptyList(),
    val discount: Long = 0L,
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val filterNoBarcodeOnly: Boolean = false,
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val isCheckoutDialogOpen: Boolean = false,
    val isPriceOverrideDialogOpen: Boolean = false,
    val itemForPriceOverride: CartItem? = null,
    val isDiscountDialogOpen: Boolean = false,
    val isCameraScannerOpen: Boolean = false,
    val isSuccessDialogOpen: Boolean = false,
    val lastTransaction: TransactionRecord? = null,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
) {
    val subtotal: Long get() = cartItems.sumOf { it.subtotal }
    val finalTotal: Long get() = (subtotal - discount).coerceAtLeast(0L)
    val totalItemsCount: Int get() = cartItems.sumOf { it.quantity }
    val canCheckout: Boolean get() = cartItems.isNotEmpty()
}
