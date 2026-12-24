package com.tokokharisma.kharismart.ui.screens.inventory.restock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.screens.inventory.restock.components.CategoryAnalysisCard
import com.tokokharisma.kharismart.ui.screens.inventory.restock.components.RestockItemRow
import com.tokokharisma.kharismart.ui.screens.inventory.restock.dialogs.AddProductToPlanDialog
import com.tokokharisma.kharismart.ui.screens.inventory.restock.dialogs.EditBudgetDialog
import com.tokokharisma.kharismart.ui.screens.inventory.restock.dialogs.RestockExportDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.components.KharismartSnackbarHost
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.ext.toRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestockPlannerScreen(
    viewModel: RestockPlannerViewModel,
    currentUser: User?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Daftar Belanja, 1: Analisis Kategori
    var showMenuDropdown by remember { mutableStateOf(false) }
    var showConfirmClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val plan = uiState.activePlan
    val totalCost = plan?.totalCost ?: 0L
    val budgetLimit = plan?.budgetLimit
    val availableCash = uiState.availableCash

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = BackgroundOffWhite,
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Column {
                        Text(
                            text = "Rencana & Pengadaan Restok",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = plan?.title ?: "Draf Rencana Belanja",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    // Share/Export Button
                    IconButton(onClick = { viewModel.openExportDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan Daftar",
                            tint = OceanBluePrimary
                        )
                    }

                    // Menu Options
                    Box {
                        IconButton(onClick = { showMenuDropdown = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu Opsi",
                                tint = TextSecondary
                            )
                        }
                        DropdownMenu(
                            expanded = showMenuDropdown,
                            onDismissRequest = { showMenuDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Muat Semua Barang Menipis", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = OceanBluePrimary)
                                },
                                onClick = {
                                    showMenuDropdown = false
                                    viewModel.autoPopulateLowStock()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Atur Plafon Anggaran", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null, tint = OceanBluePrimary)
                                },
                                onClick = {
                                    showMenuDropdown = false
                                    viewModel.openBudgetDialog()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Kosongkan Daftar Belanja", color = StatusDanger) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, tint = StatusDanger)
                                },
                                onClick = {
                                    showMenuDropdown = false
                                    showConfirmClearDialog = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        bottomBar = {
            if (plan != null && plan.items.isNotEmpty()) {
                Surface(
                    color = BackgroundWhite,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Estimasi Restok",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = totalCost.toRupiah(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                            Text(
                                text = "${plan.itemCount} item • ${plan.totalQuantity} unit",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = { viewModel.openConfirmCompleteDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Selesaikan Restok",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = OceanBluePrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Tabs: Daftar Belanja vs Analisis Kategori
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = BackgroundWhite,
                    contentColor = OceanBluePrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = OceanBluePrimary,
                            height = 3.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ListAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Daftar Belanja (${plan?.itemCount ?: 0})",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Analisis Kategori (${uiState.categoryAnalysis.size})",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                }

                // Tab Content
                if (selectedTab == 0) {
                    // Daftar Belanja Items
                    RestockItemsTab(
                        plan = plan,
                        summaryHeader = {
                            RestockSummaryHeader(
                                totalCost = totalCost,
                                budgetLimit = budgetLimit,
                                availableCash = availableCash,
                                lowStockCount = uiState.lowStockCount,
                                onEditBudget = { viewModel.openBudgetDialog() }
                            )
                        },
                        onAddProduct = { viewModel.openAddProductDialog() },
                        onAutoPopulate = { viewModel.autoPopulateLowStock() },
                        onUpdateQuantity = { item, qty ->
                            viewModel.updateItem(item.itemId, qty, item.costPrice)
                        },
                        onUpdateCost = { item, cost ->
                            viewModel.updateItem(item.itemId, item.quantityPlanned, cost)
                        },
                        onDelete = { item ->
                            viewModel.removeItem(item.itemId)
                        }
                    )
                } else {
                    // Analisis Kategori Tab
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            RestockSummaryHeader(
                                totalCost = totalCost,
                                budgetLimit = budgetLimit,
                                availableCash = availableCash,
                                lowStockCount = uiState.lowStockCount,
                                onEditBudget = { viewModel.openBudgetDialog() }
                            )
                        }
                        item {
                            CategoryAnalysisCard(
                                categoryAnalysis = uiState.categoryAnalysis,
                                totalPlanCost = totalCost,
                                budgetLimit = budgetLimit,
                                availableCash = availableCash
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (uiState.showAddProductDialog) {
        AddProductToPlanDialog(
            candidateProducts = uiState.candidateProducts,
            currentPlanItems = uiState.activePlan?.items ?: emptyList(),
            onSearch = { viewModel.searchCandidateProducts(it) },
            onAddProduct = { productId, qty ->
                viewModel.addProduct(productId, qty)
            },
            onDismiss = { viewModel.closeAddProductDialog() }
        )
    }

    if (uiState.showBudgetDialog) {
        EditBudgetDialog(
            currentBudget = budgetLimit,
            currentTotalCost = totalCost,
            onDismiss = { viewModel.closeBudgetDialog() },
            onSubmit = { newBudget -> viewModel.setBudgetLimit(newBudget) }
        )
    }

    if (uiState.showExportDialog) {
        RestockExportDialog(
            exportText = uiState.exportShareText,
            onDismiss = { viewModel.closeExportDialog() }
        )
    }

    // Dialog Konfirmasi Kosongkan Daftar Belanja (Titik 3) dengan Efek Suara Hapus
    if (showConfirmClearDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmClearDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(StatusDanger.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = StatusDanger,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Kosongkan Rencana Belanja?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus semua barang (${plan?.itemCount ?: 0} produk, ${plan?.totalQuantity ?: 0} unit) dari draf belanja saat ini?",
                        fontSize = 13.5.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = StatusDanger.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tindakan ini akan mengosongkan seluruh daftar dan tidak dapat dibatalkan.",
                            fontSize = 11.5.sp,
                            color = StatusDanger,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Mainkan efek suara notifikasi hapus khas POS
                        SoundEffectHelper.playCartRemove()
                        viewModel.clearAllItems()
                        showConfirmClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ya, Kosongkan", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showConfirmClearDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Batal", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = BackgroundWhite
        )
    }

    if (uiState.showConfirmCompleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeConfirmCompleteDialog() },
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(OceanBluePrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Konfirmasi Penyelesaian Restok",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = BackgroundOffWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ringkasan Pembelian:",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            Text(
                                text = "• Total Ragam: ${plan?.itemCount ?: 0} produk",
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "• Total Kuantitas: ${plan?.totalQuantity ?: 0} unit",
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "• Total Nilai Belanja: ${totalCost.toRupiah()}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                        }
                    }
                    Text(
                        text = "Semua stok produk akan otomatis ditambahkan ke inventori dan dicatat pada mutasi restok toko.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.completeRestock() },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ya, Selesaikan & Tambah Stok", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { viewModel.closeConfirmCompleteDialog() },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Batal", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = BackgroundWhite
        )
    }
}

@Composable
private fun RestockSummaryHeader(
    totalCost: Long,
    budgetLimit: Long?,
    availableCash: Long,
    lowStockCount: Int,
    onEditBudget: () -> Unit
) {
    Surface(
        color = BackgroundWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Available Cash Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundOffWhite)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(text = "Kas Riil Toko", fontSize = 11.5.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = availableCash.toRupiah(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (availableCash >= totalCost) StatusSafe else StatusDanger
                        )
                    }
                }

                // Budget Limit Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onEditBudget),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundOffWhite)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(text = "Plafon Anggaran", fontSize = 11.5.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (budgetLimit != null && budgetLimit > 0) budgetLimit.toRupiah() else "Belum Disetel",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Low Stock Informational Banner (Informatif & Berkarakter)
            if (lowStockCount > 0) {
                Surface(
                    color = SkyBlueContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(OceanBluePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Peringatan Stok Menipis",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                            Text(
                                text = "Ada $lowStockCount produk di bawah batas aman yang perlu diprioritaskan.",
                                fontSize = 11.5.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestockItemsTab(
    plan: com.tokokharisma.kharismart.domain.model.RestockPlan?,
    summaryHeader: @Composable () -> Unit = {},
    onAddProduct: () -> Unit,
    onAutoPopulate: () -> Unit,
    onUpdateQuantity: (com.tokokharisma.kharismart.domain.model.RestockPlanItem, Int) -> Unit,
    onUpdateCost: (com.tokokharisma.kharismart.domain.model.RestockPlanItem, Long) -> Unit,
    onDelete: (com.tokokharisma.kharismart.domain.model.RestockPlanItem) -> Unit
) {
    if (plan == null || plan.items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            summaryHeader()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Daftar Rencana Restok Masih Kosong",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Mulai dengan memuat produk yang stoknya habis/menipis secara otomatis atau tambahkan barang secara manual.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAutoPopulate,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Muat Stok Menipis")
                }

                OutlinedButton(
                    onClick = onAddProduct,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cari Produk")
                }
            }
        }
    }
} else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                summaryHeader()
            }
            // Action Buttons Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${plan.itemCount} Barang Terdaftar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SkyBlueContainer,
                            modifier = Modifier.clickable(onClick = onAutoPopulate)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = OceanBluePrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Muat Menipis", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = OceanBluePrimary)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = OceanBluePrimary,
                            modifier = Modifier.clickable(onClick = onAddProduct)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah Barang", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            items(plan.items, key = { it.itemId }) { item ->
                RestockItemRow(
                    item = item,
                    onUpdateQuantity = { qty -> onUpdateQuantity(item, qty) },
                    onUpdateCostPrice = { cost -> onUpdateCost(item, cost) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}
