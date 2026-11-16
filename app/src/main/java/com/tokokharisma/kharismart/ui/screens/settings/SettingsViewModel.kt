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

    fun addStaff(name: String, username: String, pin: String, role: String) {
        viewModelScope.launch {
            val result = userRepository.createStaff(
                name = name.trim(),
                username = username.trim().lowercase(),
                pin = pin.trim(),
                role = role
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

    fun openFactoryResetDialog() {
        _showFactoryResetDialog.value = true
    }

    fun closeFactoryResetDialog() {
        _showFactoryResetDialog.value = false
    }

    fun performFactoryReset(context: Context, database: KharismartDatabase, onResetCompleted: () -> Unit) {
        viewModelScope.launch {
            _isFactoryResetting.value = true
            try {
                // 1. Clear operational tables while preserving Admin account(s)
                withContext(Dispatchers.IO) {
                    database.runInTransaction {
                        val db = database.openHelper.writableDatabase
                        db.execSQL("DELETE FROM transaction_items")
                        db.execSQL("DELETE FROM transactions")
                        db.execSQL("DELETE FROM debt_payments")
                        db.execSQL("DELETE FROM debts")
                        db.execSQL("DELETE FROM stock_movements")
                        db.execSQL("DELETE FROM products")
                        db.execSQL("DELETE FROM categories")
                        db.execSQL("DELETE FROM finance")
                        // Preserve Admin user account(s), remove staff/cashier accounts
                        db.execSQL("DELETE FROM users WHERE role != '${Role.ADMIN}'")
                        db.execSQL("UPDATE users SET status = 1 WHERE role = '${Role.ADMIN}'")
                        try {
                            db.execSQL("DELETE FROM sqlite_sequence WHERE name IN ('transaction_items', 'transactions', 'debt_payments', 'debts', 'stock_movements', 'products', 'categories', 'finance')")
                        } catch (_: Exception) {}
                    }
                    try {
                        database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
                    } catch (_: Exception) {}
                }

                // 2. Delete product photos directory
                val photosDir = ImageStorageHelper.getPhotosDirectory(context)
                if (photosDir.exists()) {
                    photosDir.deleteRecursively()
                }

                // 3. Clear all Store Preferences (reset store name, target, etc.)
                preferencesHelper.clearAllPreferences()

                // 4. Clear cache directory (temp export and backup zips)
                try {
                    context.cacheDir.deleteRecursively()
                } catch (_: Exception) {}

                _isFactoryResetting.value = false
                _showFactoryResetDialog.value = false
                _successMessage.value = "Aplikasi berhasil direset ke setelan awal pabrik"

                onResetCompleted()
            } catch (e: Exception) {
                _isFactoryResetting.value = false
                _errorMessage.value = "Gagal mereset aplikasi: ${e.message}"
            }
        }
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
