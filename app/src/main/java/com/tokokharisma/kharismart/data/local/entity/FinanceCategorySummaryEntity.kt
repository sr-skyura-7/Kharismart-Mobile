package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo

data class FinanceCategorySummaryEntity(
    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "totalAmount")
    val totalAmount: Long,

    @ColumnInfo(name = "recordCount")
    val recordCount: Int
)
