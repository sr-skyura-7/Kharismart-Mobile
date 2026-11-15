package com.tokokharisma.kharismart.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val saleRepository: SaleRepository,
    val currentUser: User
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(HistoryPeriod.TODAY)
    val selectedPeriod: StateFlow<HistoryPeriod> = _selectedPeriod.asStateFlow()

    private val _selectedTransaction = MutableStateFlow<TransactionRecord?>(null)

    private val transactionsFlow = combine(_searchQuery, _selectedPeriod) { query, period ->
        query to period
    }.flatMapLatest { (query, period) ->
        val effectivePeriod = if (currentUser.role == Role.CASHIER) HistoryPeriod.TODAY else period

        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val now = Date()

        when (effectivePeriod) {
            HistoryPeriod.TODAY -> {
                val todayPrefix = sdfDate.format(now)
                saleRepository.searchTransactions(query = query, datePrefix = todayPrefix)
            }
            HistoryPeriod.LAST_7_DAYS -> {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -7)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                val startDate = cal.time.toIsoDateString()
                val endDate = now.toIsoDateString()
                saleRepository.searchTransactions(query = query, startDate = startDate, endDate = endDate)
            }
            HistoryPeriod.THIS_MONTH -> {
                val monthPrefix = sdfMonth.format(now)
                saleRepository.searchTransactions(query = query, datePrefix = monthPrefix)
            }
            HistoryPeriod.ALL -> {
                saleRepository.searchTransactions(query = query)
            }
        }
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        transactionsFlow,
        _searchQuery,
        _selectedPeriod,
        _selectedTransaction
    ) { transactions, query, period, selectedTx ->
        HistoryUiState(
            transactions = transactions,
            searchQuery = query,
            selectedPeriod = if (currentUser.role == Role.CASHIER) HistoryPeriod.TODAY else period,
            selectedTransaction = selectedTx,
            totalRevenue = transactions.sumOf { it.total },
            totalCount = transactions.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onPeriodChange(period: HistoryPeriod) {
        if (currentUser.role == Role.ADMIN) {
            _selectedPeriod.value = period
        }
    }

    fun selectTransaction(transaction: TransactionRecord) {
        _selectedTransaction.value = transaction
    }

    fun clearSelectedTransaction() {
        _selectedTransaction.value = null
    }
}
