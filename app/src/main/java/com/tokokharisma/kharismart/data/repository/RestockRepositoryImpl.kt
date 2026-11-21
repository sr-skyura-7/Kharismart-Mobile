package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.RestockPlanDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.entity.CategorySalesSummary
import com.tokokharisma.kharismart.data.local.entity.RestockPlanEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemDetail
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemEntity
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.domain.model.RestockPlan
import com.tokokharisma.kharismart.domain.model.RestockPlanItem
import com.tokokharisma.kharismart.domain.repository.RestockRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RestockRepositoryImpl(
    private val database: KharismartDatabase,
    private val restockPlanDao: RestockPlanDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao,
    private val transactionDao: TransactionDao,
    private val debtPaymentDao: DebtPaymentDao,
    private val financeDao: FinanceDao
) : RestockRepository {

    private fun getStartDate30DaysAgoIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -30)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale("id", "ID"))
        return sdf.format(cal.time)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getActiveDraftPlan(): Flow<RestockPlan?> {
        return restockPlanDao.getActiveDraftPlan().flatMapLatest { draft ->
            if (draft == null) {
                flowOf(null)
            } else {
                restockPlanDao.getItemsForPlan(draft.planId).map { items ->
                    draft.toDomain(items)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getPlanWithItems(planId: Long): Flow<RestockPlan?> {
        return restockPlanDao.getPlanById(planId).flatMapLatest { plan ->
            if (plan == null) {
                flowOf(null)
            } else {
                restockPlanDao.getItemsForPlan(planId).map { items ->
                    plan.toDomain(items)
                }
            }
        }
    }

    override fun getAllPlans(): Flow<List<RestockPlan>> {
        return restockPlanDao.getAllPlans().map { list ->
            list.map { it.toDomain(emptyList()) }
        }
    }

    override suspend fun getOrCreateActiveDraftPlan(): Result<RestockPlan> {
        return try {
            val existing = restockPlanDao.getActiveDraftPlanDirect()
            if (existing != null) {
                val items = restockPlanDao.getItemsForPlanDirect(existing.planId)
                Result.success(existing.toDomain(items))
            } else {
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                val dateStr = dateFormat.format(Date())
                val newEntity = RestockPlanEntity(
                    title = "Rencana Belanja $dateStr",
                    status = "draft",
                    createdAt = Date().toIsoDateString()
                )
                val id = restockPlanDao.insertPlan(newEntity)
                val created = restockPlanDao.getPlanByIdDirect(id)
                    ?: throw IllegalStateException("Gagal membuat rencana restok baru")
                Result.success(created.toDomain(emptyList()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addProductToPlan(
        planId: Long,
        productId: Long,
        quantity: Int
    ): Result<Unit> {
        return try {
            val product = productDao.getProductByIdDirect(productId)
                ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan"))

            val existingItem = restockPlanDao.getPlanItemByProductDirect(planId, productId)
            if (existingItem != null) {
                val updatedQty = existingItem.quantityPlanned + maxOf(1, quantity)
                restockPlanDao.updatePlanItem(existingItem.copy(quantityPlanned = updatedQty))
            } else {
                val initialQty = if (quantity > 0) quantity else {
                    maxOf(1, (product.minStock * 2) - product.stock)
                }
                restockPlanDao.insertPlanItem(
                    RestockPlanItemEntity(
                        planId = planId,
                        productId = productId,
                        quantityPlanned = initialQty,
                        costPrice = product.costPrice,
                        isReceived = false
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun autoPopulateLowStock(planId: Long): Result<Int> {
        return try {
            val lowStockProducts = productDao.getLowStockProducts().firstOrNull() ?: emptyList()
            var addedCount = 0

            database.withTransaction {
                for (prodWithCat in lowStockProducts) {
                    val p = prodWithCat.product
                    val existing = restockPlanDao.getPlanItemByProductDirect(planId, p.productId)
                    if (existing == null) {
                        val deficit = (p.minStock * 2) - p.stock
                        val plannedQty = maxOf(1, deficit)
                        restockPlanDao.insertPlanItem(
                            RestockPlanItemEntity(
                                planId = planId,
                                productId = p.productId,
                                quantityPlanned = plannedQty,
                                costPrice = p.costPrice,
                                isReceived = false
                            )
                        )
                        addedCount++
                    }
                }
            }
            Result.success(addedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlanItem(
        itemId: Long,
        quantity: Int,
        costPrice: Long,
        notes: String?
    ): Result<Unit> {
        return try {
            if (quantity <= 0) {
                restockPlanDao.deletePlanItem(itemId)
                return Result.success(Unit)
            }
            val existing = restockPlanDao.getPlanItemByIdDirect(itemId)
                ?: return Result.failure(IllegalArgumentException("Item tidak ditemukan"))

            restockPlanDao.updatePlanItem(
                existing.copy(
                    quantityPlanned = quantity,
                    costPrice = costPrice,
                    notes = notes?.trim()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removePlanItem(itemId: Long): Result<Unit> {
        return try {
            restockPlanDao.deletePlanItem(itemId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAllPlanItems(planId: Long): Result<Unit> {
        return try {
            restockPlanDao.deleteAllItemsByPlanId(planId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlanBudgetLimit(planId: Long, budgetLimit: Long?): Result<Unit> {
        return try {
            val plan = restockPlanDao.getPlanByIdDirect(planId)
                ?: return Result.failure(IllegalArgumentException("Rencana restok tidak ditemukan"))
            restockPlanDao.updatePlan(plan.copy(budgetLimit = budgetLimit))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlanTitleAndNotes(
        planId: Long,
        title: String,
        notes: String?
    ): Result<Unit> {
        return try {
            val plan = restockPlanDao.getPlanByIdDirect(planId)
                ?: return Result.failure(IllegalArgumentException("Rencana restok tidak ditemukan"))
            val cleanTitle = title.trim().ifBlank { plan.title }
            restockPlanDao.updatePlan(plan.copy(title = cleanTitle, notes = notes?.trim()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun completeRestockPlan(planId: Long): Result<Unit> {
        return try {
            database.withTransaction {
                val plan = restockPlanDao.getPlanByIdDirect(planId)
                    ?: throw IllegalArgumentException("Rencana restok tidak ditemukan")

                val items = restockPlanDao.getItemsForPlanDirect(planId)
                if (items.isEmpty()) {
                    throw IllegalStateException("Daftar restok masih kosong. Tambahkan produk terlebih dahulu.")
                }

                val nowIso = Date().toIsoDateString()
                for (item in items) {
                    if (item.quantityPlanned > 0) {
                        // Perbarui stok dan harga modal produk di database
                        productDao.restockWithNewCostPrice(
                            productId = item.productId,
                            quantity = item.quantityPlanned,
                            newCostPrice = item.costPrice
                        )

                        val currentProd = productDao.getProductByIdDirect(item.productId)
                        val newStock = currentProd?.stock ?: (item.currentStock + item.quantityPlanned)

                        // Catat ke kartu stok (stock movements)
                        stockMovementDao.insertMovement(
                            StockMovementEntity(
                                productId = item.productId,
                                type = "restock",
                                quantityChange = item.quantityPlanned,
                                stockAfter = newStock,
                                totalCost = item.quantityPlanned.toLong() * item.costPrice,
                                notes = "Pengadaan Masuk (Rencana #${plan.planId})",
                                createdAt = nowIso
                            )
                        )
                    }
                }

                // Tandai rencana restok sebagai selesai
                restockPlanDao.updatePlan(
                    plan.copy(
                        status = "completed",
                        completedAt = nowIso
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelRestockPlan(planId: Long): Result<Unit> {
        return try {
            val plan = restockPlanDao.getPlanByIdDirect(planId)
                ?: return Result.failure(IllegalArgumentException("Rencana restok tidak ditemukan"))
            restockPlanDao.updatePlan(plan.copy(status = "cancelled"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCategoryAnalysis(planId: Long): Flow<List<CategoryRestockAnalysis>> {
        val thirtyDaysAgo = getStartDate30DaysAgoIso()
        val itemsFlow = restockPlanDao.getItemsForPlan(planId)
        val salesFlow = restockPlanDao.getCategorySalesSummarySince(thirtyDaysAgo)

        return combine(itemsFlow, salesFlow) { items, salesList ->
            val salesMap = salesList.associateBy { it.categoryId }
            val totalPlanCost = items.sumOf { it.quantityPlanned.toLong() * it.costPrice }
            val totalStoreSales = salesList.sumOf { it.totalSalesRevenue }

            val itemsByCategory = items.groupBy { it.categoryId }

            itemsByCategory.map { (catId, catItems) ->
                val first = catItems.first()
                val catCost = catItems.sumOf { it.quantityPlanned.toLong() * it.costPrice }
                val catQty = catItems.sumOf { it.quantityPlanned }
                val costShare = if (totalPlanCost > 0) {
                    (catCost.toFloat() / totalPlanCost.toFloat()) * 100f
                } else 0f

                val salesSummary = salesMap[catId]
                val salesRev = salesSummary?.totalSalesRevenue ?: 0L
                val salesShare = if (totalStoreSales > 0) {
                    (salesRev.toFloat() / totalStoreSales.toFloat()) * 100f
                } else 0f

                // Overbudget risk: Alokasi restok kategori > 25% tapi kontribusi omzet < 10%
                val isOverbudget = costShare > 25f && salesShare < 10f && catCost > 500_000L
                val isFastMoving = salesShare >= 15f || (salesSummary?.totalUnitsSold ?: 0) >= 20

                CategoryRestockAnalysis(
                    categoryId = catId,
                    categoryName = first.categoryName,
                    itemCount = catItems.size,
                    totalQuantity = catQty,
                    totalCost = catCost,
                    costSharePercentage = costShare,
                    salesRevenue30Days = salesRev,
                    salesSharePercentage = salesShare,
                    isOverbudgetRisk = isOverbudget,
                    isFastMoving = isFastMoving
                )
            }.sortedByDescending { it.totalCost }
        }
    }

    override fun getAvailableCash(): Flow<Long> {
        return combine(
            transactionDao.getTotalCashCollectedFromSales(),
            debtPaymentDao.getTotalPayments(),
            financeDao.getTotalIncome(),
            financeDao.getTotalExpense(),
            stockMovementDao.getTotalRestockCost()
        ) { cashFromSales, debtPayments, miscIncome, opExpenses, restockPurchases ->
            val salesCash = cashFromSales ?: 0L
            val debtRepayments = debtPayments ?: 0L
            val income = miscIncome ?: 0L
            val expenses = opExpenses ?: 0L
            val restock = restockPurchases ?: 0L

            (salesCash + debtRepayments + income) - (expenses + restock)
        }
    }

    // --- Mappers ---

    private fun RestockPlanEntity.toDomain(items: List<RestockPlanItemDetail>): RestockPlan {
        return RestockPlan(
            planId = planId,
            title = title,
            status = status,
            budgetLimit = budgetLimit,
            notes = notes,
            createdAt = createdAt,
            completedAt = completedAt,
            items = items.map { it.toDomain() }
        )
    }

    private fun RestockPlanItemDetail.toDomain(): RestockPlanItem {
        return RestockPlanItem(
            itemId = itemId,
            planId = planId,
            productId = productId,
            productName = productName,
            barcode = barcode,
            categoryId = categoryId,
            categoryName = categoryName,
            currentStock = currentStock,
            minStock = minStock,
            quantityPlanned = quantityPlanned,
            costPrice = costPrice,
            sellingPrice = sellingPrice,
            isReceived = isReceived,
            notes = notes
        )
    }
}
