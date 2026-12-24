package com.tokokharisma.kharismart.ui.screens.inventory

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.text.style.TextOverflow
import com.tokokharisma.kharismart.ui.components.CategoryPickerBottomSheet
import com.tokokharisma.kharismart.ui.screens.inventory.dialogs.CategoryTemplateDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tokokharisma.kharismart.ui.screens.pos.dialogs.CameraScannerDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.hardware.HardwareBarcodeScannerListener
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    viewModel: AddEditProductViewModel,
    onNavigateBack: () -> Unit,
    onDeleteProduct: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCategoryPickerBottomSheet by remember { mutableStateOf(false) }
    var showCategoryTemplateDialog by remember { mutableStateOf(false) }
    var showCameraScanner by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageSelected(context, uri)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    val photoFile = remember(uiState.photoFileName) {
        ImageStorageHelper.getPhotoFile(context, uiState.photoFileName)
    }

    HardwareBarcodeScannerListener(
        onBarcodeScanned = { barcode ->
            viewModel.onBarcodeChanged(barcode)
        }
    ) {
        Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Edit Produk" else "Tambah Produk Baru",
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
                    if (uiState.isEditMode) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Produk",
                                tint = StatusDanger
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Photo Picker Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceVariant)
                    .border(1.dp, BorderStroke, RoundedCornerShape(16.dp))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (photoFile != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoFile)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto Produk",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Remove Photo Floating Button
                    IconButton(
                        onClick = { viewModel.removePhoto(context) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Foto",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SkyBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ketuk untuk Memilih Foto Produk",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Text(
                            text = "Otomatis dikompresi (<1MB)",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Name Field
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.onNameChanged(it) },
                label = { Text("Nama Produk *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanBluePrimary,
                    unfocusedBorderColor = BorderStroke
                )
            )

            // Category Picker Trigger Card (Consistently matching Inventory & POS styling)
            val selectedCategory = uiState.categories.find { it.categoryId == uiState.categoryId }
            val hasSelectedCategory = selectedCategory != null

            Surface(
                onClick = {
                    if (uiState.categories.isEmpty()) {
                        showCategoryTemplateDialog = true
                    } else {
                        showCategoryPickerBottomSheet = true
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = if (hasSelectedCategory) SkyBlueContainer else SurfaceVariant.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (hasSelectedCategory) OceanBluePrimary else BorderStroke
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (hasSelectedCategory) OceanBluePrimary else BackgroundWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = if (hasSelectedCategory) Color.White else OceanBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = selectedCategory?.name ?: "Pilih Kategori Produk *",
                                fontSize = 13.5.sp,
                                fontWeight = if (hasSelectedCategory) FontWeight.Bold else FontWeight.Medium,
                                color = if (hasSelectedCategory) OceanBluePrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (uiState.categories.isEmpty()) {
                                    "Belum ada kategori — ketuk untuk template"
                                } else {
                                    "Kategori Produk"
                                },
                                fontSize = 10.5.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasSelectedCategory) OceanBluePrimary.copy(alpha = 0.15f) else BackgroundWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (hasSelectedCategory) OceanBluePrimary.copy(alpha = 0.3f) else BorderStroke),
                        modifier = Modifier.padding(start = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (uiState.categories.isEmpty()) "Template" else "Pilih",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasSelectedCategory) OceanBluePrimary else TextPrimary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Pilih",
                                tint = if (hasSelectedCategory) OceanBluePrimary else TextPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            if (showCategoryPickerBottomSheet) {
                CategoryPickerBottomSheet(
                    title = "Pilih Kategori Produk",
                    subtitle = "Tentukan kategori untuk produk ini",
                    categories = uiState.categories,
                    selectedCategoryId = uiState.categoryId,
                    allowAllCategories = false,
                    onCategorySelected = { catId ->
                        if (catId != null) {
                            viewModel.onCategorySelected(catId)
                        }
                    },
                    onDismiss = { showCategoryPickerBottomSheet = false }
                )
            }

            if (showCategoryTemplateDialog) {
                CategoryTemplateDialog(
                    existingCategories = uiState.categories,
                    onDismiss = { showCategoryTemplateDialog = false },
                    onApplyTemplate = { selectedNames ->
                        viewModel.addCategoriesFromTemplate(selectedNames)
                    }
                )
            }

            // Barcode Field with In-Form Scanner and Random Generator button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = uiState.barcode,
                    onValueChange = { viewModel.onBarcodeChanged(it) },
                    label = { Text("Barcode / SKU (Opsional)") },
                    placeholder = { Text("Ketik atau scan barcode...") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showCameraScanner = true }) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Pindai Barcode Kamera",
                                tint = OceanBluePrimary
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { viewModel.generateRandomBarcode() },
                    shape = OutlinedTextFieldDefaults.shape,
                    modifier = Modifier.height(56.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Acak",
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Acak", color = OceanBluePrimary, fontSize = 13.sp)
                }
            }

            // Price & Cost Price Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.price,
                    onValueChange = { viewModel.onPriceChanged(it) },
                    label = { Text("Harga Jual (Rp) *") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    visualTransformation = RupiahAmountVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )

                OutlinedTextField(
                    value = uiState.costPrice,
                    onValueChange = { viewModel.onCostPriceChanged(it) },
                    label = { Text("Harga Modal (Rp) *") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    visualTransformation = RupiahAmountVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )
            }

            // Dynamic Live Profit Margin Preview
            val priceVal = uiState.price.toLongOrNull() ?: 0L
            val costVal = uiState.costPrice.toLongOrNull() ?: 0L
            if (priceVal > 0 && costVal > 0) {
                val margin = priceVal - costVal
                val percent = if (costVal > 0) (margin.toDouble() / costVal * 100) else 0.0
                val isProfit = margin >= 0
                Surface(
                    color = if (isProfit) SkyBlueContainer else StatusDanger.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isProfit) "Estimasi Profit / Margin:" else "Peringatan: Harga Jual di bawah Modal!",
                            fontSize = 12.sp,
                            color = if (isProfit) OceanBluePrimary else StatusDanger,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${margin.toRupiah()} (${String.format(java.util.Locale.US, "%.1f", percent)}%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfit) StatusSafe else StatusDanger
                        )
                    }
                }
            }

            // Stock & Min Stock Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.initialStock,
                    onValueChange = { viewModel.onInitialStockChanged(it) },
                    label = { Text(if (uiState.isEditMode) "Stok Saat Ini" else "Stok Awal") },
                    enabled = !uiState.isEditMode, // edit stok via restock/opname per PRD
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )

                OutlinedTextField(
                    value = uiState.minStock,
                    onValueChange = { viewModel.onMinStockChanged(it) },
                    label = { Text("Batas Min. Stok") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )
            }

            if (uiState.isEditMode) {
                Text(
                    text = "*Perubahan kuantitas stok produk yang sudah terdaftar harus dilakukan melalui fitur Restock atau Stock Opname agar riwayat audit tercatat.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    color = StatusDanger,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save Button
            Button(
                onClick = { viewModel.saveProduct() },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = if (uiState.isEditMode) "Perbarui Produk" else "Simpan Produk Baru",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
    }

    // Camera Barcode Scanner Dialog
    if (showCameraScanner) {
        CameraScannerDialog(
            onDismiss = { showCameraScanner = false },
            onBarcodeScanned = { barcode ->
                viewModel.onBarcodeChanged(barcode)
                showCameraScanner = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm && uiState.productId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus / Nonaktifkan Produk", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Jika produk ini pernah terjual, produk akan dinonaktifkan (Soft Delete) agar riwayat transaksi masa lalu tetap akurat. Jika belum pernah terjual, produk akan dihapus permanen."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteProduct?.invoke(uiState.productId!!)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
                ) {
                    Text("Lanjutkan Hapus", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
