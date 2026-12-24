package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_returns",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["transaction_id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaction_id"]),
        Index(value = ["user_id"]),
        Index(value = ["date"])
    ]
)
data class TransactionReturnEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "return_id")
    val returnId: Long = 0,

    @ColumnInfo(name = "transaction_id")
    val transactionId: Long,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "refund_amount")
    val refundAmount: Long,

    @ColumnInfo(name = "refund_method")
    val refundMethod: String, // "cash", "qris", "debt_adjustment"

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
