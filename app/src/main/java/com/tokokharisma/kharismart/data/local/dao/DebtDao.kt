package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity): Int

    @Query("SELECT * FROM debts WHERE debt_id = :debtId LIMIT 1")
    suspend fun getDebtById(debtId: Long): DebtEntity?

    @Query("SELECT * FROM debts WHERE transaction_id = :txId LIMIT 1")
    suspend fun getDebtByTransactionId(txId: Long): DebtEntity?

    @Query("SELECT * FROM debts ORDER BY debt_id DESC")
    fun getAllDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE status = :status ORDER BY debt_id DESC")
    fun getDebtsByStatus(status: String): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE customer_name LIKE '%' || :query || '%' ORDER BY debt_id DESC")
    fun searchDebts(query: String): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE status = :status AND customer_name LIKE '%' || :query || '%' ORDER BY debt_id DESC")
    fun searchDebtsByStatus(status: String, query: String): Flow<List<DebtEntity>>

    @Query("UPDATE debts SET paid_amount = :paidAmount, status = :status WHERE debt_id = :debtId")
    suspend fun updateDebtPayment(debtId: Long, paidAmount: Long, status: String): Int

    @Query("UPDATE debts SET status = 'cancelled' WHERE transaction_id = :txId")
    suspend fun cancelDebtForTransaction(txId: Long): Int

    @Query("UPDATE debts SET total_amount = :newTotal, status = :newStatus WHERE debt_id = :debtId")
    suspend fun adjustDebtTotal(debtId: Long, newTotal: Long, newStatus: String): Int

    @Query("DELETE FROM debts WHERE debt_id = :debtId AND transaction_id IS NULL")
    suspend fun deleteManualDebt(debtId: Long): Int

    @Query("SELECT SUM(total_amount - paid_amount) FROM debts WHERE status = 'unpaid'")
    fun getTotalRemainingReceivables(): Flow<Long?>

    @Query("SELECT SUM(paid_amount) FROM debts WHERE status != 'cancelled'")
    fun getTotalDebtPaymentsCollected(): Flow<Long?>

    @Query("SELECT SUM(total_amount) FROM debts WHERE status != 'cancelled'")
    fun getTotalDebtAmount(): Flow<Long?>
}
