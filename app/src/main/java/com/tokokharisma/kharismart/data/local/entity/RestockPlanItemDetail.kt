package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class RestockPlanItemDetail(
    @ColumnInfo(name = "item_id")
    val itemId: Long,

    @ColumnInfo(name = "plan_id")
    val planId: Long,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "product_name")
    val productName: String,

    @ColumnInfo(name = "barcode")
    val barcode: String?,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "category_name")
    val categoryName: String,

    @ColumnInfo(name = "current_stock")
    val currentStock: Int,

    @ColumnInfo(name = "min_stock")
    val minStock: Int,

    @ColumnInfo(name = "quantity_planned")
    val quantityPlanned: Int,

    @ColumnInfo(name = "cost_price")
    val costPrice: Long,

    @ColumnInfo(name = "selling_price")
    val sellingPrice: Long,

    @ColumnInfo(name = "is_received")
    val isReceived: Boolean,

    @ColumnInfo(name = "notes")
    val notes: String?
)
