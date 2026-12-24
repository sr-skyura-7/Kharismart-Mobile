package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["category_id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["barcode"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["name"]),
        Index(value = ["status"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "product_id")
    val productId: Long = 0,

    @ColumnInfo(name = "barcode")
    val barcode: String? = null,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "price")
    val price: Long,

    @ColumnInfo(name = "cost_price")
    val costPrice: Long,

    @ColumnInfo(name = "stock")
    val stock: Int = 0,

    @ColumnInfo(name = "min_stock")
    val minStock: Int = 5,

    @ColumnInfo(name = "photo")
    val photo: String? = null, // only stores UUID filename, e.g. "uuid.jpg"

    @ColumnInfo(name = "status")
    val status: Int = 1, // 1: Active, 0: Deactivated / Soft-deleted

    @ColumnInfo(name = "base_unit", defaultValue = "'pcs'")
    val baseUnit: String = "pcs",

    @ColumnInfo(name = "track_expiry", defaultValue = "0")
    val trackExpiry: Boolean = false
)
