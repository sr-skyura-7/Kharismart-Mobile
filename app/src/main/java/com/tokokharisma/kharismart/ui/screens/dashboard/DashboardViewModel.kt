package com.tokokharisma.kharismart.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Observe dashboard calculations reactively
        viewModelScope.launch {
            dashboardRepository.getDashboardOverview().collect { overview ->
                _uiState.update { it.copy(overview = overview, isLoading = false) }
            }
        }

        // Observe low stock products
        viewModelScope.launch {
            dashboardRepository.getLowStockProducts().collect { list ->
                _uiState.update { it.copy(lowStockProducts = list) }
            }
        }

        // Observe top category revenue
        viewModelScope.launch {
            dashboardRepository.getCategoryRevenueAnalytics(null, null).collect { list ->
                val activeCategories = list.filter { it.totalRevenue > 0 || it.totalQuantitySold > 0 }
                _uiState.update { it.copy(topCategories = activeCategories.take(3)) }
            }
        }
    }

    fun openEditTargetDialog() {
        _uiState.update { it.copy(isEditTargetDialogOpen = true) }
    }

    fun dismissEditTargetDialog() {
        _uiState.update { it.copy(isEditTargetDialogOpen = false) }
    }

    fun updateMonthlyTarget(newTarget: Long) {
        if (newTarget <= 0) {
            _uiState.update { it.copy(errorMessage = "Target penjualan harus lebih dari Rp 0") }
            return
        }

        viewModelScope.launch {
            dashboardRepository.updateMonthlyRevenueTarget(newTarget)
            _uiState.update {
                it.copy(
                    isEditTargetDialogOpen = false,
                    userMessage = "Target penjualan bulanan berhasil diperbarui!"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
