package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("SELECT SUM(total) FROM transactions")
    fun getTotalRevenue(): Flow<Long?>

    @Query("SELECT SUM(gross_profit) FROM transactions")
    fun getTotalGrossProfit(): Flow<Long?>
}
