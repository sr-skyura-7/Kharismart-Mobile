package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_return_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionReturnEntity::class,
            parentColumns = ["return_id"],
            childColumns = ["return_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TransactionItemEntity::class,
            parentColumns = ["item_id"],
            childColumns = ["transaction_item_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["return_id"]),
        Index(value = ["transaction_item_id"]),
        Index(value = ["product_id"])
    ]
)
data class TransactionReturnItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "return_item_id")
    val returnItemId: Long = 0,

    @ColumnInfo(name = "return_id")
    val returnId: Long,

    @ColumnInfo(name = "transaction_item_id")
    val transactionItemId: Long,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "quantity_returned")
    val quantityReturned: Int,

    @ColumnInfo(name = "quantity_base", defaultValue = "1")
    val quantityBase: Int = 1,

    @ColumnInfo(name = "unit_name", defaultValue = "'pcs'")
    val unitName: String = "pcs",

    @ColumnInfo(name = "refund_subtotal")
    val refundSubtotal: Long,

    @ColumnInfo(name = "restock")
    val restock: Boolean = true
)
