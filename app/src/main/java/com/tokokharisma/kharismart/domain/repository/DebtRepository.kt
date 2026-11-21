package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.DebtPayment
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun getAllDebts(): Flow<List<Debt>>
    fun getDebtsByStatus(status: String): Flow<List<Debt>>
    fun searchDebts(query: String, statusFilter: String? = null): Flow<List<Debt>>
    suspend fun getDebtById(debtId: Long): Debt?
    suspend fun getDebtByTransactionId(txId: Long): Debt?
    fun getTotalRemainingReceivables(): Flow<Long>
    fun getTotalDebtPaymentsCollected(): Flow<Long>
    fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPayment>>
    suspend fun payDebt(
        debtId: Long,
        amount: Long,
        method: String,
        notes: String? = null
    ): Result<Unit>
    suspend fun addManualDebt(
        customerName: String,
        totalAmount: Long,
        paidAmount: Long = 0L,
        dueDate: String? = null,
        notes: String? = null
    ): Result<Long>
    suspend fun updateManualDebt(
        debtId: Long,
        customerName: String,
        totalAmount: Long,
        dueDate: String? = null
    ): Result<Unit>
    suspend fun deleteManualDebt(debtId: Long): Result<Unit>
}
