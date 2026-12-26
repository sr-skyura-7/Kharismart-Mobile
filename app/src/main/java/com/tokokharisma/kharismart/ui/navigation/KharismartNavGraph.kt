package com.tokokharisma.kharismart.ui.navigation

import android.app.Activity
import android.os.SystemClock
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.activity.compose.BackHandler

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.tokokharisma.kharismart.ui.components.BottomBarContentHeight
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.KharismartNavigationRail
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.LocalBottomBarVisibility
import com.tokokharisma.kharismart.ui.components.computeBottomBarMetrics
import com.tokokharisma.kharismart.ui.theme.LocalDisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.LocalEffectiveFontScale
import com.tokokharisma.kharismart.ui.theme.LocalWindowWidthClass
import com.tokokharisma.kharismart.ui.screens.analytics.CategoryRevenueScreen
import com.tokokharisma.kharismart.ui.screens.analytics.CategoryRevenueViewModel
import com.tokokharisma.kharismart.ui.screens.closing.BookClosingScreen
import com.tokokharisma.kharismart.ui.screens.closing.BookClosingViewModel
import com.tokokharisma.kharismart.ui.screens.dashboard.DashboardScreen
import com.tokokharisma.kharismart.ui.screens.dashboard.DashboardViewModel
import com.tokokharisma.kharismart.ui.screens.debts.DebtLedgerScreen
import com.tokokharisma.kharismart.ui.screens.debts.DebtViewModel
import com.tokokharisma.kharismart.ui.screens.finance.FinanceScreen
import com.tokokharisma.kharismart.ui.screens.finance.FinanceViewModel
import com.tokokharisma.kharismart.ui.screens.history.HistoryScreen
import com.tokokharisma.kharismart.ui.screens.history.HistoryViewModel
import com.tokokharisma.kharismart.ui.screens.inventory.AddEditProductScreen
import com.tokokharisma.kharismart.ui.screens.inventory.AddEditProductViewModel
import com.tokokharisma.kharismart.ui.screens.inventory.InventoryScreen
import com.tokokharisma.kharismart.ui.screens.inventory.InventoryViewModel
import com.tokokharisma.kharismart.ui.screens.inventory.ProductDetailScreen
import com.tokokharisma.kharismart.ui.screens.inventory.ProductDetailViewModel
import com.tokokharisma.kharismart.ui.screens.inventory.restock.RestockPlannerScreen
import com.tokokharisma.kharismart.ui.screens.inventory.restock.RestockPlannerViewModel
import com.tokokharisma.kharismart.ui.screens.lock.LockScreen
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel
import com.tokokharisma.kharismart.ui.screens.menu.StoreMenuScreen
import com.tokokharisma.kharismart.ui.screens.pos.PosScreen
import com.tokokharisma.kharismart.ui.screens.pos.PosViewModel
import com.tokokharisma.kharismart.ui.screens.settings.SettingsScreen
import com.tokokharisma.kharismart.ui.screens.settings.SettingsViewModel
import com.tokokharisma.kharismart.ui.screens.splash.SplashScreen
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
    var isFastMenuMode by remember { mutableStateOf(false) }

    val monitoringUser = remember {
        User(
            userId = -1L,
            username = "monitoring",
            name = "Mode Monitoring",
            role = Role.CASHIER,
            pinHash = "",
            status = 1
        )
    }

    val bottomBarRoutes = remember {
        setOf(
            Screen.Dashboard.route,
            Screen.Inventory.route,
            Screen.Pos.route,
            Screen.Finance.route,
            Screen.DebtLedger.route,
            Screen.History.route
        )
    }

    fun lockAndResetApp() {
        lockViewModel.clearAuthenticatedUser()
        currentUser = null
        isFastMenuMode = false
        bottomBarRoutes.forEach { route ->
            navController.clearBackStack(route)
        }
        navController.navigate(Screen.Lock.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToMainTab(route: String) {
        if (navController.currentDestination?.route != route) {
            navController.navigate(route) {
                popUpTo(Screen.Dashboard.route) {
                    inclusive = false
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val smoothFadeRoutes = remember {
        setOf(
            Screen.Lock.route,
            Screen.DebtLedger.route,
            Screen.Settings.route,
            Screen.BookClosing.route,
            Screen.RestockPlanner.route,
            Screen.CategoryRevenue.route,
            Screen.StaffManagement.route
        )
    }

    var isBottomBarScrolledVisible by rememberSaveable { mutableStateOf(true) }
    var lastScrollEventTimeMs by remember { mutableLongStateOf(0L) }
    var suppressBottomBarHideUntilMs by remember { mutableLongStateOf(0L) }
    val bottomBarIdleShowDelayMs = 400L

    LaunchedEffect(isBottomBarScrolledVisible) {
        if (!isBottomBarScrolledVisible) {
            while (true) {
                val elapsed = SystemClock.elapsedRealtime() - lastScrollEventTimeMs
                val remaining = bottomBarIdleShowDelayMs - elapsed
                if (remaining <= 0L) {
                    isBottomBarScrolledVisible = true
                    break
                }
                delay(remaining)
            }
        }
    }

    val bottomBarNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (SystemClock.elapsedRealtime() < suppressBottomBarHideUntilMs) {
                    return Offset.Zero
                }
                val dy = consumed.y
                val dx = consumed.x
                val threshold = if (isBottomBarScrolledVisible) 8f else 2f
                if (abs(dy) > threshold && abs(dy) > abs(dx)) {
                    lastScrollEventTimeMs = SystemClock.elapsedRealtime()
                    if (isBottomBarScrolledVisible) {
                        isBottomBarScrolledVisible = false
                    }
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(currentRoute) {
        suppressBottomBarHideUntilMs = SystemClock.elapsedRealtime() + 650L
        isBottomBarScrolledVisible = true
    }

    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val windowWidthClass = LocalWindowWidthClass.current
    val useNavigationRail = windowWidthClass.useNavigationRail
    val sidebarCollapsed by app.preferencesHelper.sidebarCollapsed.collectAsState(initial = false)
    val isKeyboardVisible = WindowInsets.ime.getBottom(density) > 0
    val isLoggedInUser = currentUser != null && currentUser?.userId != -1L && !isFastMenuMode
    val showNavigationRail = useNavigationRail && isLoggedInUser && (currentRoute in bottomBarRoutes || currentRoute == Screen.Settings.route)
    val isBottomBarRoute = !useNavigationRail && isLoggedInUser && currentRoute in bottomBarRoutes
    val showBottomBar = isBottomBarRoute && isBottomBarScrolledVisible && !isKeyboardVisible

    val posViewModel: PosViewModel = viewModel {
        PosViewModel(
            saleRepository = app.saleRepository,
            inventoryRepository = app.inventoryRepository
        )
    }
    val posUiState by posViewModel.uiState.collectAsState()

    val navBarInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarMetrics = computeBottomBarMetrics(
        effectiveFontScale = LocalEffectiveFontScale.current,
        densityMode = LocalDisplayDensityMode.current
    )
    val bottomBarBaseHeight = bottomBarMetrics.contentHeight + navBarInsetBottom
    val activeBottomBarBaseHeight = if (isBottomBarRoute && !isKeyboardVisible) bottomBarBaseHeight else 0.dp

    val bottomBarProgress = animateFloatAsState(
        targetValue = if (showBottomBar) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bottomBarProgress"
    )
    val bottomBarVisibilityProvider = remember(bottomBarProgress) { { bottomBarProgress.value } }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(com.tokokharisma.kharismart.ui.theme.BackgroundWhite)
    ) {
        if (showNavigationRail && currentUser != null) {
            KharismartNavigationRail(
                currentRoute = currentRoute ?: Screen.Dashboard.route,
                currentUser = currentUser!!,
                collapsed = sidebarCollapsed,
                cartBadgeCount = posUiState.totalItemsCount,
                onToggleCollapse = {
                    coroutineScope.launch {
                        app.preferencesHelper.setSidebarCollapsed(!sidebarCollapsed)
                    }
                },
                onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                onNavigateToSettings = {
                    if (navController.currentDestination?.route != Screen.Settings.route) {
                        navController.navigate(Screen.Settings.route) { launchSingleTop = true }
                    }
                },
                onLockApp = { lockAndResetApp() }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(com.tokokharisma.kharismart.ui.theme.BackgroundWhite)
                .clipToBounds()
                .nestedScroll(bottomBarNestedScrollConnection)
        ) {
        CompositionLocalProvider(
            LocalBottomBarBaseHeight provides activeBottomBarBaseHeight,
            LocalBottomBarVisibility provides bottomBarVisibilityProvider
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                modifier = Modifier
                    .fillMaxSize()
                    .background(com.tokokharisma.kharismart.ui.theme.BackgroundWhite),
            enterTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                if ((fromRoute in bottomBarRoutes && toRoute in bottomBarRoutes) || toRoute in smoothFadeRoutes || fromRoute in smoothFadeRoutes) {
                    fadeIn(animationSpec = tween(durationMillis = 170, easing = LinearOutSlowInEasing))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            },
            exitTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                if ((fromRoute in bottomBarRoutes && toRoute in bottomBarRoutes) || toRoute in smoothFadeRoutes || fromRoute in smoothFadeRoutes) {
                    fadeOut(animationSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { (-it * 0.25f).toInt() },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            },
            popEnterTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                if ((fromRoute in bottomBarRoutes && toRoute in bottomBarRoutes) || toRoute in smoothFadeRoutes || fromRoute in smoothFadeRoutes) {
                    fadeIn(animationSpec = tween(durationMillis = 170, easing = LinearOutSlowInEasing))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { (-it * 0.25f).toInt() },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            },
            popExitTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                if ((fromRoute in bottomBarRoutes && toRoute in bottomBarRoutes) || toRoute in smoothFadeRoutes || fromRoute in smoothFadeRoutes) {
                    fadeOut(animationSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            }
        ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.Lock.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Lock.route) {
            LockScreen(
                viewModel = lockViewModel,
                onLoginSuccess = { user, targetRoute, isFastMenu ->
                    currentUser = user
                    isFastMenuMode = isFastMenu
                    navController.navigate(targetRoute) {
                        popUpTo(Screen.Lock.route) { inclusive = true }
                    }
                },
                onDirectFastMenuLaunch = { targetRoute ->
                    currentUser = monitoringUser
                    isFastMenuMode = true
                    navController.navigate(targetRoute) {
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
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(durationMillis = 200))
                } else null
            },
            popEnterTransition = {
                if (initialState.destination.route == Screen.StoreMenu.route) {
                    slideInHorizontally(
                        initialOffsetX = { (it * 0.12f).toInt() },
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(durationMillis = 200))
                } else null
            }
        ) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val activity = context as? Activity
                var lastBackPressTime by remember { mutableStateOf(0L) }
                BackHandler(enabled = !isFastMenuMode) {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastBackPressTime < 2000L) {
                        activity?.finish()
                    } else {
                        lastBackPressTime = currentTime
                        KharismartNotificationManager.showInfo("Tekan sekali lagi untuk keluar")
                    }
                }

                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(app.dashboardRepository)
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    currentUser = user,
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route) { launchSingleTop = true }
                    },
                    onNavigateToStaffManagement = {
                        navController.navigate(Screen.StaffManagement.route) { launchSingleTop = true }
                    },
                    onNavigateToStoreMenu = {
                        navController.navigate(Screen.StoreMenu.route) { launchSingleTop = true }
                    },
                    onNavigateToRestockPlanner = {
                        navController.navigate(Screen.RestockPlanner.route) { launchSingleTop = true }
                    },
                    onNavigateToCategoryRevenue = {
                        navController.navigate(Screen.CategoryRevenue.route) { launchSingleTop = true }
                    },
                    onLockApp = {
                        lockAndResetApp()
                    }
                )
            }
        }

        composable(
            route = Screen.StoreMenu.route,
            enterTransition = {
                if (initialState.destination.route == Screen.Dashboard.route) {
                    slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(durationMillis = 200))
                } else null
            },
            exitTransition = {
                if (targetState.destination.route == Screen.Dashboard.route) {
                    slideOutHorizontally(
                        targetOffsetX = { -it },
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(durationMillis = 200))
                } else null
            },
            popEnterTransition = {
                if (initialState.destination.route == Screen.Dashboard.route) {
                    slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(durationMillis = 200))
                } else null
            },
            popExitTransition = {
                if (targetState.destination.route == Screen.Dashboard.route) {
                    slideOutHorizontally(
                        targetOffsetX = { -it },
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(durationMillis = 200))
                } else null
            }
        ) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(app.dashboardRepository)
                }
                val dashboardUiState by dashboardViewModel.uiState.collectAsState()
                StoreMenuScreen(
                    currentUser = user,
                    overview = dashboardUiState.overview,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } },
                    onNavigateToStaffManagement = { navController.navigate(Screen.StaffManagement.route) { launchSingleTop = true } },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) { launchSingleTop = true } },
                    onNavigateToRestockPlanner = { navController.navigate(Screen.RestockPlanner.route) { launchSingleTop = true } },
                    onNavigateToCategoryRevenue = { navController.navigate(Screen.CategoryRevenue.route) { launchSingleTop = true } },
                    onNavigateToBookClosing = { navController.navigate(Screen.BookClosing.route) { launchSingleTop = true } },
                    onLockApp = {
                        lockAndResetApp()
                    }
                )
            }
        }

        composable(Screen.Finance.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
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
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    onNavigateToBookClosing = { navController.navigate(Screen.BookClosing.route) { launchSingleTop = true } }
                )
            }
        }

        composable(Screen.Pos.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                PosScreen(
                    viewModel = posViewModel,
                    currentUser = user,
                    onNavigateBack = {
                        if (isFastMenuMode || !navController.popBackStack()) {
                            lockAndResetApp()
                        }
                    },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
                )
            }
        }

        composable(Screen.Inventory.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val inventoryViewModel: InventoryViewModel = viewModel {
                    InventoryViewModel(app.inventoryRepository)
                }
                InventoryScreen(
                    viewModel = inventoryViewModel,
                    currentUser = user,
                    onNavigateBack = {
                        if (isFastMenuMode || !navController.popBackStack()) {
                            lockAndResetApp()
                        }
                    },
                    onNavigateToAddProduct = { navController.navigate(Screen.AddProduct.route) { launchSingleTop = true } },
                    onNavigateToEditProduct = { productId ->
                        navController.navigate(Screen.EditProduct.createRoute(productId)) { launchSingleTop = true }
                    },
                    onNavigateToProductDetail = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId)) { launchSingleTop = true }
                    },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    onNavigateToRestockPlanner = { navController.navigate(Screen.RestockPlanner.route) { launchSingleTop = true } }
                )
            }
        }

        composable(Screen.AddProduct.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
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
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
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

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
                val detailViewModel: ProductDetailViewModel = viewModel(
                    key = "product_detail_$productId",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return ProductDetailViewModel(app.inventoryRepository, productId = productId) as T
                        }
                    }
                )
                ProductDetailScreen(
                    viewModel = detailViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditProduct = { id ->
                        navController.navigate(Screen.EditProduct.createRoute(id)) { launchSingleTop = true }
                    }
                )
            }
        }

        composable(Screen.DebtLedger.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val debtViewModel: DebtViewModel = viewModel {
                    DebtViewModel(app.debtRepository)
                }
                DebtLedgerScreen(
                    viewModel = debtViewModel,
                    saleRepository = app.saleRepository,
                    currentUser = user,
                    onNavigateBack = {
                        if (isFastMenuMode || !navController.popBackStack()) {
                            lockAndResetApp()
                        }
                    },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) }
                )
            }
        }

        composable(Screen.History.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val historyViewModel: HistoryViewModel = viewModel {
                    HistoryViewModel(
                        saleRepository = app.saleRepository,
                        currentUser = user
                    )
                }
                HistoryScreen(
                    viewModel = historyViewModel,
                    currentUser = user,
                    onNavigateBack = {
                        if (isFastMenuMode || !navController.popBackStack()) {
                            lockAndResetApp()
                        }
                    },
                    onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                    onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                    onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                    onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                    onNavigateToDebtLedger = { navController.navigate(Screen.DebtLedger.route) { launchSingleTop = true } }
                )
            }
        }

        composable(Screen.StaffManagement.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Pengelolaan Staf & Kasir",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val staffViewModel: StaffViewModel = viewModel {
                    StaffViewModel(
                        userRepository = app.userRepository,
                        currentUser = user,
                        dashboardRepository = app.dashboardRepository
                    )
                }
                StaffManagementScreen(
                    viewModel = staffViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Settings.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Pengaturan Toko",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val settingsViewModel: SettingsViewModel = viewModel {
                    SettingsViewModel(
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
                        lockAndResetApp()
                        lockViewModel.checkInitialStatus()
                    }
                )
            }
        }

        composable(Screen.RestockPlanner.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Rencana & Pengadaan Restok",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val restockViewModel: RestockPlannerViewModel = viewModel {
                    RestockPlannerViewModel(
                        restockRepository = app.restockRepository,
                        inventoryRepository = app.inventoryRepository
                    )
                }
                RestockPlannerScreen(
                    viewModel = restockViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.CategoryRevenue.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else if (user.role != Role.ADMIN) {
                AccessDeniedScreen(
                    featureTitle = "Analisis Pendapatan Kategori",
                    onBack = { navController.popBackStack() },
                    onGoToPos = { navigateToMainTab(Screen.Pos.route) }
                )
            } else {
                val categoryViewModel: CategoryRevenueViewModel = viewModel {
                    CategoryRevenueViewModel(
                        dashboardRepository = app.dashboardRepository
                    )
                }
                CategoryRevenueScreen(
                    viewModel = categoryViewModel,
                    currentUser = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.BookClosing.route) {
            val user = currentUser
            if (user == null) {
                LaunchedEffect(Unit) {
                    lockAndResetApp()
                }
            } else {
                val closingViewModel: BookClosingViewModel = viewModel {
                    BookClosingViewModel(app.bookClosingRepository)
                }
                BookClosingScreen(
                    viewModel = closingViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        }
        }

        if (isBottomBarRoute) {
            KharismartBottomBar(
                currentRoute = currentRoute ?: Screen.Dashboard.route,
                onNavigateToDashboard = { navigateToMainTab(Screen.Dashboard.route) },
                onNavigateToInventory = { navigateToMainTab(Screen.Inventory.route) },
                onNavigateToPos = { navigateToMainTab(Screen.Pos.route) },
                onNavigateToFinance = { navigateToMainTab(Screen.Finance.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                cartBadgeCount = posUiState.totalItemsCount,
                userRole = currentUser?.role ?: Role.ADMIN,
                onNavigateToDebtLedger = { navigateToMainTab(Screen.DebtLedger.route) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        val p = bottomBarProgress.value
                        translationY = (1f - p) * size.height
                        alpha = (p * 2.5f).coerceIn(0f, 1f)
                    }
            )
        }
        }
    }
}
