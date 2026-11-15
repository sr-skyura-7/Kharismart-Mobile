package com.tokokharisma.kharismart.domain.model

import com.tokokharisma.kharismart.ui.components.StockStatus

data class Product(
    val productId: Long = 0,
    val barcode: String? = null,
    val name: String,
    val categoryId: Long,
    val categoryName: String = "",
    val price: Long,
    val costPrice: Long,
    val stock: Int = 0,
    val minStock: Int = 5,
    val photo: String? = null,
    val status: Int = 1
) {
    val stockStatus: StockStatus get() = StockStatus.fromStock(stock, minStock)
    val isActive: Boolean get() = status == 1
}
