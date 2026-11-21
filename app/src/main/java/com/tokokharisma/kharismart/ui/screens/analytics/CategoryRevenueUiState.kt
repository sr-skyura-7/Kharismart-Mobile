package com.tokokharisma.kharismart.ui.screens.analytics

import com.tokokharisma.kharismart.domain.model.AnalyticsPeriod
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics

data class CategoryRevenueUiState(
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.MONTH,
    val categoryList: List<CategoryRevenueAnalytics> = emptyList(),
    val totalRevenue: Long = 0L,
    val totalGrossProfit: Long = 0L,
    val totalUnitsSold: Int = 0,
    val averageMarginPercentage: Float = 0f,
    val topCategory: CategoryRevenueAnalytics? = null,
    val isLoading: Boolean = true,
    val showExportDialog: Boolean = false,
    val exportShareText: String = "",
    val userMessage: String? = null
)
