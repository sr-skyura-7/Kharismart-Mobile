package com.tokokharisma.kharismart.ui.screens.dashboard

import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.DailyRevenuePoint
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.domain.model.PaymentMethodSummary
import com.tokokharisma.kharismart.domain.model.Product

data class DashboardUiState(
    val overview: DashboardOverview = DashboardOverview(),
    val lowStockProducts: List<Product> = emptyList(),
    val topCategories: List<CategoryRevenueAnalytics> = emptyList(),
    val last7DaysRevenue: List<DailyRevenuePoint> = emptyList(),
    val paymentMethods: List<PaymentMethodSummary> = emptyList(),
    val isEditTargetDialogOpen: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
