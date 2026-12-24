package com.tokokharisma.kharismart.ui.screens.finance

import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.domain.model.FinanceRecord

data class FinanceUiState(
    val records: List<FinanceRecord> = emptyList(),
    val categorySummaries: List<FinanceCategorySummary> = emptyList(),
    val selectedFilter: String = "all", // "all", "expense", "income"
    val selectedMonthPrefix: String? = null, // e.g. "2026-11", or null for "Semua Waktu"
    val monthDisplayLabel: String = "Bulan Ini", // e.g. "November 2026", "Semua Waktu"
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val allTimeIncome: Long = 0L,
    val allTimeExpense: Long = 0L,
    val isAddDialogOpen: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
) {
    val netBalance: Long get() = totalIncome - totalExpense
    val allTimeNetBalance: Long get() = allTimeIncome - allTimeExpense
}
