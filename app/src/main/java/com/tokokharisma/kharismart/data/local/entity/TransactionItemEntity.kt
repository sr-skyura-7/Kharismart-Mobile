package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["transaction_id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaction_id"]),
        Index(value = ["product_id"])
    ]
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "item_id")
    val itemId: Long = 0,

    @ColumnInfo(name = "transaction_id")
    val transactionId: Long,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "quantity")
    val quantity: Int,

    @ColumnInfo(name = "price")
    val price: Long, // Selling price at time of sale

    @ColumnInfo(name = "cost_price")
    val costPrice: Long, // COGS at time of sale

    @ColumnInfo(name = "subtotal")
    val subtotal: Long,

    @ColumnInfo(name = "unit_name", defaultValue = "'pcs'")
    val unitName: String = "pcs",

    @ColumnInfo(name = "conversion_qty", defaultValue = "1")
    val conversionQty: Int = 1,

    @ColumnInfo(name = "is_wholesale", defaultValue = "0")
    val isWholesale: Boolean = false
)
