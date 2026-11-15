package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("SELECT SUM(total) FROM transactions")
    fun getTotalRevenue(): Flow<Long?>

    @Query("SELECT SUM(total) FROM transactions WHERE date LIKE :datePrefix || '%'")
    fun getRevenueByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("SELECT SUM(gross_profit) FROM transactions")
    fun getTotalGrossProfit(): Flow<Long?>

    @Query("SELECT SUM(gross_profit) FROM transactions WHERE date LIKE :datePrefix || '%'")
    fun getGrossProfitByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("SELECT SUM(CASE WHEN method = 'credit' THEN paid ELSE (paid - change_due) END) FROM transactions")
    fun getTotalCashCollectedFromSales(): Flow<Long?>

    @Query("""
        SELECT p.product_id AS productId, p.name AS productName, 
               SUM(ti.quantity) AS totalQuantitySold, SUM(ti.subtotal) AS totalRevenue 
        FROM transaction_items ti 
        JOIN products p ON ti.product_id = p.product_id 
        GROUP BY p.product_id 
        ORDER BY totalQuantitySold DESC 
        LIMIT :limit
    """)
    fun getTopSellingProducts(limit: Int = 5): Flow<List<TopSellingProductEntity>>
}
