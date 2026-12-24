package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.BookClosingEntity
import com.tokokharisma.kharismart.data.local.entity.BookClosingWithUser
import com.tokokharisma.kharismart.data.local.entity.CategoryRevenueEntity
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.DebtPaymentEntity
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.data.local.entity.TopSellingProductEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionWithDetails
import com.tokokharisma.kharismart.data.local.entity.UserEntity
import com.tokokharisma.kharismart.data.repository.BookClosingRepositoryImpl
import com.tokokharisma.kharismart.data.repository.FinanceRepositoryImpl
import com.tokokharisma.kharismart.domain.model.BookClosingCalculator
import com.tokokharisma.kharismart.domain.model.ClosingDifferenceStatus
import com.tokokharisma.kharismart.domain.model.DailyClosingPreview
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookClosingTest {

    @Test
    fun `expected cash includes only cash components and deducts expenses and restock`() {
        val preview = DailyClosingPreview(
            periodDate = "2026-12-24",
            cashSales = 500_000L,
            qrisSales = 200_000L,
            debitSales = 150_000L,
            creditSales = 100_000L,
            priveTotal = 50_000L,
            cashDebtPayments = 75_000L,
            qrisDebtPayments = 40_000L,
            incomeTotal = 25_000L,
            expenseTotal = 120_000L,
            restockTotal = 300_000L,
            grossProfit = 280_000L,
            transactionCount = 12
        )

        // Expected = 200_000 (opening) + (500_000 + 75_000 + 25_000) - (120_000 + 300_000) = 380_000
        assertEquals(380_000L, preview.expectedCash(openingCash = 200_000L))
        // Non-cash QRIS total = 200_000 + 40_000 = 240_000
        assertEquals(240_000L, preview.totalNonCashQris)
        // Net profit = 280_000 + 25_000 - 120_000 = 185_000
        assertEquals(185_000L, preview.netProfit)
        assertEquals(0L, preview.cashDifference(openingCash = 200_000L, actualCash = 380_000L))
        assertEquals(-30_000L, preview.cashDifference(openingCash = 200_000L, actualCash = 350_000L))
        assertEquals(20_000L, preview.cashDifference(openingCash = 200_000L, actualCash = 400_000L))
    }

    @Test
    fun `difference status accurately classifies match, shortage, and surplus`() {
        assertEquals(ClosingDifferenceStatus.MATCH, BookClosingCalculator.differenceStatus(0L))
        assertEquals(ClosingDifferenceStatus.SHORTAGE, BookClosingCalculator.differenceStatus(-1L))
        assertEquals(ClosingDifferenceStatus.SURPLUS, BookClosingCalculator.differenceStatus(1L))
    }

    @Test
    fun `saveDailyClosing enforces admin PIN and prevents duplicate closing for same date`() = runBlocking {
        val adminUser = UserEntity(
            userId = 1L,
            username = "owner",
            name = "Pemilik Toko",
            role = "admin",
            pinHash = PasswordHasher.hashPin("123456"),
            status = 1
        )
        val cashierUser = UserEntity(
            userId = 2L,
            username = "kasir1",
            name = "Kasir Pagi",
            role = "cashier",
            pinHash = PasswordHasher.hashPin("654321"),
            status = 1
        )
        val repository = createRepository(users = listOf(adminUser, cashierUser))

        // Cashier PIN must be rejected
        assertNull(repository.verifyAdminPin("654321"))
        val cashierAttempt = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = null,
            adminPin = "654321"
        )
        assertTrue(cashierAttempt.isFailure)

        // Wrong PIN must be rejected
        val wrongPinAttempt = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = null,
            adminPin = "000000"
        )
        assertTrue(wrongPinAttempt.isFailure)

        // Admin PIN succeeds
        val admin = repository.verifyAdminPin("123456")
        assertNotNull(admin)
        val savedResult = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 385_000L,
            notes = "Selisih receh",
            adminPin = "123456"
        )
        assertTrue(savedResult.isSuccess)
        val saved = savedResult.getOrThrow()
        assertEquals(1L, saved.closedByUserId)
        assertEquals("Pemilik Toko", saved.closedByName)
        // expected = 100_000 + (500_000 + 50_000 + 20_000) - (70_000 + 200_000) = 400_000
        assertEquals(400_000L, saved.expectedCash)
        assertEquals(-15_000L, saved.cashDifference)
        assertEquals(ClosingDifferenceStatus.SHORTAGE, saved.differenceStatus)

        // Plain text summary contains key audit details
        val textSummary = ReceiptPrinter.generateDailyClosingPlainText(saved, "TOKO KHARISMA")
        assertTrue(textSummary.contains("REKAP TUTUP BUKU HARIAN"))
        assertTrue(textSummary.contains("KURANG"))
        assertTrue(textSummary.contains("Selisih receh"))

        // Duplicate closing for the same date must be rejected
        val duplicateAttempt = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = null,
            adminPin = "123456"
        )
        assertTrue(duplicateAttempt.isFailure)
    }

    @Test
    fun `hasActivity is false only when all daily activity metrics are zero`() {
        val emptyPreview = DailyClosingPreview(periodDate = "2026-12-24")
        assertEquals(false, emptyPreview.hasActivity)

        val txOnly = emptyPreview.copy(transactionCount = 1)
        assertTrue(txOnly.hasActivity)

        val expenseOnly = emptyPreview.copy(expenseTotal = 15_000L)
        assertTrue(expenseOnly.hasActivity)

        val restockOnly = emptyPreview.copy(restockTotal = 50_000L)
        assertTrue(restockOnly.hasActivity)
    }

    @Test
    fun `saveDailyClosing requires notes when cash difference is non-zero`() = runBlocking {
        val adminUser = UserEntity(
            userId = 1L,
            username = "owner",
            name = "Pemilik Toko",
            role = "admin",
            pinHash = PasswordHasher.hashPin("123456"),
            status = 1
        )
        val repository = createRepository(users = listOf(adminUser))

        // expected = 100_000 + (500_000 + 50_000 + 20_000) - (70_000 + 200_000) = 400_000
        val missingNotesResult = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 390_000L,
            notes = "   ",
            adminPin = "123456"
        )
        assertTrue(missingNotesResult.isFailure)

        // Exact match allows blank notes
        val exactMatchResult = repository.saveDailyClosing(
            periodDate = "2026-12-24",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = "",
            adminPin = "123456"
        )
        assertTrue(exactMatchResult.isSuccess)
    }

    @Test
    fun `suggested opening cash uses previous closed day actual cash`() = runBlocking {
        val adminUser = UserEntity(
            userId = 1L,
            username = "owner",
            name = "Pemilik",
            role = "admin",
            pinHash = PasswordHasher.hashPin("112233"),
            status = 1
        )
        val repository = createRepository(users = listOf(adminUser))
        assertEquals(0L, repository.getSuggestedOpeningCash("2026-12-24"))

        val save = repository.saveDailyClosing(
            periodDate = "2026-12-23",
            openingCash = 100_000L,
            actualCash = 275_000L,
            notes = "Setor pemilik sore hari",
            adminPin = "112233"
        )
        assertTrue(save.isSuccess)
        assertEquals(275_000L, repository.getSuggestedOpeningCash("2026-12-24"))
    }

    @Test
    fun `monthly closing snapshots receivables, locks all dates in month, and supports reopen and reclose`() = runBlocking {
        val adminUser = UserEntity(
            userId = 1L,
            username = "owner",
            name = "Pemilik",
            role = "admin",
            pinHash = PasswordHasher.hashPin("998877"),
            status = 1
        )
        val store = MutableStateFlow<List<BookClosingEntity>>(emptyList())
        val dao = createFakeBookClosingDao(store, listOf(adminUser))
        val repository = createRepository(users = listOf(adminUser), closingDaoOverride = dao)

        val monthlyResult = repository.saveMonthlyClosing(
            periodMonth = "2026-11",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = "Tutup buku November",
            adminPin = "998877"
        )
        assertTrue(monthlyResult.isSuccess)
        val monthly = monthlyResult.getOrThrow()
        assertEquals("monthly", monthly.periodType)
        assertEquals("2026-11", monthly.periodDate)
        assertEquals(350_000L, monthly.receivablesSnapshot)
        assertTrue(monthly.isLocked)

        // Any day inside locked month is locked
        assertTrue(repository.isDateLocked("2026-11-15T10:00:00+07:00"))
        assertEquals(false, repository.isDateLocked("2026-12-01T10:00:00+07:00"))
        assertEquals(400_000L, repository.getSuggestedOpeningCashForMonth("2026-12"))

        // Reopen requires reason and admin PIN
        assertTrue(repository.reopenClosing(monthly.closingId, "   ", "998877").isFailure)
        assertTrue(repository.reopenClosing(monthly.closingId, "Koreksi kas", "000000").isFailure)
        assertTrue(repository.reopenClosing(monthly.closingId, "Koreksi kas", "998877").isSuccess)
        assertEquals(false, repository.isDateLocked("2026-11-15T10:00:00+07:00"))

        // Can re-close after reopen
        val reclose = repository.saveMonthlyClosing(
            periodMonth = "2026-11",
            openingCash = 100_000L,
            actualCash = 400_000L,
            notes = "Reclose setelah koreksi",
            adminPin = "998877"
        )
        assertTrue(reclose.isSuccess)
        assertTrue(repository.isDateLocked("2026-11-15T10:00:00+07:00"))

        // CSV export contains monthly marker and reopened reason
        val csv = CsvExporter.buildBookClosingsCsv(listOf(reclose.getOrThrow()))
        assertTrue(csv.contains("BULANAN"))
        assertTrue(csv.contains("2026-11"))
        assertTrue(csv.contains("Koreksi kas"))
        assertTrue(csv.contains("350000"))

        // FinanceRepository blocks add/delete on locked period
        val financeRecords = mutableListOf(
            FinanceEntity(financeId = 10L, type = "expense", category = "Listrik", amount = 50_000L, date = "2026-11-10T09:00:00+07:00", notes = null)
        )
        val financeDao = object : FinanceDao {
            override suspend fun insertFinance(finance: FinanceEntity): Long {
                financeRecords.add(finance)
                return 11L
            }
            override suspend fun deleteFinance(financeId: Long): Int = if (financeRecords.removeAll { it.financeId == financeId }) 1 else 0
            override suspend fun getFinanceById(financeId: Long): FinanceEntity? = financeRecords.firstOrNull { it.financeId == financeId }
            override fun getAllFinance(): Flow<List<FinanceEntity>> = flowOf(financeRecords)
            override fun getFinanceByType(type: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getFinanceByDatePrefix(datePrefix: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getFinanceByTypeAndDatePrefix(type: String, datePrefix: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getTotalIncome(): Flow<Long?> = flowOf(0L)
            override fun getTotalExpense(): Flow<Long?> = flowOf(0L)
            override fun getTotalIncomeByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(0L)
            override fun getTotalExpenseByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(0L)
            override fun getFinanceSummaryByCategory(datePrefix: String?): Flow<List<com.tokokharisma.kharismart.data.local.entity.FinanceCategorySummaryEntity>> = flowOf(emptyList())
        }
        val financeRepo = FinanceRepositoryImpl(financeDao, dao)
        assertTrue(financeRepo.addFinance("expense", "ATK", 10_000L, "2026-11-20T09:00:00+07:00", null).isFailure)
        assertTrue(financeRepo.deleteFinance(10L).isFailure)
        assertTrue(financeRepo.addFinance("expense", "ATK", 10_000L, "2026-12-05T09:00:00+07:00", null).isSuccess)
    }

    private fun createFakeBookClosingDao(
        closingStore: MutableStateFlow<List<BookClosingEntity>>,
        users: List<UserEntity>
    ): BookClosingDao = object : BookClosingDao {
        override suspend fun insertClosing(closing: BookClosingEntity): Long {
            val id = (closingStore.value.maxOfOrNull { it.closingId } ?: 0L) + 1L
            closingStore.value = closingStore.value + closing.copy(closingId = id)
            return id
        }

        override suspend fun updateClosing(closing: BookClosingEntity): Int {
            var updated = 0
            closingStore.value = closingStore.value.map {
                if (it.closingId == closing.closingId) {
                    updated = 1
                    closing
                } else it
            }
            return updated
        }

        override fun getAllClosings(): Flow<List<BookClosingWithUser>> = closingStore.map { list ->
            list.map { c -> BookClosingWithUser(c, users.firstOrNull { it.userId == c.closedByUserId }) }
        }

        override fun getClosingsByType(periodType: String): Flow<List<BookClosingWithUser>> = closingStore.map { list ->
            list.filter { it.periodType == periodType }
                .sortedByDescending { it.periodDate }
                .map { c -> BookClosingWithUser(c, users.firstOrNull { it.userId == c.closedByUserId }) }
        }

        override fun getClosingByPeriod(periodType: String, periodDate: String): Flow<BookClosingWithUser?> =
            closingStore.map { list ->
                list.firstOrNull { it.periodType == periodType && it.periodDate == periodDate }
                    ?.let { c -> BookClosingWithUser(c, users.firstOrNull { it.userId == c.closedByUserId }) }
            }

        override suspend fun getClosingByPeriodDirect(periodType: String, periodDate: String): BookClosingEntity? =
            closingStore.value.firstOrNull { it.periodType == periodType && it.periodDate == periodDate }

        override suspend fun getPreviousDailyClosing(beforeDate: String): BookClosingEntity? =
            closingStore.value
                .filter { it.periodType == "daily" && it.status == "closed" && it.periodDate < beforeDate }
                .maxByOrNull { it.periodDate }

        override suspend fun getLatestDailyClosing(): BookClosingEntity? =
            closingStore.value
                .filter { it.periodType == "daily" && it.status == "closed" }
                .maxByOrNull { it.periodDate }

        override suspend fun getPreviousMonthlyClosing(beforeMonth: String): BookClosingEntity? =
            closingStore.value
                .filter { it.periodType == "monthly" && it.status == "closed" && it.periodDate < beforeMonth }
                .maxByOrNull { it.periodDate }

        override suspend fun getLockedPeriodCountForDate(dayDate: String, monthDate: String): Int =
            closingStore.value.count {
                it.status == "closed" && (
                    (it.periodType == "daily" && it.periodDate == dayDate) ||
                        (it.periodType == "monthly" && it.periodDate == monthDate)
                    )
            }

        override fun getClosedDailyCountInMonth(monthPrefix: String): Flow<Int> = closingStore.map { list ->
            list.count { it.periodType == "daily" && it.status == "closed" && it.periodDate.startsWith(monthPrefix) }
        }

        override suspend fun reopenClosing(closingId: Long, reason: String): Int {
            var updated = 0
            closingStore.value = closingStore.value.map {
                if (it.closingId == closingId) {
                    updated = 1
                    it.copy(status = "reopened", reopenedReason = reason)
                } else it
            }
            return updated
        }
    }

    private fun createRepository(
        users: List<UserEntity>,
        closingDaoOverride: BookClosingDao? = null
    ): BookClosingRepositoryImpl {
        val closingStore = MutableStateFlow<List<BookClosingEntity>>(emptyList())
        val fakeBookClosingDao = closingDaoOverride ?: createFakeBookClosingDao(closingStore, users)

        val fakeTxDao = object : TransactionDao {
            override suspend fun insertTransaction(transaction: TransactionEntity): Long = error("unused")
            override suspend fun insertTransactionItems(items: List<TransactionItemEntity>): List<Long> = error("unused")
            override fun getTransactionById(txId: Long): Flow<TransactionWithDetails?> = flowOf(null)
            override suspend fun getTransactionByIdDirect(txId: Long): TransactionWithDetails? = null
            override suspend fun getTransactionByReceiptNo(receiptNo: String): TransactionEntity? = null
            override suspend fun getCountByDatePrefix(datePrefix: String): Int = 0
            override fun getAllTransactions(): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun getTransactionsByDatePrefix(datePrefix: String): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun searchTransactions(query: String): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun searchTransactionsByDatePrefix(datePrefix: String, query: String): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun searchTransactionsByDateRange(startDate: String, endDate: String, query: String): Flow<List<TransactionWithDetails>> = flowOf(emptyList())
            override fun getTotalRevenue(): Flow<Long?> = flowOf(0L)
            override fun getRevenueByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(0L)
            override fun getTotalGrossProfit(): Flow<Long?> = flowOf(0L)
            override fun getGrossProfitByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(180_000L)
            override fun getTotalCashCollectedFromSales(): Flow<Long?> = flowOf(0L)
            override fun getCashSalesByDatePrefix(datePrefix: String): Flow<Long> = flowOf(500_000L)
            override fun getQrisSalesByDatePrefix(datePrefix: String): Flow<Long> = flowOf(120_000L)
            override fun getDebitSalesByDatePrefix(datePrefix: String): Flow<Long> = flowOf(0L)
            override fun getCreditReceivableByDatePrefix(datePrefix: String): Flow<Long> = flowOf(90_000L)
            override fun getPriveTotalByDatePrefix(datePrefix: String): Flow<Long> = flowOf(0L)
            override fun getTransactionCountByDatePrefix(datePrefix: String): Flow<Int> = flowOf(8)
            override fun getTopSellingProducts(limit: Int): Flow<List<TopSellingProductEntity>> = flowOf(emptyList())
            override fun getCategoryRevenueReport(startDate: String?, endDate: String?): Flow<List<CategoryRevenueEntity>> = flowOf(emptyList())
            override fun getDailyRevenueReport(startDate: String, endDate: String): Flow<List<com.tokokharisma.kharismart.data.local.entity.DailyRevenueEntity>> = flowOf(emptyList())
            override fun getPaymentMethodSummary(): Flow<List<com.tokokharisma.kharismart.data.local.entity.PaymentMethodSummaryEntity>> = flowOf(emptyList())
            override fun getCashierPerformanceSummary(): Flow<List<com.tokokharisma.kharismart.data.local.entity.CashierPerformanceEntity>> = flowOf(emptyList())
            override suspend fun voidTransaction(txId: Long, reason: String, voidedAt: String, voidedBy: Long): Int = 0
            override suspend fun updateTransactionStatus(txId: Long, status: String): Int = 0
        }

        val fakeDebtPaymentDao = object : DebtPaymentDao {
            override suspend fun insertPayment(payment: DebtPaymentEntity): Long = error("unused")
            override fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPaymentEntity>> = flowOf(emptyList())
            override suspend fun getPaymentsForDebtDirect(debtId: Long): List<DebtPaymentEntity> = emptyList()
            override fun getTotalPayments(): Flow<Long?> = flowOf(0L)
            override fun getTotalPaymentsByMethodAndDatePrefix(method: String, datePrefix: String): Flow<Long> =
                flowOf(if (method == "cash") 50_000L else 30_000L)
        }

        val fakeFinanceDao = object : FinanceDao {
            override suspend fun insertFinance(finance: FinanceEntity): Long = error("unused")
            override suspend fun deleteFinance(financeId: Long): Int = 0
            override suspend fun getFinanceById(financeId: Long): FinanceEntity? = null
            override fun getAllFinance(): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getFinanceByType(type: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getFinanceByDatePrefix(datePrefix: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getFinanceByTypeAndDatePrefix(type: String, datePrefix: String): Flow<List<FinanceEntity>> = flowOf(emptyList())
            override fun getTotalIncome(): Flow<Long?> = flowOf(0L)
            override fun getTotalExpense(): Flow<Long?> = flowOf(0L)
            override fun getTotalIncomeByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(20_000L)
            override fun getTotalExpenseByDatePrefix(datePrefix: String): Flow<Long?> = flowOf(70_000L)
            override fun getFinanceSummaryByCategory(datePrefix: String?): Flow<List<com.tokokharisma.kharismart.data.local.entity.FinanceCategorySummaryEntity>> = flowOf(emptyList())
        }

        val fakeStockMovementDao = object : StockMovementDao {
            override suspend fun insertMovement(movement: StockMovementEntity): Long = error("unused")
            override fun getMovementsForProduct(productId: Long): Flow<List<StockMovementEntity>> = flowOf(emptyList())
            override fun getRecentMovements(limit: Int): Flow<List<StockMovementEntity>> = flowOf(emptyList())
            override fun getTotalRestockCost(): Flow<Long?> = flowOf(0L)
            override fun getRestockCostByDatePrefix(datePrefix: String): Flow<Long> = flowOf(200_000L)
        }

        val fakeUserDao = object : UserDao {
            override suspend fun insertUser(user: UserEntity): Long = error("unused")
            override suspend fun updateUser(user: UserEntity): Int = 0
            override fun getUserById(userId: Long): Flow<UserEntity?> = flowOf(users.firstOrNull { it.userId == userId })
            override suspend fun getUserByIdDirect(userId: Long): UserEntity? = users.firstOrNull { it.userId == userId }
            override suspend fun getUserByUsername(username: String): UserEntity? = users.firstOrNull { it.username == username }
            override fun getActiveUsers(): Flow<List<UserEntity>> = flowOf(users.filter { it.status == 1 })
            override suspend fun getActiveUsersDirect(): List<UserEntity> = users.filter { it.status == 1 }
            override fun getAllUsers(): Flow<List<UserEntity>> = flowOf(users)
            override fun getActiveAdminCount(): Flow<Int> = flowOf(users.count { it.role == "admin" && it.status == 1 })
            override suspend fun getActiveAdminCountDirect(): Int = users.count { it.role == "admin" && it.status == 1 }
            override suspend fun getUsersCountDirect(): Int = users.size
            override suspend fun getFirstAdmin(): UserEntity? = users.firstOrNull { it.role == "admin" && it.status == 1 }
            override suspend fun updatePin(userId: Long, newPinHash: String): Int = 0
            override suspend fun updatePhoto(userId: Long, photo: String?): Int = 0
            override suspend fun updateStatus(userId: Long, status: Int): Int = 0
            override suspend fun deleteUserById(userId: Long): Int = 0
            override suspend fun getTransactionCountByUserId(userId: Long): Int = 0
        }

        val fakeDebtDao = object : DebtDao {
            override suspend fun insertDebt(debt: DebtEntity): Long = error("unused")
            override suspend fun updateDebt(debt: DebtEntity): Int = 0
            override suspend fun updateDebtPayment(debtId: Long, paidAmount: Long, status: String): Int = 0
            override suspend fun cancelDebtForTransaction(txId: Long): Int = 0
            override suspend fun adjustDebtTotal(debtId: Long, newTotal: Long, newStatus: String): Int = 0
            override suspend fun deleteManualDebt(debtId: Long): Int = 0
            override suspend fun getDebtById(debtId: Long): DebtEntity? = null
            override suspend fun getDebtByTransactionId(txId: Long): DebtEntity? = null
            override fun getAllDebts(): Flow<List<DebtEntity>> = flowOf(emptyList())
            override fun getDebtsByStatus(status: String): Flow<List<DebtEntity>> = flowOf(emptyList())
            override fun searchDebts(query: String): Flow<List<DebtEntity>> = flowOf(emptyList())
            override fun searchDebtsByStatus(status: String, query: String): Flow<List<DebtEntity>> = flowOf(emptyList())
            override fun getTotalRemainingReceivables(): Flow<Long?> = flowOf(350_000L)
            override fun getTotalDebtPaymentsCollected(): Flow<Long?> = flowOf(0L)
            override fun getTotalDebtAmount(): Flow<Long?> = flowOf(350_000L)
        }

        return BookClosingRepositoryImpl(
            bookClosingDao = fakeBookClosingDao,
            transactionDao = fakeTxDao,
            debtPaymentDao = fakeDebtPaymentDao,
            financeDao = fakeFinanceDao,
            stockMovementDao = fakeStockMovementDao,
            userDao = fakeUserDao,
            debtDao = fakeDebtDao
        )
    }
}
