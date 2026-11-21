package com.tokokharisma.kharismart.ui.screens.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.domain.repository.SaleRepository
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
class PosViewModel(
    private val saleRepository: SaleRepository,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    private val _filterNoBarcodeOnly = MutableStateFlow(false)
    val filterNoBarcodeOnly: StateFlow<Boolean> = _filterNoBarcodeOnly.asStateFlow()

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    init {
        // Load Categories
        viewModelScope.launch {
            inventoryRepository.getCategories().collect { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }

        // Reactive Catalog Flow
        viewModelScope.launch {
            combine(_searchQuery, _selectedCategoryId, _filterNoBarcodeOnly) { query, catId, noBarcode ->
                Triple(query, catId, noBarcode)
            }.flatMapLatest { (query, catId, noBarcode) ->
                val baseFlow = when {
                    query.isNotBlank() -> {
                        saleRepository.searchProducts(query).combine(_selectedCategoryId) { searchResults, categoryId ->
                            if (categoryId == null) searchResults
                            else searchResults.filter { it.categoryId == categoryId }
                        }
                    }
                    catId != null -> saleRepository.getProductsByCategory(catId)
                    else -> saleRepository.getActiveProducts()
                }

                baseFlow.combine(_filterNoBarcodeOnly) { list, onlyNoBarcode ->
                    if (onlyNoBarcode) {
                        list.filter { it.barcode.isNullOrBlank() }
                    } else {
                        list
                    }
                }
            }.collect { productList ->
                _uiState.update { it.copy(products = productList) }
            }
        }
    }

    // --- Search & Filter ---

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
        _uiState.update { it.copy(searchQuery = newQuery) }
    }

    fun onCategorySelected(categoryId: Long?) {
        _selectedCategoryId.value = categoryId
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun toggleNoBarcodeFilter() {
        val newVal = !_filterNoBarcodeOnly.value
        _filterNoBarcodeOnly.value = newVal
        _uiState.update { it.copy(filterNoBarcodeOnly = newVal) }
    }

    // --- Cart Actions ---

    fun addToCart(product: Product, quantity: Int = 1) {
        if (product.stock <= 0) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(userMessage = "Stok '${product.name}' sudah habis") }
            return
        }

        val currentList = _uiState.value.cartItems.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.productId == product.productId }

        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            val newQty = existing.quantity + quantity
            if (newQty > product.stock) {
                SoundEffectHelper.playErrorAlert()
                _uiState.update {
                    it.copy(userMessage = "Maksimal stok tercapai untuk '${product.name}' (${product.stock})")
                }
                return
            }
            currentList[existingIndex] = existing.copy(quantity = newQty)
        } else {
            val initialQty = quantity.coerceAtMost(product.stock)
            currentList.add(CartItem(product = product, quantity = initialQty))
        }

        SoundEffectHelper.playBeep()
        _uiState.update { it.copy(cartItems = currentList) }
    }

    fun updateQuantity(productId: Long, delta: Int) {
        val currentList = _uiState.value.cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.product.productId == productId }
        if (index < 0) return

        val item = currentList[index]
        val newQty = item.quantity + delta

        if (newQty <= 0) {
            currentList.removeAt(index)
            SoundEffectHelper.playCartRemove()
        } else if (newQty > item.product.stock) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update {
                it.copy(userMessage = "Stok maksimal '${item.product.name}' adalah ${item.product.stock}")
            }
            return
        } else {
            currentList[index] = item.copy(quantity = newQty)
            if (delta > 0) {
                SoundEffectHelper.playQuantityIncrease()
            } else {
                SoundEffectHelper.playQuantityDecrease()
            }
        }

        _uiState.update { it.copy(cartItems = currentList) }
    }

    fun removeFromCart(productId: Long) {
        SoundEffectHelper.playCartRemove()
        _uiState.update { state ->
            state.copy(cartItems = state.cartItems.filterNot { it.product.productId == productId })
        }
    }

    fun clearCart() {
        SoundEffectHelper.playCartRemove()
        _uiState.update {
            it.copy(
                cartItems = emptyList(),
                discount = 0L
            )
        }
    }

    fun applyDiscount(amount: Long) {
        val grossSubtotal = _uiState.value.subtotal
        val validDiscount = amount.coerceIn(0L, grossSubtotal)
        _uiState.update { it.copy(discount = validDiscount, isDiscountDialogOpen = false) }
    }

    fun overrideItemPrice(productId: Long, customPrice: Long?) {
        val currentList = _uiState.value.cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.product.productId == productId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(customPrice = customPrice)
            _uiState.update {
                it.copy(
                    cartItems = currentList,
                    isPriceOverrideDialogOpen = false,
                    itemForPriceOverride = null
                )
            }
        }
    }

    // --- Barcode Scanning ---

    fun onBarcodeScanned(barcode: String) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return

        viewModelScope.launch {
            val product = saleRepository.getProductByBarcode(cleanBarcode)
            if (product != null) {
                addToCart(product, 1)
                _uiState.update {
                    it.copy(
                        userMessage = "Ditambahkan: ${product.name}",
                        errorMessage = null,
                        isCameraScannerOpen = false
                    )
                }
            } else {
                SoundEffectHelper.playErrorAlert()
                _uiState.update {
                    it.copy(
                        errorMessage = "Barcode '$cleanBarcode' tidak ditemukan di master produk",
                        isCameraScannerOpen = false
                    )
                }
            }
        }
    }

    // --- Checkout Processing ---

    fun checkout(
        userId: Long,
        method: String,
        paidAmount: Long = 0L,
        customerName: String? = null,
        dueDate: String? = null,
        notes: String? = null
    ) {
        val currentState = _uiState.value
        if (currentState.cartItems.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Keranjang belanja masih kosong") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = saleRepository.checkout(
                userId = userId,
                method = method,
                cartItems = currentState.cartItems,
                discount = currentState.discount,
                paidAmount = paidAmount,
                customerName = customerName,
                dueDate = dueDate,
                notes = notes
            )

            result.fold(
                onSuccess = { transaction ->
                    when (transaction.method.lowercase()) {
                        "cash" -> SoundEffectHelper.playCashPaymentSuccess()
                        "debit" -> SoundEffectHelper.playDebitPaymentSuccess()
                        else -> SoundEffectHelper.playSuccessChime()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cartItems = emptyList(),
                            discount = 0L,
                            isCheckoutDialogOpen = false,
                            isSuccessDialogOpen = true,
                            lastTransaction = transaction,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    SoundEffectHelper.playErrorAlert()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Transaksi gagal diproses"
                        )
                    }
                }
            )
        }
    }

    // --- Dialog Visibility Controls ---

    fun openCheckoutDialog() {
        if (_uiState.value.cartItems.isNotEmpty()) {
            SoundEffectHelper.playCashTabSelected()
            _uiState.update { it.copy(isCheckoutDialogOpen = true) }
        }
    }

    fun dismissCheckoutDialog() {
        _uiState.update { it.copy(isCheckoutDialogOpen = false) }
    }

    fun openPriceOverrideDialog(item: CartItem) {
        _uiState.update {
            it.copy(
                isPriceOverrideDialogOpen = true,
                itemForPriceOverride = item
            )
        }
    }

    fun dismissPriceOverrideDialog() {
        _uiState.update {
            it.copy(
                isPriceOverrideDialogOpen = false,
                itemForPriceOverride = null
            )
        }
    }

    fun openDiscountDialog() {
        _uiState.update { it.copy(isDiscountDialogOpen = true) }
    }

    fun dismissDiscountDialog() {
        _uiState.update { it.copy(isDiscountDialogOpen = false) }
    }

    fun openCameraScanner() {
        _uiState.update { it.copy(isCameraScannerOpen = true) }
    }

    fun dismissCameraScanner() {
        _uiState.update { it.copy(isCameraScannerOpen = false) }
    }

    fun dismissSuccessDialog() {
        _uiState.update { it.copy(isSuccessDialogOpen = false, lastTransaction = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
