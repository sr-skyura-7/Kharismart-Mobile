package com.tokokharisma.kharismart.ui.screens.inventory

import androidx.activity.compose.BackHandler

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.CategoryPickerBottomSheet
import com.tokokharisma.kharismart.ui.components.rememberCategoryVisual
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.components.offsetAboveBottomBar
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.inventory.components.InventoryAnalyticsChartCard
import com.tokokharisma.kharismart.ui.screens.inventory.dialogs.CategoryManageDialog
import com.tokokharisma.kharismart.ui.screens.inventory.dialogs.RestockDialog
import com.tokokharisma.kharismart.ui.screens.inventory.dialogs.StockOpnameDialog
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.CameraScannerDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.hardware.HardwareBarcodeScannerListener
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddProduct: () -> Unit,
    onNavigateToEditProduct: (Long) -> Unit,
    onNavigateToProductDetail: (Long) -> Unit = {},
    currentUser: User? = null,
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    onNavigateToPos: () -> Unit = {},
    onNavigateToDebtLedger: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToRestockPlanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCameraScanner by remember { mutableStateOf(false) }
    val isAdmin = currentUser?.role == Role.ADMIN

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { StorePreferencesHelper(context) }
    val savedLayoutMode by prefs.inventoryLayoutMode.collectAsState(initial = null)
    var localLayoutMode by rememberSaveable { mutableStateOf<String?>(null) }
    val isGridView = (localLayoutMode ?: savedLayoutMode) == "GRID"

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedbackMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedbackMessage()
        }
    }

    BackHandler(enabled = true) {
        onNavigateBack()
    }

    HardwareBarcodeScannerListener(
        onBarcodeScanned = { barcode ->
            viewModel.onSearchQueryChanged(barcode)
        }
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = BackgroundWhite,
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = if (isAdmin) "Manajemen Inventaris" else "Katalog & Stok Produk",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextPrimary
                    )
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
                    // Quick Toggle List / 2-Kolom Grid
                    IconButton(
                        onClick = {
                            val targetMode = if (isGridView) "LIST" else "GRID"
                            localLayoutMode = targetMode
                            coroutineScope.launch {
                                prefs.setInventoryLayoutMode(targetMode)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (isGridView) "Beralih ke Tampilan List" else "Beralih ke Tampilan 2 Kolom",
                            tint = OceanBluePrimary
                        )
                    }

                    if (isAdmin) {
                        IconButton(onClick = onNavigateToRestockPlanner) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAddCheck,
                                contentDescription = "Rencana Restok & Analisis Kategori",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.openCategoryDialog() }) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = "Kelola Kategori",
                                tint = OceanBluePrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onNavigateToAddProduct,
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.offsetAboveBottomBar()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Produk",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input Field
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Cari produk atau barcode...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus",
                                    tint = TextSecondary
                                )
                            }
                        }
                        IconButton(onClick = { showCameraScanner = true }) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Barcode Kamera",
                                tint = OceanBluePrimary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanBluePrimary,
                    unfocusedBorderColor = BorderStroke,
                    focusedContainerColor = BackgroundOffWhite,
                    unfocusedContainerColor = BackgroundOffWhite
                )
            )

            // Cashier Mode Informative Banner
            if (!isAdmin) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SkyBlueContainer)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Mode Kasir: Cek Stok & Harga Jual (Katalog)",
                        fontSize = 11.sp,
                        color = OceanBluePrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            var showCategoryBottomSheet by remember { mutableStateOf(false) }

            if (showCategoryBottomSheet) {
                val counts = remember(uiState.products) {
                    uiState.products.groupBy { it.categoryId }.mapValues { it.value.size }
                }
                CategoryPickerBottomSheet(
                    title = "Pilih Kategori Inventaris",
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    productCounts = counts,
                    totalProductCount = uiState.products.size,
                    onCategorySelected = { viewModel.selectCategory(it) },
                    onDismiss = { showCategoryBottomSheet = false }
                )
            }

            // Product List / Grid with Dynamic Scrollable Header Controls
            val isInitialLoading = uiState.isLoading || savedLayoutMode == null
            Crossfade(
                targetState = isInitialLoading,
                animationSpec = tween(durationMillis = 140),
                label = "inventory_content_crossfade",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) { loading ->
                when {
                    loading -> {
                        Spacer(modifier = Modifier.fillMaxSize())
                    }

                    uiState.products.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            InventoryFilterHeaderSection(
                                uiState = uiState,
                                isAdmin = isAdmin,
                                onCategoryClick = { showCategoryBottomSheet = true },
                                onToggleLowStock = { viewModel.toggleLowStockFilter() },
                                onNavigateToRestockPlanner = onNavigateToRestockPlanner
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Icon(
                                imageVector = Icons.Default.Inventory,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tidak ada produk ditemukan",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tekan tombol + di bawah untuk menambah produk baru",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    isGridView -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                InventoryFilterHeaderSection(
                                    uiState = uiState,
                                    isAdmin = isAdmin,
                                    onCategoryClick = { showCategoryBottomSheet = true },
                                    onToggleLowStock = { viewModel.toggleLowStockFilter() },
                                    onNavigateToRestockPlanner = onNavigateToRestockPlanner
                                )
                            }
                            if (uiState.products.isNotEmpty()) {
                                item(span = { GridItemSpan(2) }) {
                                    InventoryAnalyticsChartCard(
                                        products = uiState.products,
                                        isAdmin = isAdmin
                                    )
                                }
                            }
                            item(span = { GridItemSpan(2) }) {
                                Text(
                                    text = if (uiState.products.isEmpty()) "0 Produk" else "${uiState.products.size} Produk",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            items(
                                items = uiState.products,
                                key = { it.productId }
                            ) { product ->
                                ProductGridItem(
                                    product = product,
                                    isAdmin = isAdmin,
                                    onClick = { onNavigateToProductDetail(product.productId) },
                                    onEdit = { onNavigateToEditProduct(product.productId) },
                                    onRestock = { viewModel.openRestockDialog(product) },
                                    onOpname = { viewModel.openOpnameDialog(product) }
                                )
                            }
                            item(span = { GridItemSpan(2) }) {
                                Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 80.dp)) // padding for FAB + bottom bar
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                InventoryFilterHeaderSection(
                                    uiState = uiState,
                                    isAdmin = isAdmin,
                                    onCategoryClick = { showCategoryBottomSheet = true },
                                    onToggleLowStock = { viewModel.toggleLowStockFilter() },
                                    onNavigateToRestockPlanner = onNavigateToRestockPlanner
                                )
                            }
                            if (uiState.products.isNotEmpty()) {
                                item {
                                    InventoryAnalyticsChartCard(
                                        products = uiState.products,
                                        isAdmin = isAdmin
                                    )
                                }
                            }
                            item {
                                Text(
                                    text = if (uiState.products.isEmpty()) "0 Produk" else "${uiState.products.size} Produk",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            items(
                                items = uiState.products,
                                key = { it.productId }
                            ) { product ->
                                ProductListItem(
                                    product = product,
                                    isAdmin = isAdmin,
                                    onClick = { onNavigateToProductDetail(product.productId) },
                                    onEdit = { onNavigateToEditProduct(product.productId) },
                                    onRestock = { viewModel.openRestockDialog(product) },
                                    onOpname = { viewModel.openOpnameDialog(product) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 80.dp)) // padding for FAB + bottom bar
                            }
                        }
                    }
                }
            }
        }
    }
    }

    // Restock Dialog
    if (uiState.showRestockDialog && uiState.selectedProductForAction != null) {
        RestockDialog(
            product = uiState.selectedProductForAction!!,
            onDismiss = { viewModel.closeRestockDialog() },
            onSubmit = { qty, newCost, notes, expiryDate ->
                viewModel.submitRestock(uiState.selectedProductForAction!!.productId, qty, newCost, notes, expiryDate)
            }
        )
    }

    // Stock Opname Dialog
    if (uiState.showOpnameDialog && uiState.selectedProductForAction != null) {
        StockOpnameDialog(
            product = uiState.selectedProductForAction!!,
            onDismiss = { viewModel.closeOpnameDialog() },
            onSubmit = { actualStock, reason ->
                viewModel.submitStockOpname(uiState.selectedProductForAction!!.productId, actualStock, reason)
            }
        )
    }

    // Category Manage Dialog
    if (uiState.showCategoryDialog) {
        CategoryManageDialog(
            categories = uiState.categories,
            onDismiss = { viewModel.closeCategoryDialog() },
            onAddCategory = { viewModel.addCategory(it) },
            onAddCategories = { viewModel.addCategoriesFromTemplate(it) },
            onUpdateCategory = { id, newName -> viewModel.updateCategory(id, newName) },
            onDeleteCategory = { viewModel.deleteCategory(it) },
            errorMessage = uiState.errorMessage
        )
    }

    // Camera Barcode Scanner Dialog for Search / Lookup
    if (showCameraScanner) {
        CameraScannerDialog(
            onDismiss = { showCameraScanner = false },
            onBarcodeScanned = { barcode ->
                viewModel.onSearchQueryChanged(barcode)
                showCameraScanner = false
            }
        )
    }
}

