package com.tokokharisma.kharismart.ui.screens.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.UserRepository
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LockViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LockUiState())
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var usersObservationJob: Job? = null

    init {
        checkInitialStatus()
    }

    fun checkInitialStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val hasUsers = userRepository.hasUsers()
            if (!hasUsers) {
                usersObservationJob?.cancel()
                val recoveryCode = PasswordHasher.generateRecoveryCode()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isFirstRun = true,
                        setupRecoveryCode = recoveryCode,
                        selectedUser = null,
                        activeUsers = emptyList()
                    )
                }
            } else {
                _uiState.update { it.copy(isFirstRun = false) }
                startObservingUsers()
            }
        }
    }

    fun startObservingUsers() {
        usersObservationJob?.cancel()
        usersObservationJob = viewModelScope.launch {
            userRepository.getActiveUsers().collect { users ->
                _uiState.update { current ->
                    val selected = current.selectedUser?.let { prev ->
                        users.find { it.userId == prev.userId }
                    } ?: if (users.size == 1) users.firstOrNull() else null

                    current.copy(
                        isLoading = false,
                        isFirstRun = users.isEmpty(),
                        activeUsers = users,
                        selectedUser = selected
                    )
                }
            }
        }
    }

    fun updateUserPhoto(context: android.content.Context, userId: Long, uri: android.net.Uri) {
        viewModelScope.launch {
            val fileName = com.tokokharisma.kharismart.utils.media.ImageStorageHelper.saveImageFromUri(context, uri)
            if (fileName != null) {
                userRepository.updatePhoto(userId, fileName)
            }
        }
    }

    fun selectUser(user: User) {
        if (_uiState.value.isLockedOut) return
        _uiState.update { current ->
            val targetMenu = if (user.role == com.tokokharisma.kharismart.domain.model.Role.CASHIER && current.selectedFastMenu.adminOnly) {
                FastMenuTarget.POS
            } else {
                current.selectedFastMenu
            }
            current.copy(
                selectedUser = user,
                selectedFastMenu = targetMenu,
                enteredPin = "",
                errorMessage = null,
                isPinError = false,
                fastMenuNotice = null
            )
        }
    }

    fun selectFastMenu(target: FastMenuTarget) {
        val selected = _uiState.value.selectedUser
        if (selected != null && selected.role == com.tokokharisma.kharismart.domain.model.Role.CASHIER && target.adminOnly) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update {
                it.copy(
                    fastMenuNotice = "Menu '${target.label}' khusus untuk Admin. Kasir diarahkan langsung ke Kasir/POS untuk mempercepat pelayanan kasir.",
                    selectedFastMenu = FastMenuTarget.POS
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                selectedFastMenu = target,
                fastMenuNotice = null
            )
        }
    }

    fun openPinSheet(targetRoute: String = Screen.Dashboard.route, isFastMenu: Boolean = false) {
        val selected = _uiState.value.selectedUser ?: _uiState.value.activeUsers.firstOrNull()
        _uiState.update {
            it.copy(
                showPinSheet = true,
                selectedUser = selected,
                pinTargetRoute = targetRoute,
                isFastMenuTarget = isFastMenu,
                enteredPin = "",
                isPinError = false,
                errorMessage = null
            )
        }
    }

    fun closePinSheet() {
        _uiState.update {
            it.copy(
                showPinSheet = false,
                enteredPin = "",
                errorMessage = null,
                isPinError = false
            )
        }
    }

    fun clearFastMenuNotice() {
        _uiState.update { it.copy(fastMenuNotice = null) }
    }

    fun setFastMenuNotice(notice: String?) {
        _uiState.update { it.copy(fastMenuNotice = notice) }
    }

    fun onDigitEntered(digit: String) {
        val currentState = _uiState.value
        if (currentState.isLockedOut) return
        if (currentState.selectedUser == null) {
            _uiState.update {
                it.copy(
                    errorMessage = "Pilih profil pengguna terlebih dahulu",
                    isPinError = true
                )
            }
            return
        }
        if (currentState.enteredPin.length >= 6) return

        val newPin = currentState.enteredPin + digit
        _uiState.update {
            it.copy(
                enteredPin = newPin,
                isPinError = false,
                errorMessage = null
            )
        }

        // Auto submit if 6 digits entered
        if (newPin.length == 6) {
            verifyPin(newPin)
        }
    }

    fun onDeleteDigit() {
        val currentState = _uiState.value
        if (currentState.isLockedOut) return
        if (currentState.enteredPin.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    enteredPin = it.enteredPin.dropLast(1),
                    isPinError = false,
                    errorMessage = null
                )
            }
        }
    }

    fun onSubmitPin() {
        val currentState = _uiState.value
        if (currentState.selectedUser == null) {
            _uiState.update {
                it.copy(
                    errorMessage = "Pilih profil pengguna terlebih dahulu",
                    isPinError = true
                )
            }
            return
        }
        val pin = currentState.enteredPin
        if (pin.length in 4..6) {
            verifyPin(pin)
        } else {
            _uiState.update {
                it.copy(errorMessage = "PIN harus 4 sampai 6 digit")
            }
        }
    }

    private fun verifyPin(pin: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val selected = currentState.selectedUser
            if (selected == null) {
                _uiState.update {
                    it.copy(
                        enteredPin = "",
                        errorMessage = "Pilih profil pengguna terlebih dahulu",
                        isPinError = true
                    )
                }
                return@launch
            }

            val isValid = userRepository.verifyPin(selected.userId, pin)
            if (isValid) {
                // Successful login
                SoundEffectHelper.playVaultUnlock()
                _uiState.update {
                    it.copy(
                        authenticatedUser = selected,
                        failedAttempts = 0,
                        enteredPin = "",
                        isPinError = false,
                        errorMessage = null,
                        showPinSheet = false
                    )
                }
            } else {
                // Failed login
                SoundEffectHelper.playAccessDenied()
                val newFailed = currentState.failedAttempts + 1
                if (newFailed >= 5) {
                    triggerLockout()
                } else {
                    val remaining = 5 - newFailed
                    _uiState.update {
                        it.copy(
                            enteredPin = "",
                            isPinError = true,
                            failedAttempts = newFailed,
                            errorMessage = "PIN salah! Sisa percobaan: $remaining kali"
                        )
                    }
                }
            }
        }
    }

    fun triggerLockout(durationSeconds: Int = 30) {
        countdownJob?.cancel()
        _uiState.update {
            it.copy(
                enteredPin = "",
                isLockedOut = true,
                lockoutSecondsRemaining = durationSeconds,
                errorMessage = "Terlalu banyak percobaan salah. Aplikasi terkunci selama $durationSeconds detik."
            )
        }

        countdownJob = viewModelScope.launch {
            for (sec in (durationSeconds - 1) downTo 0) {
                delay(1000)
                _uiState.update {
                    it.copy(
                        lockoutSecondsRemaining = sec,
                        errorMessage = if (sec > 0) "Terlalu banyak percobaan salah. Aplikasi terkunci selama $sec detik." else null
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isLockedOut = false,
                    failedAttempts = 0,
                    errorMessage = null
                )
            }
        }
    }

    fun clearAuthenticatedUser() {
        _uiState.update {
            it.copy(
                authenticatedUser = null,
                selectedUser = null,
                enteredPin = "",
                errorMessage = null,
                isPinError = false,
                showPinSheet = false,
                isFastMenuTarget = false,
                fastMenuNotice = null
            )
        }
        startObservingUsers()
    }

    // --- First Run Setup Admin Handling ---

    fun onSetupNameChanged(name: String) {
        _uiState.update { it.copy(setupAdminName = name) }
    }

    fun onSetupUsernameChanged(username: String) {
        _uiState.update { it.copy(setupAdminUsername = username) }
    }

    fun onSetupPinDigitEntered(digit: String) {
        val current = _uiState.value
        when (current.setupStep) {
            SetupStep.ENTER_PIN -> {
                if (current.setupPin.length < 6) {
                    val updated = current.setupPin + digit
                    _uiState.update { it.copy(setupPin = updated) }
                    if (updated.length == 6) {
                        _uiState.update { it.copy(setupStep = SetupStep.CONFIRM_PIN) }
                    }
                }
            }
            SetupStep.CONFIRM_PIN -> {
                if (current.setupPinConfirm.length < 6) {
                    val updated = current.setupPinConfirm + digit
                    _uiState.update { it.copy(setupPinConfirm = updated) }
                    if (updated.length == 6) {
                        if (updated == current.setupPin) {
                            _uiState.update { it.copy(setupStep = SetupStep.SHOW_RECOVERY_CODE, errorMessage = null) }
                        } else {
                            _uiState.update {
                                it.copy(
                                    setupPinConfirm = "",
                                    errorMessage = "PIN konfirmasi tidak cocok. Coba lagi."
                                )
                            }
                        }
                    }
                }
            }
            else -> {}
        }
    }

    fun onSetupPinDelete() {
        val current = _uiState.value
        when (current.setupStep) {
            SetupStep.ENTER_PIN -> {
                if (current.setupPin.isNotEmpty()) {
                    _uiState.update { it.copy(setupPin = it.setupPin.dropLast(1)) }
                }
            }
            SetupStep.CONFIRM_PIN -> {
                if (current.setupPinConfirm.isNotEmpty()) {
                    _uiState.update { it.copy(setupPinConfirm = it.setupPinConfirm.dropLast(1)) }
                } else {
                    _uiState.update { it.copy(setupStep = SetupStep.ENTER_PIN) }
                }
            }
            else -> {}
        }
    }

    fun proceedToPinSetup() {
        val current = _uiState.value
        if (current.setupAdminName.isBlank() || current.setupAdminUsername.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama dan username toko tidak boleh kosong") }
            return
        }
        _uiState.update {
            it.copy(
                setupStep = SetupStep.ENTER_PIN,
                errorMessage = null
            )
        }
    }

    fun proceedToConfirmPin() {
        val current = _uiState.value
        if (current.setupPin.length in 4..6) {
            _uiState.update { it.copy(setupStep = SetupStep.CONFIRM_PIN, errorMessage = null) }
        } else {
            _uiState.update { it.copy(errorMessage = "PIN harus 4 sampai 6 digit") }
        }
    }

    fun proceedToShowRecoveryCode() {
        val current = _uiState.value
        if (current.setupPinConfirm == current.setupPin) {
            _uiState.update { it.copy(setupStep = SetupStep.SHOW_RECOVERY_CODE, errorMessage = null) }
        } else {
            _uiState.update {
                it.copy(
                    setupPinConfirm = "",
                    errorMessage = "PIN konfirmasi tidak cocok. Coba lagi."
                )
            }
        }
    }

    fun finishAdminSetup() {
        viewModelScope.launch {
            val state = _uiState.value
            val result = userRepository.createInitialAdmin(
                name = state.setupAdminName,
                username = state.setupAdminUsername,
                pin = state.setupPin,
                recoveryCode = state.setupRecoveryCode
            )
            result.onSuccess { adminUser ->
                _uiState.update {
                    it.copy(
                        isFirstRun = false,
                        authenticatedUser = adminUser,
                        selectedUser = adminUser,
                        activeUsers = listOf(adminUser),
                        errorMessage = null
                    )
                }
                startObservingUsers()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = "Gagal membuat admin: ${err.message}")
                }
            }
        }
    }

    // --- Recovery Dialog Handling ---

    fun openRecoveryDialog() {
        _uiState.update {
            it.copy(
                showRecoveryDialog = true,
                recoveryCodeInput = "",
                recoveryNewPin = "",
                recoveryErrorMessage = null,
                recoverySuccessMessage = null
            )
        }
    }

    fun closeRecoveryDialog() {
        _uiState.update {
            it.copy(showRecoveryDialog = false)
        }
    }

    fun onRecoveryCodeChanged(code: String) {
        _uiState.update { it.copy(recoveryCodeInput = code, recoveryErrorMessage = null) }
    }

    fun onRecoveryNewPinChanged(pin: String) {
        if (pin.length <= 6 && pin.all { it.isDigit() }) {
            _uiState.update { it.copy(recoveryNewPin = pin, recoveryErrorMessage = null) }
        }
    }

    fun submitRecovery() {
        val state = _uiState.value
        if (state.recoveryCodeInput.isBlank()) {
            _uiState.update { it.copy(recoveryErrorMessage = "Masukkan kode pemulihan") }
            return
        }
        if (state.recoveryNewPin.length !in 4..6) {
            _uiState.update { it.copy(recoveryErrorMessage = "PIN baru harus 4 sampai 6 digit angka") }
            return
        }

        viewModelScope.launch {
            val result = userRepository.resetAdminPinWithRecovery(
                recoveryCode = state.recoveryCodeInput,
                newPin = state.recoveryNewPin
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        recoverySuccessMessage = "PIN Admin berhasil direset! Silakan login dengan PIN baru.",
                        recoveryErrorMessage = null,
                        failedAttempts = 0,
                        isLockedOut = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        recoveryErrorMessage = err.message ?: "Reset PIN gagal",
                        recoverySuccessMessage = null
                    )
                }
            }
        }
    }
}
