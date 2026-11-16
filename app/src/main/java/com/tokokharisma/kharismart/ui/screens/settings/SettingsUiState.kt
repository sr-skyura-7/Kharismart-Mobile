package com.tokokharisma.kharismart.ui.screens.settings

import com.tokokharisma.kharismart.domain.model.User
import java.io.File

data class SettingsUiState(
    val storeName: String = "TOKO KHARISMA",
    val storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
    val receiptFooter: String = "Terima kasih atas kunjungan Anda",
    val monthlyRevenueTarget: Long = 10_000_000L,
    val fontScale: Float = 1.0f,
    val staffList: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val showAddStaffDialog: Boolean = false,
    val staffForPinReset: User? = null,
    val staffToDeactivate: User? = null,
    val staffToDelete: User? = null,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val backupFileReady: File? = null,
    val showFactoryResetDialog: Boolean = false,
    val isFactoryResetting: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
