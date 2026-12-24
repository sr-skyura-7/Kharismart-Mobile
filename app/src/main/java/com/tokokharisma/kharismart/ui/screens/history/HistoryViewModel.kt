package com.tokokharisma.kharismart.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.TransactionReturn
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

    private val _selectedFilter = MutableStateFlow(HistoryFilter.ALL)
    val selectedFilter: StateFlow<HistoryFilter> = _selectedFilter.asStateFlow()

    private val _selectedTransaction = MutableStateFlow<TransactionRecord?>(null)
    private val _returnedQuantities = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val _showVoidDialog = MutableStateFlow(false)
    private val _showReturnDialog = MutableStateFlow(false)
    private val _isProcessingAction = MutableStateFlow(false)

    private val selectedTxReturnsFlow = _selectedTransaction.flatMapLatest { tx ->
        if (tx == null) flowOf(emptyList()) else saleRepository.getReturnsForTransaction(tx.transactionId)
    }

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

    private val dialogStateFlow = combine(
        selectedTxReturnsFlow,
        _returnedQuantities,
        _showVoidDialog,
        _showReturnDialog,
        _isProcessingAction
    ) { returns, returnedMap, showVoid, showReturn, isProcessing ->
        DialogMeta(returns, returnedMap, showVoid, showReturn, isProcessing)
    }

    private data class DialogMeta(
        val returns: List<TransactionReturn>,
        val returnedMap: Map<Long, Int>,
        val showVoid: Boolean,
        val showReturn: Boolean,
        val isProcessing: Boolean
    )

    private val filterMetaFlow = combine(
        _searchQuery,
        _selectedPeriod,
        _selectedFilter
    ) { query, period, filter ->
        Triple(query, period, filter)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        transactionsFlow,
        filterMetaFlow,
        _selectedTransaction,
        dialogStateFlow
    ) { transactions, (query, period, filter), selectedTx, meta ->
        val filteredTransactions = when (filter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.CASH -> transactions.filter { !it.isVoided && it.method.equals("cash", ignoreCase = true) }
            HistoryFilter.QRIS -> transactions.filter { !it.isVoided && it.method.equals("qris", ignoreCase = true) }
            HistoryFilter.DEBIT -> transactions.filter { !it.isVoided && it.method.equals("debit", ignoreCase = true) }
            HistoryFilter.CREDIT -> transactions.filter { !it.isVoided && it.method.equals("credit", ignoreCase = true) }
            HistoryFilter.PRIVE -> transactions.filter { !it.isVoided && it.method.equals("prive", ignoreCase = true) }
            HistoryFilter.RETURNED -> transactions.filter { it.hasReturn }
            HistoryFilter.VOIDED -> transactions.filter { it.isVoided }
        }
        val validTransactions = filteredTransactions.filter { !it.isVoided }
        val refreshedSelected = selectedTx?.let { sel ->
            transactions.firstOrNull { it.transactionId == sel.transactionId } ?: sel
        }
        HistoryUiState(
            transactions = filteredTransactions,
            searchQuery = query,
            selectedPeriod = if (currentUser.role == Role.CASHIER) HistoryPeriod.TODAY else period,
            selectedFilter = filter,
            selectedTransaction = refreshedSelected,
            selectedTransactionReturns = meta.returns,
            returnedQuantities = meta.returnedMap,
            showVoidDialog = meta.showVoid,
            showReturnDialog = meta.showReturn,
            isProcessingAction = meta.isProcessing,
            totalRevenue = validTransactions.sumOf { it.total },
            totalCount = if (filter == HistoryFilter.VOIDED) filteredTransactions.size else validTransactions.size,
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

    fun onFilterChange(filter: HistoryFilter) {
        _selectedFilter.value = filter
    }

    fun selectTransaction(transaction: TransactionRecord) {
        _selectedTransaction.value = transaction
        _showVoidDialog.value = false
        _showReturnDialog.value = false
        viewModelScope.launch {
            _returnedQuantities.value = saleRepository.getReturnedQuantitiesMap(transaction.transactionId)
        }
    }

    fun clearSelectedTransaction() {
        _selectedTransaction.value = null
        _returnedQuantities.value = emptyMap()
        _showVoidDialog.value = false
        _showReturnDialog.value = false
    }

    fun openVoidDialog() {
        _showVoidDialog.value = true
    }

    fun dismissVoidDialog() {
        _showVoidDialog.value = false
    }

    fun openReturnDialog() {
        val tx = _selectedTransaction.value ?: return
        viewModelScope.launch {
            _returnedQuantities.value = saleRepository.getReturnedQuantitiesMap(tx.transactionId)
            _showReturnDialog.value = true
        }
    }

    fun dismissReturnDialog() {
        _showReturnDialog.value = false
    }

    fun confirmVoidTransaction(reason: String, refundDebtPaymentsToCash: Boolean) {
        val tx = _selectedTransaction.value ?: return
        viewModelScope.launch {
            _isProcessingAction.value = true
            val result = saleRepository.voidTransaction(
                transactionId = tx.transactionId,
                adminUserId = currentUser.userId,
                reason = reason,
                refundDebtPaymentsToCash = refundDebtPaymentsToCash
            )
            _isProcessingAction.value = false
            result.onSuccess {
                _showVoidDialog.value = false
                SoundEffectHelper.playSuccessChime()
                KharismartNotificationManager.showSuccess("Transaksi ${tx.receiptNo} berhasil di-void dan stok dikembalikan")
            }.onFailure { err ->
                SoundEffectHelper.playErrorAlert()
                KharismartNotificationManager.showError(err.message ?: "Gagal melakukan void transaksi")
            }
        }
    }

    fun confirmReturnItems(
        items: List<ReturnItemRequest>,
        refundMethod: String,
        reason: String,
        notes: String?
    ) {
        val tx = _selectedTransaction.value ?: return
        viewModelScope.launch {
            _isProcessingAction.value = true
            val result = saleRepository.returnTransactionItems(
                transactionId = tx.transactionId,
                userId = currentUser.userId,
                items = items,
                refundMethod = refundMethod,
                reason = reason,
                notes = notes
            )
            _isProcessingAction.value = false
            result.onSuccess {
                _showReturnDialog.value = false
                _returnedQuantities.value = saleRepository.getReturnedQuantitiesMap(tx.transactionId)
                SoundEffectHelper.playSuccessChime()
                KharismartNotificationManager.showSuccess("Retur barang untuk ${tx.receiptNo} berhasil dicatat")
            }.onFailure { err ->
                SoundEffectHelper.playErrorAlert()
                KharismartNotificationManager.showError(err.message ?: "Gagal mencatat retur barang")
            }
        }
    }
}
