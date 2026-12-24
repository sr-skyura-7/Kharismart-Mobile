package com.tokokharisma.kharismart.domain.model

enum class ClosingDifferenceStatus {
    MATCH,
    SHORTAGE,
    SURPLUS
}

data class BookClosing(
    val closingId: Long,
    val periodType: String, // "daily" or "monthly"
    val periodDate: String, // "YYYY-MM-DD" or "YYYY-MM"
    val startDate: String,
    val endDate: String,
    val closedByUserId: Long,
    val closedByName: String,
    val openingCash: Long,
    val cashSales: Long,
    val qrisSales: Long,
    val debitSales: Long,
    val creditSales: Long,
    val priveTotal: Long,
    val cashDebtPayments: Long,
    val qrisDebtPayments: Long,
    val incomeTotal: Long,
    val expenseTotal: Long,
    val restockTotal: Long,
    val expectedCash: Long,
    val actualCash: Long,
    val cashDifference: Long,
    val grossProfit: Long,
    val netProfit: Long,
    val transactionCount: Int,
    val receivablesSnapshot: Long = 0L,
    val status: String,
    val reopenedReason: String? = null,
    val notes: String?,
    val closedAt: String
) {
    val isLocked: Boolean
        get() = status == "closed"

    val isMonthly: Boolean
        get() = periodType == "monthly"

    val totalCashIn: Long
        get() = cashSales + cashDebtPayments + incomeTotal

    val totalCashOut: Long
        get() = expenseTotal + restockTotal

    val totalNonCashQris: Long
        get() = qrisSales + qrisDebtPayments

    val totalNonCashAll: Long
        get() = totalNonCashQris + debitSales

    val totalSalesVolume: Long
        get() = cashSales + qrisSales + debitSales + creditSales

    val differenceStatus: ClosingDifferenceStatus
        get() = BookClosingCalculator.differenceStatus(cashDifference)
}

data class DailyClosingPreview(
    val periodDate: String, // "YYYY-MM-DD"
    val cashSales: Long = 0L,
    val qrisSales: Long = 0L,
    val debitSales: Long = 0L,
    val creditSales: Long = 0L,
    val priveTotal: Long = 0L,
    val cashDebtPayments: Long = 0L,
    val qrisDebtPayments: Long = 0L,
    val incomeTotal: Long = 0L,
    val expenseTotal: Long = 0L,
    val restockTotal: Long = 0L,
    val grossProfit: Long = 0L,
    val transactionCount: Int = 0,
    val receivablesSnapshot: Long = 0L,
    val closedDailyCount: Int = 0
) {
    val totalCashIn: Long
        get() = cashSales + cashDebtPayments + incomeTotal

    val totalCashOut: Long
        get() = expenseTotal + restockTotal

    val totalNonCashQris: Long
        get() = qrisSales + qrisDebtPayments

    val totalNonCashAll: Long
        get() = totalNonCashQris + debitSales

    val totalSalesVolume: Long
        get() = cashSales + qrisSales + debitSales + creditSales

    val hasActivity: Boolean
        get() = transactionCount > 0 ||
            cashDebtPayments > 0L ||
            qrisDebtPayments > 0L ||
            incomeTotal > 0L ||
            expenseTotal > 0L ||
            restockTotal > 0L

    val netProfit: Long
        get() = BookClosingCalculator.calculateNetProfit(
            grossProfit = grossProfit,
            incomeTotal = incomeTotal,
            expenseTotal = expenseTotal
        )

    fun expectedCash(openingCash: Long): Long = BookClosingCalculator.calculateExpectedCash(
        openingCash = openingCash,
        cashSales = cashSales,
        cashDebtPayments = cashDebtPayments,
        incomeTotal = incomeTotal,
        expenseTotal = expenseTotal,
        restockTotal = restockTotal
    )

    fun cashDifference(openingCash: Long, actualCash: Long): Long =
        actualCash - expectedCash(openingCash)
}

object BookClosingCalculator {
    fun calculateExpectedCash(
        openingCash: Long,
        cashSales: Long,
        cashDebtPayments: Long,
        incomeTotal: Long,
        expenseTotal: Long,
        restockTotal: Long
    ): Long {
        val cashIn = cashSales + cashDebtPayments + incomeTotal
        val cashOut = expenseTotal + restockTotal
        return openingCash + cashIn - cashOut
    }

    fun calculateNetProfit(
        grossProfit: Long,
        incomeTotal: Long,
        expenseTotal: Long
    ): Long {
        return grossProfit + incomeTotal - expenseTotal
    }

    fun differenceStatus(cashDifference: Long): ClosingDifferenceStatus = when {
        cashDifference == 0L -> ClosingDifferenceStatus.MATCH
        cashDifference < 0L -> ClosingDifferenceStatus.SHORTAGE
        else -> ClosingDifferenceStatus.SURPLUS
    }
}
