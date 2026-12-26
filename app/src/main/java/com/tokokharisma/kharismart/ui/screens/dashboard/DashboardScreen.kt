package com.tokokharisma.kharismart.ui.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import com.tokokharisma.kharismart.ui.components.KharismartSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.KharismartApp
import com.tokokharisma.kharismart.R
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TopSellingProduct
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.AnimatedAmountText
import com.tokokharisma.kharismart.ui.components.KharismartBrandText
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.components.pressScale
import com.tokokharisma.kharismart.ui.components.rememberHapticAction
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.dashboard.components.DashboardAnalyticsChartCard
import com.tokokharisma.kharismart.ui.screens.dashboard.components.TopSellingChartCard
import com.tokokharisma.kharismart.ui.screens.dashboard.dialogs.EditTargetDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.LocalHideSensitiveAmounts
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme
import com.tokokharisma.kharismart.ui.theme.LocalWindowWidthClass
import kotlinx.coroutines.launch
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueSoft
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TABULAR_NUMS_FEATURE
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.oceanicToWhiteGradient
import com.tokokharisma.kharismart.utils.ext.toRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    currentUser: User,
    onNavigateToPos: () -> Unit,
    onNavigateToFinance: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToDebtLedger: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStaffManagement: () -> Unit = {},
    onNavigateToStoreMenu: () -> Unit = {},
    onNavigateToRestockPlanner: () -> Unit = {},
    onNavigateToCategoryRevenue: () -> Unit = {},
    onLockApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val overview = uiState.overview
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val listState = rememberLazyListState()
    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / 180f).coerceIn(0f, 1f)
            }
        }
    }

    val isDark = LocalIsDarkTheme.current
    val hideAmounts = LocalHideSensitiveAmounts.current
    val windowWidthClass = LocalWindowWidthClass.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val triggerHaptic = rememberHapticAction()

    val topBarContainerColor = BackgroundWhite.copy(alpha = scrollFraction)
    val titleTextColor = lerp(if (isDark) TextPrimary else Color.White, TextPrimary, scrollFraction)
    val subtitleTextColor = lerp(if (isDark) SkyBlueSoft else SkyBlueContainer, TextSecondary, scrollFraction)
    val storeIconTintColor = lerp(if (isDark) TextPrimary else Color.White, OceanBluePrimary, scrollFraction)
    val storeIconBgColor = lerp(if (isDark) SurfaceVariant.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.22f), SkyBlueContainer, scrollFraction)
    val settingsIconColor = lerp(if (isDark) TextPrimary else Color.White, TextPrimary, scrollFraction)
    val lockBorderColor = lerp(if (isDark) StatusDanger.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.6f), StatusDanger.copy(alpha = 0.5f), scrollFraction)
    val lockContentColor = lerp(if (isDark) StatusDanger else Color.White, StatusDanger, scrollFraction)
    val lockBgColor = StatusDanger.copy(alpha = 0.08f * scrollFraction)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
    ) {
        // Top Gradient Banner (smoothly transitions to white like magic without any gray dead zone)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .graphicsLayer {
                    alpha = (1f - scrollFraction * 1.3f).coerceIn(0f, 1f)
                }
                .background(brush = oceanicToWhiteGradient())
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(topBarContainerColor)
                ) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = onNavigateToStoreMenu,
                                modifier = Modifier.padding(start = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(storeIconBgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_km_logo),
                                        contentDescription = "Buka Menu Toko",
                                        tint = storeIconTintColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        },
                        title = {
                            Column {
                                KharismartBrandText(
                                    fontSize = 18.sp,
                                    textColor = titleTextColor,
                                    accentColor = if (isDark) SkyBlueSoft else OceanBluePrimary
                                )
                                Text(
                                    text = "${currentUser.name} • ${if (currentUser.role == Role.ADMIN) "Admin" else "Kasir"}",
                                    fontSize = 12.sp,
                                    color = subtitleTextColor
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    triggerHaptic(false)
                                    val app = context.applicationContext as? KharismartApp
                                    app?.let {
                                        coroutineScope.launch {
                                            it.preferencesHelper.setHideSensitiveAmounts(!hideAmounts)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (hideAmounts) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (hideAmounts) "Tampilkan Nominal" else "Sembunyikan Nominal",
                                    tint = settingsIconColor
                                )
                            }
                            if (currentUser.role == Role.ADMIN) {
                                IconButton(onClick = onNavigateToSettings) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Pengaturan",
                                        tint = settingsIconColor
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            OutlinedButton(
                                onClick = onLockApp,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, lockBorderColor),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = lockBgColor,
                                    contentColor = lockContentColor
                                ),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = lockContentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Kunci",
                                    fontSize = 12.sp,
                                    color = lockContentColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                    if (scrollFraction > 0.05f) {
                        HorizontalDivider(
                            color = BorderStroke.copy(alpha = scrollFraction),
                            thickness = 1.dp
                        )
                    }
                }
            },
            snackbarHost = { KharismartSnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Target Progress Ring Hero Card & Cash Drawer (2 kolom di tablet/landscape)
                if (windowWidthClass.isTabletOrWider) {
                    item {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                TargetProgressHeroCard(
                                    totalRevenue = overview.totalRevenue,
                                    monthlyTarget = overview.monthlyRevenueTarget,
                                    percentage = overview.targetProgressPercentage,
                                    hideAmounts = hideAmounts,
                                    onEditTarget = {
                                        if (currentUser.role == Role.ADMIN) {
                                            viewModel.openEditTargetDialog()
                                        }
                                    }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                PhysicalCashDrawerCard(
                                    physicalCash = overview.physicalCashBalance,
                                    cashFromSales = overview.totalCashFromSales,
                                    debtPayments = overview.totalDebtPayments,
                                    miscIncome = overview.totalIncome,
                                    expenses = overview.totalExpense,
                                    restockCost = overview.totalRestockCost,
                                    hideAmounts = hideAmounts,
                                    onOpenCashBook = if (currentUser.role == Role.ADMIN) onNavigateToFinance else onNavigateToPos
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (currentUser.role == Role.ADMIN) "RINGKASAN FINANSIAL & KAS" else "RINGKASAN KASIR & KAS FISIK",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (currentUser.role == Role.ADMIN) {
                                MetricCard(
                                    title = "Laba Bersih",
                                    amount = if (hideAmounts) "Rp •••••••" else overview.netProfit.toRupiah(),
                                    subtitle = if (hideAmounts) "Laba kotor: •••••" else "Laba kotor: ${overview.grossProfit.toRupiah()}",
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    iconTint = if (overview.netProfit >= 0) StatusSafe else StatusDanger,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                MetricCard(
                                    title = "Total Penjualan",
                                    amount = if (hideAmounts) "Rp •••••••" else overview.totalRevenue.toRupiah(),
                                    subtitle = "Omset Penjualan",
                                    icon = Icons.Default.PointOfSale,
                                    iconTint = OceanBluePrimary,
                                    onClick = onNavigateToPos,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MetricCard(
                                title = "Total Piutang",
                                amount = if (hideAmounts) "Rp •••••••" else overview.totalReceivables.toRupiah(),
                                subtitle = "Belum lunas (Kelola)",
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                iconTint = if (overview.totalReceivables > 0) StatusWarning else StatusSafe,
                                onClick = onNavigateToDebtLedger,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    item {
                        Spacer(modifier = Modifier.height(2.dp))
                        TargetProgressHeroCard(
                            totalRevenue = overview.totalRevenue,
                            monthlyTarget = overview.monthlyRevenueTarget,
                            percentage = overview.targetProgressPercentage,
                            hideAmounts = hideAmounts,
                            onEditTarget = {
                                if (currentUser.role == Role.ADMIN) {
                                    viewModel.openEditTargetDialog()
                                }
                            }
                        )
                    }

                    // 2. Financial Metrics Grid
                    item {
                        Text(
                            text = if (currentUser.role == Role.ADMIN) "RINGKASAN FINANSIAL & KAS" else "RINGKASAN KASIR & KAS FISIK",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Physical Cash Balance (Hero Highlight)
                        PhysicalCashDrawerCard(
                            physicalCash = overview.physicalCashBalance,
                            cashFromSales = overview.totalCashFromSales,
                            debtPayments = overview.totalDebtPayments,
                            miscIncome = overview.totalIncome,
                            expenses = overview.totalExpense,
                            restockCost = overview.totalRestockCost,
                            hideAmounts = hideAmounts,
                            onOpenCashBook = if (currentUser.role == Role.ADMIN) onNavigateToFinance else onNavigateToPos
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Metric Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (currentUser.role == Role.ADMIN) {
                                MetricCard(
                                    title = "Laba Bersih",
                                    amount = if (hideAmounts) "Rp •••••••" else overview.netProfit.toRupiah(),
                                    subtitle = if (hideAmounts) "Laba kotor: •••••" else "Laba kotor: ${overview.grossProfit.toRupiah()}",
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    iconTint = if (overview.netProfit >= 0) StatusSafe else StatusDanger,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                MetricCard(
                                    title = "Total Penjualan",
                                    amount = if (hideAmounts) "Rp •••••••" else overview.totalRevenue.toRupiah(),
                                    subtitle = "Omset Penjualan",
                                    icon = Icons.Default.PointOfSale,
                                    iconTint = OceanBluePrimary,
                                    onClick = onNavigateToPos,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            MetricCard(
                                title = "Total Piutang",
                                amount = if (hideAmounts) "Rp •••••••" else overview.totalReceivables.toRupiah(),
                                subtitle = "Belum lunas (Kelola)",
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                iconTint = if (overview.totalReceivables > 0) StatusWarning else StatusSafe,
                                onClick = onNavigateToDebtLedger,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. Low Stock Alerts
            if (uiState.lowStockProducts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STOK MENIPIS (${uiState.lowStockProducts.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusWarning
                            )
                        }

                        Text(
                            text = "Rencana Restok ->",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary,
                            modifier = Modifier.clickable(onClick = onNavigateToRestockPlanner)
                        )
                    }
                }

                itemsIndexed(
                    uiState.lowStockProducts.take(3),
                    key = { _, prod -> "low_stock_${prod.productId}" }
                ) { _, product ->
                    LowStockProductRow(product = product, onRestock = onNavigateToRestockPlanner)
                }
            }

            // 4. Interactive Analytics Panel (Admin Only — placed below urgent stock alerts)
            if (currentUser.role == Role.ADMIN) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ANALISIS PERFORMA TOKO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Text(
                            text = "Laporan Lengkap ->",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary,
                            modifier = Modifier.clickable(onClick = onNavigateToCategoryRevenue)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    DashboardAnalyticsChartCard(
                        overview = overview,
                        last7Days = uiState.last7DaysRevenue,
                        paymentMethods = uiState.paymentMethods
                    )
                }
            }

            // 5. Best-Selling Products Section (Horizontal Bar Chart)
            if (overview.topSellingProducts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PRODUK TERLARIS (TOP ${overview.topSellingProducts.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TopSellingChartCard(products = overview.topSellingProducts)
                }
            }

            // 6. Category Revenue Contribution Section
            if (uiState.topCategories.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Category, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "KONTRIBUSI KATEGORI",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }

                        Text(
                            text = "Analisis Lengkap ->",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary,
                            modifier = Modifier.clickable(onClick = onNavigateToCategoryRevenue)
                        )
                    }
                }

                itemsIndexed(
                    uiState.topCategories,
                    key = { _, cat -> "dash_cat_${cat.categoryId}" }
                ) { index, cat ->
                    DashboardCategoryRow(rank = index + 1, item = cat, onClick = onNavigateToCategoryRevenue)
                }
            }

            item {
                Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 20.dp))
            }
        }
    }
}

    if (uiState.isEditTargetDialogOpen) {
        EditTargetDialog(
            currentTarget = overview.monthlyRevenueTarget,
            onDismiss = { viewModel.dismissEditTargetDialog() },
            onSaveTarget = { viewModel.updateMonthlyTarget(it) }
        )
    }
}

// --- Target Progress Hero Card ---

@Composable
private fun TargetProgressHeroCard(
    totalRevenue: Long,
    monthlyTarget: Long,
    percentage: Float,
    hideAmounts: Boolean = false,
    onEditTarget: () -> Unit
) {
    val safePercentage = if (percentage.isNaN() || percentage.isInfinite()) 0f else percentage
    val progressNormalized = (safePercentage / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressNormalized,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "target_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Target Omset Bulanan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OceanBluePrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onEditTarget, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Ubah Target",
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                AnimatedAmountText(
                    amount = totalRevenue,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    masked = hideAmounts
                )

                Text(
                    text = if (hideAmounts) "dari target •••••••" else "dari target ${monthlyTarget.toRupiah()}",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                )

                val remaining = (monthlyTarget - totalRevenue).coerceAtLeast(0L)
                if (remaining > 0) {
                    Text(
                        text = if (hideAmounts) "Kurang ••••• lagi" else "Kurang ${remaining.toRupiah()} lagi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StatusWarning,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Text(
                        text = "🎉 Target tercapai!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusSafe,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Circular Progress Indicator Ring
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Track
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = SurfaceVariant,
                    strokeWidth = 9.dp
                )

                // Active Progress
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = if (percentage >= 100f) StatusSafe else OceanBluePrimary,
                    strokeWidth = 9.dp,
                    strokeCap = StrokeCap.Round
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${percentage.toInt()}%",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                    )
                    Text(
                        text = "capaian",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// --- Physical Cash Drawer Highlight Card (BR-14) ---

@Composable
private fun PhysicalCashDrawerCard(
    physicalCash: Long,
    cashFromSales: Long,
    debtPayments: Long,
    miscIncome: Long,
    expenses: Long,
    restockCost: Long,
    hideAmounts: Boolean = false,
    onOpenCashBook: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(StatusSafe.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = StatusSafe,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SALDO KAS FISIK (DI LACI)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        AnimatedAmountText(
                            amount = physicalCash,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (physicalCash >= 0) TextPrimary else StatusDanger,
                            masked = hideAmounts
                        )
                    }
                }

                IconButton(onClick = onOpenCashBook) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Buka Kas", tint = OceanBluePrimary)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderStroke)

            // Cash Drawer Flow Formula breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Uang Masuk:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = if (hideAmounts) "+••••••" else "+${(cashFromSales + debtPayments + miscIncome).toRupiah()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusSafe,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                    )
                }

                Column {
                    Text(text = "Uang Keluar:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = if (hideAmounts) "-••••••" else "-${(expenses + restockCost).toRupiah()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusDanger,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                    )
                }

                Column {
                    Text(text = "Restok Barang:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = if (hideAmounts) "••••••" else restockCost.toRupiah(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                    )
                }
            }
        }
    }
}

// --- Small Metric Card ---

@Composable
private fun MetricCard(
    title: String,
    amount: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = if (onClick != null) {
            modifier
                .pressScale(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    onClick = onClick
                )
        } else modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = amount,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- Action Shortcut Card ---

@Composable
private fun ActionShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.8f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// --- Low Stock Row ---

@Composable
private fun LowStockProductRow(
    product: Product,
    onRestock: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Sisa: ${product.stock} (Min: ${product.minStock})",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                StockStatusPill(stock = product.stock, minStock = product.minStock)
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onRestock,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Restok", fontSize = 11.sp, color = OceanBluePrimary)
                }
            }
        }
    }
}

// --- Top Selling Item Row ---

@Composable
private fun TopSellingItemRow(
    rank: Int,
    item: TopSellingProduct
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Badge
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (rank <= 3) SkyBlueContainer else SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (rank <= 3) OceanBluePrimary else TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.totalQuantitySold} terjual",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Text(
                text = item.totalRevenue.toRupiah(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = OceanBluePrimary
            )
        }
    }
}

@Composable
private fun DashboardCategoryRow(
    rank: Int,
    item: CategoryRevenueAnalytics,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = if (rank == 1) Color(0xFFFFD700).copy(alpha = 0.2f) else SkyBlueContainer,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$rank",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (rank == 1) Color(0xFF8A6500) else OceanBluePrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = item.categoryName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${item.totalQuantitySold} unit • Margin ${String.format("%.1f", item.profitMarginPercentage)}%",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.totalRevenue.toRupiah(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = OceanBluePrimary
                )
                Text(
                    text = "${String.format("%.1f", item.revenueContributionPercentage)}% omzet",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
