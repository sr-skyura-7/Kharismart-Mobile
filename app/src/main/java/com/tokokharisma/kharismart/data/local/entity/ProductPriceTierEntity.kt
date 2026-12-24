package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_price_tiers",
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
        Index(value = ["product_id", "min_qty"], unique = true)
    ]
)
data class ProductPriceTierEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "tier_id")
    val tierId: Long = 0,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "min_qty")
    val minQty: Int,

    @ColumnInfo(name = "unit_price")
    val unitPrice: Long
)
