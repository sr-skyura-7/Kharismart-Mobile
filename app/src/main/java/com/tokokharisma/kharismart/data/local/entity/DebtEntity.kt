package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debts",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["transaction_id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaction_id"], unique = true),
        Index(value = ["customer_name"]),
        Index(value = ["status"])
    ]
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "debt_id")
    val debtId: Long = 0,

    @ColumnInfo(name = "transaction_id")
    val transactionId: Long? = null, // null if manual debt

    @ColumnInfo(name = "customer_name")
    val customerName: String,

    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,

    @ColumnInfo(name = "paid_amount")
    val paidAmount: Long = 0L,

    @ColumnInfo(name = "status")
    val status: String = "unpaid", // "unpaid", "paid"

    @ColumnInfo(name = "created_at")
    val createdAt: String,

    @ColumnInfo(name = "due_date")
    val dueDate: String? = null
)
