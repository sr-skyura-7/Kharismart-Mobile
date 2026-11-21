package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class CategorySalesSummary(
    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "category_name")
    val categoryName: String,

    @ColumnInfo(name = "total_units_sold")
    val totalUnitsSold: Int,

    @ColumnInfo(name = "total_sales_revenue")
    val totalSalesRevenue: Long
)
