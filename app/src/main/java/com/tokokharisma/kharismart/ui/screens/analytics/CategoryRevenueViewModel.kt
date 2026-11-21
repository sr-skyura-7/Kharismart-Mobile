package com.tokokharisma.kharismart.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.AnalyticsPeriod
import com.tokokharisma.kharismart.domain.repository.DashboardRepository
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CategoryRevenueViewModel(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryRevenueUiState())
    val uiState: StateFlow<CategoryRevenueUiState> = _uiState.asStateFlow()

    init {
        observeCategoryRevenue()
    }

    fun getPeriodDateRange(period: AnalyticsPeriod): Pair<String?, String?> {
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val now = Calendar.getInstance()

        return when (period) {
            AnalyticsPeriod.TODAY -> {
                val todayStr = sdfDate.format(now.time)
                Pair(todayStr, todayStr)
            }
            AnalyticsPeriod.WEEK -> {
                val end = sdfDate.format(now.time)
                val startCal = (now.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -6)
                }
                val start = sdfDate.format(startCal.time)
                Pair(start, end)
            }
            AnalyticsPeriod.MONTH -> {
                val startCal = (now.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val endCal = (now.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }
                Pair(sdfDate.format(startCal.time), sdfDate.format(endCal.time))
            }
            AnalyticsPeriod.ALL -> Pair(null, null)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCategoryRevenue() {
        viewModelScope.launch {
            _uiState
                .map { it.selectedPeriod }
                .distinctUntilChanged()
                .flatMapLatest { period ->
                    val (startDate, endDate) = getPeriodDateRange(period)
                    dashboardRepository.getCategoryRevenueAnalytics(startDate, endDate)
                }
                .collect { list ->
                    val totalRev = list.sumOf { it.totalRevenue }
                    val totalGp = list.sumOf { it.totalGrossProfit }
                    val totalUnits = list.sumOf { it.totalQuantitySold }
                    val avgMargin = if (totalRev > 0) {
                        (totalGp.toFloat() / totalRev.toFloat()) * 100f
                    } else 0f

                    val top = list.maxByOrNull { it.totalRevenue }

                    _uiState.update {
                        it.copy(
                            categoryList = list,
                            totalRevenue = totalRev,
                            totalGrossProfit = totalGp,
                            totalUnitsSold = totalUnits,
                            averageMarginPercentage = avgMargin,
                            topCategory = if (top != null && top.totalRevenue > 0) top else null,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun setPeriod(period: AnalyticsPeriod) {
        if (_uiState.value.selectedPeriod != period) {
            _uiState.update { it.copy(selectedPeriod = period, isLoading = true) }
        }
    }

    fun openExportDialog() {
        val state = _uiState.value
        val list = state.categoryList
        if (list.isEmpty() || state.totalRevenue == 0L) {
            _uiState.update { it.copy(userMessage = "Belum ada data pendapatan pada periode ${state.selectedPeriod.label}.") }
            return
        }

        val sb = StringBuilder()
        sb.append("📊 *LAPORAN PENDAPATAN PER KATEGORI - TOKO KHARISMA*\n")
        sb.append("Periode: ${state.selectedPeriod.label} (${SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())})\n")
        sb.append("------------------------------------------\n")
        sb.append("💰 Total Omzet: ${state.totalRevenue.toRupiah()}\n")
        sb.append("📈 Total Laba Kotor: ${state.totalGrossProfit.toRupiah()} (${String.format("%.1f", state.averageMarginPercentage)}%)\n")
        sb.append("📦 Total Unit Terjual: ${state.totalUnitsSold} unit\n")
        sb.append("------------------------------------------\n\n")

        sb.append("*DETAIL PERFORMA KATEGORI:*\n")
        list.forEachIndexed { index, cat ->
            if (cat.totalRevenue > 0) {
                sb.append("${index + 1}. *${cat.categoryName}*\n")
                sb.append("   • Omzet: ${cat.totalRevenue.toRupiah()} (${String.format("%.1f", cat.revenueContributionPercentage)}%)\n")
                sb.append("   • Laba Kotor: ${cat.totalGrossProfit.toRupiah()} (Margin: ${String.format("%.1f", cat.profitMarginPercentage)}%)\n")
                sb.append("   • Terjual: ${cat.totalQuantitySold} unit • ${cat.transactionCount} transaksi\n\n")
            }
        }

        sb.append("------------------------------------------\n")
        sb.append("Kharismart POS Mobile • Sistem Kasir Pintar")

        _uiState.update {
            it.copy(
                showExportDialog = true,
                exportShareText = sb.toString()
            )
        }
    }

    fun closeExportDialog() {
        _uiState.update { it.copy(showExportDialog = false) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
