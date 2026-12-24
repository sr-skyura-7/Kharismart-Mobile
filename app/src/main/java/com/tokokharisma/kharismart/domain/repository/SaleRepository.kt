package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.TransactionReturn
import kotlinx.coroutines.flow.Flow

interface SaleRepository {

    /**
     * Active products available for sale in the POS catalog.
     */
    fun getActiveProducts(): Flow<List<Product>>

    /**
     * Search products by name or barcode.
     */
    fun searchProducts(query: String): Flow<List<Product>>

    /**
     * Filter active products by category.
     */
    fun getProductsByCategory(categoryId: Long): Flow<List<Product>>

    /**
     * Lookup active product directly by exact barcode match.
     */
    suspend fun getProductByBarcode(barcode: String): Product?

    /**
     * Lookup product and optional matching unit by exact barcode (base OR unit barcode).
     */
    suspend fun getProductAndUnitByBarcode(barcode: String): Pair<Product, ProductUnit?>?

    /**
     * Atomic POS checkout transaction.
     * All operations (receipt_no generation, transaction insert, items insert,
     * atomic stock deduction, stock movement logs, and debt recording)
     * are executed inside a single Room database transaction.
     *
     * @param userId The ID of the authenticated staff/cashier completing the sale.
     * @param method Payment method: "cash", "qris", "credit", "debit", or "prive".
     * @param cartItems List of items in the cart with their quantities and optional custom prices.
     * @param discount Grand total discount amount in Rupiah.
     * @param paidAmount Amount paid in cash/upfront. Required for cash; optional DP for credit.
     * @param customerName Customer name, mandatory if method is "credit"; taker name if method is "prive".
     * @param dueDate Optional credit due date.
     * @param notes Optional transaction notes.
     * @return Result containing the recorded [TransactionRecord] or an error.
     */
    suspend fun checkout(
        userId: Long,
        method: String,
        cartItems: List<CartItem>,
        discount: Long = 0L,
        paidAmount: Long = 0L,
        customerName: String? = null,
        dueDate: String? = null,
        notes: String? = null
    ): Result<TransactionRecord>

    /**
     * Retrieve all transaction records sorted by newest first.
     */
    fun getAllTransactions(): Flow<List<TransactionRecord>>

    /**
     * Retrieve today's transactions for the cashier view.
     */
    fun getTodayTransactions(): Flow<List<TransactionRecord>>

    /**
     * Retrieve transactions within a specific date range (inclusive).
     */
    fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionRecord>>

    /**
     * Search transactions by receipt number or notes, with optional date filters.
     */
    fun searchTransactions(
        query: String,
        datePrefix: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ): Flow<List<TransactionRecord>>

    /**
     * Observe a specific transaction by ID.
     */
    fun getTransactionById(txId: Long): Flow<TransactionRecord?>

    /**
     * Fetch a transaction directly by ID.
     */
    suspend fun getTransactionByIdDirect(txId: Long): TransactionRecord?

    /**
     * Soft-void a transaction atomically without deleting the record.
     */
    suspend fun voidTransaction(
        transactionId: Long,
        adminUserId: Long,
        reason: String,
        refundDebtPaymentsToCash: Boolean = false
    ): Result<Unit>

    /**
     * Record a partial or full return on an existing transaction.
     * Allowed across closed periods because cash refund is recorded on TODAY's open date.
     */
    suspend fun returnTransactionItems(
        transactionId: Long,
        userId: Long,
        items: List<ReturnItemRequest>,
        refundMethod: String,
        reason: String,
        notes: String? = null
    ): Result<Long>

    /**
     * Observe return records for a specific transaction.
     */
    fun getReturnsForTransaction(transactionId: Long): Flow<List<TransactionReturn>>

    /**
     * Returns map of transactionItemId -> total already returned quantity.
     */
    suspend fun getReturnedQuantitiesMap(transactionId: Long): Map<Long, Int>
}
