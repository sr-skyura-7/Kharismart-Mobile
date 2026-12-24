package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_units",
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
        Index(value = ["barcode"], unique = true)
    ]
)
data class ProductUnitEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "unit_id")
    val unitId: Long = 0,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "unit_name")
    val unitName: String,

    @ColumnInfo(name = "conversion_qty")
    val conversionQty: Int,

    @ColumnInfo(name = "selling_price")
    val sellingPrice: Long,

    @ColumnInfo(name = "cost_price")
    val costPrice: Long? = null,

    @ColumnInfo(name = "barcode")
    val barcode: String? = null
)
