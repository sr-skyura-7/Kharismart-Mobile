package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["receipt_no"], unique = true),
        Index(value = ["user_id"]),
        Index(value = ["date"]),
        Index(value = ["method"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transaction_id")
    val transactionId: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "receipt_no")
    val receiptNo: String, // format: TRX-YYYYMMDD-001

    @ColumnInfo(name = "date")
    val date: String, // ISO-8601 string

    @ColumnInfo(name = "method")
    val method: String, // "cash", "qris", "credit"

    @ColumnInfo(name = "total")
    val total: Long,

    @ColumnInfo(name = "paid")
    val paid: Long,

    @ColumnInfo(name = "change_due")
    val changeDue: Long,

    @ColumnInfo(name = "total_cost")
    val totalCost: Long,

    @ColumnInfo(name = "gross_profit")
    val grossProfit: Long,

    @ColumnInfo(name = "discount")
    val discount: Long = 0,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "status", defaultValue = "'completed'")
    val status: String = "completed", // "completed", "voided", "partial_return", "returned"

    @ColumnInfo(name = "void_reason")
    val voidReason: String? = null,

    @ColumnInfo(name = "voided_at")
    val voidedAt: String? = null,

    @ColumnInfo(name = "voided_by")
    val voidedBy: Long? = null
)
