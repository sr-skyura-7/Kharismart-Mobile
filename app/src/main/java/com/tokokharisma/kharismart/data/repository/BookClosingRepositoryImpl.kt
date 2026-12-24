package com.tokokharisma.kharismart.data.repository

import com.tokokharisma.kharismart.data.local.PeriodLockGuard
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.BookClosingEntity
import com.tokokharisma.kharismart.data.local.entity.BookClosingWithUser
import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.BookClosingCalculator
import com.tokokharisma.kharismart.domain.model.DailyClosingPreview
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.BookClosingRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Date

class BookClosingRepositoryImpl(
    private val bookClosingDao: BookClosingDao,
    private val transactionDao: TransactionDao,
    private val debtPaymentDao: DebtPaymentDao,
    private val financeDao: FinanceDao,
    private val stockMovementDao: StockMovementDao,
    private val userDao: UserDao,
    private val debtDao: DebtDao? = null
) : BookClosingRepository {

    private data class SalesBreakdown(
        val cashSales: Long,
        val qrisSales: Long,
        val debitSales: Long,
        val creditSales: Long,
        val priveTotal: Long
    )

    private data class CashMovementBreakdown(
        val cashDebtPayments: Long,
        val qrisDebtPayments: Long,
        val incomeTotal: Long,
        val expenseTotal: Long,
        val restockTotal: Long
    )

    override fun getDailyClosingPreview(datePrefix: String): Flow<DailyClosingPreview> {
        val salesFlow: Flow<SalesBreakdown> = combine(
            transactionDao.getCashSalesByDatePrefix(datePrefix),
            transactionDao.getQrisSalesByDatePrefix(datePrefix),
            transactionDao.getDebitSalesByDatePrefix(datePrefix),
            transactionDao.getCreditReceivableByDatePrefix(datePrefix),
            transactionDao.getPriveTotalByDatePrefix(datePrefix)
        ) { cash, qris, debit, credit, prive ->
            SalesBreakdown(
                cashSales = cash,
                qrisSales = qris,
                debitSales = debit,
                creditSales = credit,
                priveTotal = prive
            )
        }

        val movementsFlow: Flow<CashMovementBreakdown> = combine(
            debtPaymentDao.getTotalPaymentsByMethodAndDatePrefix("cash", datePrefix),
            debtPaymentDao.getTotalPaymentsByMethodAndDatePrefix("qris", datePrefix),
            financeDao.getTotalIncomeByDatePrefix(datePrefix),
            financeDao.getTotalExpenseByDatePrefix(datePrefix),
            stockMovementDao.getRestockCostByDatePrefix(datePrefix)
        ) { cashDebt, qrisDebt, income, expense, restock ->
            CashMovementBreakdown(
                cashDebtPayments = cashDebt,
                qrisDebtPayments = qrisDebt,
                incomeTotal = income ?: 0L,
                expenseTotal = expense ?: 0L,
                restockTotal = restock
            )
        }

        return combine(
            salesFlow,
            movementsFlow,
            transactionDao.getGrossProfitByDatePrefix(datePrefix),
            transactionDao.getTransactionCountByDatePrefix(datePrefix)
        ) { sales, movements, grossProfit, txCount ->
            DailyClosingPreview(
                periodDate = datePrefix,
                cashSales = sales.cashSales,
                qrisSales = sales.qrisSales,
                debitSales = sales.debitSales,
                creditSales = sales.creditSales,
                priveTotal = sales.priveTotal,
                cashDebtPayments = movements.cashDebtPayments,
                qrisDebtPayments = movements.qrisDebtPayments,
                incomeTotal = movements.incomeTotal,
                expenseTotal = movements.expenseTotal,
                restockTotal = movements.restockTotal,
                grossProfit = grossProfit ?: 0L,
                transactionCount = txCount
            )
        }
    }

    override fun getMonthlyClosingPreview(monthPrefix: String): Flow<DailyClosingPreview> {
        val baseFlow = getDailyClosingPreview(monthPrefix)
        val receivablesFlow: Flow<Long> = debtDao?.getTotalRemainingReceivables()?.map { it ?: 0L } ?: flowOf(0L)
        val closedDaysFlow: Flow<Int> = bookClosingDao.getClosedDailyCountInMonth(monthPrefix)

        return combine(baseFlow, receivablesFlow, closedDaysFlow) { base, receivables, closedDays ->
            base.copy(
                receivablesSnapshot = receivables,
                closedDailyCount = closedDays
            )
        }
    }

    override fun getClosingHistory(periodType: String?): Flow<List<BookClosing>> {
        val source = if (periodType.isNullOrBlank()) {
            bookClosingDao.getAllClosings()
        } else {
            bookClosingDao.getClosingsByType(periodType)
        }
        return source.map { list -> list.map { it.toDomain() } }
    }

    override fun getClosingByDate(periodDate: String, periodType: String): Flow<BookClosing?> {
        return bookClosingDao.getClosingByPeriod(periodType, periodDate).map { it?.toDomain() }
    }

    override suspend fun getSuggestedOpeningCash(forDate: String): Long {
        return bookClosingDao.getPreviousDailyClosing(forDate)?.actualCash ?: 0L
    }

    override suspend fun getSuggestedOpeningCashForMonth(forMonth: String): Long {
        return bookClosingDao.getPreviousMonthlyClosing(forMonth)?.actualCash ?: 0L
    }

    override suspend fun isDateLocked(dateString: String): Boolean {
        return PeriodLockGuard.isDateLocked(bookClosingDao, dateString)
    }

    override suspend fun verifyAdminPin(pin: String): User? {
        val cleanPin = pin.trim()
        if (cleanPin.isEmpty()) return null
        val activeUsers = userDao.getActiveUsersDirect()
        val matchedAdmin = activeUsers.firstOrNull { user ->
            user.role.equals("admin", ignoreCase = true) &&
                user.status == 1 &&
                PasswordHasher.verifyPin(cleanPin, user.pinHash)
        } ?: return null

        return User(
            userId = matchedAdmin.userId,
            username = matchedAdmin.username,
            name = matchedAdmin.name,
            role = matchedAdmin.role,
            pinHash = matchedAdmin.pinHash,
            status = matchedAdmin.status,
            photo = matchedAdmin.photo
        )
    }

    override suspend fun saveDailyClosing(
        periodDate: String,
        openingCash: Long,
        actualCash: Long,
        notes: String?,
        adminPin: String
    ): Result<BookClosing> {
        val normalizedDate = periodDate.trim()
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(normalizedDate)) {
            return Result.failure(IllegalArgumentException("Format tanggal tidak valid (gunakan YYYY-MM-DD)"))
        }
        return saveClosingInternal(
            periodType = "daily",
            periodDate = normalizedDate,
            startDate = "${normalizedDate}T00:00:00",
            endDate = "${normalizedDate}T23:59:59",
            openingCash = openingCash,
            actualCash = actualCash,
            notes = notes,
            adminPin = adminPin
        )
    }

    override suspend fun saveMonthlyClosing(
        periodMonth: String,
        openingCash: Long,
        actualCash: Long,
        notes: String?,
        adminPin: String
    ): Result<BookClosing> {
        val normalizedMonth = periodMonth.trim()
        if (!Regex("""^\d{4}-\d{2}$""").matches(normalizedMonth)) {
            return Result.failure(IllegalArgumentException("Format bulan tidak valid (gunakan YYYY-MM)"))
        }
        val (year, month) = normalizedMonth.split("-").map { it.toInt() }
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val endDayStr = lastDay.toString().padStart(2, '0')
        return saveClosingInternal(
            periodType = "monthly",
            periodDate = normalizedMonth,
            startDate = "$normalizedMonth-01T00:00:00",
            endDate = "$normalizedMonth-${endDayStr}T23:59:59",
            openingCash = openingCash,
            actualCash = actualCash,
            notes = notes,
            adminPin = adminPin
        )
    }

    private suspend fun saveClosingInternal(
        periodType: String,
        periodDate: String,
        startDate: String,
        endDate: String,
        openingCash: Long,
        actualCash: Long,
        notes: String?,
        adminPin: String
    ): Result<BookClosing> {
        return try {
            if (openingCash < 0L) {
                return Result.failure(IllegalArgumentException("Modal awal tidak boleh negatif"))
            }
            if (actualCash < 0L) {
                return Result.failure(IllegalArgumentException("Uang tunai fisik tidak boleh negatif"))
            }

            val admin = verifyAdminPin(adminPin)
                ?: return Result.failure(IllegalArgumentException("PIN Admin salah atau akun Admin tidak aktif"))

            val existing = bookClosingDao.getClosingByPeriodDirect(periodType, periodDate)
            if (existing != null && existing.status == "closed") {
                val label = if (periodType == "monthly") "bulan" else "tanggal"
                return Result.failure(IllegalStateException("Tutup buku untuk $label $periodDate sudah ditutup & terkunci"))
            }

            val preview = if (periodType == "monthly") {
                getMonthlyClosingPreview(periodDate).first()
            } else {
                getDailyClosingPreview(periodDate).first()
            }

            val expectedCash = BookClosingCalculator.calculateExpectedCash(
                openingCash = openingCash,
                cashSales = preview.cashSales,
                cashDebtPayments = preview.cashDebtPayments,
                incomeTotal = preview.incomeTotal,
                expenseTotal = preview.expenseTotal,
                restockTotal = preview.restockTotal
            )
            val cashDifference = actualCash - expectedCash
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
            if (cashDifference != 0L && cleanNotes == null) {
                return Result.failure(
                    IllegalArgumentException("Catatan wajib diisi karena terdapat selisih kas")
                )
            }

            val closedAt = Date().toIsoDateString()
            val entity = BookClosingEntity(
                closingId = existing?.closingId ?: 0L,
                periodType = periodType,
                periodDate = periodDate,
                startDate = startDate,
                endDate = endDate,
                closedByUserId = admin.userId,
                openingCash = openingCash,
                cashSales = preview.cashSales,
                qrisSales = preview.qrisSales,
                debitSales = preview.debitSales,
                creditSales = preview.creditSales,
                priveTotal = preview.priveTotal,
                cashDebtPayments = preview.cashDebtPayments,
                qrisDebtPayments = preview.qrisDebtPayments,
                incomeTotal = preview.incomeTotal,
                expenseTotal = preview.expenseTotal,
                restockTotal = preview.restockTotal,
                expectedCash = expectedCash,
                actualCash = actualCash,
                cashDifference = cashDifference,
                grossProfit = preview.grossProfit,
                netProfit = preview.netProfit,
                transactionCount = preview.transactionCount,
                receivablesSnapshot = preview.receivablesSnapshot,
                status = "closed",
                reopenedReason = existing?.reopenedReason,
                notes = cleanNotes,
                closedAt = closedAt
            )

            val finalId = if (existing == null) {
                bookClosingDao.insertClosing(entity)
            } else {
                bookClosingDao.updateClosing(entity)
                existing.closingId
            }

            Result.success(
                BookClosing(
                    closingId = finalId,
                    periodType = entity.periodType,
                    periodDate = entity.periodDate,
                    startDate = entity.startDate,
                    endDate = entity.endDate,
                    closedByUserId = admin.userId,
                    closedByName = admin.name,
                    openingCash = entity.openingCash,
                    cashSales = entity.cashSales,
                    qrisSales = entity.qrisSales,
                    debitSales = entity.debitSales,
                    creditSales = entity.creditSales,
                    priveTotal = entity.priveTotal,
                    cashDebtPayments = entity.cashDebtPayments,
                    qrisDebtPayments = entity.qrisDebtPayments,
                    incomeTotal = entity.incomeTotal,
                    expenseTotal = entity.expenseTotal,
                    restockTotal = entity.restockTotal,
                    expectedCash = entity.expectedCash,
                    actualCash = entity.actualCash,
                    cashDifference = entity.cashDifference,
                    grossProfit = entity.grossProfit,
                    netProfit = entity.netProfit,
                    transactionCount = entity.transactionCount,
                    receivablesSnapshot = entity.receivablesSnapshot,
                    status = entity.status,
                    reopenedReason = entity.reopenedReason,
                    notes = entity.notes,
                    closedAt = entity.closedAt
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reopenClosing(
        closingId: Long,
        reason: String,
        adminPin: String
    ): Result<Unit> {
        return try {
            val cleanReason = reason.trim()
            if (cleanReason.isEmpty()) {
                return Result.failure(IllegalArgumentException("Alasan pembukaan kunci wajib diisi"))
            }
            verifyAdminPin(adminPin)
                ?: return Result.failure(IllegalArgumentException("PIN Admin salah atau akun Admin tidak aktif"))

            val updated = bookClosingDao.reopenClosing(closingId, cleanReason)
            if (updated == 0) {
                return Result.failure(IllegalStateException("Data tutup buku tidak ditemukan"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun BookClosingWithUser.toDomain(): BookClosing = BookClosing(
        closingId = closing.closingId,
        periodType = closing.periodType,
        periodDate = closing.periodDate,
        startDate = closing.startDate,
        endDate = closing.endDate,
        closedByUserId = closing.closedByUserId,
        closedByName = closedByUser?.name ?: "Admin",
        openingCash = closing.openingCash,
        cashSales = closing.cashSales,
        qrisSales = closing.qrisSales,
        debitSales = closing.debitSales,
        creditSales = closing.creditSales,
        priveTotal = closing.priveTotal,
        cashDebtPayments = closing.cashDebtPayments,
        qrisDebtPayments = closing.qrisDebtPayments,
        incomeTotal = closing.incomeTotal,
        expenseTotal = closing.expenseTotal,
        restockTotal = closing.restockTotal,
        expectedCash = closing.expectedCash,
        actualCash = closing.actualCash,
        cashDifference = closing.cashDifference,
        grossProfit = closing.grossProfit,
        netProfit = closing.netProfit,
        transactionCount = closing.transactionCount,
        receivablesSnapshot = closing.receivablesSnapshot,
        status = closing.status,
        reopenedReason = closing.reopenedReason,
        notes = closing.notes,
        closedAt = closing.closedAt
    )
}
