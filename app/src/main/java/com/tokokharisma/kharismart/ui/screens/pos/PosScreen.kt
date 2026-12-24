package com.tokokharisma.kharismart.ui.screens.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import com.tokokharisma.kharismart.ui.components.KharismartSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tokokharisma.kharismart.domain.model.CartItem
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.CategoryPickerBottomSheet
import com.tokokharisma.kharismart.ui.components.rememberCategoryVisual
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.components.offsetAboveBottomBar
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.CameraScannerDialog
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.CheckoutDialog
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.CheckoutSuccessDialog
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.DiscountDialog
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.PriceOverrideDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.hardware.HardwareBarcodeScannerListener
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: PosViewModel,
    currentUser: User,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    onNavigateToDebtLedger: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isPhoneCartSheetOpen by remember { mutableStateOf(false) }

    val prefs = remember { StorePreferencesHelper(context) }
    val savedPosLayoutMode by prefs.posLayoutMode.collectAsState(initial = "GRID")
    var isGridView by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(savedPosLayoutMode) {
        isGridView = savedPosLayoutMode != "LIST"
    }

    // VFX: Bouncy scale animation for cart when item is scanned or added
    val cartBadgeScale = remember { Animatable(1f) }
    LaunchedEffect(uiState.totalItemsCount) {
        if (uiState.totalItemsCount > 0) {
            cartBadgeScale.animateTo(1.32f, spring(stiffness = Spring.StiffnessMediumLow))
            cartBadgeScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    // Display feedback messages
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    HardwareBarcodeScannerListener(
        onBarcodeScanned = { barcode ->
            viewModel.onBarcodeScanned(barcode)
        }
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = BackgroundWhite,
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = {
                        Column {
                            Text(
                                text = "Kasir & POS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Kasir: ${currentUser.name} • Toko Kharisma",
                                fontSize = 12.sp,
                                color = TextSecondary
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
                        IconButton(
                            onClick = {
                                val targetGrid = !isGridView
                                isGridView = targetGrid
                                scope.launch {
                                    prefs.setPosLayoutMode(if (targetGrid) "GRID" else "LIST")
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                contentDescription = if (isGridView) "Beralih ke Tampilan List" else "Beralih ke Tampilan Grid",
                                tint = OceanBluePrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
                )
            },
            snackbarHost = { KharismartSnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val isWideScreen = maxWidth >= 720.dp

                if (isWideScreen) {
                    // Two-column side-by-side layout (Tablet/Landscape)
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left 60%: Catalog
                        Box(
                            modifier = Modifier
                                .weight(6f)
                                .fillMaxHeight()
                        ) {
                            CatalogSection(
                                uiState = uiState,
                                isGridView = isGridView,
                                onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                                onCategorySelected = { viewModel.onCategorySelected(it) },
                                onToggleNoBarcodeFilter = { viewModel.toggleNoBarcodeFilter() },
                                onAddToCart = { viewModel.addToCart(it) },
                                onOpenScanner = { viewModel.openCameraScanner() }
                            )
                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(BorderStroke)
                        )

                        // Right 40%: Cart Panel
                        Box(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxHeight()
                                .background(SurfaceVariant.copy(alpha = 0.35f))
                        ) {
                            CartPanel(
                                uiState = uiState,
                                onUpdateQuantity = { key, delta -> viewModel.updateQuantityByKey(key, delta) },
                                onRemoveItem = { key -> viewModel.removeFromCartByKey(key) },
                                onSwitchUnit = { key, unit -> viewModel.switchCartItemUnit(key, unit) },
                                onClearCart = { viewModel.clearCart() },
                                onOpenDiscount = { viewModel.openDiscountDialog() },
                                onOpenOverridePrice = { item -> viewModel.openPriceOverrideDialog(item) },
                                onOpenCheckout = { viewModel.openCheckoutDialog() }
                            )
                        }
                    }
                } else {
                    // Single-column layout (Phone/Portrait)
                    Box(modifier = Modifier.fillMaxSize()) {
                        CatalogSection(
                            uiState = uiState,
                            isGridView = isGridView,
                            onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                            onCategorySelected = { viewModel.onCategorySelected(it) },
                            onToggleNoBarcodeFilter = { viewModel.toggleNoBarcodeFilter() },
                            onAddToCart = { viewModel.addToCart(it) },
                            onOpenScanner = { viewModel.openCameraScanner() }
                        )

                        // Floating Persistent Bottom Cart Bar
                        AnimatedVisibility(
                            visible = uiState.cartItems.isNotEmpty(),
                            enter = slideInVertically(initialOffsetY = { it }),
                            exit = slideOutVertically(targetOffsetY = { it }),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .offsetAboveBottomBar()
                                .padding(16.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        isPhoneCartSheetOpen = true
                                    },
                                color = OceanBluePrimary,
                                shadowElevation = 8.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        BadgedBox(
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = cartBadgeScale.value
                                                scaleY = cartBadgeScale.value
                                            },
                                            badge = {
                                                Badge(
                                                    containerColor = Color.White,
                                                    contentColor = OceanBluePrimary
                                                ) {
                                                    Text(
                                                        text = uiState.totalItemsCount.toString(),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ShoppingCart,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "Total Belanja",
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                            Text(
                                                text = uiState.finalTotal.toRupiah(),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.openCheckoutDialog() },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = OceanBluePrimary
                                        )
                                    ) {
                                        Text(
                                            text = "Bayar",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Phone Cart BottomSheet
                    if (isPhoneCartSheetOpen) {
                        ModalBottomSheet(
                            onDismissRequest = { isPhoneCartSheetOpen = false },
                            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                            containerColor = BackgroundWhite
                        ) {
                            CartPanel(
                                uiState = uiState,
                                onUpdateQuantity = { key, delta -> viewModel.updateQuantityByKey(key, delta) },
                                onRemoveItem = { key -> viewModel.removeFromCartByKey(key) },
                                onSwitchUnit = { key, unit -> viewModel.switchCartItemUnit(key, unit) },
                                onClearCart = { viewModel.clearCart() },
                                onOpenDiscount = { viewModel.openDiscountDialog() },
                                onOpenOverridePrice = { item -> viewModel.openPriceOverrideDialog(item) },
                                onOpenCheckout = {
                                    isPhoneCartSheetOpen = false
                                    viewModel.openCheckoutDialog()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Dialogs ---

    if (uiState.isCheckoutDialogOpen) {
        CheckoutDialog(
            totalAmount = uiState.finalTotal,
            isLoading = uiState.isLoading,
            onDismiss = { viewModel.dismissCheckoutDialog() },
            onConfirmCheckout = { method, paidAmount, customerName, dueDate, notes ->
                viewModel.checkout(
                    userId = currentUser.userId,
                    method = method,
                    paidAmount = paidAmount,
                    customerName = customerName,
                    dueDate = dueDate,
                    notes = notes
                )
            }
        )
    }

    if (uiState.isDiscountDialogOpen) {
        DiscountDialog(
            subtotal = uiState.subtotal,
            currentDiscount = uiState.discount,
            onDismiss = { viewModel.dismissDiscountDialog() },
            onApplyDiscount = { viewModel.applyDiscount(it) }
        )
    }

    uiState.itemForPriceOverride?.let { item ->
        if (uiState.isPriceOverrideDialogOpen) {
            PriceOverrideDialog(
                item = item,
                onDismiss = { viewModel.dismissPriceOverrideDialog() },
                onApplyNewPrice = { newPrice ->
                    viewModel.overrideItemPriceByKey(item.cartKey, newPrice)
                }
            )
        }
    }

    if (uiState.isCameraScannerOpen) {
        CameraScannerDialog(
            onDismiss = { viewModel.dismissCameraScanner() },
            onBarcodeScanned = { barcode ->
                viewModel.onBarcodeScanned(barcode)
            }
        )
    }

    val storeName by prefs.storeName.collectAsState(initial = "TOKO KHARISMA")
    val storeAddress by prefs.storeAddress.collectAsState(initial = "Jl. Raya Kharisma • POS Kharismart")
    val receiptFooter by prefs.receiptFooter.collectAsState(initial = "Terima kasih atas kunjungan Anda")

    uiState.lastTransaction?.let { tx ->
        if (uiState.isSuccessDialogOpen) {
            CheckoutSuccessDialog(
                transaction = tx,
                onNewTransaction = { viewModel.dismissSuccessDialog() },
                onPrintReceipt = {
                    ReceiptPrinter.printReceipt(
                        context = context,
                        transaction = tx,
                        isReprint = false,
                        storeName = storeName,
                        storeAddress = storeAddress,
                        footerText = receiptFooter
                    )
                },
                onShareReceipt = {
                    ReceiptPrinter.shareReceiptText(
                        context = context,
                        transaction = tx,
                        isReprint = false,
                        storeName = storeName,
                        storeAddress = storeAddress,
                        footerText = receiptFooter
                    )
                }
            )
        }
    }
}

// --- Catalog Section ---

@Composable
private fun CatalogSection(
    uiState: PosUiState,
    isGridView: Boolean = true,
    onSearchQueryChanged: (String) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onToggleNoBarcodeFilter: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCategoryBottomSheet by remember { mutableStateOf(false) }

    if (showCategoryBottomSheet) {
        val counts = remember(uiState.products) {
            uiState.products.groupBy { it.categoryId }.mapValues { it.value.size }
        }
        CategoryPickerBottomSheet(
            title = "Pilih Kategori Produk",
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            productCounts = counts,
            totalProductCount = uiState.products.size,
            onCategorySelected = onCategorySelected,
            onDismiss = { showCategoryBottomSheet = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // Products Catalog with Dynamic Scrollable Header Controls
        if (uiState.products.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()) {
                PosCatalogControlsHeader(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onOpenScanner = onOpenScanner,
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    filterNoBarcodeOnly = uiState.filterNoBarcodeOnly,
                    onCategoryClick = { showCategoryBottomSheet = true },
                    onToggleNoBarcodeFilter = onToggleNoBarcodeFilter
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inventory,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada produk",
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Cari kata kunci lain atau pilih kategori lain",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = LocalBottomBarBaseHeight.current + 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        PosCatalogControlsHeader(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChanged = onSearchQueryChanged,
                            onOpenScanner = onOpenScanner,
                            categories = uiState.categories,
                            selectedCategoryId = uiState.selectedCategoryId,
                            filterNoBarcodeOnly = uiState.filterNoBarcodeOnly,
                            onCategoryClick = { showCategoryBottomSheet = true },
                            onToggleNoBarcodeFilter = onToggleNoBarcodeFilter
                        )
                    }
                    items(uiState.products, key = { it.productId }) { product ->
                        ProductPosCard(
                            product = product,
                            onAddToCart = { onAddToCart(product) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = LocalBottomBarBaseHeight.current + 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        PosCatalogControlsHeader(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChanged = onSearchQueryChanged,
                            onOpenScanner = onOpenScanner,
                            categories = uiState.categories,
                            selectedCategoryId = uiState.selectedCategoryId,
                            filterNoBarcodeOnly = uiState.filterNoBarcodeOnly,
                            onCategoryClick = { showCategoryBottomSheet = true },
                            onToggleNoBarcodeFilter = onToggleNoBarcodeFilter
                        )
                    }
                    items(uiState.products, key = { it.productId }) { product ->
                        ProductPosListItem(
                            product = product,
                            onAddToCart = { onAddToCart(product) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosCatalogControlsHeader(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onOpenScanner: () -> Unit,
    categories: List<com.tokokharisma.kharismart.domain.model.Category>,
    selectedCategoryId: Long?,
    filterNoBarcodeOnly: Boolean,
    onCategoryClick: () -> Unit,
    onToggleNoBarcodeFilter: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(4.dp))

        // Search & Scanner Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("Cari barang atau scan barcode...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanBluePrimary,
                    unfocusedBorderColor = BorderStroke
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = onOpenScanner,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SkyBlueContainer)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Pindai Barcode",
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Pop-up & Quick Eceran / Non-Barcode Row
        val selectedCategoryName = categories.find { it.categoryId == selectedCategoryId }?.name ?: "Semua Kategori"

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Pop-up Picker Trigger Card
            Surface(
                onClick = onCategoryClick,
                shape = RoundedCornerShape(12.dp),
                color = if (selectedCategoryId != null) SkyBlueContainer else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selectedCategoryId != null) OceanBluePrimary else BorderStroke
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
                        val catVisual = if (selectedCategoryId != null) rememberCategoryVisual(selectedCategoryName) else null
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
                                color = if (selectedCategoryId != null) OceanBluePrimary else TextPrimary,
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
                        color = if (selectedCategoryId != null) OceanBluePrimary.copy(alpha = 0.15f) else SkyBlueContainer,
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

            // Quick Eceran / Non-Barcode Filter Chip
            Surface(
                onClick = onToggleNoBarcodeFilter,
                shape = RoundedCornerShape(12.dp),
                color = if (filterNoBarcodeOnly) SkyBlueContainer else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (filterNoBarcodeOnly) OceanBluePrimary else BorderStroke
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
                            .background(if (filterNoBarcodeOnly) OceanBluePrimary else Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null,
                            tint = if (filterNoBarcodeOnly) Color.White else OceanBluePrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Eceran",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (filterNoBarcodeOnly) OceanBluePrimary else TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "No Barcode",
                            fontSize = 10.sp,
                            color = if (filterNoBarcodeOnly) OceanBluePrimary.copy(alpha = 0.8f) else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Suppress("Unused")
@Composable
private fun CategoryChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) OceanBluePrimary else SurfaceVariant,
        contentColor = if (isSelected) Color.White else TextPrimary
    ) {
        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun ProductPosCard(
    product: Product,
    onAddToCart: () -> Unit
) {
    val context = LocalContext.current
    val photoFile = remember(product.photo) {
        ImageStorageHelper.getPhotoFile(context, product.photo)
    }
    val isOutOfStock = product.stock <= 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOutOfStock) SurfaceVariant.copy(alpha = 0.5f) else BackgroundWhite
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderStroke)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Product Image Thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (photoFile != null && photoFile.exists()) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Add indicator or Habis overlay
                if (isOutOfStock) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "STOK HABIS",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Product Name
            Text(
                text = product.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (isOutOfStock) TextSecondary else TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Stock Pill
            StockStatusPill(stock = product.stock, minStock = product.minStock)

            Spacer(modifier = Modifier.height(6.dp))

            // Price & Quick Add Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.price.toRupiah(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isOutOfStock) TextSecondary else OceanBluePrimary
                )

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isOutOfStock) SurfaceVariant else SkyBlueContainer)
                        .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah",
                        tint = if (isOutOfStock) TextSecondary else OceanBluePrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductPosListItem(
    product: Product,
    onAddToCart: () -> Unit
) {
    val context = LocalContext.current
    val photoFile = remember(product.photo) {
        ImageStorageHelper.getPhotoFile(context, product.photo)
    }
    val isOutOfStock = product.stock <= 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOutOfStock) SurfaceVariant.copy(alpha = 0.5f) else BackgroundWhite
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderStroke)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image Thumbnail
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (photoFile != null && photoFile.exists()) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (isOutOfStock) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "HABIS",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isOutOfStock) TextSecondary else TextPrimary
                )
                val barcodeText = product.barcode
                if (!barcodeText.isNullOrBlank()) {
                    Text(
                        text = barcodeText,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = product.price.toRupiah(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = if (isOutOfStock) TextSecondary else OceanBluePrimary
                    )
                    StockStatusPill(stock = product.stock, minStock = product.minStock)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Quick Add Button
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isOutOfStock) SurfaceVariant else SkyBlueContainer)
                    .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah",
                    tint = if (isOutOfStock) TextSecondary else OceanBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// --- Cart Panel ---

@Composable
private fun CartPanel(
    uiState: PosUiState,
    onUpdateQuantity: (cartKey: String, delta: Int) -> Unit,
    onRemoveItem: (cartKey: String) -> Unit,
    onSwitchUnit: (cartKey: String, unit: com.tokokharisma.kharismart.domain.model.ProductUnit?) -> Unit,
    onClearCart: () -> Unit,
    onOpenDiscount: () -> Unit,
    onOpenOverridePrice: (CartItem) -> Unit,
    onOpenCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Cart Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keranjang (${uiState.totalItemsCount})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            if (uiState.cartItems.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Text("Kosongkan", color = StatusDanger, fontSize = 12.sp)
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderStroke)

        // Cart Item List
        if (uiState.cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Keranjang masih kosong",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Pilih barang dari katalog atau scan barcode",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.cartItems, key = { it.cartKey }) { cartItem ->
                    CartItemRow(
                        item = cartItem,
                        onUpdateQuantity = { delta -> onUpdateQuantity(cartItem.cartKey, delta) },
                        onRemove = { onRemoveItem(cartItem.cartKey) },
                        onSwitchUnit = { unit -> onSwitchUnit(cartItem.cartKey, unit) },
                        onOverridePrice = { onOpenOverridePrice(cartItem) }
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderStroke)

        // Financial Calculation Summary
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtotal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Subtotal", fontSize = 13.sp, color = TextSecondary)
                Text(text = uiState.subtotal.toRupiah(), fontSize = 13.sp, color = TextPrimary)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Diskon Row (with edit icon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenDiscount),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Diskon Belanja", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Diskon",
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = if (uiState.discount > 0) "-${uiState.discount.toRupiah()}" else "Rp 0",
                    fontSize = 13.sp,
                    fontWeight = if (uiState.discount > 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (uiState.discount > 0) StatusSafe else TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Grand Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Tagihan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = uiState.finalTotal.toRupiah(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OceanBluePrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bayar / Checkout Button
            Button(
                onClick = onOpenCheckout,
                enabled = uiState.canCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White,
                    disabledContainerColor = SurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bayar / Checkout",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onUpdateQuantity: (Int) -> Unit,
    onRemove: () -> Unit,
    onSwitchUnit: (com.tokokharisma.kharismart.domain.model.ProductUnit?) -> Unit,
    onOverridePrice: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderStroke)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Product Name & Delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = StatusDanger,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Price per item & Subtotal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price per unit with override option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOverridePrice)
                        .padding(2.dp)
                ) {
                    if (item.customPrice != null) {
                        Text(
                            text = item.product.price.toRupiah(),
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.effectivePrice.toRupiah(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary
                        )
                    } else if (item.isWholesaleApplied) {
                        Text(
                            text = item.product.price.toRupiah(),
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.effectivePrice.toRupiah()} / ${item.unitName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusSafe
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusSafe.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Grosir",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusSafe,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "${item.effectivePrice.toRupiah()} / ${item.unitName}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Ubah Harga",
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }

                // Subtotal
                Text(
                    text = item.subtotal.toRupiah(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.product.units.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val baseSelected = item.selectedUnit == null
                        Surface(
                            onClick = { onSwitchUnit(null) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (baseSelected) OceanBluePrimary else SurfaceVariant
                        ) {
                            Text(
                                text = item.product.baseUnit,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (baseSelected) Color.White else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        item.product.units.forEach { u ->
                            val isSelected = item.selectedUnit?.unitId == u.unitId
                            Surface(
                                onClick = { onSwitchUnit(u) },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) OceanBluePrimary else SurfaceVariant
                            ) {
                                Text(
                                    text = u.unitName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariant)
                        .clickable { onUpdateQuantity(-1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Kurang",
                        tint = TextPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }

                Text(
                    text = item.quantity.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer)
                        .clickable { onUpdateQuantity(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah",
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                }
            }
        }
    }
}
