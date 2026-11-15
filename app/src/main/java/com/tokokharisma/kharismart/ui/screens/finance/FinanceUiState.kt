package com.tokokharisma.kharismart.ui.screens.finance

import com.tokokharisma.kharismart.domain.model.FinanceRecord

data class FinanceUiState(
    val records: List<FinanceRecord> = emptyList(),
    val selectedFilter: String = "all", // "all", "expense", "income"
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val isAddDialogOpen: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
) {
    val netBalance: Long get() = totalIncome - totalExpense
}
