package com.tokokharisma.kharismart.data.repository

import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.UserEntity
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.UserRepository
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun hasUsers(): Boolean {
        return userDao.getUsersCountDirect() > 0
    }

    override fun getActiveUsers(): Flow<List<User>> {
        return userDao.getActiveUsers().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getUserById(userId: Long): User? {
        return userDao.getUserByIdDirect(userId)?.toDomain()
    }

    override suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)?.toDomain()
    }

    override suspend fun verifyPin(userId: Long, pin: String): Boolean {
        val entity = userDao.getUserByIdDirect(userId) ?: return false
        if (entity.status != 1) return false
        return PasswordHasher.verifyPin(pin, entity.pinHash)
    }

    override suspend fun findUserByPin(pin: String): User? {
        val activeUsers = userDao.getActiveUsersDirect()
        for (entity in activeUsers) {
            if (PasswordHasher.verifyPin(pin, entity.pinHash)) {
                return entity.toDomain()
            }
        }
        return null
    }

    override suspend fun createInitialAdmin(
        name: String,
        username: String,
        pin: String,
        recoveryCode: String
    ): Result<User> {
        return try {
            val pinHash = PasswordHasher.hashPin(pin)
            val recoveryHash = PasswordHasher.hashRecoveryCode(recoveryCode)
            val entity = UserEntity(
                username = username.trim().lowercase(),
                name = name.trim(),
                pinHash = pinHash,
                role = Role.ADMIN,
                status = 1,
                recoveryHash = recoveryHash
            )
            val id = userDao.insertUser(entity)
            Result.success(entity.copy(userId = id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createStaff(
        name: String,
        username: String,
        pin: String,
        role: String,
        photo: String?
    ): Result<User> {
        return try {
            val cleanUsername = username.trim().lowercase()
            val existing = userDao.getUserByUsername(cleanUsername)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Username '$cleanUsername' sudah digunakan"))
            }
            val pinHash = PasswordHasher.hashPin(pin)
            val entity = UserEntity(
                username = cleanUsername,
                name = name.trim(),
                pinHash = pinHash,
                role = role,
                status = 1,
                photo = photo
            )
            val id = userDao.insertUser(entity)
            Result.success(entity.copy(userId = id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStaff(userId: Long, name: String, username: String, role: String, photo: String?): Result<User> {
        return try {
            val user = userDao.getUserByIdDirect(userId)
                ?: return Result.failure(IllegalArgumentException("Pengguna tidak ditemukan"))

            val cleanUsername = username.trim().lowercase()
            if (cleanUsername != user.username) {
                val existing = userDao.getUserByUsername(cleanUsername)
                if (existing != null && existing.userId != userId) {
                    return Result.failure(IllegalArgumentException("Username '$cleanUsername' sudah digunakan oleh staf lain"))
                }
            }

            // If demoting an admin, ensure there is at least one other active admin
            if (user.role == Role.ADMIN && role != Role.ADMIN) {
                val activeAdminCount = userDao.getActiveAdminCountDirect()
                if (activeAdminCount <= 1) {
                    return Result.failure(IllegalStateException("Tidak dapat mengubah peran admin terakhir. Toko harus memiliki minimal 1 admin aktif."))
                }
            }

            val updatedEntity = user.copy(
                name = name.trim(),
                username = cleanUsername,
                role = role,
                photo = photo ?: user.photo
            )
            userDao.updateUser(updatedEntity)
            Result.success(updatedEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePhoto(userId: Long, photo: String?): Result<Unit> {
        return try {
            val updated = userDao.updatePhoto(userId, photo)
            if (updated > 0) Result.success(Unit) else Result.failure(IllegalStateException("Pengguna tidak ditemukan"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetAdminPinWithRecovery(recoveryCode: String, newPin: String): Result<Unit> {
        return try {
            val admin = userDao.getFirstAdmin()
                ?: return Result.failure(IllegalStateException("Akun admin tidak ditemukan"))

            val storedRecoveryHash = admin.recoveryHash
                ?: return Result.failure(IllegalStateException("Kode pemulihan belum diatur"))

            if (!PasswordHasher.verifyRecoveryCode(recoveryCode, storedRecoveryHash)) {
                return Result.failure(IllegalArgumentException("Kode pemulihan salah"))
            }

            val newPinHash = PasswordHasher.hashPin(newPin)
            userDao.updatePin(admin.userId, newPinHash)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePin(userId: Long, newPin: String): Result<Unit> {
        return try {
            val pinHash = PasswordHasher.hashPin(newPin)
            userDao.updatePin(userId, pinHash)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deactivateUser(userId: Long): Result<Unit> {
        return try {
            val user = userDao.getUserByIdDirect(userId)
                ?: return Result.failure(IllegalArgumentException("Pengguna tidak ditemukan"))

            if (user.role == Role.ADMIN) {
                val activeAdminCount = userDao.getActiveAdminCountDirect()
                if (activeAdminCount <= 1) {
                    return Result.failure(IllegalStateException("Admin aktif terakhir tidak boleh dinonaktifkan"))
                }
            }

            userDao.updateStatus(userId, 0)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun activateUser(userId: Long): Result<Unit> {
        return try {
            val user = userDao.getUserByIdDirect(userId)
                ?: return Result.failure(IllegalArgumentException("Pengguna tidak ditemukan"))

            userDao.updateStatus(userId, 1)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteStaff(userId: Long): Result<Unit> {
        return try {
            val user = userDao.getUserByIdDirect(userId)
                ?: return Result.failure(IllegalArgumentException("Akun staf tidak ditemukan"))
            if (user.role == Role.ADMIN) {
                return Result.failure(IllegalStateException("Akun Admin utama tidak dapat dihapus"))
            }

            val txCount = userDao.getTransactionCountByUserId(userId)
            if (txCount > 0) {
                userDao.updateStatus(userId, 0)
                return Result.failure(IllegalStateException("Staf memiliki $txCount riwayat transaksi penjualan. Akun telah dinonaktifkan agar data pembukuan toko tetap valid."))
            }

            val rows = userDao.deleteUserById(userId)
            if (rows > 0) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus data staf"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { list ->
            list.map { it.toDomain() }
        }
    }

    private fun UserEntity.toDomain(): User {
        return User(
            userId = userId,
            username = username,
            name = name,
            pinHash = pinHash,
            role = role,
            status = status,
            recoveryHash = recoveryHash,
            photo = photo
        )
    }
}
