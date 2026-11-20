package com.tokokharisma.kharismart.domain.model

data class User(
    val userId: Long = 0,
    val username: String,
    val name: String,
    val pinHash: String,
    val role: String,
    val status: Int = 1,
    val recoveryHash: String? = null,
    val photo: String? = null
) {
    val isActive: Boolean get() = status == 1
    val isAdmin: Boolean get() = role == Role.ADMIN
    val isCashier: Boolean get() = role == Role.CASHIER
}
