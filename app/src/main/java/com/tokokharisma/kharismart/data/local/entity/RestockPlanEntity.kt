package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "restock_plans",
    indices = [
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class RestockPlanEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "plan_id")
    val planId: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "status")
    val status: String = "draft", // "draft", "completed", "cancelled"

    @ColumnInfo(name = "budget_limit")
    val budgetLimit: Long? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: String,

    @ColumnInfo(name = "completed_at")
    val completedAt: String? = null
)
