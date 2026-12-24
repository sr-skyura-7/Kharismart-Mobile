package com.tokokharisma.kharismart.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class FilterState(
    val query: String = "",
    val categoryId: Long? = null,
    val lowStockOnly: Boolean = false
)

private data class DialogState(
    val selectedProduct: Product? = null,
    val showRestock: Boolean = false,
    val showOpname: Boolean = false,
    val showCategory: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class InventoryViewModel(
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(FilterState())
    private val _dialogState = MutableStateFlow(DialogState())

    val uiState: StateFlow<InventoryUiState> = combine(
        inventoryRepository.getActiveProducts(),
        inventoryRepository.getCategories(),
        inventoryRepository.getExpiringBatches(warningDays = 30),
        _filterState,
        _dialogState
    ) { products, categories, expiringBatches, filter, dialogState ->
        var filtered = products

        if (filter.query.isNotBlank()) {
            val q = filter.query.trim().lowercase()
            filtered = filtered.filter {
                it.name.lowercase().contains(q) || (it.barcode != null && it.barcode.contains(q))
            }
        }
        if (filter.categoryId != null) {
            filtered = filtered.filter { it.categoryId == filter.categoryId }
        }
        if (filter.lowStockOnly) {
            filtered = filtered.filter { it.stock <= it.minStock }
        }

        InventoryUiState(
            isLoading = false,
            products = filtered,
            categories = categories,
            selectedCategoryId = filter.categoryId,
            searchQuery = filter.query,
            filterLowStockOnly = filter.lowStockOnly,
            expiringBatches = expiringBatches,
            selectedProductForAction = dialogState.selectedProduct,
            showRestockDialog = dialogState.showRestock,
            showOpnameDialog = dialogState.showOpname,
            showCategoryDialog = dialogState.showCategory,
            message = dialogState.message,
            errorMessage = dialogState.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InventoryUiState()
    )

    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun selectCategory(categoryId: Long?) {
        _filterState.update { current ->
            val newCat = if (current.categoryId == categoryId) null else categoryId
            current.copy(
                categoryId = newCat,
                lowStockOnly = false
            )
        }
    }

    fun toggleLowStockFilter() {
        _filterState.update { current ->
            val newLowStock = !current.lowStockOnly
            current.copy(
                lowStockOnly = newLowStock,
                categoryId = if (newLowStock) null else current.categoryId
            )
        }
    }

    fun openRestockDialog(product: Product) {
        _dialogState.update {
            it.copy(
                selectedProduct = product,
                showRestock = true,
                errorMessage = null,
                message = null
            )
        }
    }

    fun closeRestockDialog() {
        _dialogState.update { it.copy(showRestock = false, selectedProduct = null) }
    }

    fun openOpnameDialog(product: Product) {
        _dialogState.update {
            it.copy(
                selectedProduct = product,
                showOpname = true,
                errorMessage = null,
                message = null
            )
        }
    }

    fun closeOpnameDialog() {
        _dialogState.update { it.copy(showOpname = false, selectedProduct = null) }
    }

    fun openCategoryDialog() {
        _dialogState.update {
            it.copy(
                showCategory = true,
                errorMessage = null,
                message = null
            )
        }
    }

    fun closeCategoryDialog() {
        _dialogState.update { it.copy(showCategory = false) }
    }

    fun submitRestock(productId: Long, quantity: Int, newCostPrice: Long?, notes: String?, expiryDate: String? = null) {
        viewModelScope.launch {
            val result = inventoryRepository.restockProduct(productId, quantity, newCostPrice, notes, expiryDate)
            result.onSuccess {
                SoundEffectHelper.playRestockSuccess()
                _dialogState.update {
                    it.copy(
                        showRestock = false,
                        selectedProduct = null,
                        message = "Restock berhasil ditambahkan",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                SoundEffectHelper.playErrorAlert()
                _dialogState.update {
                    it.copy(
                        showRestock = false,
                        selectedProduct = null,
                        errorMessage = err.message ?: "Restock gagal"
                    )
                }
            }
        }
    }

    fun submitStockOpname(productId: Long, actualStock: Int, reason: String) {
        val prevStock = _dialogState.value.selectedProduct?.stock ?: actualStock
        viewModelScope.launch {
            val result = inventoryRepository.adjustStockOpname(productId, actualStock, reason)
            result.onSuccess {
                if (actualStock < prevStock) {
                    SoundEffectHelper.playStockOpnameDiscrepancy()
                } else {
                    SoundEffectHelper.playStockOpnameMatch()
                }
                _dialogState.update {
                    it.copy(
                        showOpname = false,
                        selectedProduct = null,
                        message = "Penyesuaian stok opname berhasil disimpan",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                SoundEffectHelper.playErrorAlert()
                _dialogState.update {
                    it.copy(
                        showOpname = false,
                        selectedProduct = null,
                        errorMessage = err.message ?: "Stok opname gagal"
                    )
                }
            }
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            val result = inventoryRepository.addCategory(name)
            result.onSuccess {
                _dialogState.update { it.copy(message = "Kategori berhasil dibuat", errorMessage = null) }
            }.onFailure { err ->
                _dialogState.update { it.copy(errorMessage = err.message ?: "Gagal menambah kategori") }
            }
        }
    }

    fun addCategoriesFromTemplate(names: List<String>) {
        viewModelScope.launch {
            val result = inventoryRepository.addCategories(names)
            result.onSuccess { count ->
                val msg = if (count > 0) {
                    "$count kategori dari template berhasil ditambahkan"
                } else {
                    "Semua kategori yang dipilih sudah ada"
                }
                _dialogState.update { it.copy(message = msg, errorMessage = null) }
            }.onFailure { err ->
                _dialogState.update { it.copy(errorMessage = err.message ?: "Gagal menambahkan template kategori") }
            }
        }
    }

    fun updateCategory(categoryId: Long, newName: String) {
        viewModelScope.launch {
            val result = inventoryRepository.updateCategory(categoryId, newName)
            result.onSuccess {
                _dialogState.update { it.copy(message = "Kategori berhasil diperbarui", errorMessage = null) }
            }.onFailure { err ->
                _dialogState.update { it.copy(errorMessage = err.message ?: "Gagal memperbarui kategori") }
            }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            val result = inventoryRepository.deleteCategory(categoryId)
            result.onSuccess {
                if (_filterState.value.categoryId == categoryId) {
                    _filterState.update { it.copy(categoryId = null) }
                }
                _dialogState.update { it.copy(message = "Kategori berhasil dihapus", errorMessage = null) }
            }.onFailure { err ->
                _dialogState.update { it.copy(errorMessage = err.message ?: "Gagal menghapus kategori") }
            }
        }
    }

    fun deleteOrDeactivateProduct(productId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            val result = inventoryRepository.deleteOrDeactivateProduct(productId)
            result.onSuccess { wasDeactivated ->
                val msg = if (wasDeactivated) {
                    "Produk dinonaktifkan (disimpan dalam riwayat karena pernah terjual)"
                } else {
                    "Produk berhasil dihapus"
                }
                _dialogState.update { it.copy(message = msg, errorMessage = null) }
                onComplete()
            }.onFailure { err ->
                _dialogState.update { it.copy(errorMessage = err.message ?: "Gagal menghapus produk") }
            }
        }
    }

    fun clearFeedbackMessage() {
        _dialogState.update { it.copy(message = null, errorMessage = null) }
    }
}
