package com.tokokharisma.kharismart.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.UserRepository
import com.tokokharisma.kharismart.utils.backup.BackupRestoreManager
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsViewModel(
    private val userRepository: UserRepository,
    private val preferencesHelper: StorePreferencesHelper,
    val currentUser: User
) : ViewModel() {

    private val _showAddStaffDialog = MutableStateFlow(false)
    private val _staffForPinReset = MutableStateFlow<User?>(null)
    private val _staffToDeactivate = MutableStateFlow<User?>(null)
    private val _staffToDelete = MutableStateFlow<User?>(null)
    private val _isBackingUp = MutableStateFlow(false)
    private val _isRestoring = MutableStateFlow(false)
    private val _backupFileReady = MutableStateFlow<File?>(null)
    private val _showFactoryResetDialog = MutableStateFlow(false)
    private val _isFactoryResetting = MutableStateFlow(false)
    private val _resetTargetToConfirm = MutableStateFlow<ResetTarget?>(null)
    private val _isResettingModule = MutableStateFlow(false)
    private val _successMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesHelper.storeName,
        preferencesHelper.storeAddress,
        preferencesHelper.receiptFooter,
        preferencesHelper.monthlyRevenueTarget,
        userRepository.getAllUsers()
    ) { name, addr, footer, target, users ->
        SettingsUiState(
            storeName = name,
            storeAddress = addr,
            receiptFooter = footer,
            monthlyRevenueTarget = target,
            staffList = users
        )
    }.combine(preferencesHelper.fontScale) { state, scale ->
        state.copy(fontScale = scale)
    }.combine(preferencesHelper.soundEffectsEnabled) { state, soundEnabled ->
        state.copy(soundEffectsEnabled = soundEnabled)
    }.combine(preferencesHelper.darkModeOption) { state, darkMode ->
        state.copy(darkModeOption = darkMode)
    }.combine(_showAddStaffDialog) { state, showAdd ->
        state.copy(showAddStaffDialog = showAdd)
    }.combine(_staffForPinReset) { state, resetUser ->
        state.copy(staffForPinReset = resetUser)
    }.combine(_staffToDeactivate) { state, deactUser ->
        state.copy(staffToDeactivate = deactUser)
    }.combine(_staffToDelete) { state, deleteUser ->
        state.copy(staffToDelete = deleteUser)
    }.combine(_isBackingUp) { state, backingUp ->
        state.copy(isBackingUp = backingUp)
    }.combine(_isRestoring) { state, restoring ->
        state.copy(isRestoring = restoring)
    }.combine(_backupFileReady) { state, file ->
        state.copy(backupFileReady = file)
    }.combine(_showFactoryResetDialog) { state, showReset ->
        state.copy(showFactoryResetDialog = showReset)
    }.combine(_isFactoryResetting) { state, resetting ->
        state.copy(isFactoryResetting = resetting)
    }.combine(_resetTargetToConfirm) { state, target ->
        state.copy(resetTargetToConfirm = target)
    }.combine(_isResettingModule) { state, resettingModule ->
        state.copy(isResettingModule = resettingModule)
    }.combine(_successMessage) { state, success ->
        state.copy(successMessage = success)
    }.combine(_errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState(isLoading = true)
    )

    fun saveStoreSettings(name: String, address: String, footer: String, target: Long) {
        viewModelScope.launch {
            try {
                if (name.isNotBlank()) preferencesHelper.setStoreName(name)
                if (address.isNotBlank()) preferencesHelper.setStoreAddress(address)
                if (footer.isNotBlank()) preferencesHelper.setReceiptFooter(footer)
                if (target >= 0) preferencesHelper.setMonthlyRevenueTarget(target)
                _successMessage.value = "Pengaturan toko berhasil disimpan"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal menyimpan pengaturan toko"
            }
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            try {
                preferencesHelper.setFontScale(scale)
                _successMessage.value = "Ukuran huruf aplikasi berhasil diubah"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal mengubah ukuran huruf"
            }
        }
    }

    fun openAddStaffDialog() {
        _showAddStaffDialog.value = true
    }

    fun closeAddStaffDialog() {
        _showAddStaffDialog.value = false
    }

    fun openResetPinDialog(user: User) {
        _staffForPinReset.value = user
    }

    fun closeResetPinDialog() {
        _staffForPinReset.value = null
    }

    fun openDeactivateDialog(user: User) {
        _staffToDeactivate.value = user
    }

    fun closeDeactivateDialog() {
        _staffToDeactivate.value = null
    }

    fun addStaff(name: String, username: String, pin: String, role: String, photo: String? = null) {
        viewModelScope.launch {
            val result = userRepository.createStaff(
                name = name.trim(),
                username = username.trim().lowercase(),
                pin = pin.trim(),
                role = role,
                photo = photo
            )
            result.onSuccess {
                _successMessage.value = "Staf '${it.name}' (${it.role.uppercase()}) berhasil ditambahkan"
                _showAddStaffDialog.value = false
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal menambahkan staf"
            }
        }
    }

    fun resetStaffPin(userId: Long, newPin: String) {
        viewModelScope.launch {
            val result = userRepository.updatePin(userId, newPin)
            result.onSuccess {
                _successMessage.value = "PIN staf berhasil diubah"
                _staffForPinReset.value = null
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal memperbarui PIN"
            }
        }
    }

    fun deactivateStaff(userId: Long) {
        viewModelScope.launch {
            val result = userRepository.deactivateUser(userId)
            result.onSuccess {
                _successMessage.value = "Akun staf berhasil dinonaktifkan"
                _staffToDeactivate.value = null
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal menonaktifkan akun"
            }
        }
    }

    fun activateStaff(userId: Long) {
        viewModelScope.launch {
            val result = userRepository.activateUser(userId)
            result.onSuccess {
                _successMessage.value = "Akun staf berhasil diaktifkan kembali"
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal mengaktifkan akun"
            }
        }
    }

    fun confirmDeleteStaff(user: User) {
        _staffToDelete.value = user
    }

    fun dismissDeleteStaffDialog() {
        _staffToDelete.value = null
    }

    fun deleteStaff(userId: Long) {
        viewModelScope.launch {
            val result = userRepository.deleteStaff(userId)
            _staffToDelete.value = null
            result.onSuccess {
                _successMessage.value = "Data staf berhasil dihapus dari sistem"
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Gagal menghapus staf"
            }
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                preferencesHelper.setSoundEffectsEnabled(enabled)
                com.tokokharisma.kharismart.utils.audio.SoundEffectHelper.isEnabled = enabled
                _successMessage.value = if (enabled) "Efek suara kasir diaktifkan" else "Efek suara kasir dinonaktifkan"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal mengubah pengaturan efek suara"
            }
        }
    }

    fun setDarkModeOption(option: String) {
        viewModelScope.launch {
            try {
                preferencesHelper.setDarkModeOption(option)
                val msg = when (option.uppercase()) {
                    "DARK" -> "Tampilan diubah ke Mode Gelap"
                    "LIGHT" -> "Tampilan diubah ke Mode Terang"
                    else -> "Tampilan mengikuti tema sistem perangkat"
                }
                _successMessage.value = msg
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal mengubah preferensi tema tampilan"
            }
        }
    }

    fun openResetConfirmDialog(target: ResetTarget) {
        _resetTargetToConfirm.value = target
    }

    fun closeResetConfirmDialog() {
        _resetTargetToConfirm.value = null
    }

    fun openFactoryResetDialog() {
        _resetTargetToConfirm.value = ResetTarget.FACTORY_RESET
    }

    fun closeFactoryResetDialog() {
        _resetTargetToConfirm.value = null
    }

    fun performSelectiveReset(
        target: ResetTarget,
        context: Context,
        database: KharismartDatabase,
        onFactoryResetCompleted: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isResettingModule.value = true
            _isFactoryResetting.value = (target == ResetTarget.FACTORY_RESET)
            try {
                when (target) {
                    ResetTarget.TRANSACTIONS -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                // Putuskan relasi FK agar catatan piutang pelanggan tetap aman tanpa error RESTRICT
                                db.execSQL("UPDATE debts SET transaction_id = NULL WHERE transaction_id IS NOT NULL")
                                db.execSQL("DELETE FROM transaction_items")
                                db.execSQL("DELETE FROM transactions")
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name IN ('transaction_items', 'transactions')")
                                } catch (_: Exception) {}
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh riwayat transaksi penjualan berhasil direset bersih"
                    }
                    ResetTarget.PRODUCTS -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                db.execSQL("DELETE FROM transaction_items")
                                db.execSQL("DELETE FROM restock_plan_items")
                                db.execSQL("DELETE FROM restock_plans")
                                db.execSQL("DELETE FROM stock_movements")
                                db.execSQL("DELETE FROM products")
                                db.execSQL("DELETE FROM categories")
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name IN ('transaction_items', 'restock_plan_items', 'restock_plans', 'stock_movements', 'products', 'categories')")
                                } catch (_: Exception) {}
                            }
                            val photosDir = ImageStorageHelper.getPhotosDirectory(context)
                            if (photosDir.exists()) {
                                photosDir.deleteRecursively()
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh data master produk, kategori, stok, dan rencana restock berhasil direset bersih"
                    }
                    ResetTarget.FINANCES -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                db.execSQL("DELETE FROM finance")
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name = 'finance'")
                                } catch (_: Exception) {}
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh catatan kas & keuangan toko berhasil direset bersih"
                    }
                    ResetTarget.DEBTS -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                db.execSQL("DELETE FROM debt_payments")
                                db.execSQL("DELETE FROM debts")
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name IN ('debt_payments', 'debts')")
                                } catch (_: Exception) {}
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh catatan hutang & piutang pelanggan berhasil direset bersih"
                    }
                    ResetTarget.BOOK_CLOSINGS -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                db.execSQL("DELETE FROM book_closings")
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name = 'book_closings'")
                                } catch (_: Exception) {}
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh riwayat tutup buku harian berhasil direset bersih"
                    }
                    ResetTarget.STAFF -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                val adminId = db.query(
                                    "SELECT user_id FROM users WHERE role = ? ORDER BY user_id ASC LIMIT 1",
                                    arrayOf(Role.ADMIN)
                                ).use { cursor ->
                                    if (cursor.moveToFirst()) cursor.getLong(0) else null
                                } ?: throw IllegalStateException("Akun Admin tidak ditemukan")
                                // Alihkan riwayat transaksi kasir ke Admin agar hapus akun staf tidak melanggar FK RESTRICT
                                db.execSQL(
                                    "UPDATE transactions SET user_id = ? WHERE user_id IN (SELECT user_id FROM users WHERE role != ?)",
                                    arrayOf<Any>(adminId, Role.ADMIN)
                                )
                                db.execSQL("DELETE FROM users WHERE role != ?", arrayOf(Role.ADMIN))
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        _successMessage.value = "Seluruh akun staf kasir berhasil direset (Akun Admin tetap aman)"
                    }
                    ResetTarget.STORE_PREFERENCES -> {
                        preferencesHelper.setStoreName("TOKO KHARISMA")
                        preferencesHelper.setStoreAddress("Jl. Raya Kharisma • POS Kharismart")
                        preferencesHelper.setReceiptFooter("Terima kasih atas kunjungan Anda")
                        preferencesHelper.setMonthlyRevenueTarget(10_000_000L)
                        _successMessage.value = "Pengaturan profil toko berhasil dikembalikan ke default"
                    }
                    ResetTarget.FACTORY_RESET -> {
                        withContext(Dispatchers.IO) {
                            database.runInTransaction {
                                val db = database.openHelper.writableDatabase
                                db.execSQL("DELETE FROM transaction_items")
                                db.execSQL("DELETE FROM debt_payments")
                                db.execSQL("DELETE FROM debts")
                                db.execSQL("DELETE FROM transactions")
                                db.execSQL("DELETE FROM restock_plan_items")
                                db.execSQL("DELETE FROM restock_plans")
                                db.execSQL("DELETE FROM stock_movements")
                                db.execSQL("DELETE FROM products")
                                db.execSQL("DELETE FROM categories")
                                db.execSQL("DELETE FROM finance")
                                db.execSQL("DELETE FROM book_closings")
                                db.execSQL("DELETE FROM users WHERE role != ?", arrayOf(Role.ADMIN))
                                db.execSQL("UPDATE users SET status = 1 WHERE role = ?", arrayOf(Role.ADMIN))
                                try {
                                    db.execSQL("DELETE FROM sqlite_sequence WHERE name IN ('transaction_items', 'transactions', 'debt_payments', 'debts', 'restock_plan_items', 'restock_plans', 'stock_movements', 'products', 'categories', 'finance', 'book_closings')")
                                } catch (_: Exception) {}
                            }
                            try {
                                database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                            } catch (_: Exception) {}
                        }
                        val photosDir = ImageStorageHelper.getPhotosDirectory(context)
                        if (photosDir.exists()) {
                            photosDir.deleteRecursively()
                        }
                        preferencesHelper.clearAllPreferences()
                        try {
                            context.cacheDir.deleteRecursively()
                        } catch (_: Exception) {}
                        _successMessage.value = "Aplikasi berhasil direset ke setelan awal pabrik"
                        _resetTargetToConfirm.value = null
                        _isResettingModule.value = false
                        _isFactoryResetting.value = false
                        onFactoryResetCompleted?.invoke()
                        return@launch
                    }
                }
                _isResettingModule.value = false
                _isFactoryResetting.value = false
                _resetTargetToConfirm.value = null
            } catch (e: Exception) {
                _isResettingModule.value = false
                _isFactoryResetting.value = false
                _errorMessage.value = "Gagal mereset data: ${e.message}"
            }
        }
    }

    fun performFactoryReset(context: Context, database: KharismartDatabase, onResetCompleted: () -> Unit) {
        performSelectiveReset(ResetTarget.FACTORY_RESET, context, database, onResetCompleted)
    }

    fun createBackup(context: Context, database: KharismartDatabase) {
        viewModelScope.launch {
            _isBackingUp.value = true
            val result = BackupRestoreManager.createBackupZip(context, database)
            _isBackingUp.value = false
            result.onSuccess { zipFile ->
                _backupFileReady.value = zipFile
                _successMessage.value = "Backup berhasil dibuat: ${zipFile.name}"
            }.onFailure { e ->
                _errorMessage.value = "Gagal membuat backup: ${e.message}"
            }
        }
    }

    fun restoreBackup(context: Context, database: KharismartDatabase, sourceUri: Uri) {
        viewModelScope.launch {
            _isRestoring.value = true
            val result = BackupRestoreManager.restoreFromZipUri(context, database, sourceUri)
            _isRestoring.value = false
            result.onSuccess {
                _successMessage.value = "Pemulihan database & foto produk berhasil! Silakan buka kembali aplikasi."
            }.onFailure { e ->
                _errorMessage.value = "Gagal memulihkan backup: ${e.message}"
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
        _backupFileReady.value = null
    }
}
