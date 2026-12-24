package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockMovementDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMovement(movement: StockMovementEntity): Long

    @Query("SELECT * FROM stock_movements WHERE product_id = :productId ORDER BY movement_id DESC")
    fun getMovementsForProduct(productId: Long): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements ORDER BY movement_id DESC LIMIT :limit")
    fun getRecentMovements(limit: Int = 50): Flow<List<StockMovementEntity>>

    @Query("SELECT SUM(total_cost) FROM stock_movements WHERE type = 'restock'")
    fun getTotalRestockCost(): Flow<Long?>

    @Query("""
        SELECT COALESCE(SUM(total_cost), 0)
        FROM stock_movements
        WHERE type = 'restock' AND created_at LIKE :datePrefix || '%'
    """)
    fun getRestockCostByDatePrefix(datePrefix: String): Flow<Long>
}
