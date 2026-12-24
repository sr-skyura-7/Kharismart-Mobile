package com.tokokharisma.kharismart.data.repository

import com.tokokharisma.kharismart.data.local.PeriodLockGuard
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceRepositoryImpl(
    private val financeDao: FinanceDao,
    private val bookClosingDao: BookClosingDao? = null
) : FinanceRepository {

    override fun getAllFinance(): Flow<List<FinanceRecord>> {
        return financeDao.getAllFinance().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getFinanceByType(type: String): Flow<List<FinanceRecord>> {
        return financeDao.getFinanceByType(type).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getFinanceByDatePrefix(datePrefix: String): Flow<List<FinanceRecord>> {
        return financeDao.getFinanceByDatePrefix(datePrefix).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getFinanceFiltered(type: String, datePrefix: String?): Flow<List<FinanceRecord>> {
        val flow = when {
            datePrefix == null -> {
                when (type) {
                    "expense" -> financeDao.getFinanceByType("expense")
                    "income" -> financeDao.getFinanceByType("income")
                    else -> financeDao.getAllFinance()
                }
            }
            else -> {
                when (type) {
                    "expense" -> financeDao.getFinanceByTypeAndDatePrefix("expense", datePrefix)
                    "income" -> financeDao.getFinanceByTypeAndDatePrefix("income", datePrefix)
                    else -> financeDao.getFinanceByDatePrefix(datePrefix)
                }
            }
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addFinance(
        type: String,
        category: String,
        amount: Long,
        date: String,
        notes: String?
    ): Result<FinanceRecord> {
        return try {
            val cleanType = type.lowercase().trim()
            if (cleanType !in listOf("income", "expense")) {
                return Result.failure(IllegalArgumentException("Tipe keuangan harus 'income' atau 'expense'"))
            }

            val cleanCategory = category.trim()
            if (cleanCategory.isBlank()) {
                return Result.failure(IllegalArgumentException("Kategori keuangan wajib diisi"))
            }

            if (amount <= 0) {
                return Result.failure(IllegalArgumentException("Nominal harus lebih besar dari Rp 0"))
            }

            PeriodLockGuard.requireUnlocked(bookClosingDao, date, "menambah catatan buku kas")

            val entity = FinanceEntity(
                type = cleanType,
                category = cleanCategory,
                amount = amount,
                date = date,
                notes = notes?.trim()?.takeIf { it.isNotBlank() }
            )

            val id = financeDao.insertFinance(entity)
            Result.success(entity.copy(financeId = id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFinance(financeId: Long): Result<Unit> {
        return try {
            val existing = financeDao.getFinanceById(financeId)
                ?: return Result.failure(IllegalArgumentException("Data keuangan tidak ditemukan"))
            PeriodLockGuard.requireUnlocked(bookClosingDao, existing.date, "menghapus catatan buku kas")
            val affected = financeDao.deleteFinance(financeId)
            if (affected > 0) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalArgumentException("Data keuangan tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getTotalIncome(): Flow<Long> {
        return financeDao.getTotalIncome().map { it ?: 0L }
    }

    override fun getTotalExpense(): Flow<Long> {
        return financeDao.getTotalExpense().map { it ?: 0L }
    }

    override fun getTotalIncomeByDatePrefix(datePrefix: String): Flow<Long> {
        return financeDao.getTotalIncomeByDatePrefix(datePrefix).map { it ?: 0L }
    }

    override fun getTotalExpenseByDatePrefix(datePrefix: String): Flow<Long> {
        return financeDao.getTotalExpenseByDatePrefix(datePrefix).map { it ?: 0L }
    }

    override fun getFinanceCategorySummary(datePrefix: String?): Flow<List<FinanceCategorySummary>> {
        return financeDao.getFinanceSummaryByCategory(datePrefix).map { list ->
            list.map { item ->
                FinanceCategorySummary(
                    category = item.category,
                    type = item.type,
                    totalAmount = item.totalAmount,
                    recordCount = item.recordCount
                )
            }
        }
    }

    private fun FinanceEntity.toDomain() = FinanceRecord(
        financeId = financeId,
        type = type,
        category = category,
        amount = amount,
        date = date,
        notes = notes
    )
}
