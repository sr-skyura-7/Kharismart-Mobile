package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun hasUsers(): Boolean
    fun getActiveUsers(): Flow<List<User>>
    suspend fun getUserById(userId: Long): User?
    suspend fun getUserByUsername(username: String): User?
    suspend fun verifyPin(userId: Long, pin: String): Boolean
    suspend fun findUserByPin(pin: String): User?
    suspend fun createInitialAdmin(name: String, username: String, pin: String, recoveryCode: String): Result<User>
    suspend fun createStaff(name: String, username: String, pin: String, role: String, photo: String? = null): Result<User>
    suspend fun updateStaff(userId: Long, name: String, username: String, role: String, photo: String? = null): Result<User>
    suspend fun updatePhoto(userId: Long, photo: String?): Result<Unit>
    suspend fun resetAdminPinWithRecovery(recoveryCode: String, newPin: String): Result<Unit>
    suspend fun updatePin(userId: Long, newPin: String): Result<Unit>
    suspend fun deactivateUser(userId: Long): Result<Unit>
    suspend fun activateUser(userId: Long): Result<Unit>
    suspend fun deleteStaff(userId: Long): Result<Unit>
    fun getAllUsers(): Flow<List<User>>
}
