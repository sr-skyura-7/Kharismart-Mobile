package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id")
    val userId: Long = 0,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "pin_hash")
    val pinHash: String, // Format: "saltHex:hashHex"

    @ColumnInfo(name = "role")
    val role: String, // "admin" or "cashier"

    @ColumnInfo(name = "status")
    val status: Int = 1, // 1: Active, 0: Inactive

    @ColumnInfo(name = "recovery_hash")
    val recoveryHash: String? = null,

    @ColumnInfo(name = "photo")
    val photo: String? = null
)
