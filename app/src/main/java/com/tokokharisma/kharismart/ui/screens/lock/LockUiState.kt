package com.tokokharisma.kharismart.ui.screens.lock

import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.navigation.Screen

enum class FastMenuTarget(
    val label: String,
    val shortLabel: String,
    val description: String,
    val route: String,
    val adminOnly: Boolean
) {
    POS(
        label = "Kasir Cepat (POS)",
        shortLabel = "Kasir Cepat",
        description = "Buka langsung layar kasir & scanner untuk melayani antrian tanpa PIN",
        route = Screen.Pos.route,
        adminOnly = false
    ),
    INVENTORY(
        label = "Cek Stok Barang",
        shortLabel = "Cek Stok",
        description = "Cek katalog & sisa stok barang toko seketika tanpa PIN",
        route = Screen.Inventory.route,
        adminOnly = false
    ),
    DEBT_LEDGER(
        label = "Buku Piutang",
        shortLabel = "Piutang",
        description = "Pencatatan nota piutang & pembayaran bon tempo pelanggan tanpa PIN",
        route = Screen.DebtLedger.route,
        adminOnly = false
    ),
    HISTORY(
        label = "Riwayat Kasir Hari Ini",
        shortLabel = "Riwayat",
        description = "Lihat riwayat nota transaksi hari ini tanpa PIN",
        route = Screen.History.route,
        adminOnly = false
    ),
    DASHBOARD(
        label = "Dashboard Toko",
        shortLabel = "Dashboard",
        description = "Ringkasan finansial, laba bersih, & target omzet (Khusus Admin 🔒)",
        route = Screen.Dashboard.route,
        adminOnly = true
    )
}

data class LockUiState(
    val isLoading: Boolean = true,
    val isFirstRun: Boolean = false,

    // Initial Setup state (if isFirstRun == true)
    val setupAdminName: String = "Pemilik Toko",
    val setupAdminUsername: String = "admin",
    val setupRecoveryCode: String = "",
    val setupPin: String = "",
    val setupPinConfirm: String = "",
    val setupStep: SetupStep = SetupStep.ENTER_DETAILS,

    // Normal Lock Screen state
    val activeUsers: List<User> = emptyList(),
    val selectedUser: User? = null,
    val enteredPin: String = "",
    val failedAttempts: Int = 0,
    val isLockedOut: Boolean = false,
    val lockoutSecondsRemaining: Int = 0,
    val errorMessage: String? = null,
    val isPinError: Boolean = false,
    val authenticatedUser: User? = null,

    // BRImo-style Fast Menu & Bottom Sheet state
    val selectedFastMenu: FastMenuTarget = FastMenuTarget.POS,
    val showPinSheet: Boolean = false,
    val pinTargetRoute: String = Screen.Dashboard.route,
    val isFastMenuTarget: Boolean = false,
    val fastMenuNotice: String? = null,

    // Recovery Dialog state
    val showRecoveryDialog: Boolean = false,
    val recoveryCodeInput: String = "",
    val recoveryNewPin: String = "",
    val recoveryErrorMessage: String? = null,
    val recoverySuccessMessage: String? = null
)

enum class SetupStep {
    ENTER_DETAILS,
    ENTER_PIN,
    CONFIRM_PIN,
    SHOW_RECOVERY_CODE
}
