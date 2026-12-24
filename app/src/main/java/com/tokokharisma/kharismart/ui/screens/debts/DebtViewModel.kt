package com.tokokharisma.kharismart.ui.screens.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.repository.DebtRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DebtViewModel(
    private val debtRepository: DebtRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow(DebtStatusFilter.ALL)
    val statusFilter: StateFlow<DebtStatusFilter> = _statusFilter.asStateFlow()

    private val _selectedDebtForPayment = MutableStateFlow<Debt?>(null)
    private val _selectedDebtForDetail = MutableStateFlow<Debt?>(null)
    private val _selectedDebtForEdit = MutableStateFlow<Debt?>(null)
    private val _showAddManualDialog = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _successMessage = MutableStateFlow<String?>(null)

    private val debtsFlow = combine(_searchQuery, _statusFilter) { query, filter ->
        query to filter
    }.flatMapLatest { (query, filter) ->
        debtRepository.searchDebts(query = query, statusFilter = filter.value)
    }

    private val paymentsForSelectedDebtFlow = combine(_selectedDebtForPayment, _selectedDebtForDetail) { paymentDebt, detailDebt ->
        paymentDebt ?: detailDebt
    }.flatMapLatest { debt ->
        if (debt != null) {
            debtRepository.getPaymentsForDebt(debt.debtId)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }

    val uiState: StateFlow<DebtUiState> = combine(
        debtsFlow,
        debtRepository.getTotalRemainingReceivables(),
        debtRepository.getTotalDebtPaymentsCollected(),
        _searchQuery,
        _statusFilter
    ) { debts, remaining, collected, query, filter ->
        DebtUiState(
            debts = debts,
            totalRemainingReceivables = remaining,
            totalCollected = collected,
            searchQuery = query,
            statusFilter = filter
        )
    }.combine(_selectedDebtForPayment) { state, selectedDebt ->
        state.copy(selectedDebtForPayment = selectedDebt)
    }.combine(_selectedDebtForDetail) { state, detailDebt ->
        state.copy(selectedDebtForDetail = detailDebt)
    }.combine(_selectedDebtForEdit) { state, editDebt ->
        state.copy(selectedDebtForEdit = editDebt)
    }.combine(paymentsForSelectedDebtFlow) { state, payments ->
        state.copy(selectedDebtPayments = payments)
    }.combine(_showAddManualDialog) { state, showAdd ->
        state.copy(showAddManualDialog = showAdd)
    }.combine(_errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.combine(_successMessage) { state, success ->
        state.copy(successMessage = success)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DebtUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(filter: DebtStatusFilter) {
        _statusFilter.value = filter
    }

    fun openPaymentDialog(debt: Debt) {
        _selectedDebtForPayment.value = debt
    }

    fun closePaymentDialog() {
        _selectedDebtForPayment.value = null
    }

    fun openDetailDialog(debt: Debt) {
        _selectedDebtForDetail.value = debt
    }

    fun closeDetailDialog() {
        _selectedDebtForDetail.value = null
    }

    fun openEditDialog(debt: Debt) {
        _selectedDebtForEdit.value = debt
    }

    fun closeEditDialog() {
        _selectedDebtForEdit.value = null
    }

    fun openAddManualDialog() {
        _showAddManualDialog.value = true
    }

    fun closeAddManualDialog() {
        _showAddManualDialog.value = false
    }

    fun payDebt(debtId: Long, amount: Long, method: String, notes: String?) {
        viewModelScope.launch {
            val result = debtRepository.payDebt(
                debtId = debtId,
                amount = amount,
                method = method,
                notes = notes
            )
            result.onSuccess {
                SoundEffectHelper.playDebtRepaymentSuccess()
                _selectedDebtForPayment.value = null
                _successMessage.value = "Pembayaran piutang berhasil dicatat"
            }.onFailure { e ->
                SoundEffectHelper.playErrorAlert()
                _selectedDebtForPayment.value = null
                _errorMessage.value = e.message ?: "Gagal memproses pembayaran piutang"
            }
        }
    }

    fun addManualDebt(
        customerName: String,
        totalAmount: Long,
        paidAmount: Long = 0L,
        dueDate: String? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val result = debtRepository.addManualDebt(
                customerName = customerName,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                dueDate = dueDate,
                notes = notes
            )
            result.onSuccess {
                SoundEffectHelper.playNewDebtRecorded()
                _showAddManualDialog.value = false
                _successMessage.value = "Piutang baru untuk '$customerName' berhasil dicatat"
            }.onFailure { e ->
                SoundEffectHelper.playErrorAlert()
                _showAddManualDialog.value = false
                _errorMessage.value = e.message ?: "Gagal mencatat piutang"
            }
        }
    }

    fun updateManualDebt(
        debtId: Long,
        customerName: String,
        totalAmount: Long,
        dueDate: String? = null
    ) {
        viewModelScope.launch {
            val result = debtRepository.updateManualDebt(
                debtId = debtId,
                customerName = customerName,
                totalAmount = totalAmount,
                dueDate = dueDate
            )
            result.onSuccess {
                _selectedDebtForEdit.value = null
                _successMessage.value = "Catatan piutang '$customerName' berhasil diperbarui"
            }.onFailure { e ->
                SoundEffectHelper.playErrorAlert()
                _selectedDebtForEdit.value = null
                _errorMessage.value = e.message ?: "Gagal memperbarui piutang"
            }
        }
    }

    fun deleteManualDebt(debtId: Long) {
        viewModelScope.launch {
            val result = debtRepository.deleteManualDebt(debtId)
            result.onSuccess {
                _successMessage.value = "Piutang manual berhasil dihapus"
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal menghapus piutang"
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
