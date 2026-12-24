package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class DailyRevenueEntity(
    @ColumnInfo(name = "day")
    val day: String,

    @ColumnInfo(name = "totalRevenue")
    val totalRevenue: Long,

    @ColumnInfo(name = "totalGrossProfit")
    val totalGrossProfit: Long,

    @ColumnInfo(name = "transactionCount")
    val transactionCount: Int
)
