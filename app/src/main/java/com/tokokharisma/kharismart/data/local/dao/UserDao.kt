package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity): Int

    @Query("SELECT * FROM users WHERE user_id = :userId LIMIT 1")
    fun getUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE user_id = :userId LIMIT 1")
    suspend fun getUserByIdDirect(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE status = 1 ORDER BY role ASC, name ASC")
    fun getActiveUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE status = 1 ORDER BY role ASC, name ASC")
    suspend fun getActiveUsersDirect(): List<UserEntity>

    @Query("SELECT * FROM users ORDER BY user_id ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin' AND status = 1")
    fun getActiveAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin' AND status = 1")
    suspend fun getActiveAdminCountDirect(): Int

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUsersCountDirect(): Int

    @Query("SELECT * FROM users WHERE role = 'admin' AND status = 1 LIMIT 1")
    suspend fun getFirstAdmin(): UserEntity?

    @Query("UPDATE users SET pin_hash = :newPinHash WHERE user_id = :userId")
    suspend fun updatePin(userId: Long, newPinHash: String): Int

    @Query("UPDATE users SET photo = :photo WHERE user_id = :userId")
    suspend fun updatePhoto(userId: Long, photo: String?): Int

    @Query("UPDATE users SET status = :status WHERE user_id = :userId")
    suspend fun updateStatus(userId: Long, status: Int): Int

    @Query("DELETE FROM users WHERE user_id = :userId")
    suspend fun deleteUserById(userId: Long): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE user_id = :userId")
    suspend fun getTransactionCountByUserId(userId: Long): Int
}
