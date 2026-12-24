package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.tokokharisma.kharismart.data.local.entity.CashierPerformanceEntity
import com.tokokharisma.kharismart.data.local.entity.CategoryRevenueEntity
import com.tokokharisma.kharismart.data.local.entity.DailyRevenueEntity
import com.tokokharisma.kharismart.data.local.entity.PaymentMethodSummaryEntity
import com.tokokharisma.kharismart.data.local.entity.TopSellingProductEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>): List<Long>

    @Transaction
    @Query("SELECT * FROM transactions WHERE transaction_id = :txId LIMIT 1")
    fun getTransactionById(txId: Long): Flow<TransactionWithDetails?>

    @Transaction
    @Query("SELECT * FROM transactions WHERE transaction_id = :txId LIMIT 1")
    suspend fun getTransactionByIdDirect(txId: Long): TransactionWithDetails?

    @Query("SELECT * FROM transactions WHERE receipt_no = :receiptNo LIMIT 1")
    suspend fun getTransactionByReceiptNo(receiptNo: String): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE receipt_no LIKE :datePrefix || '%'")
    suspend fun getCountByDatePrefix(datePrefix: String): Int

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY transaction_id DESC")
    fun getAllTransactions(): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE date LIKE :datePrefix || '%' ORDER BY transaction_id DESC")
    fun getTransactionsByDatePrefix(datePrefix: String): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY transaction_id DESC")
    fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE receipt_no LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' ORDER BY transaction_id DESC")
    fun searchTransactions(query: String): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE date LIKE :datePrefix || '%' AND (receipt_no LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') ORDER BY transaction_id DESC")
    fun searchTransactionsByDatePrefix(datePrefix: String, query: String): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate AND (receipt_no LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') ORDER BY transaction_id DESC")
    fun searchTransactionsByDateRange(startDate: String, endDate: String, query: String): Flow<List<TransactionWithDetails>>

    @Query("UPDATE transactions SET status = 'voided', void_reason = :reason, voided_at = :voidedAt, voided_by = :voidedBy WHERE transaction_id = :txId")
    suspend fun voidTransaction(txId: Long, reason: String, voidedAt: String, voidedBy: Long): Int

    @Query("UPDATE transactions SET status = :status WHERE transaction_id = :txId")
    suspend fun updateTransactionStatus(txId: Long, status: String): Int

    @Query("SELECT SUM(total) FROM transactions WHERE status != 'voided'")
    fun getTotalRevenue(): Flow<Long?>

    @Query("SELECT SUM(total) FROM transactions WHERE date LIKE :datePrefix || '%' AND status != 'voided'")
    fun getRevenueByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("SELECT SUM(gross_profit) FROM transactions WHERE status != 'voided'")
    fun getTotalGrossProfit(): Flow<Long?>

    @Query("SELECT SUM(gross_profit) FROM transactions WHERE date LIKE :datePrefix || '%' AND status != 'voided'")
    fun getGrossProfitByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("SELECT SUM(CASE WHEN method = 'credit' THEN paid ELSE (paid - change_due) END) FROM transactions WHERE status != 'voided'")
    fun getTotalCashCollectedFromSales(): Flow<Long?>

    @Query("""
        SELECT COALESCE(SUM(
            CASE
                WHEN method = 'cash' THEN (paid - change_due)
                WHEN method = 'credit' THEN paid
                ELSE 0
            END
        ), 0)
        FROM transactions
        WHERE date LIKE :datePrefix || '%' AND status != 'voided'
    """)
    fun getCashSalesByDatePrefix(datePrefix: String): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(paid - change_due), 0)
        FROM transactions
        WHERE method = 'qris' AND date LIKE :datePrefix || '%' AND status != 'voided'
    """)
    fun getQrisSalesByDatePrefix(datePrefix: String): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(paid - change_due), 0)
        FROM transactions
        WHERE method = 'debit' AND date LIKE :datePrefix || '%' AND status != 'voided'
    """)
    fun getDebitSalesByDatePrefix(datePrefix: String): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(total - paid), 0)
        FROM transactions
        WHERE method = 'credit' AND date LIKE :datePrefix || '%' AND status != 'voided'
    """)
    fun getCreditReceivableByDatePrefix(datePrefix: String): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(total), 0)
        FROM transactions
        WHERE method = 'prive' AND date LIKE :datePrefix || '%' AND status != 'voided'
    """)
    fun getPriveTotalByDatePrefix(datePrefix: String): Flow<Long>

    @Query("SELECT COUNT(*) FROM transactions WHERE date LIKE :datePrefix || '%' AND status != 'voided'")
    fun getTransactionCountByDatePrefix(datePrefix: String): Flow<Int>

    @Query("""
        SELECT p.product_id AS productId, p.name AS productName, 
               SUM(ti.quantity * ti.conversion_qty) AS totalQuantitySold, SUM(ti.subtotal) AS totalRevenue 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transaction_id = t.transaction_id
        JOIN products p ON ti.product_id = p.product_id 
        WHERE t.status != 'voided'
        GROUP BY p.product_id 
        ORDER BY totalQuantitySold DESC 
        LIMIT :limit
    """)
    fun getTopSellingProducts(limit: Int = 5): Flow<List<TopSellingProductEntity>>

    @Query("""
        SELECT 
            c.category_id AS categoryId,
            c.name AS categoryName,
            COALESCE(SUM(filtered_items.base_qty), 0) AS totalQuantitySold,
            COALESCE(SUM(filtered_items.subtotal), 0) AS totalRevenue,
            COALESCE(SUM(filtered_items.gross_profit), 0) AS totalGrossProfit,
            COUNT(DISTINCT filtered_items.transaction_id) AS transactionCount
        FROM categories c
        LEFT JOIN products p ON c.category_id = p.category_id
        LEFT JOIN (
            SELECT 
                ti.product_id,
                ti.transaction_id,
                (ti.quantity * ti.conversion_qty) AS base_qty,
                ti.subtotal,
                (ti.subtotal - (ti.quantity * ti.cost_price)) AS gross_profit
            FROM transaction_items ti
            INNER JOIN transactions t ON ti.transaction_id = t.transaction_id
            WHERE t.status != 'voided'
              AND (:startDate IS NULL OR substr(t.date, 1, 10) >= substr(:startDate, 1, 10))
              AND (:endDate IS NULL OR substr(t.date, 1, 10) <= substr(:endDate, 1, 10))
        ) filtered_items ON p.product_id = filtered_items.product_id
        GROUP BY c.category_id
        ORDER BY totalRevenue DESC
    """)
    fun getCategoryRevenueReport(startDate: String?, endDate: String?): Flow<List<CategoryRevenueEntity>>

    @Query("""
        SELECT
            substr(date, 1, 10) AS day,
            COALESCE(SUM(total), 0) AS totalRevenue,
            COALESCE(SUM(gross_profit), 0) AS totalGrossProfit,
            COUNT(*) AS transactionCount
        FROM transactions
        WHERE status != 'voided'
          AND substr(date, 1, 10) >= :startDate AND substr(date, 1, 10) <= :endDate
        GROUP BY substr(date, 1, 10)
        ORDER BY day ASC
    """)
    fun getDailyRevenueReport(startDate: String, endDate: String): Flow<List<DailyRevenueEntity>>

    @Query("""
        SELECT
            method,
            COUNT(*) AS transactionCount,
            COALESCE(SUM(total), 0) AS totalRevenue
        FROM transactions
        WHERE status != 'voided'
        GROUP BY method
        ORDER BY totalRevenue DESC
    """)
    fun getPaymentMethodSummary(): Flow<List<PaymentMethodSummaryEntity>>

    @Query("""
        SELECT
            u.user_id AS userId,
            u.name AS userName,
            COUNT(t.transaction_id) AS transactionCount,
            COALESCE(SUM(t.total), 0) AS totalRevenue
        FROM users u
        LEFT JOIN transactions t ON u.user_id = t.user_id AND t.status != 'voided'
        GROUP BY u.user_id
        ORDER BY totalRevenue DESC, transactionCount DESC
    """)
    fun getCashierPerformanceSummary(): Flow<List<CashierPerformanceEntity>>
}
