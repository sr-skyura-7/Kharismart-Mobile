package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokokharisma.kharismart.data.local.entity.ProductBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductBatchDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBatch(batch: ProductBatchEntity): Long

    @Delete
    suspend fun deleteBatch(batch: ProductBatchEntity): Int

    @Query("SELECT * FROM product_batches WHERE product_id = :productId AND remaining_qty > 0 ORDER BY expiry_date ASC, batch_id ASC")
    suspend fun getActiveBatchesFefo(productId: Long): List<ProductBatchEntity>

    @Query("SELECT * FROM product_batches WHERE product_id = :productId AND remaining_qty > 0 ORDER BY expiry_date ASC, batch_id ASC")
    fun getBatchesForProduct(productId: Long): Flow<List<ProductBatchEntity>>

    @Query("SELECT * FROM product_batches WHERE remaining_qty > 0 ORDER BY expiry_date ASC, batch_id ASC")
    fun getAllActiveBatches(): Flow<List<ProductBatchEntity>>

    @Query("SELECT * FROM product_batches WHERE remaining_qty > 0 AND expiry_date <= :cutoffDate ORDER BY expiry_date ASC, batch_id ASC")
    fun getExpiringBatches(cutoffDate: String): Flow<List<ProductBatchEntity>>

    @Query("SELECT COUNT(*) FROM product_batches WHERE remaining_qty > 0 AND expiry_date <= :cutoffDate")
    fun countExpiringBatches(cutoffDate: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM product_batches WHERE remaining_qty > 0 AND expiry_date < :todayDate")
    fun countExpiredBatches(todayDate: String): Flow<Int>

    @Query("UPDATE product_batches SET remaining_qty = remaining_qty - :quantity WHERE batch_id = :batchId AND remaining_qty >= :quantity")
    suspend fun deductBatchQtyAtomic(batchId: Long, quantity: Int): Int

    @Query("UPDATE product_batches SET remaining_qty = remaining_qty + :quantity WHERE batch_id = :batchId")
    suspend fun increaseBatchQty(batchId: Long, quantity: Int): Int

    @Query("UPDATE product_batches SET remaining_qty = :newQty WHERE batch_id = :batchId")
    suspend fun updateBatchQty(batchId: Long, newQty: Int): Int
}
