package com.tokokharisma.kharismart.ui.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AboutAppDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.UserGuideDialog
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TopSellingProduct
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.dashboard.dialogs.EditTargetDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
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
    onLockApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val overview = uiState.overview
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var showAboutDialog by remember { mutableStateOf(false) }
    var showUserGuideDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val packageInfo = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (e: Exception) {
            null
        }
    }
    val versionName = packageInfo?.versionName ?: "1.8.7"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        packageInfo?.longVersionCode ?: 13L
    } else {
        @Suppress("DEPRECATION")
        packageInfo?.versionCode?.toLong() ?: 13L
    }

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

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = BackgroundWhite,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
            ) {
                SidebarDrawerContent(
                    currentUser = currentUser,
                    overview = overview,
                    onNavigateToDebtLedger = {
                        coroutineScope.launch { drawerState.close() }
                        onNavigateToDebtLedger()
                    },
                    onNavigateToStaffManagement = {
                        coroutineScope.launch { drawerState.close() }
                        onNavigateToStaffManagement()
                    },
                    onNavigateToSettings = {
                        coroutineScope.launch { drawerState.close() }
                        onNavigateToSettings()
                    },
                    onOpenUserGuide = {
                        coroutineScope.launch { drawerState.close() }
                        showUserGuideDialog = true
                    },
                    onOpenAbout = {
                        coroutineScope.launch { drawerState.close() }
                        showAboutDialog = true
                    },
                    onLockApp = {
                        coroutineScope.launch { drawerState.close() }
                        onLockApp()
                    },
                    onCloseDrawer = {
                        coroutineScope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            // Top Gradient Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                OceanBlueDark,
                                OceanBluePrimary,
                                SkyBlueLight.copy(alpha = 0.5f),
                                BackgroundWhite
                            )
                        )
                    )
            )

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = { coroutineScope.launch { drawerState.open() } },
                                modifier = Modifier.padding(start = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = "Buka Menu Toko",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        },
                        title = {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { coroutineScope.launch { drawerState.open() } }
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Kharismart",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Buka Sidebar",
                                        tint = SkyBlueContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${currentUser.name} • ${if (currentUser.role == Role.ADMIN) "Admin" else "Kasir"}",
                                    fontSize = 12.sp,
                                    color = SkyBlueContainer
                                )
                            }
                        },
                    actions = {
                        if (currentUser.role == Role.ADMIN) {
                            IconButton(onClick = onNavigateToSettings) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Pengaturan",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        OutlinedButton(
                            onClick = onLockApp,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Kunci", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Target Progress Ring Hero Card
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    TargetProgressHeroCard(
                        totalRevenue = overview.totalRevenue,
                        monthlyTarget = overview.monthlyRevenueTarget,
                        percentage = overview.targetProgressPercentage,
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
                                amount = overview.netProfit.toRupiah(),
                                subtitle = "Laba kotor: ${overview.grossProfit.toRupiah()}",
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                iconTint = if (overview.netProfit >= 0) StatusSafe else StatusDanger,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            MetricCard(
                                title = "Total Penjualan",
                                amount = overview.totalRevenue.toRupiah(),
                                subtitle = "Omset Penjualan",
                                icon = Icons.Default.PointOfSale,
                                iconTint = OceanBluePrimary,
                                onClick = onNavigateToPos,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        MetricCard(
                            title = "Total Piutang",
                            amount = overview.totalReceivables.toRupiah(),
                            subtitle = "Belum lunas (Kelola)",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            iconTint = if (overview.totalReceivables > 0) StatusWarning else StatusSafe,
                            onClick = onNavigateToDebtLedger,
                            modifier = Modifier.weight(1f)
                        )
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
                            text = "Kelola di Inventaris",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary,
                            modifier = Modifier.clickable(onClick = onNavigateToInventory)
                        )
                    }
                }

                itemsIndexed(
                    uiState.lowStockProducts.take(3),
                    key = { _, prod -> "low_stock_${prod.productId}" }
                ) { _, product ->
                    LowStockProductRow(product = product, onRestock = onNavigateToInventory)
                }
            }

            // 5. Best-Selling Products Section
            if (overview.topSellingProducts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PRODUK TERLARIS (TOP SELLING)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }

                itemsIndexed(
                    overview.topSellingProducts,
                    key = { index, item -> "top_selling_${item.productId}_$index" }
                ) { index, item ->
                    TopSellingItemRow(rank = index + 1, item = item)
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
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

    if (showAboutDialog) {
        AboutAppDialog(
            versionName = versionName,
            versionCode = versionCode,
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showUserGuideDialog) {
        UserGuideDialog(
            onDismiss = { showUserGuideDialog = false }
        )
    }
}

// --- Target Progress Hero Card ---

@Composable
private fun TargetProgressHeroCard(
    totalRevenue: Long,
    monthlyTarget: Long,
    percentage: Float,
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

                Text(
                    text = totalRevenue.toRupiah(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )

                Text(
                    text = "dari target ${monthlyTarget.toRupiah()}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                val remaining = (monthlyTarget - totalRevenue).coerceAtLeast(0L)
                if (remaining > 0) {
                    Text(
                        text = "Kurang ${remaining.toRupiah()} lagi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StatusWarning,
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
                        color = TextPrimary
                    )
                    Text(
                        text = "capaian",
                        fontSize = 9.sp,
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
                        Text(
                            text = physicalCash.toRupiah(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (physicalCash >= 0) TextPrimary else StatusDanger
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
                        text = "+${(cashFromSales + debtPayments + miscIncome).toRupiah()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusSafe
                    )
                }

                Column {
                    Text(text = "Uang Keluar:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "-${(expenses + restockCost).toRupiah()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusDanger
                    )
                }

                Column {
                    Text(text = "Restok Barang:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = restockCost.toRupiah(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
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
    Card(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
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

// --- Sidebar Navigation Drawer Components ---

@Composable
private fun SidebarDrawerContent(
    currentUser: User,
    overview: DashboardOverview,
    onNavigateToDebtLedger: () -> Unit,
    onNavigateToStaffManagement: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenUserGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    onLockApp: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 1. Sidebar Header (Gradient)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(OceanBlueDark, OceanBluePrimary)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = onCloseDrawer,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup Menu",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Kharismart POS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Toko Kharisma • Sistem Kasir Pintar",
                    fontSize = 12.sp,
                    color = SkyBlueContainer
                )

                Spacer(modifier = Modifier.height(14.dp))

                // User pill container
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.name.firstOrNull()?.uppercase() ?: "U",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = OceanBluePrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Text(
                                text = "@${currentUser.username}",
                                fontSize = 11.sp,
                                color = SkyBlueContainer
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = if (currentUser.role == Role.ADMIN) "ADMIN" else "KASIR",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Menu Items Section
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = "FITUR & BUKU TOKO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )

            // Buku Hutang & Piutang
            SidebarMenuItem(
                icon = Icons.Default.Payments,
                title = "Buku Hutang & Piutang",
                subtitle = if (overview.totalReceivables > 0)
                    "${overview.totalReceivables.toRupiah()} belum lunas"
                else
                    "Kelola tempo & pelunasan pelanggan",
                badgeText = if (overview.totalReceivables > 0) "Ada Tagihan" else null,
                onClick = onNavigateToDebtLedger
            )

            if (currentUser.role == Role.ADMIN) {
                // Pengelolaan Staf & Kasir
                SidebarMenuItem(
                    icon = Icons.Default.ManageAccounts,
                    title = "Pengelolaan Staf & Kasir",
                    subtitle = "Akun staf, hak akses, & reset PIN",
                    onClick = onNavigateToStaffManagement
                )

                // Pengaturan Toko
                SidebarMenuItem(
                    icon = Icons.Default.Settings,
                    title = "Pengaturan Toko",
                    subtitle = "Profil, struk, pajak, & backup ZIP",
                    onClick = onNavigateToSettings
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "BANTUAN & INFORMASI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )

            // Panduan Penggunaan
            SidebarMenuItem(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = "Panduan Penggunaan",
                subtitle = "Petunjuk alur operasional kasir",
                onClick = onOpenUserGuide
            )

            // Tentang Aplikasi
            SidebarMenuItem(
                icon = Icons.Default.Info,
                title = "Tentang Aplikasi",
                subtitle = "Kharismart POS v1.8.7",
                onClick = onOpenAbout
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "AKSES SESI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )

            // Kunci Aplikasi
            SidebarMenuItem(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = "Kunci Aplikasi",
                subtitle = "Keluar sesi & kunci layar dengan PIN",
                iconColor = StatusDanger,
                onClick = onLockApp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Kharismart POS Mobile v1.8.7",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
                Text(
                    text = "Offline First • Toko Kharisma",
                    fontSize = 10.sp,
                    color = TextSecondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SidebarMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    iconColor: Color = OceanBluePrimary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (iconColor == StatusDanger) StatusDanger.copy(alpha = 0.12f) else SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (iconColor == StatusDanger) StatusDanger else TextPrimary
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StatusWarning.copy(alpha = 0.15f),
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = StatusWarning,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
