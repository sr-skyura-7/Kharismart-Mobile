package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokokharisma.kharismart.data.local.entity.FinanceCategorySummaryEntity
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFinance(finance: FinanceEntity): Long

    @Query("DELETE FROM finance WHERE finance_id = :financeId")
    suspend fun deleteFinance(financeId: Long): Int

    @Query("SELECT * FROM finance WHERE finance_id = :financeId LIMIT 1")
    suspend fun getFinanceById(financeId: Long): FinanceEntity?

    @Query("SELECT * FROM finance ORDER BY date DESC, finance_id DESC")
    fun getAllFinance(): Flow<List<FinanceEntity>>

    @Query("SELECT * FROM finance WHERE type = :type ORDER BY date DESC, finance_id DESC")
    fun getFinanceByType(type: String): Flow<List<FinanceEntity>>

    @Query("SELECT * FROM finance WHERE date LIKE :datePrefix || '%' ORDER BY date DESC, finance_id DESC")
    fun getFinanceByDatePrefix(datePrefix: String): Flow<List<FinanceEntity>>

    @Query("SELECT * FROM finance WHERE type = :type AND date LIKE :datePrefix || '%' ORDER BY date DESC, finance_id DESC")
    fun getFinanceByTypeAndDatePrefix(type: String, datePrefix: String): Flow<List<FinanceEntity>>

    @Query("SELECT SUM(amount) FROM finance WHERE type = 'income'")
    fun getTotalIncome(): Flow<Long?>

    @Query("SELECT SUM(amount) FROM finance WHERE type = 'expense'")
    fun getTotalExpense(): Flow<Long?>

    @Query("SELECT SUM(amount) FROM finance WHERE type = 'income' AND date LIKE :datePrefix || '%'")
    fun getTotalIncomeByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("SELECT SUM(amount) FROM finance WHERE type = 'expense' AND date LIKE :datePrefix || '%'")
    fun getTotalExpenseByDatePrefix(datePrefix: String): Flow<Long?>

    @Query("""
        SELECT
            category,
            type,
            COALESCE(SUM(amount), 0) AS totalAmount,
            COUNT(*) AS recordCount
        FROM finance
        WHERE (:datePrefix IS NULL OR date LIKE :datePrefix || '%')
        GROUP BY category, type
        ORDER BY totalAmount DESC
    """)
    fun getFinanceSummaryByCategory(datePrefix: String?): Flow<List<FinanceCategorySummaryEntity>>
}
