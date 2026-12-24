package com.tokokharisma.kharismart.ui.screens.inventory

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.SecureRandom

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
    val photoFileName: String? = null,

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
                        photoFileName = product.photo
                    )
                }
            } else {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Produk tidak ditemukan")
                }
            }
        }
    }

    fun onNameChanged(name: String) = _uiState.update { it.copy(name = name, errorMessage = null) }
    fun onBarcodeChanged(barcode: String) = _uiState.update { it.copy(barcode = barcode, errorMessage = null) }
    fun onCategorySelected(categoryId: Long) = _uiState.update { it.copy(categoryId = categoryId, errorMessage = null) }

    fun addCategoriesFromTemplate(names: List<String>) {
        viewModelScope.launch {
            val result = inventoryRepository.addCategories(names)
            result.onSuccess { count ->
                if (count > 0) {
                    KharismartNotificationManager.showSuccess("$count kategori dari template berhasil ditambahkan")
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Gagal menambahkan template kategori") }
            }
        }
    }
    fun onPriceChanged(price: String) = _uiState.update { it.copy(price = price.filter { it.isDigit() }, errorMessage = null) }
    fun onCostPriceChanged(costPrice: String) = _uiState.update { it.copy(costPrice = costPrice.filter { it.isDigit() }, errorMessage = null) }
    fun onInitialStockChanged(stock: String) = _uiState.update { it.copy(initialStock = stock.filter { it.isDigit() }, errorMessage = null) }
    fun onMinStockChanged(minStock: String) = _uiState.update { it.copy(minStock = minStock.filter { it.isDigit() }, errorMessage = null) }

    fun generateRandomBarcode() {
        val random = SecureRandom()
        val num = (10000000..99999999).random()
        _uiState.update { it.copy(barcode = "KHM$num", errorMessage = null) }
    }

    fun onImageSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            val fileName = ImageStorageHelper.saveImageFromUri(context, uri)
            if (fileName != null) {
                _uiState.update { it.copy(photoFileName = fileName, errorMessage = null) }
            } else {
                _uiState.update { it.copy(errorMessage = "Gagal memproses gambar") }
            }
        }
    }

    fun removePhoto(context: Context) {
        val currentFile = _uiState.value.photoFileName
        if (currentFile != null) {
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

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            if (state.isEditMode && state.productId != null) {
                val result = inventoryRepository.updateProduct(
                    productId = state.productId,
                    name = state.name,
                    barcode = state.barcode.ifBlank { null },
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    minStock = minStock,
                    photo = state.photoFileName
                )
                result.onSuccess {
                    KharismartNotificationManager.showSuccess("Produk '${state.name}' berhasil diperbarui")
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memperbarui produk") }
                }
            } else {
                val initialStock = state.initialStock.toIntOrNull() ?: 0
                val result = inventoryRepository.addProduct(
                    name = state.name,
                    barcode = state.barcode.ifBlank { null },
                    categoryId = categoryId,
                    price = price,
                    costPrice = costPrice,
                    initialStock = initialStock,
                    minStock = minStock,
                    photo = state.photoFileName
                )
                result.onSuccess {
                    KharismartNotificationManager.showSuccess("Produk '${state.name}' berhasil ditambahkan")
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal menambah produk") }
                }
            }
        }
    }
}
