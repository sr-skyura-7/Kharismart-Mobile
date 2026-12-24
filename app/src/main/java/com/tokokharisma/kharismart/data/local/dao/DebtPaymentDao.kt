package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokokharisma.kharismart.data.local.entity.DebtPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtPaymentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: DebtPaymentEntity): Long

    @Query("SELECT * FROM debt_payments WHERE debt_id = :debtId ORDER BY payment_id DESC")
    fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPaymentEntity>>

    @Query("SELECT * FROM debt_payments WHERE debt_id = :debtId ORDER BY payment_id DESC")
    suspend fun getPaymentsForDebtDirect(debtId: Long): List<DebtPaymentEntity>

    @Query("SELECT SUM(amount) FROM debt_payments")
    fun getTotalPayments(): Flow<Long?>

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM debt_payments
        WHERE method = :method AND date LIKE :datePrefix || '%'
    """)
    fun getTotalPaymentsByMethodAndDatePrefix(method: String, datePrefix: String): Flow<Long>
}
