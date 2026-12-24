package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_batches",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["product_id"]),
        Index(value = ["expiry_date"])
    ]
)
data class ProductBatchEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "batch_id")
    val batchId: Long = 0,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "remaining_qty")
    val remainingQty: Int, // in base units

    @ColumnInfo(name = "expiry_date")
    val expiryDate: String, // YYYY-MM-DD

    @ColumnInfo(name = "received_at")
    val receivedAt: String, // ISO-8601

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
