package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.dao.CategoryDao
import com.tokokharisma.kharismart.data.local.dao.ProductBatchDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.ProductPricingDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.entity.CategoryEntity
import com.tokokharisma.kharismart.data.local.entity.ProductBatchEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductPriceTierEntity
import com.tokokharisma.kharismart.data.local.entity.ProductUnitEntity
import com.tokokharisma.kharismart.data.local.entity.ProductWithCategory
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.CategoryTemplates
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductBatch
import com.tokokharisma.kharismart.domain.model.ProductPriceTier
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.model.StockMovement
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class InventoryRepositoryImpl(
    private val database: KharismartDatabase,
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao,
    private val productPricingDao: ProductPricingDao? = null,
    private val productBatchDao: ProductBatchDao? = null
) : InventoryRepository {

    private fun attachPricing(productsFlow: Flow<List<ProductWithCategory>>): Flow<List<Product>> {
        val pricing = productPricingDao ?: return productsFlow.map { list -> list.map { it.toDomain() } }
        return combine(
            productsFlow,
            pricing.getAllUnits(),
            pricing.getAllPriceTiers()
        ) { products, allUnits, allTiers ->
            val unitsByProduct = allUnits.groupBy { it.productId }
            val tiersByProduct = allTiers.groupBy { it.productId }
            products.map { pwc ->
                val pId = pwc.product.productId
                pwc.toDomain(
                    units = unitsByProduct[pId].orEmpty().map { it.toDomain() },
                    tiers = tiersByProduct[pId].orEmpty().map { it.toDomain() }
                )
            }
        }
    }

    // --- Category Management ---

    override fun getCategories(): Flow<List<Category>> = categoryDao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategoryById(categoryId: Long): Category? = categoryDao.getCategoryById(categoryId)?.toDomain()

    override suspend fun addCategory(name: String): Result<Category> {
        return try {
            val cleanName = name.trim()
            if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Nama kategori tidak boleh kosong"))
            if (categoryDao.getCategoryByName(cleanName) != null) {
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
                val newNames = CategoryTemplates.filterNewCategories(candidates = names, existingNames = existingNames)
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
            if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Nama kategori tidak boleh kosong"))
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
                return Result.failure(IllegalStateException("Kategori tidak dapat dihapus karena masih memuat $productCount produk aktif."))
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

    override fun getActiveProducts(): Flow<List<Product>> = attachPricing(productDao.getAllActiveProducts())

    override fun searchProducts(query: String): Flow<List<Product>> = attachPricing(productDao.searchProducts(query.trim()))

    override fun getProductsByCategory(categoryId: Long): Flow<List<Product>> = attachPricing(productDao.getProductsByCategory(categoryId))

    override fun getLowStockProducts(): Flow<List<Product>> = attachPricing(productDao.getLowStockProducts())

    override fun getProductFlow(productId: Long): Flow<Product?> {
        val pricing = productPricingDao
        val prodFlow = productDao.getProductWithCategoryFlow(productId)
        return if (pricing == null) {
            prodFlow.map { it?.toDomain() }
        } else {
            combine(
                prodFlow,
                pricing.getUnitsForProduct(productId),
                pricing.getPriceTiersForProduct(productId)
            ) { pwc, units, tiers ->
                pwc?.toDomain(
                    units = units.map { it.toDomain() },
                    tiers = tiers.map { it.toDomain() }
                )
            }
        }
    }

    override suspend fun getProductById(productId: Long): Product? {
        val entity = productDao.getProductByIdDirect(productId) ?: return null
        val category = categoryDao.getCategoryById(entity.categoryId)
        val units = productPricingDao?.getUnitsForProductDirect(productId).orEmpty().map { it.toDomain() }
        val tiers = productPricingDao?.getPriceTiersForProductDirect(productId).orEmpty().map { it.toDomain() }
        return ProductWithCategory(entity, category).toDomain(units = units, tiers = tiers)
    }

    override suspend fun getProductByBarcode(barcode: String): Product? {
        val clean = barcode.trim()
        if (clean.isBlank()) return null
        val entity = productDao.getProductByBarcode(clean) ?: return null
        val category = categoryDao.getCategoryById(entity.categoryId)
        val units = productPricingDao?.getUnitsForProductDirect(entity.productId).orEmpty().map { it.toDomain() }
        val tiers = productPricingDao?.getPriceTiersForProductDirect(entity.productId).orEmpty().map { it.toDomain() }
        return ProductWithCategory(entity, category).toDomain(units = units, tiers = tiers)
    }

    override suspend fun addProduct(
        name: String,
        barcode: String?,
        categoryId: Long,
        price: Long,
        costPrice: Long,
        initialStock: Int,
        minStock: Int,
        photo: String?,
        baseUnit: String,
        trackExpiry: Boolean,
        initialExpiryDate: String?,
        units: List<ProductUnit>,
        priceTiers: List<ProductPriceTier>
    ): Result<Product> {
        return try {
            val cleanName = name.trim()
            val cleanBarcode = barcode?.trim()?.ifBlank { null }
            val cleanBaseUnit = baseUnit.trim().ifBlank { "pcs" }

            if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Nama produk tidak boleh kosong"))
            if (price < 0 || costPrice < 0) return Result.failure(IllegalArgumentException("Harga tidak boleh negatif"))
            if (initialStock < 0) return Result.failure(IllegalArgumentException("Stok awal tidak boleh negatif"))

            if (cleanBarcode != null) {
                val existing = productDao.getProductByBarcode(cleanBarcode)
                val unitConflict = productPricingDao?.getUnitByBarcode(cleanBarcode)
                if (existing != null || unitConflict != null) {
                    return Result.failure(IllegalArgumentException("Barcode '$cleanBarcode' sudah digunakan produk/satuan lain"))
                }
            }

            validateUnitsAndTiers(units, priceTiers, cleanBarcode, excludingProductId = null)

            database.withTransaction {
                val nowIso = Date().toIsoDateString()
                val entity = ProductEntity(
                    barcode = cleanBarcode,
                    name = cleanName,
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    stock = initialStock,
                    minStock = minStock,
                    photo = photo,
                    status = 1,
                    baseUnit = cleanBaseUnit,
                    trackExpiry = trackExpiry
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
                            createdAt = nowIso
                        )
                    )
                    if (trackExpiry && !initialExpiryDate.isNullOrBlank() && productBatchDao != null) {
                        productBatchDao.insertBatch(
                            ProductBatchEntity(
                                productId = id,
                                remainingQty = initialStock,
                                expiryDate = initialExpiryDate.trim().take(10),
                                receivedAt = nowIso,
                                notes = "Batch stok awal"
                            )
                        )
                    }
                }

                saveUnitsAndTiers(id, units, priceTiers)

                val savedUnits = productPricingDao?.getUnitsForProductDirect(id).orEmpty().map { it.toDomain() }
                val savedTiers = productPricingDao?.getPriceTiersForProductDirect(id).orEmpty().map { it.toDomain() }
                val category = categoryDao.getCategoryById(categoryId)
                Result.success(ProductWithCategory(entity.copy(productId = id), category).toDomain(savedUnits, savedTiers))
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
        photo: String?,
        baseUnit: String,
        trackExpiry: Boolean,
        units: List<ProductUnit>,
        priceTiers: List<ProductPriceTier>
    ): Result<Unit> {
        return try {
            val existing = productDao.getProductByIdDirect(productId)
                ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan"))

            val cleanName = name.trim()
            val cleanBarcode = barcode?.trim()?.ifBlank { null }
            val cleanBaseUnit = baseUnit.trim().ifBlank { "pcs" }

            if (cleanBarcode != null && cleanBarcode != existing.barcode) {
                val conflict = productDao.getProductByBarcode(cleanBarcode)
                val unitConflict = productPricingDao?.getUnitByBarcode(cleanBarcode)
                if ((conflict != null && conflict.productId != productId) ||
                    (unitConflict != null && unitConflict.productId != productId)
                ) {
                    return Result.failure(IllegalArgumentException("Barcode '$cleanBarcode' sudah digunakan produk/satuan lain"))
                }
            }

            validateUnitsAndTiers(units, priceTiers, cleanBarcode, excludingProductId = productId)

            database.withTransaction {
                val updated = existing.copy(
                    name = cleanName,
                    barcode = cleanBarcode,
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    minStock = minStock,
                    photo = photo ?: existing.photo,
                    baseUnit = cleanBaseUnit,
                    trackExpiry = trackExpiry
                )
                productDao.updateProduct(updated)
                saveUnitsAndTiers(productId, units, priceTiers)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun validateUnitsAndTiers(
        units: List<ProductUnit>,
        priceTiers: List<ProductPriceTier>,
        baseBarcode: String?,
        excludingProductId: Long?
    ) {
        val seenBarcodes = mutableSetOf<String>()
        if (baseBarcode != null) seenBarcodes.add(baseBarcode)

        for (unit in units) {
            if (unit.unitName.isBlank()) throw IllegalArgumentException("Nama satuan tambahan tidak boleh kosong")
            if (unit.conversionQty <= 1) throw IllegalArgumentException("Isi satuan '${unit.unitName}' harus lebih dari 1")
            if (unit.sellingPrice < 0) throw IllegalArgumentException("Harga jual satuan '${unit.unitName}' tidak boleh negatif")
            val ub = unit.barcode?.trim()?.ifBlank { null }
            if (ub != null) {
                if (!seenBarcodes.add(ub)) throw IllegalArgumentException("Barcode satuan '$ub' duplikat")
                val prodConflict = productDao.getProductByBarcode(ub)
                if (prodConflict != null && prodConflict.productId != excludingProductId) {
                    throw IllegalArgumentException("Barcode satuan '$ub' sudah digunakan produk '${prodConflict.name}'")
                }
                val unitConflict = productPricingDao?.getUnitByBarcode(ub)
                if (unitConflict != null && unitConflict.productId != excludingProductId) {
                    throw IllegalArgumentException("Barcode satuan '$ub' sudah digunakan satuan lain")
                }
            }
        }

        val seenMinQty = mutableSetOf<Int>()
        for (tier in priceTiers) {
            if (tier.minQty <= 1) throw IllegalArgumentException("Minimal qty grosir harus lebih dari 1")
            if (tier.unitPrice < 0) throw IllegalArgumentException("Harga grosir tidak boleh negatif")
            if (!seenMinQty.add(tier.minQty)) throw IllegalArgumentException("Minimal qty grosir ${tier.minQty} duplikat")
        }
    }

    private suspend fun saveUnitsAndTiers(
        productId: Long,
        units: List<ProductUnit>,
        priceTiers: List<ProductPriceTier>
    ) {
        val pricing = productPricingDao ?: return
        pricing.deleteUnitsForProduct(productId)
        val unitEntities = units.map {
            ProductUnitEntity(
                unitId = 0L,
                productId = productId,
                unitName = it.unitName.trim(),
                conversionQty = it.conversionQty,
                sellingPrice = it.sellingPrice,
                costPrice = it.costPrice,
                barcode = it.barcode?.trim()?.ifBlank { null }
            )
        }
        if (unitEntities.isNotEmpty()) pricing.insertUnits(unitEntities)

        pricing.deletePriceTiersForProduct(productId)
        val tierEntities = priceTiers.map {
            ProductPriceTierEntity(
                tierId = 0L,
                productId = productId,
                minQty = it.minQty,
                unitPrice = it.unitPrice
            )
        }
        if (tierEntities.isNotEmpty()) pricing.insertPriceTiers(tierEntities)
    }

    override suspend fun deleteOrDeactivateProduct(productId: Long): Result<Boolean> {
        return try {
            val product = productDao.getProductByIdDirect(productId)
                ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan"))
            val salesCount = productDao.countSalesForProduct(productId)
            if (salesCount > 0) {
                productDao.softDeleteProduct(productId)
                Result.success(true)
            } else {
                productDao.deleteProduct(product)
                Result.success(false)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun restockProduct(
        productId: Long,
        quantity: Int,
        newCostPrice: Long?,
        notes: String?,
        expiryDate: String?
    ): Result<Unit> {
        return try {
            if (quantity <= 0) return Result.failure(IllegalArgumentException("Jumlah restock harus lebih dari 0"))
            database.withTransaction {
                val current = productDao.getProductByIdDirect(productId)
                    ?: throw IllegalArgumentException("Produk tidak ditemukan")
                val nowIso = Date().toIsoDateString()
                val effectiveCostPrice = newCostPrice ?: current.costPrice
                if (newCostPrice != null) {
                    productDao.restockWithNewCostPrice(productId, quantity, newCostPrice)
                } else {
                    productDao.increaseStock(productId, quantity)
                }
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = productId,
                        type = "restock",
                        quantityChange = quantity,
                        stockAfter = current.stock + quantity,
                        totalCost = effectiveCostPrice * quantity,
                        notes = notes ?: "Restock masuk",
                        createdAt = nowIso
                    )
                )
                val cleanExpiry = expiryDate?.trim()?.take(10)?.ifBlank { null }
                if (cleanExpiry != null && productBatchDao != null) {
                    productBatchDao.insertBatch(
                        ProductBatchEntity(
                            productId = productId,
                            remainingQty = quantity,
                            expiryDate = cleanExpiry,
                            receivedAt = nowIso,
                            notes = notes?.takeIf { it.isNotBlank() } ?: "Restock masuk"
                        )
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun adjustStockOpname(productId: Long, actualStock: Int, reason: String): Result<Unit> {
        return try {
            if (actualStock < 0) return Result.failure(IllegalArgumentException("Jumlah stok fisik tidak boleh negatif"))
            if (reason.isBlank()) return Result.failure(IllegalArgumentException("Alasan penyesuaian stok opname wajib diisi"))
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
                        totalCost = null,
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
        return stockMovementDao.getMovementsForProduct(productId).map { list -> list.map { it.toDomain() } }
    }

    private fun cutoffDateString(warningDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, warningDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun todayDateString(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun getBatchesForProduct(productId: Long): Flow<List<ProductBatch>> {
        val batchDao = productBatchDao ?: return flowOf(emptyList())
        return batchDao.getBatchesForProduct(productId).map { list -> list.map { it.toDomain() } }
    }

    override fun getExpiringBatches(warningDays: Int): Flow<List<ProductBatch>> {
        val batchDao = productBatchDao ?: return flowOf(emptyList())
        val cutoff = cutoffDateString(warningDays)
        return combine(
            batchDao.getExpiringBatches(cutoff),
            productDao.getAllActiveProducts()
        ) { batches, products ->
            val productMap = products.associateBy { it.product.productId }
            batches.mapNotNull { batch ->
                val p = productMap[batch.productId]?.product ?: return@mapNotNull null
                if (!p.trackExpiry) return@mapNotNull null
                batch.toDomain(productName = p.name, baseUnit = p.baseUnit)
            }
        }
    }

    override fun countExpiringBatches(warningDays: Int): Flow<Int> = getExpiringBatches(warningDays).map { it.size }

    override fun countExpiredBatches(): Flow<Int> {
        val today = todayDateString()
        return getExpiringBatches(warningDays = 0).map { list -> list.count { it.expiryDate.take(10) < today } }
    }

    override suspend fun addBatch(productId: Long, quantity: Int, expiryDate: String, notes: String?): Result<Long> {
        return try {
            val batchDao = productBatchDao ?: return Result.failure(IllegalStateException("Modul batch kedaluwarsa belum terinisialisasi"))
            if (quantity <= 0) return Result.failure(IllegalArgumentException("Jumlah batch harus lebih dari 0"))
            val cleanDate = expiryDate.trim().take(10)
            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleanDate)) {
                return Result.failure(IllegalArgumentException("Format tanggal harus YYYY-MM-DD"))
            }
            val id = batchDao.insertBatch(
                ProductBatchEntity(
                    productId = productId,
                    remainingQty = quantity,
                    expiryDate = cleanDate,
                    receivedAt = Date().toIsoDateString(),
                    notes = notes?.takeIf { it.isNotBlank() }
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteBatch(batch: ProductBatch): Result<Unit> {
        return try {
            val batchDao = productBatchDao ?: return Result.failure(IllegalStateException("Modul batch kedaluwarsa belum terinisialisasi"))
            batchDao.deleteBatch(
                ProductBatchEntity(batch.batchId, batch.productId, batch.remainingQty, batch.expiryDate, batch.receivedAt, batch.notes)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun ProductBatchEntity.toDomain(productName: String = "", baseUnit: String = "pcs") = ProductBatch(
        batchId = batchId,
        productId = productId,
        productName = productName,
        baseUnit = baseUnit,
        remainingQty = remainingQty,
        expiryDate = expiryDate,
        receivedAt = receivedAt,
        notes = notes
    )

    private fun CategoryEntity.toDomain() = Category(categoryId = categoryId, name = name)

    private fun ProductWithCategory.toDomain(
        units: List<ProductUnit> = emptyList(),
        tiers: List<ProductPriceTier> = emptyList()
    ) = Product(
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
        status = product.status,
        baseUnit = product.baseUnit,
        trackExpiry = product.trackExpiry,
        units = units,
        priceTiers = tiers
    )

    private fun ProductUnitEntity.toDomain() = ProductUnit(
        unitId = unitId,
        productId = productId,
        unitName = unitName,
        conversionQty = conversionQty,
        sellingPrice = sellingPrice,
        costPrice = costPrice,
        barcode = barcode
    )

    private fun ProductPriceTierEntity.toDomain() = ProductPriceTier(
        tierId = tierId,
        productId = productId,
        minQty = minQty,
        unitPrice = unitPrice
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
