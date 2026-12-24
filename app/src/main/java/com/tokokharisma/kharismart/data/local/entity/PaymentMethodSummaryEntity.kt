package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class PaymentMethodSummaryEntity(
    @ColumnInfo(name = "method")
    val method: String,

    @ColumnInfo(name = "transactionCount")
    val transactionCount: Int,

    @ColumnInfo(name = "totalRevenue")
    val totalRevenue: Long
)
