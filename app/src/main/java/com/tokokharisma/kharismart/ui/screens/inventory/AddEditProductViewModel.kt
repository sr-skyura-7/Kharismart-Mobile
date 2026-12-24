package com.tokokharisma.kharismart.ui.screens.inventory

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.ProductPriceTier
import com.tokokharisma.kharismart.domain.model.ProductUnit
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.SecureRandom

data class EditableProductUnit(
    val id: Long = System.nanoTime(),
    val unitName: String = "",
    val conversionQty: String = "",
    val sellingPrice: String = "",
    val barcode: String = ""
)

data class EditablePriceTier(
    val id: Long = System.nanoTime(),
    val minQty: String = "",
    val unitPrice: String = ""
)

data class AddEditProductUiState(
    val productId: Long? = null,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,

    val name: String = "",
    val barcode: String = "",
    val categoryId: Long? = null,
    val price: String = "",
    val costPrice: String = "",
    val initialStock: String = "0",
    val minStock: String = "5",
    val baseUnit: String = "pcs",
    val trackExpiry: Boolean = false,
    val initialExpiryDate: String = "",
    val photoFileName: String? = null,

    val editableUnits: List<EditableProductUnit> = emptyList(),
    val editablePriceTiers: List<EditablePriceTier> = emptyList(),

    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null
)

