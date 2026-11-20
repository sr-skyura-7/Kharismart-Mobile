package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.UserRepository
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel
import com.tokokharisma.kharismart.utils.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LockViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeUserRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeUserRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when repository has no users, isFirstRun is true`() = runTest {
        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isFirstRun)
        assertTrue(viewModel.uiState.value.setupRecoveryCode.startsWith("KHARISMA-"))
    }

    @Test
    fun `entering correct PIN logs in user successfully`() = runTest {
        val adminPin = "123456"
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin(adminPin),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isFirstRun)
        assertEquals(adminUser, viewModel.uiState.value.selectedUser)

        // Enter 6 digits
        for (ch in adminPin) {
            viewModel.onDigitEntered(ch.toString())
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.authenticatedUser)
        assertEquals(adminUser.userId, viewModel.uiState.value.authenticatedUser?.userId)
        assertEquals(0, viewModel.uiState.value.failedAttempts)
        assertFalse(viewModel.uiState.value.isLockedOut)
    }

    @Test
    fun `entering incorrect PIN increments failed attempts`() = runTest {
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin("123456"),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Enter wrong 6 digits
        "999999".forEach { viewModel.onDigitEntered(it.toString()) }
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.authenticatedUser)
        assertEquals(1, viewModel.uiState.value.failedAttempts)
        assertTrue(viewModel.uiState.value.isPinError)
        assertFalse(viewModel.uiState.value.isLockedOut)
    }

    @Test
    fun `5 consecutive failed attempts activates 30 second lockout`() = runTest {
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin("123456"),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Enter wrong PIN 4 times
        repeat(4) {
            "000000".forEach { viewModel.onDigitEntered(it.toString()) }
            testDispatcher.scheduler.runCurrent()
        }
        assertEquals(4, viewModel.uiState.value.failedAttempts)
        assertFalse(viewModel.uiState.value.isLockedOut)

        // 5th wrong attempt triggers lockout
        "000000".forEach { viewModel.onDigitEntered(it.toString()) }
        testDispatcher.scheduler.runCurrent()

        assertTrue(viewModel.uiState.value.isLockedOut)
        assertEquals(30, viewModel.uiState.value.lockoutSecondsRemaining)

        // Cannot enter more digits while locked out
        viewModel.onDigitEntered("1")
        assertEquals("", viewModel.uiState.value.enteredPin)

        // Advance 10 seconds into lockout
        testDispatcher.scheduler.advanceTimeBy(10_000)
        testDispatcher.scheduler.runCurrent()
        assertTrue(viewModel.uiState.value.isLockedOut)
        assertEquals(20, viewModel.uiState.value.lockoutSecondsRemaining)

        // Advance remaining 21 seconds to complete lockout
        testDispatcher.scheduler.advanceTimeBy(21_000)
        testDispatcher.scheduler.runCurrent()
        assertFalse(viewModel.uiState.value.isLockedOut)
        assertEquals(0, viewModel.uiState.value.failedAttempts)
    }

    @Test
    fun `adding new staff updates active users and allows cashier login`() = runTest {
        val adminPin = "123456"
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin(adminPin),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.activeUsers.size)

        // Admin adds staff in background (like in Settings)
        val cashierPin = "654321"
        fakeRepository.createStaff("Siti", "siti", cashierPin, Role.CASHIER)
        viewModel.clearAuthenticatedUser()
        testDispatcher.scheduler.advanceUntilIdle()

        // Active users now contains both Admin and Siti!
        assertEquals(2, viewModel.uiState.value.activeUsers.size)
        val cashierUser = viewModel.uiState.value.activeUsers.find { it.role == Role.CASHIER }
        assertNotNull(cashierUser)

        // Multiple users exist, selectedUser should be null until chosen
        assertNull(viewModel.uiState.value.selectedUser)

        // Attempting to enter digit without selecting profile should fail
        viewModel.onDigitEntered("6")
        assertEquals("", viewModel.uiState.value.enteredPin)
        assertEquals("Pilih profil pengguna terlebih dahulu", viewModel.uiState.value.errorMessage)

        // Select cashier and login with cashier PIN
        viewModel.selectUser(cashierUser!!)
        for (ch in cashierPin) {
            viewModel.onDigitEntered(ch.toString())
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(cashierUser.userId, viewModel.uiState.value.authenticatedUser?.userId)
    }

    @Test
    fun `entering another user PIN while a user is selected fails and does not switch user`() = runTest {
        val adminPin = "111111"
        val cashierPin = "222222"
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin(adminPin),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)
        fakeRepository.createStaff("Kasir", "kasir", cashierPin, Role.CASHIER)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Explicitly select Admin
        viewModel.selectUser(adminUser)
        assertEquals(adminUser, viewModel.uiState.value.selectedUser)

        // Enter cashier's PIN instead
        for (ch in cashierPin) {
            viewModel.onDigitEntered(ch.toString())
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Should NOT log in as cashier (authenticatedUser must be null, error shown)
        assertNull(viewModel.uiState.value.authenticatedUser)
        assertTrue(viewModel.uiState.value.isPinError)
        assertEquals(1, viewModel.uiState.value.failedAttempts)
    }

    @Test
    fun `cashier user defaults to POS fast menu and is restricted from selecting Admin-only Dashboard`() = runTest {
        val cashierUser = User(
            userId = 2,
            username = "kasir",
            name = "Siti",
            pinHash = PasswordHasher.hashPin("123456"),
            role = Role.CASHIER
        )
        fakeRepository.users.add(cashierUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectUser(cashierUser)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.POS, viewModel.uiState.value.selectedFastMenu)

        // Cashier tries to select DASHBOARD (admin only)
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DASHBOARD)

        // Should be blocked: kept at POS and notice populated
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.POS, viewModel.uiState.value.selectedFastMenu)
        assertNotNull(viewModel.uiState.value.fastMenuNotice)
        assertTrue(viewModel.uiState.value.fastMenuNotice!!.contains("khusus untuk Admin"))

        // Cashier can select other non-admin targets freely
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.INVENTORY)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.INVENTORY, viewModel.uiState.value.selectedFastMenu)
        assertNull(viewModel.uiState.value.fastMenuNotice)
    }

    @Test
    fun `admin user can select any fast menu target freely`() = runTest {
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin("123456"),
            role = Role.ADMIN
        )
        fakeRepository.users.add(adminUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectUser(adminUser)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.POS, viewModel.uiState.value.selectedFastMenu)

        // Admin selects Dashboard
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DASHBOARD)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DASHBOARD, viewModel.uiState.value.selectedFastMenu)
        assertNull(viewModel.uiState.value.fastMenuNotice)

        // Admin selects Inventory
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.INVENTORY)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.INVENTORY, viewModel.uiState.value.selectedFastMenu)

        // Admin selects Debt Ledger
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DEBT_LEDGER)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DEBT_LEDGER, viewModel.uiState.value.selectedFastMenu)
    }

    @Test
    fun `switching from admin with dashboard selected to cashier resets fast menu to POS`() = runTest {
        val adminUser = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin("111111"),
            role = Role.ADMIN
        )
        val cashierUser = User(
            userId = 2,
            username = "kasir",
            name = "Siti",
            pinHash = PasswordHasher.hashPin("222222"),
            role = Role.CASHIER
        )
        fakeRepository.users.add(adminUser)
        fakeRepository.users.add(cashierUser)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Admin selects Dashboard
        viewModel.selectUser(adminUser)
        viewModel.selectFastMenu(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DASHBOARD)
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.DASHBOARD, viewModel.uiState.value.selectedFastMenu)

        // Switch to Cashier
        viewModel.selectUser(cashierUser)
        // Must safely fall back to POS
        assertEquals(com.tokokharisma.kharismart.ui.screens.lock.FastMenuTarget.POS, viewModel.uiState.value.selectedFastMenu)
    }

    @Test
    fun `openPinSheet and closePinSheet manage pin sheet state properly`() = runTest {
        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.showPinSheet)

        viewModel.openPinSheet()
        assertTrue(viewModel.uiState.value.showPinSheet)

        viewModel.closePinSheet()
        assertFalse(viewModel.uiState.value.showPinSheet)
    }

    @Test
    fun `updatePhoto updates the user photo in repository and active users list`() = runTest {
        val user = User(
            userId = 1,
            username = "admin",
            name = "Owner",
            pinHash = PasswordHasher.hashPin("123456"),
            role = Role.ADMIN,
            photo = null
        )
        fakeRepository.users.add(user)

        val viewModel = LockViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.activeUsers.size)
        assertNull(viewModel.uiState.value.selectedUser?.photo)

        fakeRepository.updatePhoto(1L, "new_profile_photo.jpg")
        testDispatcher.scheduler.advanceUntilIdle()

        val updatedUser = fakeRepository.getUserById(1L)
        assertEquals("new_profile_photo.jpg", updatedUser?.photo)
    }
}

class FakeUserRepository : UserRepository {
    val users = mutableListOf<User>()
    private val activeUsersFlow = MutableStateFlow<List<User>>(emptyList())

    override suspend fun hasUsers(): Boolean = users.isNotEmpty()

    override fun getActiveUsers(): Flow<List<User>> {
        activeUsersFlow.value = users.filter { it.status == 1 }
        return activeUsersFlow
    }

    override suspend fun getUserById(userId: Long): User? = users.find { it.userId == userId }

    override suspend fun getUserByUsername(username: String): User? = users.find { it.username == username }

    override suspend fun verifyPin(userId: Long, pin: String): Boolean {
        val user = getUserById(userId) ?: return false
        return PasswordHasher.verifyPin(pin, user.pinHash)
    }

    override suspend fun findUserByPin(pin: String): User? {
        return users.find { PasswordHasher.verifyPin(pin, it.pinHash) }
    }

    override suspend fun createInitialAdmin(
        name: String,
        username: String,
        pin: String,
        recoveryCode: String
    ): Result<User> {
        val user = User(
            userId = (users.size + 1).toLong(),
            username = username,
            name = name,
            pinHash = PasswordHasher.hashPin(pin),
            role = Role.ADMIN,
            status = 1,
            recoveryHash = PasswordHasher.hashRecoveryCode(recoveryCode)
        )
        users.add(user)
        activeUsersFlow.value = users
        return Result.success(user)
    }

    override suspend fun createStaff(
        name: String,
        username: String,
        pin: String,
        role: String,
        photo: String?
    ): Result<User> {
        val user = User(
            userId = (users.size + 1).toLong(),
            username = username,
            name = name,
            pinHash = PasswordHasher.hashPin(pin),
            role = role,
            status = 1,
            photo = photo
        )
        users.add(user)
        activeUsersFlow.value = users
        return Result.success(user)
    }

    override suspend fun updateStaff(
        userId: Long,
        name: String,
        username: String,
        role: String,
        photo: String?
    ): Result<User> {
        val user = getUserById(userId) ?: return Result.failure(Exception("User not found"))
        val idx = users.indexOf(user)
        val updated = user.copy(name = name, username = username, role = role, photo = photo ?: user.photo)
        users[idx] = updated
        activeUsersFlow.value = users.filter { it.status == 1 }
        return Result.success(updated)
    }

    override suspend fun updatePhoto(userId: Long, photo: String?): Result<Unit> {
        val user = getUserById(userId) ?: return Result.failure(Exception("User not found"))
        val idx = users.indexOf(user)
        val updated = user.copy(photo = photo)
        users[idx] = updated
        activeUsersFlow.value = users.filter { it.status == 1 }
        return Result.success(Unit)
    }

    override suspend fun resetAdminPinWithRecovery(recoveryCode: String, newPin: String): Result<Unit> {
        val admin = users.find { it.role == Role.ADMIN } ?: return Result.failure(Exception("Not found"))
        if (!PasswordHasher.verifyRecoveryCode(recoveryCode, admin.recoveryHash ?: "")) {
            return Result.failure(Exception("Invalid recovery code"))
        }
        val idx = users.indexOf(admin)
        users[idx] = admin.copy(pinHash = PasswordHasher.hashPin(newPin))
        return Result.success(Unit)
    }

    override suspend fun updatePin(userId: Long, newPin: String): Result<Unit> {
        val user = getUserById(userId) ?: return Result.failure(Exception("Not found"))
        val idx = users.indexOf(user)
        users[idx] = user.copy(pinHash = PasswordHasher.hashPin(newPin))
        return Result.success(Unit)
    }

    override suspend fun deactivateUser(userId: Long): Result<Unit> {
        val user = getUserById(userId) ?: return Result.failure(Exception("Not found"))
        val idx = users.indexOf(user)
        users[idx] = user.copy(status = 0)
        return Result.success(Unit)
    }

    override suspend fun activateUser(userId: Long): Result<Unit> {
        val user = getUserById(userId) ?: return Result.failure(Exception("Not found"))
        val idx = users.indexOf(user)
        users[idx] = user.copy(status = 1)
        return Result.success(Unit)
    }

    override suspend fun deleteStaff(userId: Long): Result<Unit> {
        val user = getUserById(userId) ?: return Result.failure(Exception("Staff not found"))
        users.remove(user)
        activeUsersFlow.value = users.filter { it.status == 1 }
        return Result.success(Unit)
    }

    override fun getAllUsers(): Flow<List<User>> {
        val allUsersFlow = MutableStateFlow<List<User>>(users)
        allUsersFlow.value = users
        return allUsersFlow
    }
}
