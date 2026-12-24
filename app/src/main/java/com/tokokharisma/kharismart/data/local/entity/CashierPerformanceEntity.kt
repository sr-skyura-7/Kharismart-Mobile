package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class CashierPerformanceEntity(
    @ColumnInfo(name = "userId")
    val userId: Long,

    @ColumnInfo(name = "userName")
    val userName: String,

    @ColumnInfo(name = "transactionCount")
    val transactionCount: Int,

    @ColumnInfo(name = "totalRevenue")
    val totalRevenue: Long
)
