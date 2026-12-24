package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductBatch
import com.tokokharisma.kharismart.domain.model.ProductPriceTier
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.model.StockMovement
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    // Categories
    fun getCategories(): Flow<List<Category>>
    suspend fun getCategoryById(categoryId: Long): Category?
    suspend fun addCategory(name: String): Result<Category>
    suspend fun addCategories(names: List<String>): Result<Int>
    suspend fun updateCategory(categoryId: Long, newName: String): Result<Unit>
    suspend fun deleteCategory(categoryId: Long): Result<Unit>

    // Products
    fun getActiveProducts(): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    fun getProductsByCategory(categoryId: Long): Flow<List<Product>>
    fun getLowStockProducts(): Flow<List<Product>>
    fun getProductFlow(productId: Long): Flow<Product?>
    suspend fun getProductById(productId: Long): Product?
    suspend fun getProductByBarcode(barcode: String): Product?

    suspend fun addProduct(
        name: String,
        barcode: String?,
        categoryId: Long,
        price: Long,
        costPrice: Long,
        initialStock: Int,
        minStock: Int,
        photo: String?,
        baseUnit: String = "pcs",
        trackExpiry: Boolean = false,
        initialExpiryDate: String? = null,
        units: List<ProductUnit> = emptyList(),
        priceTiers: List<ProductPriceTier> = emptyList()
    ): Result<Product>

    suspend fun updateProduct(
        productId: Long,
        name: String,
        barcode: String?,
        categoryId: Long,
        price: Long,
        costPrice: Long,
        minStock: Int,
        photo: String?,
        baseUnit: String = "pcs",
        trackExpiry: Boolean = false,
        units: List<ProductUnit> = emptyList(),
        priceTiers: List<ProductPriceTier> = emptyList()
    ): Result<Unit>

    /**
     * Soft delete: If product has ever been sold, status is changed to 0 (inactive).
     * If never sold, hard delete from database is allowed.
     * Returns true if soft-deleted, false if hard-deleted.
     */
    suspend fun deleteOrDeactivateProduct(productId: Long): Result<Boolean>

    /**
     * Restock: Increases stock quantity and records as cash expense/purchase.
     * Optionally updates capital price (cost price).
     */
    suspend fun restockProduct(
        productId: Long,
        quantity: Int,
        newCostPrice: Long?,
        notes: String?,
        expiryDate: String? = null
    ): Result<Unit>

    /**
     * Stock Opname (Physical Adjustment):
     * Updates physical stock count with a written reason.
     * Not calculated as operational expense.
     */
    suspend fun adjustStockOpname(
        productId: Long,
        actualStock: Int,
        reason: String
    ): Result<Unit>

    fun getMovementsForProduct(productId: Long): Flow<List<StockMovement>>

    // Expiry Batches
    fun getBatchesForProduct(productId: Long): Flow<List<ProductBatch>>
    fun getExpiringBatches(warningDays: Int = 30): Flow<List<ProductBatch>>
    fun countExpiringBatches(warningDays: Int = 30): Flow<Int>
    fun countExpiredBatches(): Flow<Int>
    suspend fun addBatch(productId: Long, quantity: Int, expiryDate: String, notes: String? = null): Result<Long>
    suspend fun deleteBatch(batch: ProductBatch): Result<Unit>
}
