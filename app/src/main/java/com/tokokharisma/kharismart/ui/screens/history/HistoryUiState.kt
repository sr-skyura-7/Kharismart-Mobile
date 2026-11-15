package com.tokokharisma.kharismart.ui.screens.history

import com.tokokharisma.kharismart.domain.model.TransactionRecord

enum class HistoryPeriod(val label: String) {
    TODAY("Hari Ini"),
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    ALL("Semua")
}

data class HistoryUiState(
    val transactions: List<TransactionRecord> = emptyList(),
    val searchQuery: String = "",
    val selectedPeriod: HistoryPeriod = HistoryPeriod.TODAY,
    val selectedTransaction: TransactionRecord? = null,
    val totalRevenue: Long = 0L,
    val totalCount: Int = 0,
    val isLoading: Boolean = false
)
