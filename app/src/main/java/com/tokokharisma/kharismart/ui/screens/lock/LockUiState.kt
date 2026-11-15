package com.tokokharisma.kharismart.ui.screens.lock

import com.tokokharisma.kharismart.domain.model.User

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
