package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.ProductPriceTierEntity
import com.tokokharisma.kharismart.data.local.entity.ProductUnitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductPricingDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUnit(unit: ProductUnitEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUnits(units: List<ProductUnitEntity>): List<Long>

    @Update
    suspend fun updateUnit(unit: ProductUnitEntity): Int

    @Delete
    suspend fun deleteUnit(unit: ProductUnitEntity): Int

    @Query("DELETE FROM product_units WHERE product_id = :productId")
    suspend fun deleteUnitsForProduct(productId: Long): Int

    @Query("SELECT * FROM product_units WHERE product_id = :productId ORDER BY conversion_qty ASC")
    fun getUnitsForProduct(productId: Long): Flow<List<ProductUnitEntity>>

    @Query("SELECT * FROM product_units WHERE product_id = :productId ORDER BY conversion_qty ASC")
    suspend fun getUnitsForProductDirect(productId: Long): List<ProductUnitEntity>

    @Query("SELECT * FROM product_units")
    fun getAllUnits(): Flow<List<ProductUnitEntity>>

    @Query("SELECT * FROM product_units WHERE barcode = :barcode LIMIT 1")
    suspend fun getUnitByBarcode(barcode: String): ProductUnitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceTier(tier: ProductPriceTierEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceTiers(tiers: List<ProductPriceTierEntity>): List<Long>

    @Query("DELETE FROM product_price_tiers WHERE product_id = :productId")
    suspend fun deletePriceTiersForProduct(productId: Long): Int

    @Query("SELECT * FROM product_price_tiers WHERE product_id = :productId ORDER BY min_qty ASC")
    fun getPriceTiersForProduct(productId: Long): Flow<List<ProductPriceTierEntity>>

    @Query("SELECT * FROM product_price_tiers WHERE product_id = :productId ORDER BY min_qty ASC")
    suspend fun getPriceTiersForProductDirect(productId: Long): List<ProductPriceTierEntity>

    @Query("SELECT * FROM product_price_tiers ORDER BY min_qty ASC")
    fun getAllPriceTiers(): Flow<List<ProductPriceTierEntity>>
}
