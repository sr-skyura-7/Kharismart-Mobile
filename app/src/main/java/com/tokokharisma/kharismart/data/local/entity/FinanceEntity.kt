package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "finance",
    indices = [
        Index(value = ["date"]),
        Index(value = ["type"]),
        Index(value = ["category"])
    ]
)
data class FinanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "finance_id")
    val financeId: Long = 0,

    @ColumnInfo(name = "type")
    val type: String, // "income" or "expense"

    @ColumnInfo(name = "category")
    val category: String, // e.g., "Listrik", "Gaji", "Operasional", "Kebersihan", "Sewa", "Pendapatan Lain"

    @ColumnInfo(name = "amount")
    val amount: Long,

    @ColumnInfo(name = "date")
    val date: String, // ISO-8601 string

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
