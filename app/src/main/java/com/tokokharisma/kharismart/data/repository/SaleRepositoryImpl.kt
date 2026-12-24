package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.PeriodLockGuard
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.ProductBatchDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.ProductPricingDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.TransactionReturnDao
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductPriceTierEntity
import com.tokokharisma.kharismart.data.local.entity.ProductUnitEntity
import com.tokokharisma.kharismart.data.local.entity.ProductWithCategory
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionWithDetails
import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductPriceTier
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.TransactionReturn
import com.tokokharisma.kharismart.domain.model.TransactionReturnItem
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import com.tokokharisma.kharismart.utils.ext.toReceiptDatePrefix
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SaleRepositoryImpl(
    private val database: KharismartDatabase,
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val stockMovementDao: StockMovementDao,
    private val debtDao: DebtDao,
    private val bookClosingDao: BookClosingDao? = null,
    private val transactionReturnDao: TransactionReturnDao? = null,
    private val financeDao: FinanceDao? = null,
    private val productPricingDao: ProductPricingDao? = null,
    private val productBatchDao: ProductBatchDao? = null
) : SaleRepository {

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

    override fun getActiveProducts(): Flow<List<Product>> = attachPricing(productDao.getAllActiveProducts())

    override fun searchProducts(query: String): Flow<List<Product>> = attachPricing(productDao.searchProducts(query))

    override fun getProductsByCategory(categoryId: Long): Flow<List<Product>> = attachPricing(productDao.getProductsByCategory(categoryId))

    override suspend fun getProductByBarcode(barcode: String): Product? = getProductAndUnitByBarcode(barcode)?.first

    override suspend fun getProductAndUnitByBarcode(barcode: String): Pair<Product, ProductUnit?>? {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return null

        val directProduct = productDao.getProductByBarcode(cleanBarcode)
        if (directProduct != null) {
            val units = productPricingDao?.getUnitsForProductDirect(directProduct.productId).orEmpty().map { it.toDomain() }
            val tiers = productPricingDao?.getPriceTiersForProductDirect(directProduct.productId).orEmpty().map { it.toDomain() }
            return directProduct.toDomain(units = units, tiers = tiers) to null
        }

        val unitEntity = productPricingDao?.getUnitByBarcode(cleanBarcode) ?: return null
        val parentProduct = productDao.getProductByIdDirect(unitEntity.productId) ?: return null
        if (parentProduct.status != 1) return null

        val units = productPricingDao.getUnitsForProductDirect(parentProduct.productId).map { it.toDomain() }
        val tiers = productPricingDao.getPriceTiersForProductDirect(parentProduct.productId).map { it.toDomain() }
        val matchedUnit = units.firstOrNull { it.unitId == unitEntity.unitId } ?: unitEntity.toDomain()
        return parentProduct.toDomain(units = units, tiers = tiers) to matchedUnit
    }

    override suspend fun checkout(
        userId: Long,
        method: String,
        cartItems: List<CartItem>,
        discount: Long,
        paidAmount: Long,
        customerName: String?,
        dueDate: String?,
        notes: String?
    ): Result<TransactionRecord> {
        return try {
            if (cartItems.isEmpty()) return Result.failure(IllegalArgumentException("Keranjang belanja masih kosong"))
            for (item in cartItems) {
                if (item.quantity <= 0) return Result.failure(IllegalArgumentException("Jumlah barang '${item.product.name}' tidak valid"))
            }

            val validMethod = method.lowercase().trim()
            if (validMethod !in listOf("cash", "qris", "credit", "debit", "prive")) {
                return Result.failure(IllegalArgumentException("Metode pembayaran '$method' tidak valid"))
            }
            if (validMethod == "credit" && customerName.isNullOrBlank()) {
                return Result.failure(IllegalArgumentException("Nama pelanggan wajib diisi untuk transaksi kredit/hutang"))
            }

            PeriodLockGuard.requireUnlocked(bookClosingDao, Date().toIsoDateString(), "membuat transaksi baru")

            val record = database.withTransaction {
                data class ItemCalc(
                    val cartItem: CartItem,
                    val freshProduct: ProductEntity,
                    val unitName: String,
                    val conversionQty: Int,
                    val baseQty: Int,
                    val effectivePrice: Long,
                    val effectiveCostPrice: Long,
                    val isWholesale: Boolean,
                    val subtotal: Long,
                    val cogsSubtotal: Long
                )

                val itemCalculations = mutableListOf<ItemCalc>()
                val requiredBaseStockByProduct = mutableMapOf<Long, Int>()

                for (cartItem in cartItems) {
                    val freshProduct = productDao.getProductByIdDirect(cartItem.product.productId)
                        ?: throw IllegalStateException("Produk '${cartItem.product.name}' tidak ditemukan di database")
                    if (freshProduct.status != 1) throw IllegalStateException("Produk '${freshProduct.name}' sudah dinonaktifkan")

                    val freshUnit = if (cartItem.selectedUnit != null && productPricingDao != null) {
                        productPricingDao.getUnitsForProductDirect(freshProduct.productId)
                            .firstOrNull { it.unitId == cartItem.selectedUnit.unitId }
                            ?: cartItem.selectedUnit.let {
                                ProductUnitEntity(it.unitId, freshProduct.productId, it.unitName, it.conversionQty, it.sellingPrice, it.costPrice, it.barcode)
                            }
                    } else {
                        cartItem.selectedUnit?.let {
                            ProductUnitEntity(it.unitId, freshProduct.productId, it.unitName, it.conversionQty, it.sellingPrice, it.costPrice, it.barcode)
                        }
                    }

                    val conversionQty = freshUnit?.conversionQty?.coerceAtLeast(1) ?: 1
                    val unitName = freshUnit?.unitName ?: freshProduct.baseUnit
                    val baseQty = cartItem.quantity * conversionQty

                    val newRequiredTotal = (requiredBaseStockByProduct[freshProduct.productId] ?: 0) + baseQty
                    if (freshProduct.stock < newRequiredTotal) {
                        throw IllegalStateException(
                            "Stok tidak mencukupi untuk '${freshProduct.name}'. Stok tersisa: ${freshProduct.stock} ${freshProduct.baseUnit}, dibutuhkan: $newRequiredTotal ${freshProduct.baseUnit}"
                        )
                    }
                    requiredBaseStockByProduct[freshProduct.productId] = newRequiredTotal

                    val matchingTier = if (freshUnit == null && productPricingDao != null) {
                        productPricingDao.getPriceTiersForProductDirect(freshProduct.productId)
                            .filter { it.minQty in 1..cartItem.quantity }
                            .maxByOrNull { it.minQty }
                    } else if (freshUnit == null) {
                        cartItem.matchingTier?.let {
                            ProductPriceTierEntity(it.tierId, freshProduct.productId, it.minQty, it.unitPrice)
                        }
                    } else {
                        null
                    }

                    val isWholesale = cartItem.customPrice == null && (freshUnit != null || matchingTier != null)
                    val effectivePrice = cartItem.customPrice
                        ?: freshUnit?.sellingPrice
                        ?: matchingTier?.unitPrice
                        ?: freshProduct.price
                    val effectiveCostPrice = freshUnit?.costPrice ?: (freshProduct.costPrice * conversionQty)

                    itemCalculations.add(
                        ItemCalc(
                            cartItem = cartItem,
                            freshProduct = freshProduct,
                            unitName = unitName,
                            conversionQty = conversionQty,
                            baseQty = baseQty,
                            effectivePrice = effectivePrice,
                            effectiveCostPrice = effectiveCostPrice,
                            isWholesale = isWholesale,
                            subtotal = effectivePrice * cartItem.quantity,
                            cogsSubtotal = effectiveCostPrice * cartItem.quantity
                        )
                    )
                }

                val grossTotal = itemCalculations.sumOf { it.subtotal }
                val validDiscount = if (validMethod == "prive") grossTotal else discount.coerceIn(0L, grossTotal)
                val finalTotal = if (validMethod == "prive") 0L else (grossTotal - validDiscount)
                val totalCost = itemCalculations.sumOf { it.cogsSubtotal }
                val grossProfit = if (validMethod == "prive") -totalCost else (finalTotal - totalCost)

                val actualPaid: Long
                val changeDue: Long
                when (validMethod) {
                    "cash" -> {
                        if (paidAmount < finalTotal) {
                            throw IllegalArgumentException(
                                "Uang pembayaran (${paidAmount.toRupiah()}) kurang dari total tagihan (${finalTotal.toRupiah()})"
                            )
                        }
                        actualPaid = paidAmount
                        changeDue = paidAmount - finalTotal
                    }
                    "debit", "qris" -> {
                        actualPaid = finalTotal
                        changeDue = 0L
                    }
                    "credit" -> {
                        actualPaid = paidAmount.coerceIn(0L, finalTotal)
                        changeDue = 0L
                    }
                    "prive" -> {
                        actualPaid = 0L
                        changeDue = 0L
                    }
                    else -> throw IllegalArgumentException("Metode pembayaran tidak valid")
                }

                val now = Date()
                val datePrefix = "TRX-${now.toReceiptDatePrefix()}-"
                val todayCount = transactionDao.getCountByDatePrefix(datePrefix)
                val receiptNo = String.format(Locale.US, "TRX-%s-%03d", now.toReceiptDatePrefix(), todayCount + 1)
                val nowIso = now.toIsoDateString()

                val effectiveNotes = if (validMethod == "prive") {
                    buildString {
                        append("Prive: ")
                        append(customerName?.takeIf { it.isNotBlank() } ?: "Keluarga Admin")
                        if (!notes.isNullOrBlank()) append(" - ").append(notes.trim())
                    }
                } else {
                    notes?.takeIf { it.isNotBlank() }
                }

                val txId = transactionDao.insertTransaction(
                    TransactionEntity(
                        userId = userId,
                        receiptNo = receiptNo,
                        date = nowIso,
                        method = validMethod,
                        total = finalTotal,
                        paid = actualPaid,
                        changeDue = changeDue,
                        totalCost = totalCost,
                        grossProfit = grossProfit,
                        discount = validDiscount,
                        notes = effectiveNotes,
                        status = "completed"
                    )
                )

                val itemIds = transactionDao.insertTransactionItems(
                    itemCalculations.map { item ->
                        TransactionItemEntity(
                            transactionId = txId,
                            productId = item.freshProduct.productId,
                            quantity = item.cartItem.quantity,
                            price = item.effectivePrice,
                            costPrice = item.effectiveCostPrice,
                            subtotal = item.subtotal,
                            unitName = item.unitName,
                            conversionQty = item.conversionQty,
                            isWholesale = item.isWholesale
                        )
                    }
                )

                val itemRecords = mutableListOf<TransactionItemRecord>()
                val runningStockMap = mutableMapOf<Long, Int>()

                itemCalculations.forEachIndexed { index, item ->
                    val updated = productDao.deductStockAtomic(item.freshProduct.productId, item.baseQty)
                    if (updated == 0) {
                        throw IllegalStateException("Gagal memotong stok produk '${item.freshProduct.name}'. Stok mungkin telah berubah.")
                    }

                    val previousStock = runningStockMap[item.freshProduct.productId] ?: item.freshProduct.stock
                    val newStock = previousStock - item.baseQty
                    runningStockMap[item.freshProduct.productId] = newStock

                    // FEFO automatic batch deduction (non-blocking for legacy untracked stock)
                    if (item.freshProduct.trackExpiry && productBatchDao != null) {
                        var qtyLeft = item.baseQty
                        val batches = productBatchDao.getActiveBatchesFefo(item.freshProduct.productId)
                        for (batch in batches) {
                            if (qtyLeft <= 0) break
                            val toDeduct = minOf(qtyLeft, batch.remainingQty)
                            productBatchDao.deductBatchQtyAtomic(batch.batchId, toDeduct)
                            qtyLeft -= toDeduct
                        }
                    }

                    val unitInfo = if (item.conversionQty > 1) " (${item.cartItem.quantity} ${item.unitName} = ${item.baseQty} ${item.freshProduct.baseUnit})" else ""
                    stockMovementDao.insertMovement(
                        StockMovementEntity(
                            productId = item.freshProduct.productId,
                            transactionId = txId,
                            type = if (validMethod == "prive") "prive" else "sale",
                            quantityChange = -item.baseQty,
                            stockAfter = newStock,
                            totalCost = item.cogsSubtotal,
                            notes = if (validMethod == "prive") "Prive: $receiptNo$unitInfo (${customerName ?: "Keluarga Admin"})" else "Penjualan struk: $receiptNo$unitInfo",
                            createdAt = nowIso
                        )
                    )

                    itemRecords.add(
                        TransactionItemRecord(
                            itemId = itemIds.getOrElse(index) { 0L },
                            transactionId = txId,
                            productId = item.freshProduct.productId,
                            productName = item.freshProduct.name,
                            quantity = item.cartItem.quantity,
                            price = item.effectivePrice,
                            costPrice = item.effectiveCostPrice,
                            subtotal = item.subtotal,
                            unitName = item.unitName,
                            conversionQty = item.conversionQty,
                            isWholesale = item.isWholesale
                        )
                    )
                }

                if (validMethod == "credit") {
                    val remainingDebt = finalTotal - actualPaid
                    debtDao.insertDebt(
                        DebtEntity(
                            transactionId = txId,
                            customerName = customerName!!.trim(),
                            totalAmount = finalTotal,
                            paidAmount = actualPaid,
                            status = if (remainingDebt <= 0L) "paid" else "unpaid",
                            createdAt = nowIso,
                            dueDate = dueDate?.takeIf { it.isNotBlank() }
                        )
                    )
                }

                TransactionRecord(
                    transactionId = txId,
                    userId = userId,
                    cashierName = "",
                    receiptNo = receiptNo,
                    date = nowIso,
                    method = validMethod,
                    total = finalTotal,
                    paid = actualPaid,
                    changeDue = changeDue,
                    totalCost = totalCost,
                    grossProfit = grossProfit,
                    discount = validDiscount,
                    notes = effectiveNotes,
                    status = "completed",
                    items = itemRecords
                )
            }

            Result.success(record)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun voidTransaction(
        transactionId: Long,
        adminUserId: Long,
        reason: String,
        refundDebtPaymentsToCash: Boolean
    ): Result<Unit> {
        return try {
            val cleanReason = reason.trim()
            if (cleanReason.isBlank()) return Result.failure(IllegalArgumentException("Alasan pembatalan (void) wajib diisi"))

            database.withTransaction {
                val txDetails = transactionDao.getTransactionByIdDirect(transactionId)
                    ?: throw IllegalArgumentException("Transaksi tidak ditemukan")
                val tx = txDetails.transaction
                if (tx.status == "voided") throw IllegalStateException("Transaksi ${tx.receiptNo} sudah pernah dibatalkan")

                val existingReturned = transactionReturnDao?.getTotalReturnedQuantityForTransaction(transactionId) ?: 0
                if (existingReturned > 0) {
                    throw IllegalStateException("Transaksi ${tx.receiptNo} sudah memiliki retur sebagian dan tidak dapat di-void penuh")
                }

                PeriodLockGuard.requireUnlocked(bookClosingDao, tx.date, "membatalkan transaksi ${tx.receiptNo}")
                val nowIso = Date().toIsoDateString()

                for (itemWithProd in txDetails.items) {
                    val item = itemWithProd.item
                    val baseQty = item.quantity * item.conversionQty.coerceAtLeast(1)
                    val product = productDao.getProductByIdDirect(item.productId) ?: continue
                    productDao.increaseStock(item.productId, baseQty)
                    stockMovementDao.insertMovement(
                        StockMovementEntity(
                            productId = item.productId,
                            transactionId = tx.transactionId,
                            type = "void_return",
                            quantityChange = baseQty,
                            stockAfter = product.stock + baseQty,
                            totalCost = null,
                            notes = "Void transaksi ${tx.receiptNo}: $cleanReason",
                            createdAt = nowIso
                        )
                    )
                }

                val linkedDebt = debtDao.getDebtByTransactionId(tx.transactionId)
                if (linkedDebt != null && linkedDebt.status != "cancelled") {
                    if (refundDebtPaymentsToCash && linkedDebt.paidAmount > 0L && financeDao != null) {
                        financeDao.insertFinance(
                            FinanceEntity(
                                type = "expense",
                                category = "Void / Batal Transaksi",
                                amount = linkedDebt.paidAmount,
                                date = nowIso,
                                notes = "Pengembalian bayaran piutang void ${tx.receiptNo} (${linkedDebt.customerName}): $cleanReason"
                            )
                        )
                    }
                    debtDao.cancelDebtForTransaction(tx.transactionId)
                }

                transactionDao.voidTransaction(tx.transactionId, cleanReason, nowIso, adminUserId)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun returnTransactionItems(
        transactionId: Long,
        userId: Long,
        items: List<ReturnItemRequest>,
        refundMethod: String,
        reason: String,
        notes: String?
    ): Result<Long> {
        return try {
            val cleanReason = reason.trim()
            if (cleanReason.isBlank()) return Result.failure(IllegalArgumentException("Alasan retur wajib diisi"))
            val activeItems = items.filter { it.quantityToReturn > 0 }
            if (activeItems.isEmpty()) return Result.failure(IllegalArgumentException("Pilih minimal 1 barang untuk diretur"))
            val validRefundMethod = refundMethod.lowercase().trim()
            if (validRefundMethod !in listOf("cash", "qris", "debt_adjustment")) {
                return Result.failure(IllegalArgumentException("Metode pengembalian dana tidak valid"))
            }
            val retDao = transactionReturnDao ?: return Result.failure(IllegalStateException("Modul retur belum terinisialisasi"))

            val nowIso = Date().toIsoDateString()
            PeriodLockGuard.requireUnlocked(bookClosingDao, nowIso, "mencatat retur barang")

            val returnId = database.withTransaction {
                val txDetails = transactionDao.getTransactionByIdDirect(transactionId)
                    ?: throw IllegalArgumentException("Transaksi tidak ditemukan")
                val tx = txDetails.transaction
                if (tx.status == "voided") throw IllegalStateException("Transaksi yang sudah di-void tidak dapat diretur")

                val itemMap = txDetails.items.associateBy { it.item.itemId }
                var totalRefund = 0L

                val returnItemEntities = mutableListOf<TransactionReturnItemEntity>()
                for (req in activeItems) {
                    val original = itemMap[req.transactionItemId]?.item
                        ?: throw IllegalArgumentException("Item transaksi tidak ditemukan")
                    val alreadyReturned = retDao.getTotalReturnedQuantityForItem(original.itemId)
                    val remainingReturnable = original.quantity - alreadyReturned
                    if (req.quantityToReturn > remainingReturnable) {
                        throw IllegalArgumentException(
                            "Jumlah retur melebihi sisa yang dapat diretur (maks: $remainingReturnable ${original.unitName})"
                        )
                    }
                    val baseQty = req.quantityToReturn * original.conversionQty.coerceAtLeast(1)
                    val subtotal = original.price * req.quantityToReturn
                    totalRefund += subtotal
                    returnItemEntities.add(
                        TransactionReturnItemEntity(
                            returnId = 0L,
                            transactionItemId = original.itemId,
                            productId = original.productId,
                            quantityReturned = req.quantityToReturn,
                            quantityBase = baseQty,
                            unitName = original.unitName,
                            refundSubtotal = subtotal,
                            restock = req.restock
                        )
                    )
                }

                val effectiveRefund = totalRefund.coerceAtMost(tx.total)
                val newReturnId = retDao.insertReturn(
                    TransactionReturnEntity(
                        transactionId = tx.transactionId,
                        userId = userId,
                        date = nowIso,
                        refundAmount = effectiveRefund,
                        refundMethod = validRefundMethod,
                        reason = cleanReason,
                        notes = notes?.takeIf { it.isNotBlank() }
                    )
                )
                retDao.insertReturnItems(returnItemEntities.map { it.copy(returnId = newReturnId) })

                for (retItem in returnItemEntities) {
                    val product = productDao.getProductByIdDirect(retItem.productId) ?: continue
                    if (retItem.restock) {
                        productDao.increaseStock(retItem.productId, retItem.quantityBase)
                        stockMovementDao.insertMovement(
                            StockMovementEntity(
                                productId = retItem.productId,
                                transactionId = tx.transactionId,
                                type = "return_restock",
                                quantityChange = retItem.quantityBase,
                                stockAfter = product.stock + retItem.quantityBase,
                                totalCost = null,
                                notes = "Retur kembali ke stok (${tx.receiptNo}): $cleanReason",
                                createdAt = nowIso
                            )
                        )
                    } else {
                        stockMovementDao.insertMovement(
                            StockMovementEntity(
                                productId = retItem.productId,
                                transactionId = tx.transactionId,
                                type = "return_damaged",
                                quantityChange = 0,
                                stockAfter = product.stock,
                                totalCost = null,
                                notes = "Retur barang rusak (${retItem.quantityReturned} ${retItem.unitName}, ${tx.receiptNo}): $cleanReason",
                                createdAt = nowIso
                            )
                        )
                    }
                }

                when (validRefundMethod) {
                    "cash", "qris" -> {
                        if (effectiveRefund > 0L && financeDao != null) {
                            val methodLabel = if (validRefundMethod == "qris") "QRIS" else "Tunai"
                            financeDao.insertFinance(
                                FinanceEntity(
                                    type = "expense",
                                    category = "Retur Penjualan",
                                    amount = effectiveRefund,
                                    date = nowIso,
                                    notes = "Retur ($methodLabel) ${tx.receiptNo}: $cleanReason"
                                )
                            )
                        }
                    }
                    "debt_adjustment" -> {
                        val linkedDebt = debtDao.getDebtByTransactionId(tx.transactionId)
                        if (linkedDebt == null || linkedDebt.status == "cancelled") {
                            throw IllegalStateException("Transaksi ini tidak memiliki piutang aktif untuk dipotong")
                        }
                        val remainingDebt = (linkedDebt.totalAmount - linkedDebt.paidAmount).coerceAtLeast(0L)
                        val reduction = effectiveRefund.coerceAtMost(remainingDebt)
                        val newTotal = (linkedDebt.totalAmount - reduction).coerceAtLeast(linkedDebt.paidAmount)
                        val newStatus = if (linkedDebt.paidAmount >= newTotal) "paid" else "unpaid"
                        debtDao.adjustDebtTotal(linkedDebt.debtId, newTotal, newStatus)
                    }
                }

                val totalOriginalQty = txDetails.items.sumOf { it.item.quantity }
                val totalReturnedQty = retDao.getTotalReturnedQuantityForTransaction(tx.transactionId)
                transactionDao.updateTransactionStatus(tx.transactionId, if (totalReturnedQty >= totalOriginalQty) "returned" else "partial_return")
                newReturnId
            }

            Result.success(returnId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getReturnsForTransaction(transactionId: Long): Flow<List<TransactionReturn>> {
        val retDao = transactionReturnDao ?: return flowOf(emptyList())
        return retDao.getReturnsForTransaction(transactionId).map { list ->
            list.map { ret ->
                val items = retDao.getItemsForReturn(ret.returnId).map {
                    TransactionReturnItem(
                        returnItemId = it.returnItemId,
                        returnId = it.returnId,
                        transactionItemId = it.transactionItemId,
                        productId = it.productId,
                        quantityReturned = it.quantityReturned,
                        quantityBase = it.quantityBase,
                        unitName = it.unitName,
                        refundSubtotal = it.refundSubtotal,
                        restock = it.restock
                    )
                }
                TransactionReturn(
                    returnId = ret.returnId,
                    transactionId = ret.transactionId,
                    userId = ret.userId,
                    date = ret.date,
                    refundAmount = ret.refundAmount,
                    refundMethod = ret.refundMethod,
                    reason = ret.reason,
                    notes = ret.notes,
                    items = items
                )
            }
        }
    }

    override suspend fun getReturnedQuantitiesMap(transactionId: Long): Map<Long, Int> {
        val retDao = transactionReturnDao ?: return emptyMap()
        val tx = transactionDao.getTransactionByIdDirect(transactionId) ?: return emptyMap()
        return tx.items.associate { it.item.itemId to retDao.getTotalReturnedQuantityForItem(it.item.itemId) }
    }

    override fun getAllTransactions(): Flow<List<TransactionRecord>> = transactionDao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override fun getTodayTransactions(): Flow<List<TransactionRecord>> {
        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return transactionDao.getTransactionsByDatePrefix(todayPrefix).map { list -> list.map { it.toDomain() } }
    }

    override fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionRecord>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun searchTransactions(query: String, datePrefix: String?, startDate: String?, endDate: String?): Flow<List<TransactionRecord>> {
        val cleanQuery = query.trim()
        val flow = when {
            startDate != null && endDate != null -> if (cleanQuery.isBlank()) transactionDao.getTransactionsByDateRange(startDate, endDate) else transactionDao.searchTransactionsByDateRange(startDate, endDate, cleanQuery)
            datePrefix != null -> if (cleanQuery.isBlank()) transactionDao.getTransactionsByDatePrefix(datePrefix) else transactionDao.searchTransactionsByDatePrefix(datePrefix, cleanQuery)
            else -> if (cleanQuery.isBlank()) transactionDao.getAllTransactions() else transactionDao.searchTransactions(cleanQuery)
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override fun getTransactionById(txId: Long): Flow<TransactionRecord?> = transactionDao.getTransactionById(txId).map { it?.toDomain() }

    override suspend fun getTransactionByIdDirect(txId: Long): TransactionRecord? = transactionDao.getTransactionByIdDirect(txId)?.toDomain()

    private fun ProductEntity.toDomain(
        categoryName: String = "",
        units: List<ProductUnit> = emptyList(),
        tiers: List<ProductPriceTier> = emptyList()
    ) = Product(
        productId = productId,
        barcode = barcode,
        name = name,
        categoryId = categoryId,
        categoryName = categoryName,
        price = price,
        costPrice = costPrice,
        stock = stock,
        minStock = minStock,
        photo = photo,
        status = status,
        baseUnit = baseUnit,
        trackExpiry = trackExpiry,
        units = units,
        priceTiers = tiers
    )

    private fun ProductWithCategory.toDomain(
        units: List<ProductUnit> = emptyList(),
        tiers: List<ProductPriceTier> = emptyList()
    ) = product.toDomain(categoryName = category?.name ?: "Tanpa Kategori", units = units, tiers = tiers)

    private fun ProductUnitEntity.toDomain() = ProductUnit(unitId, productId, unitName, conversionQty, sellingPrice, costPrice, barcode)

    private fun ProductPriceTierEntity.toDomain() = ProductPriceTier(tierId, productId, minQty, unitPrice)

    private fun TransactionWithDetails.toDomain() = TransactionRecord(
        transactionId = transaction.transactionId,
        userId = transaction.userId,
        cashierName = user?.name ?: "Kasir",
        receiptNo = transaction.receiptNo,
        date = transaction.date,
        method = transaction.method,
        total = transaction.total,
        paid = transaction.paid,
        changeDue = transaction.changeDue,
        totalCost = transaction.totalCost,
        grossProfit = transaction.grossProfit,
        discount = transaction.discount,
        notes = transaction.notes,
        status = transaction.status,
        voidReason = transaction.voidReason,
        voidedAt = transaction.voidedAt,
        voidedBy = transaction.voidedBy,
        items = items.map { itemWithProd ->
            TransactionItemRecord(
                itemId = itemWithProd.item.itemId,
                transactionId = itemWithProd.item.transactionId,
                productId = itemWithProd.item.productId,
                productName = itemWithProd.product?.name ?: "Produk",
                quantity = itemWithProd.item.quantity,
                price = itemWithProd.item.price,
                costPrice = itemWithProd.item.costPrice,
                subtotal = itemWithProd.item.subtotal,
                unitName = itemWithProd.item.unitName,
                conversionQty = itemWithProd.item.conversionQty,
                isWholesale = itemWithProd.item.isWholesale
            )
        }
    )
}
