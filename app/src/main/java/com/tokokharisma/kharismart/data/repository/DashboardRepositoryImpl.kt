package com.tokokharisma.kharismart.data.repository

import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.TopSellingProduct
import com.tokokharisma.kharismart.domain.repository.DashboardRepository
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class DashboardRepositoryImpl(
    private val transactionDao: TransactionDao,
    private val debtDao: DebtDao,
    private val debtPaymentDao: DebtPaymentDao,
    private val financeDao: FinanceDao,
    private val stockMovementDao: StockMovementDao,
    private val productDao: ProductDao,
    private val preferencesHelper: StorePreferencesHelper
) : DashboardRepository {

    private data class SalesStats(
        val totalRevenue: Long,
        val grossProfit: Long,
        val cashCollected: Long
    )

    private data class CashFlowStats(
        val receivables: Long,
        val debtPayments: Long,
        val miscIncome: Long,
        val operationalExpenses: Long,
        val restockPurchases: Long
    )

    override fun getDashboardOverview(): Flow<DashboardOverview> {
        val salesFlow: Flow<SalesStats> = combine(
            transactionDao.getTotalRevenue(),
            transactionDao.getTotalGrossProfit(),
            transactionDao.getTotalCashCollectedFromSales()
        ) { rev, gp, cash ->
            SalesStats(
                totalRevenue = rev ?: 0L,
                grossProfit = gp ?: 0L,
                cashCollected = cash ?: 0L
            )
        }

        val cashFlowFlow: Flow<CashFlowStats> = combine(
            debtDao.getTotalRemainingReceivables(),
            debtPaymentDao.getTotalPayments(),
            financeDao.getTotalIncome(),
            financeDao.getTotalExpense(),
            stockMovementDao.getTotalRestockCost()
        ) { rec, dp, inc, exp, restock ->
            CashFlowStats(
                receivables = rec ?: 0L,
                debtPayments = dp ?: 0L,
                miscIncome = inc ?: 0L,
                operationalExpenses = exp ?: 0L,
                restockPurchases = restock ?: 0L
            )
        }

        val topSellingFlow: Flow<List<TopSellingProduct>> = transactionDao.getTopSellingProducts(5).map { list ->
            list.map {
                TopSellingProduct(
                    productId = it.productId,
                    productName = it.productName,
                    totalQuantitySold = it.totalQuantitySold,
                    totalRevenue = it.totalRevenue
                )
            }
        }

        val lowStockCountFlow: Flow<Int> = productDao.getLowStockProducts().map { it.size }
        val targetFlow: Flow<Long> = preferencesHelper.monthlyRevenueTarget

        return combine(
            salesFlow,
            cashFlowFlow,
            topSellingFlow,
            lowStockCountFlow,
            targetFlow
        ) { sales, cashFlow, topSelling, lowStockCount, target ->
            // PRD BR-14 Accounting & Analytics Formulas:
            // Net Profit = Gross Profit + Misc Income - Operational Expenses
            val netProfit = sales.grossProfit + cashFlow.miscIncome - cashFlow.operationalExpenses

            // Physical Cash Balance = Sales Cash/QRIS + Debt Repayments + Misc Income - Expenses - Restock Purchases
            val physicalCash = (sales.cashCollected + cashFlow.debtPayments + cashFlow.miscIncome) -
                    (cashFlow.operationalExpenses + cashFlow.restockPurchases)

            val progressPct = if (target > 0L) {
                ((sales.totalRevenue.toFloat() / target.toFloat()) * 100f).coerceAtLeast(0f)
            } else {
                0f
            }

            DashboardOverview(
                physicalCashBalance = physicalCash,
                totalRevenue = sales.totalRevenue,
                grossProfit = sales.grossProfit,
                netProfit = netProfit,
                totalReceivables = cashFlow.receivables,
                totalIncome = cashFlow.miscIncome,
                totalExpense = cashFlow.operationalExpenses,
                totalRestockCost = cashFlow.restockPurchases,
                totalCashFromSales = sales.cashCollected,
                totalDebtPayments = cashFlow.debtPayments,
                monthlyRevenueTarget = target,
                targetProgressPercentage = progressPct,
                topSellingProducts = topSelling,
                lowStockCount = lowStockCount
            )
        }
    }

    override fun getLowStockProducts(): Flow<List<Product>> {
        return productDao.getLowStockProducts().map { list ->
            list.map { withCat ->
                Product(
                    productId = withCat.product.productId,
                    barcode = withCat.product.barcode,
                    name = withCat.product.name,
                    categoryId = withCat.product.categoryId,
                    categoryName = withCat.category?.name ?: "Tanpa Kategori",
                    price = withCat.product.price,
                    costPrice = withCat.product.costPrice,
                    stock = withCat.product.stock,
                    minStock = withCat.product.minStock,
                    photo = withCat.product.photo,
                    status = withCat.product.status
                )
            }
        }
    }

    override suspend fun updateMonthlyRevenueTarget(newTarget: Long) {
        preferencesHelper.setMonthlyRevenueTarget(newTarget)
    }

    override fun getMonthlyRevenueTarget(): Flow<Long> {
        return preferencesHelper.monthlyRevenueTarget
    }

    override fun getCategoryRevenueAnalytics(
        startDate: String?,
        endDate: String?
    ): Flow<List<CategoryRevenueAnalytics>> {
        return transactionDao.getCategoryRevenueReport(startDate, endDate).map { list ->
            val totalStoreRevenue = list.sumOf { it.totalRevenue }
            list.map { item ->
                val contributionPct = if (totalStoreRevenue > 0) {
                    (item.totalRevenue.toFloat() / totalStoreRevenue.toFloat()) * 100f
                } else 0f

                val marginPct = if (item.totalRevenue > 0) {
                    (item.totalGrossProfit.toFloat() / item.totalRevenue.toFloat()) * 100f
                } else 0f

                CategoryRevenueAnalytics(
                    categoryId = item.categoryId,
                    categoryName = item.categoryName,
                    totalQuantitySold = item.totalQuantitySold,
                    totalRevenue = item.totalRevenue,
                    totalGrossProfit = item.totalGrossProfit,
                    transactionCount = item.transactionCount,
                    revenueContributionPercentage = contributionPct,
                    profitMarginPercentage = marginPct
                )
            }.sortedByDescending { it.totalRevenue }
        }
    }
}