@Composable
private fun InventoryFilterHeaderSection(
    uiState: InventoryUiState,
    isAdmin: Boolean,
    onCategoryClick: () -> Unit,
    onToggleLowStock: () -> Unit,
    onNavigateToRestockPlanner: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (uiState.expiringBatches.isNotEmpty()) {
            val expiredCount = uiState.expiringBatches.count {
                it.status() == com.tokokharisma.kharismart.domain.model.ExpiryStatus.EXPIRED
            }
            val soonCount = uiState.expiringBatches.size - expiredCount
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (expiredCount > 0) StatusDanger.copy(alpha = 0.1f) else StatusWarning.copy(alpha = 0.14f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (expiredCount > 0) StatusDanger.copy(alpha = 0.4f) else StatusWarning.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = buildString {
                            append("Peringatan Kedaluwarsa: ")
                            if (expiredCount > 0) append("$expiredCount sudah exp")
                            if (expiredCount > 0 && soonCount > 0) append(" • ")
                            if (soonCount > 0) append("$soonCount segera exp (≤30 hari)")
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (expiredCount > 0) StatusDanger else StatusWarningText
                    )
                    val preview = uiState.expiringBatches.take(2).joinToString(", ") {
                        "${it.productName} (${it.expiryDate})"
                    }
                    Text(
                        text = preview + if (uiState.expiringBatches.size > 2) ", ..." else "",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        val selectedCategoryName = uiState.categories.find { it.categoryId == uiState.selectedCategoryId }?.name ?: "Semua Kategori"

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Pop-up Picker Trigger Card
            Surface(
                onClick = onCategoryClick,
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.selectedCategoryId != null && !uiState.filterLowStockOnly) SkyBlueContainer else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (uiState.selectedCategoryId != null && !uiState.filterLowStockOnly) OceanBluePrimary else BorderStroke
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        val hasCategorySelected = uiState.selectedCategoryId != null && !uiState.filterLowStockOnly
                        val catVisual = if (hasCategorySelected) rememberCategoryVisual(selectedCategoryName) else null
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(catVisual?.container ?: SkyBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = catVisual?.icon ?: Icons.Default.GridView,
                                contentDescription = null,
                                tint = catVisual?.accent ?: OceanBluePrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = selectedCategoryName,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.selectedCategoryId != null && !uiState.filterLowStockOnly) OceanBluePrimary else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Kategori Produk",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (uiState.selectedCategoryId != null && !uiState.filterLowStockOnly) OceanBluePrimary.copy(alpha = 0.15f) else SkyBlueContainer,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            OceanBluePrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Pilih",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Pilih",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // "Stok Menipis" Warning Filter Card
            Surface(
                onClick = onToggleLowStock,
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.filterLowStockOnly) StatusWarning.copy(alpha = 0.15f) else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (uiState.filterLowStockOnly) StatusWarning else BorderStroke
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (uiState.filterLowStockOnly) StatusWarning else StatusWarningContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (uiState.filterLowStockOnly) Color.White else StatusWarningText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Menipis",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.filterLowStockOnly) StatusWarning else TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "Stok Habis",
                            fontSize = 10.sp,
                            color = if (uiState.filterLowStockOnly) StatusWarning.copy(alpha = 0.85f) else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Low Stock Restock Planner Banner
        if (uiState.filterLowStockOnly && isAdmin) {
            Surface(
                color = SkyBlueContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(onClick = onNavigateToRestockPlanner)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlaylistAddCheck,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buka Rencana Restok & Analisis Anggaran",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary
                        )
                    }
                    Text(
                        text = "Kelola ->",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OceanBluePrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductListItem(
    product: Product,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onOpname: () -> Unit
) {
    val context = LocalContext.current
    val photoFile = remember(product.photo) {
        ImageStorageHelper.getPhotoFile(context, product.photo)
    }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image Thumbnail
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (photoFile != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoFile)
                            .crossfade(true)
                            .build(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    StockStatusPill(
                        stock = product.stock,
                        minStock = product.minStock
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = product.categoryName,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (product.barcode != null) {
                        Text(text = "•", fontSize = 12.sp, color = TextSecondary)
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = product.barcode,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = product.price.toRupiah(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary
                        )
                        if (isAdmin) {
                            Text(
                                text = "Modal: ${product.costPrice.toRupiah()}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    if (isAdmin) {
                        // Context Menu for Quick Restock / Opname
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opsi",
                                    tint = TextSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Detail Barang") },
                                    onClick = {
                                        showMenu = false
                                        onClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Restock Masuk") },
                                    onClick = {
                                        showMenu = false
                                        onRestock()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Stock Opname") },
                                    onClick = {
                                        showMenu = false
                                        onOpname()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Edit Produk") },
                                    onClick = {
                                        showMenu = false
                                        onEdit()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductGridItem(
    product: Product,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onOpname: () -> Unit
) {
    val context = LocalContext.current
    val photoFile = remember(product.photo) {
        ImageStorageHelper.getPhotoFile(context, product.photo)
    }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Product Image Thumbnail (with floating Stock badge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (photoFile != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoFile)
                            .crossfade(true)
                            .build(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Floating StockStatusPill in top-end corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    StockStatusPill(
                        stock = product.stock,
                        minStock = product.minStock
                    )
                }
            }

            // Card Body Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                // Category Tag
                Text(
                    text = product.categoryName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = OceanBluePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Product Name (2 lines fixed to keep uniform grid card height)
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Barcode (if available)
                if (product.barcode != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = product.barcode,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                } else {
                    Spacer(modifier = Modifier.height(15.dp)) // keep alignment uniform across grid cards
                }

                // Price and Quick Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = product.price.toRupiah(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isAdmin) {
                            Text(
                                text = "Modal: ${product.costPrice.toRupiah()}",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isAdmin) {
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opsi",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Detail Barang") },
                                    onClick = {
                                        showMenu = false
                                        onClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Restock Masuk") },
                                    onClick = {
                                        showMenu = false
                                        onRestock()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Stock Opname") },
                                    onClick = {
                                        showMenu = false
                                        onOpname()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Edit Produk") },
                                    onClick = {
                                        showMenu = false
                                        onEdit()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryFilterChip(
    label: String,
    isSelected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    activeColor: Color = OceanBluePrimary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) activeColor else SurfaceVariant,
        contentColor = if (isSelected) Color.White else TextPrimary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else TextPrimary
            )
        }
    }
}
