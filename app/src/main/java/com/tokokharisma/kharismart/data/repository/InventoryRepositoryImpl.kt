package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.dao.CategoryDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.entity.CategoryEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductWithCategory
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.CategoryTemplates
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.StockMovement
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

class InventoryRepositoryImpl(
    private val database: KharismartDatabase,
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao
) : InventoryRepository {

    // --- Category Management ---

    override fun getCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getCategoryById(categoryId: Long): Category? {
        return categoryDao.getCategoryById(categoryId)?.toDomain()
    }

    override suspend fun addCategory(name: String): Result<Category> {
        return try {
            val cleanName = name.trim()
            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Nama kategori tidak boleh kosong"))
            }
            val existing = categoryDao.getCategoryByName(cleanName)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Kategori '$cleanName' sudah ada"))
            }
            val entity = CategoryEntity(name = cleanName)
            val id = categoryDao.insertCategory(entity)
            Result.success(entity.copy(categoryId = id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addCategories(names: List<String>): Result<Int> {
        return try {
            var insertedCount = 0
            database.withTransaction {
                val existingNames = categoryDao.getAllCategoriesDirect().map { it.name }
                val newNames = CategoryTemplates.filterNewCategories(
                    candidates = names,
                    existingNames = existingNames
                )
                for (name in newNames) {
                    categoryDao.insertCategory(CategoryEntity(name = name))
                    insertedCount++
                }
            }
            Result.success(insertedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateCategory(categoryId: Long, newName: String): Result<Unit> {
        return try {
            val cleanName = newName.trim()
            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Nama kategori tidak boleh kosong"))
            }
            val existing = categoryDao.getCategoryByName(cleanName)
            if (existing != null && existing.categoryId != categoryId) {
                return Result.failure(IllegalArgumentException("Kategori '$cleanName' sudah digunakan"))
            }
            categoryDao.updateCategory(CategoryEntity(categoryId = categoryId, name = cleanName))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCategory(categoryId: Long): Result<Unit> {
        return try {
            val productCount = categoryDao.countProductsByCategoryId(categoryId)
            if (productCount > 0) {
                return Result.failure(
                    IllegalStateException("Kategori tidak dapat dihapus karena masih memuat $productCount produk aktif.")
                )
            }
            val category = categoryDao.getCategoryById(categoryId)
                ?: return Result.failure(IllegalArgumentException("Kategori tidak ditemukan"))
            categoryDao.deleteCategory(category)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Product Management ---

    override fun getActiveProducts(): Flow<List<Product>> {
        return productDao.getAllActiveProducts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return productDao.searchProducts(query.trim()).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getProductsByCategory(categoryId: Long): Flow<List<Product>> {
        return productDao.getProductsByCategory(categoryId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getLowStockProducts(): Flow<List<Product>> {
        return productDao.getLowStockProducts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getProductFlow(productId: Long): Flow<Product?> {
        return productDao.getProductWithCategoryFlow(productId).map { it?.toDomain() }
    }

    override suspend fun getProductById(productId: Long): Product? {
        val entity = productDao.getProductByIdDirect(productId) ?: return null
        val category = categoryDao.getCategoryById(entity.categoryId)
        return ProductWithCategory(entity, category).toDomain()
    }

    override suspend fun getProductByBarcode(barcode: String): Product? {
        val clean = barcode.trim()
        if (clean.isBlank()) return null
        val entity = productDao.getProductByBarcode(clean) ?: return null
        val category = categoryDao.getCategoryById(entity.categoryId)
        return ProductWithCategory(entity, category).toDomain()
    }

    override suspend fun addProduct(
        name: String,
        barcode: String?,
        categoryId: Long,
        price: Long,
        costPrice: Long,
        initialStock: Int,
        minStock: Int,
        photo: String?
    ): Result<Product> {
        return try {
            val cleanName = name.trim()
            val cleanBarcode = barcode?.trim()?.ifBlank { null }

            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Nama produk tidak boleh kosong"))
            }
            if (price < 0 || costPrice < 0) {
                return Result.failure(IllegalArgumentException("Harga tidak boleh negatif"))
            }
            if (initialStock < 0) {
                return Result.failure(IllegalArgumentException("Stok awal tidak boleh negatif"))
            }

            if (cleanBarcode != null) {
                val existing = productDao.getProductByBarcode(cleanBarcode)
                if (existing != null) {
                    return Result.failure(IllegalArgumentException("Barcode '$cleanBarcode' sudah digunakan produk lain"))
                }
            }

            database.withTransaction {
                val entity = ProductEntity(
                    barcode = cleanBarcode,
                    name = cleanName,
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    stock = initialStock,
                    minStock = minStock,
                    photo = photo,
                    status = 1
                )
                val id = productDao.insertProduct(entity)

                if (initialStock > 0) {
                    stockMovementDao.insertMovement(
                        StockMovementEntity(
                            productId = id,
                            type = "initial",
                            quantityChange = initialStock,
                            stockAfter = initialStock,
                            totalCost = costPrice * initialStock,
                            notes = "Stok awal produk",
                            createdAt = Date().toIsoDateString()
                        )
                    )
                }

                val category = categoryDao.getCategoryById(categoryId)
                Result.success(ProductWithCategory(entity.copy(productId = id), category).toDomain())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProduct(
        productId: Long,
        name: String,
        barcode: String?,
        categoryId: Long,
        price: Long,
        costPrice: Long,
        minStock: Int,
        photo: String?
    ): Result<Unit> {
        return try {
            val existing = productDao.getProductByIdDirect(productId)
                ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan"))

            val cleanName = name.trim()
            val cleanBarcode = barcode?.trim()?.ifBlank { null }

            if (cleanBarcode != null && cleanBarcode != existing.barcode) {
                val conflict = productDao.getProductByBarcode(cleanBarcode)
                if (conflict != null && conflict.productId != productId) {
                    return Result.failure(IllegalArgumentException("Barcode '$cleanBarcode' sudah digunakan produk lain"))
                }
            }

            val updated = existing.copy(
                name = cleanName,
                barcode = cleanBarcode,
                categoryId = categoryId,
                price = price,
                costPrice = costPrice,
                minStock = minStock,
                photo = photo ?: existing.photo
            )
            productDao.updateProduct(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteOrDeactivateProduct(productId: Long): Result<Boolean> {
        return try {
            val product = productDao.getProductByIdDirect(productId)
                ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan"))

            val salesCount = productDao.countSalesForProduct(productId)
            if (salesCount > 0) {
                // Soft delete: memiliki riwayat transaksi
                productDao.softDeleteProduct(productId)
                Result.success(true) // deactivated
            } else {
                // Hard delete: belum pernah ada transaksi penjualan
                productDao.deleteProduct(product)
                Result.success(false) // permanently deleted
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Restock & Stock Opname ---

    override suspend fun restockProduct(
        productId: Long,
        quantity: Int,
        newCostPrice: Long?,
        notes: String?
    ): Result<Unit> {
        return try {
            if (quantity <= 0) {
                return Result.failure(IllegalArgumentException("Jumlah restock harus lebih dari 0"))
            }

            database.withTransaction {
                val current = productDao.getProductByIdDirect(productId)
                    ?: throw IllegalArgumentException("Produk tidak ditemukan")

                val effectiveCostPrice = newCostPrice ?: current.costPrice
                if (newCostPrice != null) {
                    productDao.restockWithNewCostPrice(productId, quantity, newCostPrice)
                } else {
                    productDao.increaseStock(productId, quantity)
                }

                val newStock = current.stock + quantity
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = productId,
                        type = "restock",
                        quantityChange = quantity,
                        stockAfter = newStock,
                        totalCost = effectiveCostPrice * quantity,
                        notes = notes ?: "Restock masuk",
                        createdAt = Date().toIsoDateString()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun adjustStockOpname(
        productId: Long,
        actualStock: Int,
        reason: String
    ): Result<Unit> {
        return try {
            if (actualStock < 0) {
                return Result.failure(IllegalArgumentException("Jumlah stok fisik tidak boleh negatif"))
            }
            if (reason.isBlank()) {
                return Result.failure(IllegalArgumentException("Alasan penyesuaian stok opname wajib diisi"))
            }

            database.withTransaction {
                val current = productDao.getProductByIdDirect(productId)
                    ?: throw IllegalArgumentException("Produk tidak ditemukan")

                val diff = actualStock - current.stock
                productDao.updateStock(productId, actualStock)

                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = productId,
                        type = "adjustment",
                        quantityChange = diff,
                        stockAfter = actualStock,
                        totalCost = null, // Stock Opname bukan pengeluaran kas
                        notes = reason.trim(),
                        createdAt = Date().toIsoDateString()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMovementsForProduct(productId: Long): Flow<List<StockMovement>> {
        return stockMovementDao.getMovementsForProduct(productId).map { list ->
            list.map { it.toDomain() }
        }
    }

    // --- Mappers ---

    private fun CategoryEntity.toDomain() = Category(categoryId = categoryId, name = name)

    private fun ProductWithCategory.toDomain() = Product(
        productId = product.productId,
        barcode = product.barcode,
        name = product.name,
        categoryId = product.categoryId,
        categoryName = category?.name ?: "Tanpa Kategori",
        price = product.price,
        costPrice = product.costPrice,
        stock = product.stock,
        minStock = product.minStock,
        photo = product.photo,
        status = product.status
    )

    private fun StockMovementEntity.toDomain() = StockMovement(
        movementId = movementId,
        productId = productId,
        transactionId = transactionId,
        type = type,
        quantityChange = quantityChange,
        stockAfter = stockAfter,
        totalCost = totalCost,
        notes = notes,
        createdAt = createdAt
    )
}
