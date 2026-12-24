package com.tokokharisma.kharismart.ui.screens.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val calendar: Calendar = Calendar.getInstance()

    private val _selectedMonthPrefix = MutableStateFlow<String?>(formatYearMonth(calendar.time))
    val selectedMonthPrefix: StateFlow<String?> = _selectedMonthPrefix.asStateFlow()

    private val _selectedFilter = MutableStateFlow("all")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _uiState = MutableStateFlow(
        FinanceUiState(
            selectedMonthPrefix = _selectedMonthPrefix.value,
            monthDisplayLabel = formatMonthLabel(calendar.time),
            isLoading = true
        )
    )
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    private data class FinanceSnapshot(
        val records: List<FinanceRecord>,
        val totalIncome: Long,
        val totalExpense: Long,
        val allTimeIncome: Long,
        val allTimeExpense: Long,
        val categorySummaries: List<FinanceCategorySummary>
    )

    init {
        val recordsFlow = combine(_selectedFilter, _selectedMonthPrefix) { filter, month ->
            Pair(filter, month)
        }.flatMapLatest { (filter, month) ->
            financeRepository.getFinanceFiltered(filter, month)
        }

        val incomeFlow = _selectedMonthPrefix.flatMapLatest { month ->
            if (month == null) financeRepository.getTotalIncome()
            else financeRepository.getTotalIncomeByDatePrefix(month)
        }

        val expenseFlow = _selectedMonthPrefix.flatMapLatest { month ->
            if (month == null) financeRepository.getTotalExpense()
            else financeRepository.getTotalExpenseByDatePrefix(month)
        }

        val summariesFlow = _selectedMonthPrefix.flatMapLatest { month ->
            financeRepository.getFinanceCategorySummary(month)
        }

        viewModelScope.launch {
            combine(
                combine(recordsFlow, incomeFlow, expenseFlow) { records, income, expense ->
                    Triple(records, income, expense)
                },
                combine(
                    financeRepository.getTotalIncome(),
                    financeRepository.getTotalExpense(),
                    summariesFlow
                ) { allTimeIncome, allTimeExpense, summaries ->
                    Triple(allTimeIncome, allTimeExpense, summaries)
                }
            ) { (records, income, expense), (allTimeIncome, allTimeExpense, summaries) ->
                FinanceSnapshot(
                    records = records,
                    totalIncome = income,
                    totalExpense = expense,
                    allTimeIncome = allTimeIncome,
                    allTimeExpense = allTimeExpense,
                    categorySummaries = summaries
                )
            }.collect { snap ->
                _uiState.update {
                    it.copy(
                        records = snap.records,
                        totalIncome = snap.totalIncome,
                        totalExpense = snap.totalExpense,
                        allTimeIncome = snap.allTimeIncome,
                        allTimeExpense = snap.allTimeExpense,
                        categorySummaries = snap.categorySummaries,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun goToPreviousMonth() {
        calendar.add(Calendar.MONTH, -1)
        val prefix = formatYearMonth(calendar.time)
        val label = formatMonthLabel(calendar.time)
        _selectedMonthPrefix.value = prefix
        _uiState.update { it.copy(selectedMonthPrefix = prefix, monthDisplayLabel = label) }
    }

    fun goToNextMonth() {
        calendar.add(Calendar.MONTH, 1)
        val prefix = formatYearMonth(calendar.time)
        val label = formatMonthLabel(calendar.time)
        _selectedMonthPrefix.value = prefix
        _uiState.update { it.copy(selectedMonthPrefix = prefix, monthDisplayLabel = label) }
    }

    fun goToCurrentMonth() {
        calendar.time = Date()
        val prefix = formatYearMonth(calendar.time)
        val label = formatMonthLabel(calendar.time)
        _selectedMonthPrefix.value = prefix
        _uiState.update { it.copy(selectedMonthPrefix = prefix, monthDisplayLabel = label) }
    }

    fun selectAllTime() {
        _selectedMonthPrefix.value = null
        _uiState.update { it.copy(selectedMonthPrefix = null, monthDisplayLabel = "Semua Waktu") }
    }

    fun addFinance(
        type: String,
        category: String,
        amount: Long,
        date: String,
        notes: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = financeRepository.addFinance(type, category, amount, date, notes)
            result.fold(
                onSuccess = {
                    if (type == "expense") {
                        SoundEffectHelper.playExpenseRecorded()
                    } else {
                        SoundEffectHelper.playIncomeRecorded()
                    }
                    val label = if (type == "expense") "Pengeluaran" else "Pemasukan"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAddDialogOpen = false,
                            userMessage = "$label berhasil dicatat!"
                        )
                    }
                },
                onFailure = { error ->
                    SoundEffectHelper.playErrorAlert()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAddDialogOpen = false,
                            errorMessage = error.message ?: "Gagal mencatat transaksi kas"
                        )
                    }
                }
            )
        }
    }

    fun deleteFinance(financeId: Long) {
        viewModelScope.launch {
            val result = financeRepository.deleteFinance(financeId)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(userMessage = "Data kas berhasil dihapus") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message ?: "Gagal menghapus data") }
                }
            )
        }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = true) }
    }

    fun dismissAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = false) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }

    companion object {
        fun formatYearMonth(date: Date): String {
            return SimpleDateFormat("yyyy-MM", Locale.US).format(date)
        }

        fun formatMonthLabel(date: Date): String {
            return SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(date)
        }
    }
}
