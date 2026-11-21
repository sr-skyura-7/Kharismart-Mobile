package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "restock_plan_items",
    foreignKeys = [
        ForeignKey(
            entity = RestockPlanEntity::class,
            parentColumns = ["plan_id"],
            childColumns = ["plan_id"],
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
        Index(value = ["plan_id"]),
        Index(value = ["product_id"])
    ]
)
data class RestockPlanItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "item_id")
    val itemId: Long = 0,

    @ColumnInfo(name = "plan_id")
    val planId: Long,

    @ColumnInfo(name = "product_id")
    val productId: Long,

    @ColumnInfo(name = "quantity_planned")
    val quantityPlanned: Int,

    @ColumnInfo(name = "cost_price")
    val costPrice: Long,

    @ColumnInfo(name = "is_received")
    val isReceived: Boolean = false,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
