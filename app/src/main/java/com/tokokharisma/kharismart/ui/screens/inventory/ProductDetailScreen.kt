package com.tokokharisma.kharismart.ui.screens.inventory

import androidx.activity.compose.BackHandler
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.StockMovement
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.rememberCategoryVisual
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke as ThemeBorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel,
    currentUser: User,
    onNavigateBack: () -> Unit,
    onNavigateToEditProduct: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isAdmin = currentUser.role == Role.ADMIN

    BackHandler(enabled = true) {
        onNavigateBack()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val photoFile = remember(uiState.product?.photo) {
        ImageStorageHelper.getPhotoFile(context, uiState.product?.photo)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundOffWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Barang",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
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
                    if (isAdmin && uiState.product != null) {
                        IconButton(onClick = { onNavigateToEditProduct(uiState.product!!.productId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Produk",
                                tint = OceanBluePrimary
                            )
                        }
                        IconButton(onClick = { viewModel.openDeleteDialog() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Produk",
                                tint = StatusDanger
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        bottomBar = {
            if (isAdmin && uiState.product != null) {
                Surface(
                    color = BackgroundWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.openRestockDialog() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OceanBluePrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Restock",
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                        }

                        Button(
                            onClick = { onNavigateToEditProduct(uiState.product!!.productId) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit Produk",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) }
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
        } else if (uiState.product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Barang tidak ditemukan atau telah dihapus",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            val product = uiState.product!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Image Section with Badges
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = TextSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Belum Ada Foto Produk",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Category Badge (Top Left)
                        val detailCatName = product.categoryName.ifBlank { "Umum" }
                        val detailCatVisual = rememberCategoryVisual(detailCatName)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = detailCatVisual.container.copy(alpha = 0.94f),
                            border = BorderStroke(0.5.dp, detailCatVisual.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = detailCatVisual.icon,
                                    contentDescription = null,
                                    tint = detailCatVisual.accent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = detailCatName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = detailCatVisual.accent
                                )
                            }
                        }

                        // Stock Status Badge (Top Right)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            StockStatusPill(stock = product.stock, minStock = product.minStock)
                        }
                    }
                }

                // 2. Main Info Card (Nama & Barcode)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = product.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = ThemeBorderStroke, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Barcode Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.QrCode,
                                    contentDescription = null,
                                    tint = OceanBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Barcode / SKU",
                                        fontSize = 10.5.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = product.barcode ?: "Tanpa Barcode",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (product.barcode != null) TextPrimary else TextSecondary
                                    )
                                }
                            }

                            if (!product.barcode.isNullOrBlank()) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(product.barcode))
                                        KharismartNotificationManager.showSuccess("Barcode disalin ke clipboard")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Salin Barcode",
                                        tint = OceanBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Price & Profit Margins Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sell,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Informasi Harga & Keuntungan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Harga Jual (Konsumen)",
                                    fontSize = 11.5.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = product.price.toRupiah(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanBluePrimary
                                )
                            }

                            if (isAdmin) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Harga Modal (Beli)",
                                        fontSize = 11.5.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = product.costPrice.toRupiah(),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(12.dp))

                            val profit = uiState.profitPerUnit
                            val marginPct = uiState.profitMarginPercent
                            val isProfitable = profit >= 0

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isProfitable) SkyBlueContainer else StatusDangerContainer,
                                border = BorderStroke(1.dp, if (isProfitable) OceanBluePrimary.copy(alpha = 0.2f) else StatusDanger.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isProfitable) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                            contentDescription = null,
                                            tint = if (isProfitable) StatusSafe else StatusDanger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Margin Keuntungan / Item",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "${profit.toRupiah()} (${String.format(java.util.Locale.US, "%.1f", marginPct)}%)",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isProfitable) StatusSafe else StatusDanger
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Potensi Laba Stok",
                                            fontSize = 10.5.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = uiState.totalPotentialProfit.toRupiah(),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isProfitable) StatusSafe else StatusDanger
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Stock Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ketersediaan Stok Gudang",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Current Stock Column
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Stok Saat Ini", fontSize = 11.sp, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${product.stock} unit",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            product.stock <= 0 -> StatusDanger
                                            product.stock <= product.minStock -> StatusWarning
                                            else -> StatusSafe
                                        }
                                    )
                                }
                            }

                            // Min Stock Column
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Batas Minimum", fontSize = 11.sp, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${product.minStock} unit",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBlueLight.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Total Aset Modal Stok:",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = uiState.totalStockCostValue.toRupiah(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OceanBluePrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Stock Movement History Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, ThemeBorderStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = OceanBluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Riwayat Mutasi Stok",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${uiState.stockMovements.size} entri",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (uiState.stockMovements.isEmpty()) {
                            Text(
                                text = "Belum ada riwayat mutasi stok untuk produk ini.",
                                fontSize = 12.5.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.stockMovements.take(15).forEach { movement ->
                                    StockMovementItemView(movement = movement)
                                }
                            }
                        }
                    }
                }

                val currentProd = uiState.product
                if (currentProd != null && (currentProd.units.isNotEmpty() || currentProd.priceTiers.isNotEmpty())) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                        border = BorderStroke(1.dp, ThemeBorderStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Satuan & Harga Grosir",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Satuan dasar: ${currentProd.baseUnit} (${currentProd.price.toRupiah()})",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            currentProd.units.forEach { u ->
                                Text(
                                    text = "• ${u.unitName} (${u.conversionQty} ${currentProd.baseUnit}): ${u.sellingPrice.toRupiah()}${if (!u.barcode.isNullOrBlank()) " • ${u.barcode}" else ""}",
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                            currentProd.priceTiers.forEach { t ->
                                Text(
                                    text = "• Grosir ≥ ${t.minQty} ${currentProd.baseUnit}: ${t.unitPrice.toRupiah()}/${currentProd.baseUnit}",
                                    fontSize = 12.sp,
                                    color = StatusSafe
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (currentProd != null && (currentProd.trackExpiry || uiState.batches.isNotEmpty())) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                        border = BorderStroke(1.dp, ThemeBorderStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Batch Kedaluwarsa (FEFO)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            if (uiState.batches.isEmpty()) {
                                Text("Belum ada batch ber-tanggal kedaluwarsa. Isi saat Restock.", fontSize = 12.sp, color = TextSecondary)
                            } else {
                                uiState.batches.forEach { batch ->
                                    val expStatus = batch.status()
                                    val statusColor = when (expStatus) {
                                        com.tokokharisma.kharismart.domain.model.ExpiryStatus.EXPIRED -> StatusDanger
                                        com.tokokharisma.kharismart.domain.model.ExpiryStatus.EXPIRING_SOON -> StatusWarningText
                                        com.tokokharisma.kharismart.domain.model.ExpiryStatus.SAFE -> StatusSafe
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Exp: ${batch.expiryDate} • ${batch.remainingQty} ${currentProd.baseUnit}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            if (!batch.notes.isNullOrBlank()) Text(batch.notes, fontSize = 11.sp, color = TextSecondary)
                                        }
                                        Text(expStatus.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = statusColor)
                                        TextButton(onClick = { viewModel.deleteBatch(batch) }) {
                                            Text("Hapus", fontSize = 11.sp, color = StatusDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Restock Dialog
    if (uiState.showRestockDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeRestockDialog() },
            title = {
                Text(
                    text = "Restock: ${uiState.product?.name ?: ""}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.restockQuantity,
                        onValueChange = { viewModel.onRestockQuantityChanged(it) },
                        label = { Text("Jumlah Masuk (unit) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = ThemeBorderStroke
                        )
                    )

                    OutlinedTextField(
                        value = uiState.restockCostPrice,
                        onValueChange = { viewModel.onRestockCostPriceChanged(it) },
                        label = { Text("Harga Modal Beli Baru (Opsional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = ThemeBorderStroke
                        )
                    )

                    if (uiState.product?.trackExpiry == true) {
                        OutlinedTextField(
                            value = uiState.restockExpiryDate,
                            onValueChange = { viewModel.onRestockExpiryDateChanged(it) },
                            label = { Text("Tgl Kedaluwarsa Batch (Opsional)") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = ThemeBorderStroke
                            )
                        )
                    }

                    OutlinedTextField(
                        value = uiState.restockNotes,
                        onValueChange = { viewModel.onRestockNotesChanged(it) },
                        label = { Text("Catatan / Nama Supplier") },
                        placeholder = { Text("Contoh: Dari Agen Sumber Rejeki") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = ThemeBorderStroke
                        )
                    )

                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage ?: "",
                            fontSize = 12.sp,
                            color = StatusDanger
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.submitRestock() },
                    enabled = !uiState.isRestocking,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                ) {
                    if (uiState.isRestocking) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan Restock", color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeRestockDialog() }) {
                    Text("Batal")
                }
            },
            containerColor = BackgroundWhite
        )
    }

    // Delete Confirmation Dialog
    if (uiState.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.closeDeleteDialog() },
            title = {
                Text(
                    text = "Hapus Produk?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus '${uiState.product?.name}'? Jika produk memiliki riwayat transaksi, produk akan dinonaktifkan secara aman agar tidak merusak laporan penjualan.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmDelete(onSuccess = onNavigateBack)
                    },
                    enabled = !uiState.isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Hapus", color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeDeleteDialog() }) {
                    Text("Batal")
                }
            },
            containerColor = BackgroundWhite
        )
    }
}

@Composable
private fun StockMovementItemView(movement: StockMovement) {
    val isPositive = movement.quantityChange > 0
    val changeText = if (isPositive) "+${movement.quantityChange}" else "${movement.quantityChange}"
    val typeLabel = when (movement.type) {
        "restock" -> "Restock Masuk"
        "sale" -> "Penjualan Kasir"
        "opname" -> "Stock Opname"
        "adjustment" -> "Penyesuaian"
        else -> movement.type.replaceFirstChar { it.uppercase() }
    }
    val badgeColor = when (movement.type) {
        "restock" -> StatusSafe
        "sale" -> OceanBluePrimary
        "opname" -> StatusWarning
        else -> TextSecondary
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SurfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = typeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = movement.createdAt.toFormattedDate(),
                        fontSize = 10.5.sp,
                        color = TextSecondary
                    )
                }
                if (!movement.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = movement.notes,
                        fontSize = 11.5.sp,
                        color = TextPrimary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$changeText unit",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) StatusSafe else StatusDanger
                )
                Text(
                    text = "Sisa: ${movement.stockAfter}",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
