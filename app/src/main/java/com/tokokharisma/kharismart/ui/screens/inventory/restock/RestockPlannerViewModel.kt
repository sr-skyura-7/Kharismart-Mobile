package com.tokokharisma.kharismart.ui.screens.inventory.restock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.RestockPlan
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.domain.repository.RestockRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RestockPlannerViewModel(
    private val restockRepository: RestockRepository,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RestockPlannerUiState())
    val uiState: StateFlow<RestockPlannerUiState> = _uiState.asStateFlow()

    private var allProductsCache: List<Product> = emptyList()

    init {
        // Buat atau muat rencana draf aktif saat layar dibuka
        viewModelScope.launch {
            restockRepository.getOrCreateActiveDraftPlan()
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal memuat rencana restok: ${err.message}", isLoading = false) }
                }
        }

        // Amati draf aktif
        viewModelScope.launch {
            restockRepository.getActiveDraftPlan().collect { plan ->
                _uiState.update { it.copy(activePlan = plan, isLoading = false) }
            }
        }

        // Amati analisis kategori berdasarkan plan id aktif
        observeCategoryAnalysis()

        // Amati saldo kas toko riil
        viewModelScope.launch {
            restockRepository.getAvailableCash().collect { cash ->
                _uiState.update { it.copy(availableCash = cash) }
            }
        }

        // Amati katalog produk untuk pencarian dan penghitungan stok menipis
        viewModelScope.launch {
            inventoryRepository.getActiveProducts().collect { products ->
                allProductsCache = products
                val lowCount = products.count { it.stock <= it.minStock }
                _uiState.update {
                    it.copy(
                        lowStockCount = lowCount,
                        candidateProducts = if (it.candidateProducts.isEmpty()) products.take(20) else it.candidateProducts
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCategoryAnalysis() {
        viewModelScope.launch {
            _uiState
                .map { it.activePlan?.planId }
                .distinctUntilChanged()
                .flatMapLatest { planId ->
                    if (planId != null) {
                        restockRepository.getCategoryAnalysis(planId)
                    } else {
                        flowOf(emptyList())
                    }
                }
                .collect { analysisList ->
                    _uiState.update { it.copy(categoryAnalysis = analysisList) }
                }
        }
    }

    fun searchCandidateProducts(query: String) {
        val q = query.trim().lowercase()
        val filtered = if (q.isBlank()) {
            allProductsCache.take(20)
        } else {
            allProductsCache.filter {
                it.name.lowercase().contains(q) || (it.barcode != null && it.barcode.contains(q))
            }.take(30)
        }
        _uiState.update { it.copy(candidateProducts = filtered) }
    }

    fun openAddProductDialog() {
        searchCandidateProducts("")
        _uiState.update { it.copy(showAddProductDialog = true) }
    }

    fun closeAddProductDialog() {
        _uiState.update { it.copy(showAddProductDialog = false) }
    }

    fun addProduct(productId: Long, qty: Int = 1) {
        val planId = _uiState.value.activePlan?.planId ?: return
        viewModelScope.launch {
            restockRepository.addProductToPlan(planId, productId, qty)
                .onSuccess {
                    // Notifikasi penambahan ditangani secara dinamis dan elegan oleh banner di dalam AddProductToPlanDialog,
                    // mencegah duplikasi popup mengambang di background screen yang tertutup oleh dialog.
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal menambah produk: ${err.message}") }
                }
        }
    }

    fun autoPopulateLowStock() {
        val planId = _uiState.value.activePlan?.planId ?: return
        val hasLowStock = _uiState.value.lowStockCount > 0
        viewModelScope.launch {
            restockRepository.autoPopulateLowStock(planId)
                .onSuccess { count ->
                    val msg = when {
                        count > 0 -> "Berhasil menambahkan $count produk stok menipis ke daftar restok!"
                        !hasLowStock -> "Tidak ada produk dengan stok menipis saat ini."
                        else -> "Semua produk berstatus stok menipis sudah ada di daftar rencana."
                    }
                    _uiState.update { it.copy(message = msg) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal memuat barang menipis: ${err.message}") }
                }
        }
    }

    fun updateItem(itemId: Long, quantity: Int, costPrice: Long, notes: String? = null) {
        viewModelScope.launch {
            restockRepository.updatePlanItem(itemId, quantity, costPrice, notes)
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal memperbarui item: ${err.message}") }
                }
        }
    }

    fun removeItem(itemId: Long) {
        viewModelScope.launch {
            restockRepository.removePlanItem(itemId)
                .onSuccess {
                    _uiState.update { it.copy(message = "Item dihapus dari rencana restok") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal menghapus item: ${err.message}") }
                }
        }
    }

    fun clearAllItems() {
        val planId = _uiState.value.activePlan?.planId ?: return
        viewModelScope.launch {
            restockRepository.clearAllPlanItems(planId)
                .onSuccess {
                    _uiState.update { it.copy(message = "Daftar rencana restok telah dikosongkan") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal mengosongkan: ${err.message}") }
                }
        }
    }

    fun openBudgetDialog() {
        _uiState.update { it.copy(showBudgetDialog = true) }
    }

    fun closeBudgetDialog() {
        _uiState.update { it.copy(showBudgetDialog = false) }
    }

    fun setBudgetLimit(budget: Long?) {
        val planId = _uiState.value.activePlan?.planId ?: return
        viewModelScope.launch {
            restockRepository.updatePlanBudgetLimit(planId, budget)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showBudgetDialog = false,
                            message = "Plafon anggaran restok berhasil diperbarui"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = "Gagal memperbarui anggaran: ${err.message}") }
                }
        }
    }

    fun openConfirmCompleteDialog() {
        val plan = _uiState.value.activePlan
        if (plan == null || plan.items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Daftar restok masih kosong. Tambahkan barang terlebih dahulu.") }
            return
        }
        _uiState.update { it.copy(showConfirmCompleteDialog = true) }
    }

    fun closeConfirmCompleteDialog() {
        _uiState.update { it.copy(showConfirmCompleteDialog = false) }
    }

    fun completeRestock() {
        val planId = _uiState.value.activePlan?.planId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showConfirmCompleteDialog = false) }
            restockRepository.completeRestockPlan(planId)
                .onSuccess {
                    // Buat draf baru untuk rencana belanja berikutnya
                    restockRepository.getOrCreateActiveDraftPlan()
                    SoundEffectHelper.playRestockSuccess()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Alhamdulillah! Restok berhasil diselesaikan, stok bertambah & riwayat tercatat."
                        )
                    }
                }
                .onFailure { err ->
                    SoundEffectHelper.playErrorAlert()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Gagal menyelesaikan restok: ${err.message}"
                        )
                    }
                }
        }
    }

    fun openExportDialog() {
        val plan = _uiState.value.activePlan
        if (plan == null || plan.items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Daftar rencana masih kosong.") }
            return
        }

        val sb = StringBuilder()
        sb.append("📋 *DAFTAR PESANAN RESTOK - TOKO KHARISMA*\n")
        sb.append("Tanggal: ${plan.createdAt.toFormattedDate()}\n")
        sb.append("------------------------------------\n")

        val grouped = plan.items.groupBy { it.categoryName }
        var counter = 1
        for ((category, items) in grouped) {
            sb.append("\n📁 *Kategori: $category*\n")
            for (item in items) {
                sb.append("${counter++}. ${item.productName}\n")
                sb.append("   • Jumlah: ${item.quantityPlanned} Unit\n")
                sb.append("   • Est. Modal: ${item.costPrice.toRupiah()} / unit\n")
                sb.append("   • Subtotal: ${item.subtotal.toRupiah()}\n")
            }
        }

        sb.append("\n------------------------------------\n")
        sb.append("📦 Total Item: ${plan.itemCount} macam (${plan.totalQuantity} unit)\n")
        sb.append("💰 Estimasi Total Biaya: ${plan.totalCost.toRupiah()}\n")
        if (plan.budgetLimit != null && plan.budgetLimit > 0) {
            sb.append("🎯 Plafon Anggaran: ${plan.budgetLimit.toRupiah()}\n")
        }
        sb.append("------------------------------------\n")
        sb.append("Mohon dicek ketersediaannya. Terima kasih! 🙏")

        _uiState.update {
            it.copy(
                showExportDialog = true,
                exportShareText = sb.toString()
            )
        }
    }

    fun closeExportDialog() {
        _uiState.update { it.copy(showExportDialog = false) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}
