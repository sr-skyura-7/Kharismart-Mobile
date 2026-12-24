package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {
    fun getAllFinance(): Flow<List<FinanceRecord>>
    fun getFinanceByType(type: String): Flow<List<FinanceRecord>>
    fun getFinanceByDatePrefix(datePrefix: String): Flow<List<FinanceRecord>>
    fun getFinanceFiltered(type: String, datePrefix: String?): Flow<List<FinanceRecord>>
    suspend fun addFinance(
        type: String,
        category: String,
        amount: Long,
        date: String,
        notes: String?
    ): Result<FinanceRecord>
    suspend fun deleteFinance(financeId: Long): Result<Unit>
    fun getTotalIncome(): Flow<Long>
    fun getTotalExpense(): Flow<Long>
    fun getTotalIncomeByDatePrefix(datePrefix: String): Flow<Long>
    fun getTotalExpenseByDatePrefix(datePrefix: String): Flow<Long>
    fun getFinanceCategorySummary(datePrefix: String?): Flow<List<FinanceCategorySummary>>
}
