package com.tokokharisma.kharismart.ui.screens.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.CashierPerformanceSummary
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.DashboardRepository
import com.tokokharisma.kharismart.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StaffUiState(
    val staffList: List<User> = emptyList(),
    val cashierPerformances: List<CashierPerformanceSummary> = emptyList(),
    val showAddStaffDialog: Boolean = false,
    val staffToEdit: User? = null,
    val staffForPinReset: User? = null,
    val staffToDeactivate: User? = null,
    val staffToDelete: User? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class StaffViewModel(
    private val userRepository: UserRepository,
    val currentUser: User,
    private val dashboardRepository: DashboardRepository? = null
) : ViewModel() {

    private val _showAddStaffDialog = MutableStateFlow(false)
    private val _staffToEdit = MutableStateFlow<User?>(null)
    private val _staffForPinReset = MutableStateFlow<User?>(null)
    private val _staffToDeactivate = MutableStateFlow<User?>(null)
    private val _staffToDelete = MutableStateFlow<User?>(null)
    private val _successMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<StaffUiState> = combine(
        userRepository.getAllUsers(),
        _showAddStaffDialog,
        _staffToEdit,
        _staffForPinReset,
        _staffToDeactivate
    ) { users, showAdd, editUser, resetUser, deactUser ->
        StaffUiState(
            staffList = users,
            showAddStaffDialog = showAdd,
            staffToEdit = editUser,
            staffForPinReset = resetUser,
            staffToDeactivate = deactUser
        )
    }.combine(_staffToDelete) { state, deleteUser ->
        state.copy(staffToDelete = deleteUser)
    }.combine(_successMessage) { state, success ->
        state.copy(successMessage = success)
    }.combine(_errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.combine(dashboardRepository?.getCashierPerformanceSummary() ?: flowOf(emptyList())) { state, perf ->
        state.copy(cashierPerformances = perf)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StaffUiState(isLoading = true)
    )

    fun openAddStaffDialog() {
        _showAddStaffDialog.value = true
    }

    fun closeAddStaffDialog() {
        _showAddStaffDialog.value = false
    }

    fun openEditStaffDialog(user: User) {
        _staffToEdit.value = user
    }

    fun closeEditStaffDialog() {
        _staffToEdit.value = null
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

    fun confirmDeleteStaff(user: User) {
        _staffToDelete.value = user
    }

    fun dismissDeleteStaffDialog() {
        _staffToDelete.value = null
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
                _showAddStaffDialog.value = false
                _successMessage.value = "Staf '${it.name}' (${it.role.uppercase()}) berhasil ditambahkan"
            }.onFailure { e ->
                _showAddStaffDialog.value = false
                _errorMessage.value = e.message ?: "Gagal menambahkan staf"
            }
        }
    }

    fun updateStaff(userId: Long, name: String, username: String, role: String, photo: String? = null) {
        viewModelScope.launch {
            val result = userRepository.updateStaff(
                userId = userId,
                name = name.trim(),
                username = username.trim().lowercase(),
                role = role,
                photo = photo
            )
            result.onSuccess {
                _staffToEdit.value = null
                _successMessage.value = "Data staf '${it.name}' berhasil diperbarui"
            }.onFailure { e ->
                _staffToEdit.value = null
                _errorMessage.value = e.message ?: "Gagal memperbarui data staf"
            }
        }
    }

    fun resetStaffPin(userId: Long, newPin: String) {
        viewModelScope.launch {
            val result = userRepository.updatePin(userId, newPin)
            result.onSuccess {
                _staffForPinReset.value = null
                _successMessage.value = "PIN staf berhasil diubah"
            }.onFailure { e ->
                _staffForPinReset.value = null
                _errorMessage.value = e.message ?: "Gagal memperbarui PIN"
            }
        }
    }

    fun deactivateStaff(userId: Long) {
        viewModelScope.launch {
            val result = userRepository.deactivateUser(userId)
            result.onSuccess {
                _staffToDeactivate.value = null
                _successMessage.value = "Akun staf berhasil dinonaktifkan"
            }.onFailure { e ->
                _staffToDeactivate.value = null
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

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}
