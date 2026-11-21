package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class CategoryRevenueEntity(
    @ColumnInfo(name = "categoryId")
    val categoryId: Long,

    @ColumnInfo(name = "categoryName")
    val categoryName: String,

    @ColumnInfo(name = "totalQuantitySold")
    val totalQuantitySold: Int,

    @ColumnInfo(name = "totalRevenue")
    val totalRevenue: Long,

    @ColumnInfo(name = "totalGrossProfit")
    val totalGrossProfit: Long,

    @ColumnInfo(name = "transactionCount")
    val transactionCount: Int
)
