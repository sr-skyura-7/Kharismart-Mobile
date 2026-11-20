package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity): Int

    @Delete
    suspend fun deleteProduct(product: ProductEntity): Int

    @Transaction
    @Query("SELECT * FROM products WHERE product_id = :productId LIMIT 1")
    fun getProductWithCategoryFlow(productId: Long): Flow<ProductWithCategory?>

    @Query("SELECT * FROM products WHERE product_id = :productId LIMIT 1")
    fun getProductById(productId: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE product_id = :productId LIMIT 1")
    suspend fun getProductByIdDirect(productId: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode AND status = 1 LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Transaction
    @Query("SELECT * FROM products WHERE status = 1 ORDER BY name ASC")
    fun getAllActiveProducts(): Flow<List<ProductWithCategory>>

    @Transaction
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProductsIncludingInactive(): Flow<List<ProductWithCategory>>

    @Transaction
    @Query("""
        SELECT * FROM products 
        WHERE status = 1 AND (
            LOWER(name) LIKE '%' || LOWER(:query) || '%' 
            OR barcode LIKE '%' || :query || '%'
        )
        ORDER BY name ASC
    """)
    fun searchProducts(query: String): Flow<List<ProductWithCategory>>

    @Transaction
    @Query("SELECT * FROM products WHERE category_id = :categoryId AND status = 1 ORDER BY name ASC")
    fun getProductsByCategory(categoryId: Long): Flow<List<ProductWithCategory>>

    @Transaction
    @Query("SELECT * FROM products WHERE status = 1 AND stock <= min_stock ORDER BY stock ASC")
    fun getLowStockProducts(): Flow<List<ProductWithCategory>>

    @Query("UPDATE products SET stock = :newStock WHERE product_id = :productId")
    suspend fun updateStock(productId: Long, newStock: Int): Int

    @Query("UPDATE products SET stock = stock + :quantity WHERE product_id = :productId")
    suspend fun increaseStock(productId: Long, quantity: Int): Int

    @Query("UPDATE products SET stock = stock + :quantity, cost_price = :newCostPrice WHERE product_id = :productId")
    suspend fun restockWithNewCostPrice(productId: Long, quantity: Int, newCostPrice: Long): Int

    @Query("UPDATE products SET stock = stock - :quantity WHERE product_id = :productId AND stock >= :quantity")
    suspend fun deductStockAtomic(productId: Long, quantity: Int): Int

    @Query("UPDATE products SET status = 0 WHERE product_id = :productId")
    suspend fun softDeleteProduct(productId: Long): Int

    @Query("SELECT COUNT(*) FROM stock_movements WHERE product_id = :productId AND type = 'sale'")
    suspend fun countSalesForProduct(productId: Long): Int
}
