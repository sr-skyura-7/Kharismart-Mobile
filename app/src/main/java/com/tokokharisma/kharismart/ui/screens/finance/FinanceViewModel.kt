package com.tokokharisma.kharismart.ui.screens.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("all")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    init {
        // Observe records reactively based on selected filter
        viewModelScope.launch {
            _selectedFilter.flatMapLatest { filter ->
                when (filter) {
                    "expense" -> financeRepository.getFinanceByType("expense")
                    "income" -> financeRepository.getFinanceByType("income")
                    else -> financeRepository.getAllFinance()
                }
            }.collect { list ->
                _uiState.update { it.copy(records = list) }
            }
        }

        // Observe total income
        viewModelScope.launch {
            financeRepository.getTotalIncome().collect { income ->
                _uiState.update { it.copy(totalIncome = income) }
            }
        }

        // Observe total expense
        viewModelScope.launch {
            financeRepository.getTotalExpense().collect { expense ->
                _uiState.update { it.copy(totalExpense = expense) }
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
        _uiState.update { it.copy(selectedFilter = filter) }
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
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
}
