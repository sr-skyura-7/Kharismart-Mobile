package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.PeriodLockGuard
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductWithCategory
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionWithDetails
import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.TransactionItemRecord
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import com.tokokharisma.kharismart.utils.ext.toReceiptDatePrefix
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlinx.coroutines.flow.Flow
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
    private val bookClosingDao: BookClosingDao? = null
) : SaleRepository {

    override fun getActiveProducts(): Flow<List<Product>> {
        return productDao.getAllActiveProducts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return productDao.searchProducts(query).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getProductsByCategory(categoryId: Long): Flow<List<Product>> {
        return productDao.getProductsByCategory(categoryId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProductByBarcode(barcode: String): Product? {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return null
        return productDao.getProductByBarcode(cleanBarcode)?.let { entity ->
            Product(
                productId = entity.productId,
                barcode = entity.barcode,
                name = entity.name,
                categoryId = entity.categoryId,
                categoryName = "",
                price = entity.price,
                costPrice = entity.costPrice,
                stock = entity.stock,
                minStock = entity.minStock,
                photo = entity.photo,
                status = entity.status
            )
        }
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
            if (cartItems.isEmpty()) {
                return Result.failure(IllegalArgumentException("Keranjang belanja masih kosong"))
            }

            for (item in cartItems) {
                if (item.quantity <= 0) {
                    return Result.failure(IllegalArgumentException("Jumlah barang '${item.product.name}' tidak valid"))
                }
            }

            val validMethod = method.lowercase().trim()
            if (validMethod !in listOf("cash", "qris", "credit", "debit", "prive")) {
                return Result.failure(IllegalArgumentException("Metode pembayaran '$method' tidak valid"))
            }

            if (validMethod == "credit" && customerName.isNullOrBlank()) {
                return Result.failure(IllegalArgumentException("Nama pelanggan wajib diisi untuk transaksi kredit/hutang"))
            }

            PeriodLockGuard.requireUnlocked(bookClosingDao, Date().toIsoDateString(), "membuat transaksi baru")

            // Atomic Room Transaction
            val record = database.withTransaction {
                // 1. Validate fresh stock and compute financials on backend
                data class ItemCalc(
                    val cartItem: CartItem,
                    val freshProduct: ProductEntity,
                    val effectivePrice: Long,
                    val subtotal: Long,
                    val cogsSubtotal: Long
                )

                val itemCalculations = mutableListOf<ItemCalc>()
                for (cartItem in cartItems) {
                    val freshProduct = productDao.getProductByIdDirect(cartItem.product.productId)
                        ?: throw IllegalStateException("Produk '${cartItem.product.name}' tidak ditemukan di database")

                    if (freshProduct.status != 1) {
                        throw IllegalStateException("Produk '${freshProduct.name}' sudah dinonaktifkan")
                    }

                    if (freshProduct.stock < cartItem.quantity) {
                        throw IllegalStateException(
                            "Stok tidak mencukupi untuk '${freshProduct.name}'. Stok tersisa: ${freshProduct.stock}, diminta: ${cartItem.quantity}"
                        )
                    }

                    val effectivePrice = cartItem.customPrice ?: freshProduct.price
                    val subtotal = effectivePrice * cartItem.quantity
                    val cogsSubtotal = freshProduct.costPrice * cartItem.quantity

                    itemCalculations.add(
                        ItemCalc(
                            cartItem = cartItem,
                            freshProduct = freshProduct,
                            effectivePrice = effectivePrice,
                            subtotal = subtotal,
                            cogsSubtotal = cogsSubtotal
                        )
                    )
                }

                val grossTotal = itemCalculations.sumOf { it.subtotal }
                val validDiscount = if (validMethod == "prive") grossTotal else discount.coerceIn(0L, grossTotal)
                val finalTotal = if (validMethod == "prive") 0L else (grossTotal - validDiscount)
                val totalCost = itemCalculations.sumOf { it.cogsSubtotal }
                val grossProfit = if (validMethod == "prive") -totalCost else (finalTotal - totalCost)

                // 2. Validate Payment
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
                        // Split payment: upfront cash paid can be partial (0..finalTotal)
                        actualPaid = paidAmount.coerceIn(0L, finalTotal)
                        changeDue = 0L
                    }
                    "prive" -> {
                        // Prive / personal consumption: non-cash transaction, 0 cash inflow
                        actualPaid = 0L
                        changeDue = 0L
                    }
                    else -> throw IllegalArgumentException("Metode pembayaran tidak valid")
                }

                // 3. Generate sequential receipt number TRX-YYYYMMDD-001
                val now = Date()
                val datePrefix = "TRX-${now.toReceiptDatePrefix()}-"
                val todayCount = transactionDao.getCountByDatePrefix(datePrefix)
                val receiptNo = String.format(Locale.US, "TRX-%s-%03d", now.toReceiptDatePrefix(), todayCount + 1)
                val nowIso = now.toIsoDateString()

                val effectiveNotes = if (validMethod == "prive") {
                    buildString {
                        append("Prive: ")
                        append(customerName?.takeIf { it.isNotBlank() } ?: "Keluarga Admin")
                        if (!notes.isNullOrBlank()) {
                            append(" - ").append(notes.trim())
                        }
                    }
                } else {
                    notes?.takeIf { it.isNotBlank() }
                }

                // 4. Insert Transaction
                val txEntity = TransactionEntity(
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
                    notes = effectiveNotes
                )
                val txId = transactionDao.insertTransaction(txEntity)

                // 5. Insert Transaction Items
                val itemEntities = itemCalculations.map { item ->
                    TransactionItemEntity(
                        transactionId = txId,
                        productId = item.freshProduct.productId,
                        quantity = item.cartItem.quantity,
                        price = item.effectivePrice,
                        costPrice = item.freshProduct.costPrice,
                        subtotal = item.subtotal
                    )
                }
                transactionDao.insertTransactionItems(itemEntities)

                // 6. Atomically deduct stock and record stock movements
                val itemRecords = mutableListOf<TransactionItemRecord>()
                for (item in itemCalculations) {
                    val updated = productDao.deductStockAtomic(item.freshProduct.productId, item.cartItem.quantity)
                    if (updated == 0) {
                        throw IllegalStateException(
                            "Gagal memotong stok produk '${item.freshProduct.name}'. Stok mungkin telah berubah."
                        )
                    }

                    val newStock = item.freshProduct.stock - item.cartItem.quantity
                    stockMovementDao.insertMovement(
                        StockMovementEntity(
                            productId = item.freshProduct.productId,
                            transactionId = txId,
                            type = if (validMethod == "prive") "prive" else "sale",
                            quantityChange = -item.cartItem.quantity,
                            stockAfter = newStock,
                            totalCost = item.cogsSubtotal,
                            notes = if (validMethod == "prive") "Prive: $receiptNo (${customerName ?: "Keluarga Admin"})" else "Penjualan struk: $receiptNo",
                            createdAt = nowIso
                        )
                    )

                    itemRecords.add(
                        TransactionItemRecord(
                            transactionId = txId,
                            productId = item.freshProduct.productId,
                            productName = item.freshProduct.name,
                            quantity = item.cartItem.quantity,
                            price = item.effectivePrice,
                            costPrice = item.freshProduct.costPrice,
                            subtotal = item.subtotal
                        )
                    )
                }

                // 7. If method == "credit", insert into debts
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

                // 8. Return built TransactionRecord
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
                    notes = notes,
                    items = itemRecords
                )
            }

            Result.success(record)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllTransactions(): Flow<List<TransactionRecord>> {
        return transactionDao.getAllTransactions().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTodayTransactions(): Flow<List<TransactionRecord>> {
        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return transactionDao.getTransactionsByDatePrefix(todayPrefix).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionRecord>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun searchTransactions(
        query: String,
        datePrefix: String?,
        startDate: String?,
        endDate: String?
    ): Flow<List<TransactionRecord>> {
        val cleanQuery = query.trim()
        val flow = when {
            startDate != null && endDate != null -> {
                if (cleanQuery.isBlank()) {
                    transactionDao.getTransactionsByDateRange(startDate, endDate)
                } else {
                    transactionDao.searchTransactionsByDateRange(startDate, endDate, cleanQuery)
                }
            }
            datePrefix != null -> {
                if (cleanQuery.isBlank()) {
                    transactionDao.getTransactionsByDatePrefix(datePrefix)
                } else {
                    transactionDao.searchTransactionsByDatePrefix(datePrefix, cleanQuery)
                }
            }
            else -> {
                if (cleanQuery.isBlank()) {
                    transactionDao.getAllTransactions()
                } else {
                    transactionDao.searchTransactions(cleanQuery)
                }
            }
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override fun getTransactionById(txId: Long): Flow<TransactionRecord?> {
        return transactionDao.getTransactionById(txId).map { it?.toDomain() }
    }

    override suspend fun getTransactionByIdDirect(txId: Long): TransactionRecord? {
        return transactionDao.getTransactionByIdDirect(txId)?.toDomain()
    }

    // --- Mappers ---

    private fun ProductWithCategory.toDomain(): Product {
        return Product(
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
    }

    private fun TransactionWithDetails.toDomain(): TransactionRecord {
        return TransactionRecord(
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
            items = items.map { itemWithProd ->
                TransactionItemRecord(
                    itemId = itemWithProd.item.itemId,
                    transactionId = itemWithProd.item.transactionId,
                    productId = itemWithProd.item.productId,
                    productName = itemWithProd.product?.name ?: "Produk",
                    quantity = itemWithProd.item.quantity,
                    price = itemWithProd.item.price,
                    costPrice = itemWithProd.item.costPrice,
                    subtotal = itemWithProd.item.subtotal
                )
            }
        )
    }
}
