package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionReturnDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReturn(ret: TransactionReturnEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReturnItems(items: List<TransactionReturnItemEntity>): List<Long>

    @Query("SELECT * FROM transaction_returns WHERE transaction_id = :transactionId ORDER BY return_id DESC")
    fun getReturnsForTransaction(transactionId: Long): Flow<List<TransactionReturnEntity>>

    @Query("SELECT * FROM transaction_returns WHERE transaction_id = :transactionId ORDER BY return_id DESC")
    suspend fun getReturnsForTransactionDirect(transactionId: Long): List<TransactionReturnEntity>

    @Query("SELECT * FROM transaction_return_items WHERE return_id = :returnId")
    suspend fun getItemsForReturn(returnId: Long): List<TransactionReturnItemEntity>

    @Query("SELECT COALESCE(SUM(quantity_returned), 0) FROM transaction_return_items WHERE transaction_item_id = :transactionItemId")
    suspend fun getTotalReturnedQuantityForItem(transactionItemId: Long): Int

    @Query("""
        SELECT COALESCE(SUM(quantity_returned), 0)
        FROM transaction_return_items tri
        INNER JOIN transaction_returns tr ON tri.return_id = tr.return_id
        WHERE tr.transaction_id = :transactionId
    """)
    suspend fun getTotalReturnedQuantityForTransaction(transactionId: Long): Int

    @Query("SELECT COALESCE(SUM(refund_amount), 0) FROM transaction_returns WHERE date LIKE :datePrefix || '%' AND refund_method IN ('cash', 'qris')")
    fun getCashRefundTotalByDatePrefix(datePrefix: String): Flow<Long>
}
