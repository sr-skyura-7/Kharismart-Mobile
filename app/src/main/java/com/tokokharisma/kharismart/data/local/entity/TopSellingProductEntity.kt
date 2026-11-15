package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class TopSellingProductEntity(
    @ColumnInfo(name = "productId")
    val productId: Long,

    @ColumnInfo(name = "productName")
    val productName: String,

    @ColumnInfo(name = "totalQuantitySold")
    val totalQuantitySold: Int,

    @ColumnInfo(name = "totalRevenue")
    val totalRevenue: Long
)
