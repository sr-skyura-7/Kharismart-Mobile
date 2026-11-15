package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debt_payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["debt_id"],
            childColumns = ["debt_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["debt_id"]),
        Index(value = ["date"])
    ]
)
data class DebtPaymentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "payment_id")
    val paymentId: Long = 0,

    @ColumnInfo(name = "debt_id")
    val debtId: Long,

    @ColumnInfo(name = "amount")
    val amount: Long,

    @ColumnInfo(name = "method")
    val method: String, // "cash" or "qris"

    @ColumnInfo(name = "date")
    val date: String, // ISO-8601 string

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