class AddEditProductViewModel(
    private val inventoryRepository: InventoryRepository,
    private val productId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditProductUiState(productId = productId, isEditMode = productId != null))
    val uiState: StateFlow<AddEditProductUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        if (productId != null) {
            loadExistingProduct(productId)
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            inventoryRepository.getCategories().collect { list ->
                _uiState.update { current ->
                    current.copy(
                        categories = list,
                        categoryId = current.categoryId ?: list.firstOrNull()?.categoryId
                    )
                }
            }
        }
    }

    private fun loadExistingProduct(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val product = inventoryRepository.getProductById(id)
            if (product != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        name = product.name,
                        barcode = product.barcode ?: "",
                        categoryId = product.categoryId,
                        price = product.price.toString(),
                        costPrice = product.costPrice.toString(),
                        initialStock = product.stock.toString(),
                        minStock = product.minStock.toString(),
                        baseUnit = product.baseUnit,
                        trackExpiry = product.trackExpiry,
                        photoFileName = product.photo,
                        editableUnits = product.units.mapIndexed { idx, u ->
                            EditableProductUnit(
                                id = idx + 1L,
                                unitName = u.unitName,
                                conversionQty = u.conversionQty.toString(),
                                sellingPrice = u.sellingPrice.toString(),
                                barcode = u.barcode ?: ""
                            )
                        },
                        editablePriceTiers = product.priceTiers.mapIndexed { idx, t ->
                            EditablePriceTier(
                                id = idx + 1L,
                                minQty = t.minQty.toString(),
                                unitPrice = t.unitPrice.toString()
                            )
                        }
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Produk tidak ditemukan") }
            }
        }
    }

    fun onNameChanged(name: String) = _uiState.update { it.copy(name = name, errorMessage = null) }
    fun onBarcodeChanged(barcode: String) = _uiState.update { it.copy(barcode = barcode, errorMessage = null) }
    fun onCategorySelected(categoryId: Long) = _uiState.update { it.copy(categoryId = categoryId, errorMessage = null) }
    fun onBaseUnitChanged(unit: String) = _uiState.update { it.copy(baseUnit = unit, errorMessage = null) }
    fun onTrackExpiryChanged(enabled: Boolean) = _uiState.update { it.copy(trackExpiry = enabled, errorMessage = null) }
    fun onInitialExpiryDateChanged(date: String) = _uiState.update { it.copy(initialExpiryDate = date, errorMessage = null) }

    fun addCategoriesFromTemplate(names: List<String>) {
        viewModelScope.launch {
            inventoryRepository.addCategories(names).onSuccess { count ->
                if (count > 0) KharismartNotificationManager.showSuccess("$count kategori dari template berhasil ditambahkan")
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Gagal menambahkan template kategori") }
            }
        }
    }

    fun onPriceChanged(price: String) = _uiState.update { it.copy(price = price.filter { it.isDigit() }, errorMessage = null) }
    fun onCostPriceChanged(costPrice: String) = _uiState.update { it.copy(costPrice = costPrice.filter { it.isDigit() }, errorMessage = null) }
    fun onInitialStockChanged(stock: String) = _uiState.update { it.copy(initialStock = stock.filter { it.isDigit() }, errorMessage = null) }
    fun onMinStockChanged(minStock: String) = _uiState.update { it.copy(minStock = minStock.filter { it.isDigit() }, errorMessage = null) }

    fun addEditableUnit() {
        _uiState.update { it.copy(editableUnits = it.editableUnits + EditableProductUnit(), errorMessage = null) }
    }

    fun removeEditableUnit(id: Long) {
        _uiState.update { it.copy(editableUnits = it.editableUnits.filterNot { u -> u.id == id }, errorMessage = null) }
    }

    fun updateEditableUnit(
        id: Long,
        unitName: String? = null,
        conversionQty: String? = null,
        sellingPrice: String? = null,
        barcode: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                editableUnits = state.editableUnits.map { u ->
                    if (u.id != id) u else u.copy(
                        unitName = unitName ?: u.unitName,
                        conversionQty = conversionQty?.filter { it.isDigit() } ?: u.conversionQty,
                        sellingPrice = sellingPrice?.filter { it.isDigit() } ?: u.sellingPrice,
                        barcode = barcode ?: u.barcode
                    )
                },
                errorMessage = null
            )
        }
    }

    fun addEditablePriceTier() {
        _uiState.update { it.copy(editablePriceTiers = it.editablePriceTiers + EditablePriceTier(), errorMessage = null) }
    }

    fun removeEditablePriceTier(id: Long) {
        _uiState.update { it.copy(editablePriceTiers = it.editablePriceTiers.filterNot { t -> t.id == id }, errorMessage = null) }
    }

    fun updateEditablePriceTier(id: Long, minQty: String? = null, unitPrice: String? = null) {
        _uiState.update { state ->
            state.copy(
                editablePriceTiers = state.editablePriceTiers.map { t ->
                    if (t.id != id) t else t.copy(
                        minQty = minQty?.filter { it.isDigit() } ?: t.minQty,
                        unitPrice = unitPrice?.filter { it.isDigit() } ?: t.unitPrice
                    )
                },
                errorMessage = null
            )
        }
    }

    fun generateRandomBarcode() {
        val random = SecureRandom()
        val num = (10000000..99999999).random()
        _uiState.update { it.copy(barcode = "KHM$num", errorMessage = null) }
    }

    fun onImageSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            val fileName = ImageStorageHelper.saveImageFromUri(context, uri)
            if (fileName != null) _uiState.update { it.copy(photoFileName = fileName, errorMessage = null) }
            else _uiState.update { it.copy(errorMessage = "Gagal memproses gambar") }
        }
    }

    fun removePhoto(context: Context) {
        _uiState.value.photoFileName?.let { currentFile ->
            ImageStorageHelper.deletePhoto(context, currentFile)
            _uiState.update { it.copy(photoFileName = null) }
        }
    }

    fun saveProduct() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama produk wajib diisi") }
            return
        }
        val categoryId = state.categoryId
        if (categoryId == null) {
            _uiState.update { it.copy(errorMessage = "Pilih kategori produk") }
            return
        }
        val price = state.price.toLongOrNull() ?: 0L
        val costPrice = state.costPrice.toLongOrNull() ?: 0L
        val minStock = state.minStock.toIntOrNull() ?: 5
        if (price < 0 || costPrice < 0) {
            _uiState.update { it.copy(errorMessage = "Harga tidak boleh negatif") }
            return
        }

        val parsedUnits = mutableListOf<ProductUnit>()
        for (u in state.editableUnits) {
            if (u.unitName.isBlank() && u.conversionQty.isBlank() && u.sellingPrice.isBlank()) continue
            val conv = u.conversionQty.toIntOrNull() ?: 0
            val sell = u.sellingPrice.toLongOrNull() ?: -1L
            if (u.unitName.isBlank() || conv <= 1 || sell < 0L) {
                _uiState.update { it.copy(errorMessage = "Lengkapi satuan tambahan (nama wajib, isi > 1, harga valid)") }
                return
            }
            parsedUnits.add(ProductUnit(unitName = u.unitName.trim(), conversionQty = conv, sellingPrice = sell, barcode = u.barcode.trim().ifBlank { null }))
        }

        val parsedTiers = mutableListOf<ProductPriceTier>()
        for (t in state.editablePriceTiers) {
            if (t.minQty.isBlank() && t.unitPrice.isBlank()) continue
            val mq = t.minQty.toIntOrNull() ?: 0
            val up = t.unitPrice.toLongOrNull() ?: -1L
            if (mq <= 1 || up < 0L) {
                _uiState.update { it.copy(errorMessage = "Lengkapi harga grosir (min qty > 1, harga valid)") }
                return
            }
            parsedTiers.add(ProductPriceTier(minQty = mq, unitPrice = up))
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val cleanBaseUnit = state.baseUnit.trim().ifBlank { "pcs" }
            if (state.isEditMode && state.productId != null) {
                inventoryRepository.updateProduct(
                    productId = state.productId,
                    name = state.name,
                    barcode = state.barcode.ifBlank { null },
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    minStock = minStock,
                    photo = state.photoFileName,
                    baseUnit = cleanBaseUnit,
                    trackExpiry = state.trackExpiry,
                    units = parsedUnits,
                    priceTiers = parsedTiers
                ).onSuccess {
                    KharismartNotificationManager.showSuccess("Produk '${state.name}' berhasil diperbarui")
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memperbarui produk") }
                }
            } else {
                inventoryRepository.addProduct(
                    name = state.name,
                    barcode = state.barcode.ifBlank { null },
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    initialStock = state.initialStock.toIntOrNull() ?: 0,
                    minStock = minStock,
                    photo = state.photoFileName,
                    baseUnit = cleanBaseUnit,
                    trackExpiry = state.trackExpiry,
                    initialExpiryDate = if (state.trackExpiry) state.initialExpiryDate.trim().ifBlank { null } else null,
                    units = parsedUnits,
                    priceTiers = parsedTiers
                ).onSuccess {
                    KharismartNotificationManager.showSuccess("Produk '${state.name}' berhasil ditambahkan")
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal menambah produk") }
                }
            }
        }
    }
}
