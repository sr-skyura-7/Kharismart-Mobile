package com.tokokharisma.kharismart.data.repository

import androidx.room.withTransaction
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.PeriodLockGuard
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.DebtPaymentEntity
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.DebtPayment
import com.tokokharisma.kharismart.domain.repository.DebtRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

class DebtRepositoryImpl(
    private val database: KharismartDatabase,
    private val debtDao: DebtDao,
    private val debtPaymentDao: DebtPaymentDao,
    private val bookClosingDao: BookClosingDao? = null
) : DebtRepository {

    override fun getAllDebts(): Flow<List<Debt>> {
        return debtDao.getAllDebts().map { list -> list.map { it.toDomain() } }
    }

    override fun getDebtsByStatus(status: String): Flow<List<Debt>> {
        return debtDao.getDebtsByStatus(status).map { list -> list.map { it.toDomain() } }
    }

    override fun searchDebts(query: String, statusFilter: String?): Flow<List<Debt>> {
        val clean = query.trim()
        val flow = if (statusFilter.isNullOrBlank() || statusFilter == "all") {
            if (clean.isBlank()) debtDao.getAllDebts() else debtDao.searchDebts(clean)
        } else {
            if (clean.isBlank()) debtDao.getDebtsByStatus(statusFilter) else debtDao.searchDebtsByStatus(statusFilter, clean)
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getDebtById(debtId: Long): Debt? {
        return debtDao.getDebtById(debtId)?.toDomain()
    }

    override suspend fun getDebtByTransactionId(txId: Long): Debt? {
        return debtDao.getDebtByTransactionId(txId)?.toDomain()
    }

    override fun getTotalRemainingReceivables(): Flow<Long> {
        return debtDao.getTotalRemainingReceivables().map { it ?: 0L }
    }

    override fun getTotalDebtPaymentsCollected(): Flow<Long> {
        return debtDao.getTotalDebtPaymentsCollected().map { it ?: 0L }
    }

    override fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPayment>> {
        return debtPaymentDao.getPaymentsForDebt(debtId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun payDebt(
        debtId: Long,
        amount: Long,
        method: String,
        notes: String?
    ): Result<Unit> {
        return try {
            if (amount <= 0L) {
                return Result.failure(IllegalArgumentException("Nominal pembayaran harus lebih dari 0"))
            }

            val validMethod = method.lowercase().trim()
            if (validMethod !in listOf("cash", "qris")) {
                return Result.failure(IllegalArgumentException("Metode pembayaran '$method' tidak valid"))
            }

            PeriodLockGuard.requireUnlocked(bookClosingDao, Date().toIsoDateString(), "mencatat pelunasan piutang")

            database.withTransaction {
                val debt = debtDao.getDebtById(debtId)
                    ?: throw IllegalArgumentException("Data piutang dengan ID $debtId tidak ditemukan")

                val remaining = debt.totalAmount - debt.paidAmount
                if (amount > remaining) {
                    throw IllegalArgumentException(
                        "Nominal pembayaran (${amount.toRupiah()}) melebihi sisa piutang (${remaining.toRupiah()})"
                    )
                }

                val newPaidAmount = debt.paidAmount + amount
                val newStatus = if (newPaidAmount >= debt.totalAmount) "paid" else "unpaid"

                val updatedRows = debtDao.updateDebtPayment(debtId, newPaidAmount, newStatus)
                if (updatedRows == 0) {
                    throw IllegalStateException("Gagal memperbarui status piutang")
                }

                debtPaymentDao.insertPayment(
                    DebtPaymentEntity(
                        debtId = debtId,
                        amount = amount,
                        method = validMethod,
                        date = Date().toIsoDateString(),
                        notes = notes?.takeIf { it.isNotBlank() }
                    )
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addManualDebt(
        customerName: String,
        totalAmount: Long,
        paidAmount: Long,
        dueDate: String?,
        notes: String?
    ): Result<Long> {
        return try {
            val cleanName = customerName.trim()
            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Nama pelanggan wajib diisi"))
            }

            if (totalAmount <= 0L) {
                return Result.failure(IllegalArgumentException("Total piutang harus lebih dari 0"))
            }

            if (paidAmount < 0L || paidAmount > totalAmount) {
                return Result.failure(IllegalArgumentException("Nominal pembayaran awal tidak valid"))
            }

            val debtId = database.withTransaction {
                val nowIso = Date().toIsoDateString()
                val status = if (paidAmount >= totalAmount) "paid" else "unpaid"

                val newDebtId = debtDao.insertDebt(
                    DebtEntity(
                        transactionId = null,
                        customerName = cleanName,
                        totalAmount = totalAmount,
                        paidAmount = paidAmount,
                        status = status,
                        createdAt = nowIso,
                        dueDate = dueDate?.takeIf { it.isNotBlank() }
                    )
                )

                if (paidAmount > 0L) {
                    debtPaymentDao.insertPayment(
                        DebtPaymentEntity(
                            debtId = newDebtId,
                            amount = paidAmount,
                            method = "cash",
                            date = nowIso,
                            notes = notes?.takeIf { it.isNotBlank() } ?: "Pembayaran awal / DP"
                        )
                    )
                }

                newDebtId
            }

            Result.success(debtId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateManualDebt(
        debtId: Long,
        customerName: String,
        totalAmount: Long,
        dueDate: String?
    ): Result<Unit> {
        return try {
            val cleanName = customerName.trim()
            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Nama pelanggan wajib diisi"))
            }

            if (totalAmount <= 0L) {
                return Result.failure(IllegalArgumentException("Total piutang harus lebih dari 0"))
            }

            val debt = debtDao.getDebtById(debtId)
                ?: return Result.failure(IllegalArgumentException("Data piutang tidak ditemukan"))

            if (debt.transactionId != null) {
                return Result.failure(IllegalStateException("Piutang dari transaksi POS kasir tidak dapat diedit secara manual"))
            }

            if (totalAmount < debt.paidAmount) {
                return Result.failure(
                    IllegalArgumentException("Total piutang (${totalAmount.toRupiah()}) tidak boleh lebih kecil dari yang sudah dibayar (${debt.paidAmount.toRupiah()})")
                )
            }

            val newStatus = if (debt.paidAmount >= totalAmount) "paid" else "unpaid"
            val updated = debt.copy(
                customerName = cleanName,
                totalAmount = totalAmount,
                status = newStatus,
                dueDate = dueDate?.takeIf { it.isNotBlank() }
            )

            val rows = debtDao.updateDebt(updated)
            if (rows == 0) {
                return Result.failure(IllegalStateException("Gagal memperbarui catatan piutang"))
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteManualDebt(debtId: Long): Result<Unit> {
        return try {
            val debt = debtDao.getDebtById(debtId)
                ?: return Result.failure(IllegalArgumentException("Data piutang tidak ditemukan"))

            if (debt.transactionId != null) {
                return Result.failure(IllegalStateException("Piutang dari transaksi POS kasir tidak dapat dihapus secara manual"))
            }

            val deleted = debtDao.deleteManualDebt(debtId)
            if (deleted == 0) {
                return Result.failure(IllegalStateException("Gagal menghapus piutang manual"))
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun DebtEntity.toDomain() = Debt(
        debtId = debtId,
        transactionId = transactionId,
        customerName = customerName,
        totalAmount = totalAmount,
        paidAmount = paidAmount,
        status = status,
        createdAt = createdAt,
        dueDate = dueDate
    )

    private fun DebtPaymentEntity.toDomain() = DebtPayment(
        paymentId = paymentId,
        debtId = debtId,
        amount = amount,
        method = method,
        date = date,
        notes = notes
    )
}
