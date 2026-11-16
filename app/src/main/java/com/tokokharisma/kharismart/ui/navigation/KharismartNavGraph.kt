package com.tokokharisma.kharismart.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tokokharisma.kharismart.KharismartApp
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.screens.dashboard.DashboardScreen
import com.tokokharisma.kharismart.ui.screens.dashboard.DashboardViewModel
import com.tokokharisma.kharismart.ui.screens.debts.DebtLedgerScreen
import com.tokokharisma.kharismart.ui.screens.debts.DebtViewModel
import com.tokokharisma.kharismart.ui.screens.finance.FinanceScreen
import com.tokokharisma.kharismart.ui.screens.finance.FinanceViewModel
import com.tokokharisma.kharismart.ui.screens.history.HistoryScreen
import com.tokokharisma.kharismart.ui.screens.history.HistoryViewModel
import com.tokokharisma.kharismart.ui.screens.home.MainPlaceholderScreen
import com.tokokharisma.kharismart.ui.screens.inventory.AddEditProductScreen
import com.tokokharisma.kharismart.ui.screens.inventory.AddEditProductViewModel
import com.tokokharisma.kharismart.ui.screens.inventory.InventoryScreen
import com.tokokharisma.kharismart.ui.screens.inventory.InventoryViewModel
import com.tokokharisma.kharismart.ui.screens.lock.LockScreen
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel
import com.tokokharisma.kharismart.ui.screens.pos.PosScreen
import com.tokokharisma.kharismart.ui.screens.pos.PosViewModel
import com.tokokharisma.kharismart.ui.screens.settings.SettingsScreen
import com.tokokharisma.kharismart.ui.screens.settings.SettingsViewModel

@Composable
fun KharismartNavGraph(
    lockViewModel: LockViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as KharismartApp
    var currentUser by remember { mutableStateOf<User?>(null) }

    NavHost(
        navController = navController,
        startDestination = Screen.Lock.route,
        modifier = modifier
    ) {
        composable(Screen.Lock.route) {
            LockScreen(
                viewModel = lockViewModel,
                onLoginSuccess = { user ->
                    currentUser = user
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Lock.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            currentUser?.let { user ->
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(app.dashboardRepository)
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    currentUser = user,
                    onNavigateToPos = {
                        navController.navigate(Screen.Pos.route)
                    },
                    onNavigateToFinance = {
                        navController.navigate(Screen.Finance.route)
                    },
                    onNavigateToInventory = {
                        navController.navigate(Screen.Inventory.route)
                    },
                    onNavigateToDebtLedger = {
                        navController.navigate(Screen.DebtLedger.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onLockApp = {
                        lockViewModel.clearAuthenticatedUser()
                        currentUser = null
                        navController.navigate(Screen.Lock.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.Finance.route) {
            val financeViewModel: FinanceViewModel = viewModel {
                FinanceViewModel(app.financeRepository)
            }
            FinanceScreen(
                viewModel = financeViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Pos.route) {
            currentUser?.let { user ->
                val posViewModel: PosViewModel = viewModel {
                    PosViewModel(
                        saleRepository = app.saleRepository,
                        inventoryRepository = app.inventoryRepository
                    )
                }
                PosScreen(
                    viewModel = posViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Inventory.route) {
            val inventoryViewModel: InventoryViewModel = viewModel {
                InventoryViewModel(app.inventoryRepository)
            }
            InventoryScreen(
                viewModel = inventoryViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddProduct = { navController.navigate(Screen.AddProduct.route) },
                onNavigateToEditProduct = { productId ->
                    navController.navigate(Screen.EditProduct.createRoute(productId))
                }
            )
        }

        composable(Screen.AddProduct.route) {
            val addEditViewModel: AddEditProductViewModel = viewModel {
                AddEditProductViewModel(app.inventoryRepository, productId = null)
            }
            AddEditProductScreen(
                viewModel = addEditViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val addEditViewModel: AddEditProductViewModel = viewModel(
                key = "edit_product_$productId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AddEditProductViewModel(app.inventoryRepository, productId = productId) as T
                    }
                }
            )
            val inventoryViewModel: InventoryViewModel = viewModel {
                InventoryViewModel(app.inventoryRepository)
            }
            AddEditProductScreen(
                viewModel = addEditViewModel,
                onNavigateBack = { navController.popBackStack() },
                onDeleteProduct = { id ->
                    inventoryViewModel.deleteOrDeactivateProduct(id) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Screen.DebtLedger.route) {
            currentUser?.let { user ->
                val debtViewModel: DebtViewModel = viewModel {
                    DebtViewModel(app.debtRepository)
                }
                DebtLedgerScreen(
                    viewModel = debtViewModel,
                    saleRepository = app.saleRepository,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.History.route) {
            currentUser?.let { user ->
                val historyViewModel: HistoryViewModel = viewModel {
                    HistoryViewModel(
                        saleRepository = app.saleRepository,
                        currentUser = user
                    )
                }
                HistoryScreen(
                    viewModel = historyViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Settings.route) {
            currentUser?.let { user ->
                val settingsViewModel: SettingsViewModel = viewModel {
                    SettingsViewModel(
                        userRepository = app.userRepository,
                        preferencesHelper = app.preferencesHelper,
                        currentUser = user
                    )
                }
                SettingsScreen(
                    viewModel = settingsViewModel,
                    database = app.database,
                    saleRepository = app.saleRepository,
                    financeRepository = app.financeRepository,
                    debtRepository = app.debtRepository,
                    onNavigateBack = { navController.popBackStack() },
                    onFactoryResetCompleted = {
                        currentUser = null
                        lockViewModel.checkInitialStatus()
                        navController.navigate(Screen.Lock.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
