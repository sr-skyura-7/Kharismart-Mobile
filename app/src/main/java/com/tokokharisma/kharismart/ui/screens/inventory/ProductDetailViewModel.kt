package com.tokokharisma.kharismart.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val inventoryRepository: InventoryRepository,
    val productId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
        observeStockMovements()
        observeBatches()
    }

    private fun observeBatches() {
        viewModelScope.launch {
            inventoryRepository.getBatchesForProduct(productId).collect { list ->
                _uiState.update { it.copy(batches = list) }
            }
        }
    }

    fun deleteBatch(batch: com.tokokharisma.kharismart.domain.model.ProductBatch) {
        viewModelScope.launch {
            inventoryRepository.deleteBatch(batch).onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Gagal menghapus batch") }
            }
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            inventoryRepository.getProductFlow(productId).collect { product ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        product = product
                    )
                }
            }
        }
    }

    private fun observeStockMovements() {
        viewModelScope.launch {
            inventoryRepository.getMovementsForProduct(productId).collect { movements ->
                _uiState.update {
                    it.copy(stockMovements = movements)
                }
            }
        }
    }

    fun openRestockDialog() {
        val currentCost = _uiState.value.product?.costPrice?.toString() ?: ""
        _uiState.update {
            it.copy(
                showRestockDialog = true,
                restockQuantity = "",
                restockCostPrice = currentCost,
                restockNotes = "",
                restockExpiryDate = "",
                errorMessage = null
            )
        }
    }

    fun closeRestockDialog() {
        _uiState.update { it.copy(showRestockDialog = false) }
    }

    fun onRestockQuantityChanged(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _uiState.update { it.copy(restockQuantity = value) }
        }
    }

    fun onRestockCostPriceChanged(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _uiState.update { it.copy(restockCostPrice = value) }
        }
    }

    fun onRestockNotesChanged(value: String) {
        _uiState.update { it.copy(restockNotes = value) }
    }

    fun onRestockExpiryDateChanged(value: String) {
        _uiState.update { it.copy(restockExpiryDate = value) }
    }

    fun submitRestock() {
        val qty = _uiState.value.restockQuantity.toIntOrNull() ?: 0
        if (qty <= 0) {
            _uiState.update { it.copy(errorMessage = "Jumlah restock harus lebih dari 0") }
            return
        }

        val newCost = _uiState.value.restockCostPrice.toLongOrNull()
        val notes = _uiState.value.restockNotes.ifBlank { null }
        val expiry = _uiState.value.restockExpiryDate.trim().ifBlank { null }

        viewModelScope.launch {
            _uiState.update { it.copy(isRestocking = true) }
            val result = inventoryRepository.restockProduct(productId, qty, newCost, notes, expiry)
            result.onSuccess {
                SoundEffectHelper.playRestockSuccess()
                _uiState.update {
                    it.copy(
                        isRestocking = false,
                        showRestockDialog = false,
                        successMessage = "Berhasil menambah stok +$qty unit"
                    )
                }
            }.onFailure { err ->
                SoundEffectHelper.playErrorAlert()
                _uiState.update {
                    it.copy(
                        isRestocking = false,
                        errorMessage = err.message ?: "Gagal melakukan restock"
                    )
                }
            }
        }
    }

    fun openDeleteDialog() {
        _uiState.update { it.copy(showDeleteConfirm = true) }
    }

    fun closeDeleteDialog() {
        _uiState.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDelete(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            val result = inventoryRepository.deleteOrDeactivateProduct(productId)
            result.onSuccess { isSoftDeleted ->
                val deleteMsg = if (isSoftDeleted) "Produk dinonaktifkan karena memiliki riwayat transaksi" else "Produk berhasil dihapus"
                KharismartNotificationManager.showSuccess(deleteMsg)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        showDeleteConfirm = false,
                        isDeleted = true,
                        successMessage = deleteMsg
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage = err.message ?: "Gagal menghapus produk"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
