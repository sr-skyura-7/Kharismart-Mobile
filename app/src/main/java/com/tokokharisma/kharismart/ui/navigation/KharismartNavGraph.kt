package com.tokokharisma.kharismart.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tokokharisma.kharismart.KharismartApp
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.AccessDeniedScreen
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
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
import com.tokokharisma.kharismart.ui.screens.menu.StoreMenuScreen
import com.tokokharisma.kharismart.ui.screens.pos.PosScreen
import com.tokokharisma.kharismart.ui.screens.pos.PosViewModel
import com.tokokharisma.kharismart.ui.screens.settings.SettingsScreen
import com.tokokharisma.kharismart.ui.screens.settings.SettingsViewModel
import com.tokokharisma.kharismart.ui.screens.staff.StaffManagementScreen
import com.tokokharisma.kharismart.ui.screens.staff.StaffViewModel

@Composable
fun KharismartNavGraph(
    lockViewModel: LockViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as KharismartApp
    var currentUser by remember { mutableStateOf<User?>(null) }

    fun navigateToMainTab(route: String) {
        if (navController.currentDestination?.route != route) {
            navController.navigate(route) {
                popUpTo(Screen.Dashboard.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = remember {
        setOf(
            Screen.Dashboard.route,
            Screen.Inventory.route,
            Screen.Pos.route,
            Screen.Finance.route,
            Screen.History.route
        )
    }
    val showBottomBar = currentRoute in bottomBarRoutes

    val posViewModel: PosViewModel = viewModel {
        PosViewModel(
            saleRepository = app.saleRepository,
            inventoryRepository = app.inventoryRepository
        )
    }
    val posUiState by posViewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 200)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 220, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 180))
            ) {
                KharismartBottomBar(
                    currentRoute = currentRoute ?: Screen.Dashboard.route,
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    cartBadgeCount = posUiState.totalItemsCount
                )
            }
        }
    ) { innerPadding ->
        val bottomBarPadding by animateDpAsState(
            targetValue = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            label = "bottomBarPaddingAnim"
        )

        NavHost(
            navController = navController,
            startDestination = Screen.Lock.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomBarPadding),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { (it * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 150))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { (-it * 0.06f).toInt() },
                    animationSpec = tween(durationMillis = 160, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 140))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { (-it * 0.06f).toInt() },
                    animationSpec = tween(durationMillis = 180, easing = LinearOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 150))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { (it * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 160, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 140))
            }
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

        composable(
            route = Screen.Dashboard.route,
            exitTransition = {
                if (targetState.destination.route == Screen.StoreMenu.route) {
                    slideOutHorizontally(
                        targetOffsetX = { (it * 0.12f).toInt() },
                        animationSpec = tween(durationMillis = 260, easing = FastOutLinearInEasing)
                    ) + fadeOut(animationSpec = tween(durationMillis = 180))
                } else null
            },
            popEnterTransition = {
                if (initialState.destination.route == Screen.StoreMenu.route) {
                    slideInHorizontally(
                        initialOffsetX = { (it * 0.12f).toInt() },
                        animationSpec = tween(durationMillis = 260, easing = LinearOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(durationMillis = 180))
                } else null
            }
        ) {
            currentUser?.let { user ->
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(app.dashboardRepository)
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    currentUser = user,
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateToStaffManagement = {
                        navController.navigate(Screen.StaffManagement.route)
                    },
                    onNavigateToStoreMenu = {
                        navController.navigate(Screen.StoreMenu.route)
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

        composable(
            route = Screen.StoreMenu.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 200))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(durationMillis = 240, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 180))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 200))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(durationMillis = 240, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 180))
            }
        ) {
            currentUser?.let { user ->
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(app.dashboardRepository)
                }
                val dashboardUiState by dashboardViewModel.uiState.collectAsState()
                StoreMenuScreen(
                    currentUser = user,
                    overview = dashboardUiState.overview,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) },
                    onNavigateToStaffManagement = { navController.navigate(Screen.StaffManagement.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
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
            if (currentUser?.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Buku Kas & Keuangan Toko",
                    onBack = { navigateToMainTab(Screen.Dashboard.route) },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val financeViewModel: FinanceViewModel = viewModel {
                    FinanceViewModel(app.financeRepository)
                }
                FinanceScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
                )
            }
        }

        composable(Screen.Pos.route) {
            currentUser?.let { user ->
                PosScreen(
                    viewModel = posViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
                )
            }
        }

        composable(Screen.Inventory.route) {
            val inventoryViewModel: InventoryViewModel = viewModel {
                InventoryViewModel(app.inventoryRepository)
            }
            InventoryScreen(
                viewModel = inventoryViewModel,
                currentUser = currentUser,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddProduct = { navController.navigate(Screen.AddProduct.route) },
                onNavigateToEditProduct = { productId ->
                    navController.navigate(Screen.EditProduct.createRoute(productId))
                },
                onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
            )
        }

        composable(Screen.AddProduct.route) {
            if (currentUser?.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Tambah Produk Inventaris",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val addEditViewModel: AddEditProductViewModel = viewModel {
                    AddEditProductViewModel(app.inventoryRepository, productId = null)
                }
                AddEditProductScreen(
                    viewModel = addEditViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            if (currentUser?.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Edit Produk Inventaris",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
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
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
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
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) }
                )
            }
        }

        composable(Screen.StaffManagement.route) {
            currentUser?.let { user ->
                if (user.role != Role.ADMIN) {
                    AccessDeniedScreen(
                        featureTitle = "Pengelolaan Staf & Kasir",
                        onBack = { navController.popBackStack() },
                        onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                    )
                } else {
                    val staffViewModel: StaffViewModel = viewModel {
                        StaffViewModel(
                            userRepository = app.userRepository,
                            currentUser = user
                        )
                    }
                    StaffManagementScreen(
                        viewModel = staffViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }

        composable(Screen.Settings.route) {
            currentUser?.let { user ->
                if (user.role != Role.ADMIN) {
                    AccessDeniedScreen(
                        featureTitle = "Pengaturan Toko",
                        onBack = { navController.popBackStack() },
                        onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                    )
                } else {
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
}
}
