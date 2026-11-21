package com.tokokharisma.kharismart.ui.screens.inventory.restock

import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.RestockPlan

data class RestockPlannerUiState(
    val isLoading: Boolean = true,
    val activePlan: RestockPlan? = null,
    val categoryAnalysis: List<CategoryRestockAnalysis> = emptyList(),
    val availableCash: Long = 0L,
    val lowStockCount: Int = 0,
    val candidateProducts: List<Product> = emptyList(),
    val isSearchingCandidates: Boolean = false,
    val showAddProductDialog: Boolean = false,
    val showBudgetDialog: Boolean = false,
    val showConfirmCompleteDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val exportShareText: String = "",
    val message: String? = null,
    val errorMessage: String? = null
)
