package com.tokokharisma.kharismart.ui.screens.debts

import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.DebtPayment

enum class DebtStatusFilter(val label: String, val value: String?) {
    ALL("Semua", null),
    UNPAID("Belum Lunas", "unpaid"),
    PAID("Lunas", "paid")
}

data class DebtUiState(
    val debts: List<Debt> = emptyList(),
    val totalRemainingReceivables: Long = 0L,
    val totalCollected: Long = 0L,
    val searchQuery: String = "",
    val statusFilter: DebtStatusFilter = DebtStatusFilter.ALL,
    val isLoading: Boolean = false,
    val selectedDebtForPayment: Debt? = null,
    val selectedDebtForDetail: Debt? = null,
    val selectedDebtForEdit: Debt? = null,
    val selectedDebtPayments: List<DebtPayment> = emptyList(),
    val showAddManualDialog: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
