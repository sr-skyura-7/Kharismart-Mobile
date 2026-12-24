package com.tokokharisma.kharismart.ui.screens.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.ProductUnit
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

    private fun totalBaseQtyInCart(
        items: List<CartItem>,
        productId: Long,
        excludingCartKey: String? = null
    ): Int = items.filter { it.product.productId == productId && it.cartKey != excludingCartKey }.sumOf { it.baseQuantity }

    fun addToCart(product: Product, quantity: Int = 1, unit: ProductUnit? = null) {
        if (product.stock <= 0) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(userMessage = "Stok '${product.name}' sudah habis") }
            return
        }

        val conversion = unit?.conversionQty?.coerceAtLeast(1) ?: 1
        val targetKey = "${product.productId}:${unit?.unitId ?: 0L}"
        val currentList = _uiState.value.cartItems.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.cartKey == targetKey }
        val otherBaseUsed = totalBaseQtyInCart(currentList, product.productId, excludingCartKey = targetKey)

        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            val newQty = existing.quantity + quantity
            if (otherBaseUsed + (newQty * conversion) > product.stock) {
                SoundEffectHelper.playErrorAlert()
                _uiState.update { it.copy(userMessage = "Maksimal stok tercapai untuk '${product.name}' (${product.stock} ${product.baseUnit})") }
                return
            }
            currentList[existingIndex] = existing.copy(quantity = newQty)
        } else {
            val requiredBase = otherBaseUsed + (quantity * conversion)
            if (requiredBase > product.stock) {
                val maxCanAdd = ((product.stock - otherBaseUsed) / conversion).coerceAtLeast(0)
                if (maxCanAdd <= 0) {
                    SoundEffectHelper.playErrorAlert()
                    _uiState.update { it.copy(userMessage = "Stok '${product.name}' tidak cukup untuk 1 ${unit?.unitName ?: product.baseUnit} ($conversion ${product.baseUnit})") }
                    return
                }
                currentList.add(CartItem(product = product, quantity = maxCanAdd, selectedUnit = unit))
            } else {
                currentList.add(CartItem(product = product, quantity = quantity, selectedUnit = unit))
            }
        }

        SoundEffectHelper.playBeep()
        _uiState.update { it.copy(cartItems = currentList) }
    }

    fun updateQuantityByKey(cartKey: String, delta: Int) {
        val currentList = _uiState.value.cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.cartKey == cartKey }
        if (index < 0) return

        val item = currentList[index]
        val newQty = item.quantity + delta
        val otherBaseUsed = totalBaseQtyInCart(currentList, item.product.productId, excludingCartKey = cartKey)

        if (newQty <= 0) {
            currentList.removeAt(index)
            SoundEffectHelper.playCartRemove()
        } else if (otherBaseUsed + (newQty * item.conversionQty) > item.product.stock) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(userMessage = "Stok maksimal '${item.product.name}' adalah ${item.product.stock} ${item.product.baseUnit}") }
            return
        } else {
            currentList[index] = item.copy(quantity = newQty)
            if (delta > 0) SoundEffectHelper.playQuantityIncrease() else SoundEffectHelper.playQuantityDecrease()
        }

        _uiState.update { it.copy(cartItems = currentList) }
    }

    fun switchCartItemUnit(cartKey: String, newUnit: ProductUnit?) {
        val currentList = _uiState.value.cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.cartKey == cartKey }
        if (index < 0) return

        val item = currentList[index]
        val newKey = "${item.product.productId}:${newUnit?.unitId ?: 0L}"
        if (newKey == cartKey) return

        val newConversion = newUnit?.conversionQty?.coerceAtLeast(1) ?: 1
        val otherBaseUsed = totalBaseQtyInCart(currentList, item.product.productId, excludingCartKey = cartKey)
        if (otherBaseUsed + (item.quantity * newConversion) > item.product.stock) {
            val maxQty = ((item.product.stock - otherBaseUsed) / newConversion).coerceAtLeast(0)
            if (maxQty <= 0) {
                SoundEffectHelper.playErrorAlert()
                _uiState.update { it.copy(userMessage = "Stok '${item.product.name}' tidak mencukupi untuk satuan ${newUnit?.unitName ?: item.product.baseUnit}") }
                return
            }
            currentList[index] = item.copy(selectedUnit = newUnit, quantity = maxQty, customPrice = null)
        } else {
            val existingSameUnitIdx = currentList.indexOfFirst { it.cartKey == newKey }
            if (existingSameUnitIdx >= 0) {
                val target = currentList[existingSameUnitIdx]
                currentList[existingSameUnitIdx] = target.copy(quantity = target.quantity + item.quantity)
                currentList.removeAt(index)
            } else {
                currentList[index] = item.copy(selectedUnit = newUnit, customPrice = null)
            }
        }

        SoundEffectHelper.playQuantityIncrease()
        _uiState.update { it.copy(cartItems = currentList) }
    }

    fun updateQuantity(productId: Long, delta: Int) {
        val item = _uiState.value.cartItems.firstOrNull { it.product.productId == productId } ?: return
        updateQuantityByKey(item.cartKey, delta)
    }

    fun removeFromCartByKey(cartKey: String) {
        SoundEffectHelper.playCartRemove()
        _uiState.update { state -> state.copy(cartItems = state.cartItems.filterNot { it.cartKey == cartKey }) }
    }

    fun removeFromCart(productId: Long) {
        val item = _uiState.value.cartItems.firstOrNull { it.product.productId == productId } ?: return
        removeFromCartByKey(item.cartKey)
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

    fun overrideItemPriceByKey(cartKey: String, customPrice: Long?) {
        val currentList = _uiState.value.cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.cartKey == cartKey }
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

    fun overrideItemPrice(productId: Long, customPrice: Long?) {
        val item = _uiState.value.cartItems.firstOrNull { it.product.productId == productId } ?: return
        overrideItemPriceByKey(item.cartKey, customPrice)
    }

    // --- Barcode Scanning ---

    fun onBarcodeScanned(barcode: String) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return

        viewModelScope.launch {
            val match = saleRepository.getProductAndUnitByBarcode(cleanBarcode)
            if (match != null) {
                val (product, unit) = match
                addToCart(product, 1, unit)
                val unitLabel = if (unit != null) " (${unit.unitName})" else ""
                _uiState.update {
                    it.copy(
                        userMessage = "Ditambahkan: ${product.name}$unitLabel",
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
