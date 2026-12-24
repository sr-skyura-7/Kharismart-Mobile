package com.tokokharisma.kharismart.ui.screens.history

import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.TransactionReturn

enum class HistoryPeriod(val label: String) {
    TODAY("Hari Ini"),
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    ALL("Semua")
}

enum class HistoryFilter(val label: String) {
    ALL("Semua"),
    CASH("Tunai"),
    QRIS("QRIS"),
    DEBIT("Debit"),
    CREDIT("Kredit"),
    PRIVE("Prive"),
    RETURNED("Retur"),
    VOIDED("Void")
}

data class HistoryUiState(
    val transactions: List<TransactionRecord> = emptyList(),
    val searchQuery: String = "",
    val selectedPeriod: HistoryPeriod = HistoryPeriod.TODAY,
    val selectedFilter: HistoryFilter = HistoryFilter.ALL,
    val selectedTransaction: TransactionRecord? = null,
    val selectedTransactionReturns: List<TransactionReturn> = emptyList(),
    val returnedQuantities: Map<Long, Int> = emptyMap(),
    val showVoidDialog: Boolean = false,
    val showReturnDialog: Boolean = false,
    val isProcessingAction: Boolean = false,
    val totalRevenue: Long = 0L,
    val totalCount: Int = 0,
    val isLoading: Boolean = false
)
