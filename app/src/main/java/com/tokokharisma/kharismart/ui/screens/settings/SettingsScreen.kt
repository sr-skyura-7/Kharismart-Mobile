package com.tokokharisma.kharismart.ui.screens.settings

import android.net.Uri
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewCompact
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.tokokharisma.kharismart.ui.components.KharismartSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.domain.repository.DebtRepository
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.ui.components.pressScale
import com.tokokharisma.kharismart.ui.components.rememberHapticAction
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AboutAppDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.UserGuideDialog
import com.tokokharisma.kharismart.ui.theme.AppScaleConfig
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.DisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.LocalEffectiveFontScale
import com.tokokharisma.kharismart.ui.theme.LocalWindowWidthClass
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.rememberPrefersReducedMotion
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.backup.BackupRestoreManager
import com.tokokharisma.kharismart.utils.export.CsvExporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    database: KharismartDatabase,
    saleRepository: SaleRepository,
    financeRepository: FinanceRepository,
    debtRepository: DebtRepository,
    onNavigateBack: () -> Unit,
    onFactoryResetCompleted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Store settings edit state
    var storeNameInput by remember { mutableStateOf(uiState.storeName) }
    var storeAddressInput by remember { mutableStateOf(uiState.storeAddress) }
    var receiptFooterInput by remember { mutableStateOf(uiState.receiptFooter) }
    var revenueTargetInput by remember { mutableStateOf(uiState.monthlyRevenueTarget.toString()) }

    var selectedRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    var showUserGuideDialog by remember { mutableStateOf(false) }

    val packageInfo = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (e: Exception) {
            null
        }
    }
    val versionName = packageInfo?.versionName ?: "1.13.0"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        packageInfo?.longVersionCode ?: 20L
    } else {
        @Suppress("DEPRECATION")
        packageInfo?.versionCode?.toLong() ?: 20L
    }

    // Sync input fields when uiState emits initial preferences
    LaunchedEffect(uiState.storeName, uiState.storeAddress, uiState.receiptFooter, uiState.monthlyRevenueTarget) {
        storeNameInput = uiState.storeName
        storeAddressInput = uiState.storeAddress
        receiptFooterInput = uiState.receiptFooter
        revenueTargetInput = uiState.monthlyRevenueTarget.toString()
    }

    // SAF Document Picker for Restore
    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            selectedRestoreUri = it
            showRestoreConfirmDialog = true
        }
    }

    // SAF Document Creator for saving Backup ZIP to local storage (Downloads/Documents)
    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { targetUri: Uri? ->
        if (targetUri != null) {
            uiState.backupFileReady?.let { file ->
                val result = BackupRestoreManager.writeBackupToUri(context, file, targetUri)
                if (result.isSuccess) {
                    KharismartNotificationManager.showSuccess("File backup berhasil disimpan ke perangkat!")
                } else {
                    KharismartNotificationManager.showError("Gagal menyimpan file: ${result.exceptionOrNull()?.message}")
                }
            }
        }
    }

    // Snackbars
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pengaturan Toko & Preferensi",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Konfigurasi sistem & pencadangan data",
                            fontSize = 12.sp,
                            color = OceanBluePrimary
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val isWideSettings = LocalWindowWidthClass.current.isTabletOrWider
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isWideSettings) Modifier.widthIn(max = 920.dp) else Modifier)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // ---------------------------------------------------------
            // 1. PENGATURAN IDENTITAS TOKO & STRUK
            // ---------------------------------------------------------
            item {
                Spacer(modifier = Modifier.height(2.dp))
                SectionTitle(title = "IDENTITAS & STRUK TOKO", icon = Icons.Default.Storefront)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = storeNameInput,
                            onValueChange = { storeNameInput = it },
                            label = { Text("Nama Toko (Header Struk)") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Storefront, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(20.dp))
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = storeAddressInput,
                            onValueChange = { storeAddressInput = it },
                            label = { Text("Alamat / Subtitle Struk") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(20.dp))
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = receiptFooterInput,
                            onValueChange = { receiptFooterInput = it },
                            label = { Text("Pesan Kaki Struk (Footer)") },
                            leadingIcon = {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Notes, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(20.dp))
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = revenueTargetInput,
                            onValueChange = { revenueTargetInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Target Omset Bulanan") },
                            prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = TextPrimary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.saveStoreSettings(
                                    name = storeNameInput,
                                    address = storeAddressInput,
                                    footer = receiptFooterInput,
                                    target = revenueTargetInput.toLongOrNull() ?: 10_000_000L
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OceanBluePrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Pengaturan Toko", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // ---------------------------------------------------------
            // 2. PENGATURAN UKURAN HURUF (GUI FONT SCALE) - SLIDER
            // ---------------------------------------------------------
            item {
                SectionTitle(title = "UKURAN HURUF APLIKASI (GUI FONT)", icon = Icons.Default.FormatSize)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Sesuaikan ukuran huruf (80%–135%) dan kerapatan tampilan agar nyaman dibaca tanpa merusak tata letak aplikasi.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        var sliderPosition by remember(uiState.fontScale) {
                            mutableFloatStateOf(AppScaleConfig.clampFontScaleMultiplier(uiState.fontScale))
                        }
                        val currentPercentage = (sliderPosition * 100).roundToInt()
                        val scaleCategory = AppScaleConfig.categoryLabelFor(sliderPosition)
                        val systemBaseScale = LocalConfiguration.current.fontScale.coerceAtLeast(0.5f)
                        val isPreviewClamped = AppScaleConfig.isEffectiveScaleClamped(systemBaseScale, sliderPosition)
                        val effectivePreviewScale = AppScaleConfig.clampEffectiveFontScale(systemBaseScale, sliderPosition)
                        val effectiveGlobalScale = LocalEffectiveFontScale.current

                        // Header with dynamic badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Skala Huruf",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SkyBlueContainer,
                                border = BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "$currentPercentage% • $scaleCategory",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanBluePrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // A- / Slider / A+ controls (micro-adjustment like AkasaVrata & SkyFlow)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = sliderPosition > AppScaleConfig.MIN_FONT_SCALE) {
                                        val next = AppScaleConfig.clampFontScaleMultiplier(
                                            sliderPosition - AppScaleConfig.FONT_SCALE_STEP
                                        )
                                        sliderPosition = next
                                        viewModel.setFontScale(next)
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceVariant.copy(alpha = if (sliderPosition > AppScaleConfig.MIN_FONT_SCALE) 0.9f else 0.4f),
                                border = BorderStroke(1.dp, BorderStroke)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "A-",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sliderPosition > AppScaleConfig.MIN_FONT_SCALE) TextPrimary else TextSecondary.copy(alpha = 0.45f)
                                    )
                                }
                            }

                            Slider(
                                value = sliderPosition,
                                onValueChange = { newValue ->
                                    sliderPosition = AppScaleConfig.clampFontScaleMultiplier(newValue)
                                },
                                onValueChangeFinished = {
                                    viewModel.setFontScale(sliderPosition)
                                },
                                valueRange = AppScaleConfig.MIN_FONT_SCALE..AppScaleConfig.MAX_FONT_SCALE,
                                steps = AppScaleConfig.FONT_SCALE_SLIDER_STEPS,
                                colors = SliderDefaults.colors(
                                    thumbColor = OceanBluePrimary,
                                    activeTrackColor = OceanBluePrimary,
                                    inactiveTrackColor = SkyBlueContainer,
                                    activeTickColor = Color.White.copy(alpha = 0.7f),
                                    inactiveTickColor = OceanBluePrimary.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            Surface(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = sliderPosition < AppScaleConfig.MAX_FONT_SCALE) {
                                        val next = AppScaleConfig.clampFontScaleMultiplier(
                                            sliderPosition + AppScaleConfig.FONT_SCALE_STEP
                                        )
                                        sliderPosition = next
                                        viewModel.setFontScale(next)
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceVariant.copy(alpha = if (sliderPosition < AppScaleConfig.MAX_FONT_SCALE) 0.9f else 0.4f),
                                border = BorderStroke(1.dp, BorderStroke)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "A+",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sliderPosition < AppScaleConfig.MAX_FONT_SCALE) TextPrimary else TextSecondary.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // 4 Quick Preset Chips (Kecil / Normal / Besar / Ekstra)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppScaleConfig.scalePresets().forEach { preset ->
                                val isPresetSelected = kotlin.math.abs(sliderPosition - preset.scale) < 0.01f
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            sliderPosition = preset.scale
                                            viewModel.setFontScale(preset.scale)
                                        },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isPresetSelected) SkyBlueContainer else SurfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isPresetSelected) OceanBluePrimary.copy(alpha = 0.6f) else BorderStroke
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = preset.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isPresetSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isPresetSelected) OceanBluePrimary else TextPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${(preset.scale * 100).roundToInt()}%",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPresetSelected) OceanBluePrimary else TextSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        if (isPreviewClamped) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = SkyBlueContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "Batas aman aktif: skala gabungan sistem & aplikasi dijaga di ${(effectivePreviewScale * 100).roundToInt()}% (maks 150%) agar tata letak tetap rapi.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                        // Reset button if different from default 100%
                        if (kotlin.math.abs(sliderPosition - AppScaleConfig.DEFAULT_FONT_SCALE) > 0.01f) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        sliderPosition = AppScaleConfig.DEFAULT_FONT_SCALE
                                        viewModel.setFontScale(AppScaleConfig.DEFAULT_FONT_SCALE)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = OceanBluePrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reset ke Standar (100%)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OceanBluePrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Dynamic Live Preview Box — scoped ONLY to the preview box (no leak to Sound/Theme!)
                        val currentDensity = LocalDensity.current
                        val livePreviewDensity = remember(currentDensity, effectivePreviewScale) {
                            Density(
                                density = currentDensity.density,
                                fontScale = effectivePreviewScale
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SkyBlueContainer.copy(alpha = 0.4f))
                                .border(1.dp, OceanBluePrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            CompositionLocalProvider(LocalDensity provides livePreviewDensity) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pratinjau Teks Kasir",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = OceanBluePrimary
                                        )
                                        Text(
                                            text = "Rp 45.000",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = OceanBluePrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "1x Beras Ramos 5kg • Efektif ${(effectiveGlobalScale * 100).roundToInt()}%",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), modifier = Modifier.padding(vertical = 12.dp))

                        // Display Density Mode Selector (Ringkas / Standar / Nyaman)
                        val activeDensity = DisplayDensityMode.fromKey(uiState.displayDensityMode)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SkyBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ViewCompact,
                                        contentDescription = null,
                                        tint = OceanBluePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Kerapatan Tampilan UI",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = activeDensity.description,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DisplayDensityMode.entries.forEach { mode ->
                                    val isSelected = activeDensity == mode
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { viewModel.setDisplayDensityMode(mode) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) OceanBluePrimary else SurfaceVariant.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, if (isSelected) OceanBluePrimary else BorderStroke)
                                    ) {
                                        Text(
                                            text = mode.label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else TextPrimary,
                                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), modifier = Modifier.padding(vertical = 12.dp))

                        // Sound Effects Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SkyBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = OceanBluePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Efek Suara Kasir",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Suara beep scanner & nada sukses checkout",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.soundEffectsEnabled,
                                onCheckedChange = { viewModel.setSoundEffectsEnabled(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = OceanBluePrimary
                                )
                            )
                        }

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), modifier = Modifier.padding(vertical = 12.dp))

                        // Theme Mode (Dark Mode) Selector
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SkyBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = OceanBluePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Tema Tampilan UI",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Pilih tema terang, gelap, atau otomatis mengikuti sistem",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val haptic = rememberHapticAction()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val options = listOf(
                                    Triple("SYSTEM", "Sistem", Icons.Default.BrightnessAuto),
                                    Triple("LIGHT", "Terang", Icons.Default.LightMode),
                                    Triple("DARK", "Gelap", Icons.Default.DarkMode)
                                )

                                options.forEach { (mode, label, icon) ->
                                    val isSelected = uiState.darkModeOption.equals(mode, ignoreCase = true)
                                    val interactionSource = remember { MutableInteractionSource() }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .pressScale(interactionSource)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = interactionSource,
                                                indication = androidx.compose.foundation.LocalIndication.current
                                            ) {
                                                haptic(false)
                                                viewModel.setDarkModeOption(mode)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) SkyBlueContainer.copy(alpha = 0.65f) else SurfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) OceanBluePrimary else BorderStroke
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                ThemeMiniPreview(mode = mode)
                                                if (isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(2.dp)
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(OceanBluePrimary),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = if (isSelected) OceanBluePrimary else TextSecondary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) OceanBluePrimary else TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------------------------------------------------------
            // 3. DISASTER RECOVERY (BACKUP & RESTORE ZIP)
            // ---------------------------------------------------------
            item {
                SectionTitle(title = "CADANGKAN & PULIHKAN (DISASTER RECOVERY)", icon = Icons.Default.Backup)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Aplikasi berjalan 100% offline. Simpan file cadangan (.zip) ke Flashdisk (OTG) atau Google Drive untuk mencegah kehilangan data jika perangkat rusak.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Backup Button
                            Button(
                                onClick = { viewModel.createBackup(context, database) },
                                enabled = !uiState.isBackingUp && !uiState.isRestoring,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OceanBluePrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                if (uiState.isBackingUp) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Memproses...", fontSize = 12.sp, color = Color.White)
                                } else {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Backup ZIP", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                }
                            }

                            // Restore Button
                            OutlinedButton(
                                onClick = {
                                    restoreFileLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                                },
                                enabled = !uiState.isBackingUp && !uiState.isRestoring,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OceanBluePrimary)
                            ) {
                                if (uiState.isRestoring) {
                                    CircularProgressIndicator(color = OceanBluePrimary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Memulihkan...", fontSize = 12.sp)
                                } else {
                                    Icon(imageVector = Icons.Default.Restore, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore ZIP", color = OceanBluePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        // Backup File ready prompt: Simpan ke Perangkat / Bagikan
                        uiState.backupFileReady?.let { file ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SkyBlueContainer)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "File Backup Siap:", fontSize = 11.sp, color = OceanBlueDark, fontWeight = FontWeight.Bold)
                                    Text(text = file.name, fontSize = 10.sp, color = TextPrimary)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { saveBackupLauncher.launch(file.name) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = OceanBluePrimary,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Simpan", fontSize = 11.sp, color = Color.White)
                                    }
                                    OutlinedButton(
                                        onClick = { BackupRestoreManager.shareBackupZip(context, file) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, OceanBluePrimary),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Bagikan", fontSize = 11.sp, color = OceanBluePrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------------------------------------------------------
            // 4. EKSPOR LAPORAN SPREADSHEET (.CSV)
            // ---------------------------------------------------------
            item {
                SectionTitle(title = "EKSPOR LAPORAN SPREADSHEET (.CSV)", icon = Icons.Default.TableChart)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column {
                        // Export Penjualan
                        SettingMenuTile(
                            title = "Ekspor Riwayat Penjualan",
                            subtitle = "Semua struk, item terjual, kasir, dan laba kotor",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            trailingIcon = Icons.Default.Share,
                            onClick = {
                                coroutineScope.launch {
                                    val txs = saleRepository.getAllTransactions().first()
                                    val file = CsvExporter.exportTransactionsToCsv(context, txs)
                                    CsvExporter.shareCsvFile(context, file, "Bagikan Laporan Penjualan CSV")
                                }
                            }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Export Kas
                        SettingMenuTile(
                            title = "Ekspor Buku Kas Keuangan",
                            subtitle = "Biaya operasional, listrik, gaji, dan pendapatan lain",
                            icon = Icons.Default.MonetizationOn,
                            trailingIcon = Icons.Default.Share,
                            onClick = {
                                coroutineScope.launch {
                                    val finances = financeRepository.getAllFinance().first()
                                    val file = CsvExporter.exportFinanceToCsv(context, finances)
                                    CsvExporter.shareCsvFile(context, file, "Bagikan Laporan Buku Kas CSV")
                                }
                            }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Export Piutang
                        SettingMenuTile(
                            title = "Ekspor Buku Hutang & Piutang",
                            subtitle = "Daftar tagihan pelanggan dan status pelunasan",
                            icon = Icons.Default.People,
                            trailingIcon = Icons.Default.Share,
                            onClick = {
                                coroutineScope.launch {
                                    val debts = debtRepository.getAllDebts().first()
                                    val file = CsvExporter.exportDebtsToCsv(context, debts)
                                    CsvExporter.shareCsvFile(context, file, "Bagikan Laporan Buku Piutang CSV")
                                }
                            }
                        )
                    }
                }
            }

            // ---------------------------------------------------------
            // 5. PANDUAN PENGGUNA & INFORMASI APLIKASI
            // ---------------------------------------------------------
            item {
                SectionTitle(title = "BANTUAN & INFORMASI", icon = Icons.Default.Info)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column {
                        // Panduan Pengguna Baru
                        SettingMenuTile(
                            title = "Panduan Pengguna Baru",
                            subtitle = "Petunjuk lengkap cara memulai dan mengoperasikan aplikasi",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { showUserGuideDialog = true }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Tentang Aplikasi
                        SettingMenuTile(
                            title = "Tentang Aplikasi",
                            subtitle = "Kharismart POS v$versionName • Spesifikasi, lisensi, & fitur",
                            icon = Icons.Default.Info,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { showAboutAppDialog = true }
                        )
                    }
                }
            }

            // ---------------------------------------------------------
            // 6. MANAJEMEN & RESET DATA SELEKTIF
            // ---------------------------------------------------------
            item {
                SectionTitle(title = "MANAJEMEN & RESET DATA SELEKTIF", icon = Icons.Default.DeleteSweep)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Reset data operasional secara selektif per menu tanpa perlu menghapus seluruh sistem aplikasi. Pilih modul yang ingin dibersihkan:",
                            fontSize = 11.5.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 1. Reset Riwayat Transaksi
                        SelectiveResetItem(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "Reset Riwayat Transaksi",
                            subtitle = "Hapus riwayat penjualan & nota (Produk & stok aman)",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.TRANSACTIONS) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 2. Reset Data Produk & Stok
                        SelectiveResetItem(
                            icon = Icons.Default.Inventory,
                            title = "Reset Data Produk & Stok",
                            subtitle = "Hapus daftar produk, kategori, stok, & foto produk",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.PRODUCTS) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 3. Reset Buku Kas & Keuangan
                        SelectiveResetItem(
                            icon = Icons.Default.MonetizationOn,
                            title = "Reset Buku Kas & Keuangan",
                            subtitle = "Hapus catatan arus kas masuk, keluar, & beban toko",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.FINANCES) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 4. Reset Buku Hutang & Piutang
                        SelectiveResetItem(
                            icon = Icons.Default.Payments,
                            title = "Reset Buku Hutang & Piutang",
                            subtitle = "Hapus catatan piutang pelanggan & riwayat cicilan",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.DEBTS) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 5. Reset Riwayat Tutup Buku
                        SelectiveResetItem(
                            icon = Icons.Default.EventAvailable,
                            title = "Reset Riwayat Tutup Buku",
                            subtitle = "Hapus seluruh arsip tutup buku harian",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.BOOK_CLOSINGS) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 6. Reset Akun Staf Kasir
                        SelectiveResetItem(
                            icon = Icons.Default.ManageAccounts,
                            title = "Reset Akun Staf Kasir",
                            subtitle = "Hapus akun staf kasir tambahan (Akun Admin tetap aman)",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.STAFF) }
                        )

                        HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))

                        // 6. Reset Setelan Profil Toko
                        SelectiveResetItem(
                            icon = Icons.Default.Storefront,
                            title = "Reset Setelan Toko",
                            subtitle = "Kembalikan nama toko, alamat, footer struk ke default",
                            onClick = { viewModel.openResetConfirmDialog(ResetTarget.STORE_PREFERENCES) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 7. Reset Total Pabrik
                        Button(
                            onClick = { viewModel.openFactoryResetDialog() },
                            enabled = !uiState.isFactoryResetting && !uiState.isResettingModule,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusDanger,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kembalikan ke Setelan Pabrik (Reset Total)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
        }
    }

    // Selective Reset & Factory Reset Confirmation Dialog
    uiState.resetTargetToConfirm?.let { target ->
        val reducedMotion = rememberPrefersReducedMotion()
        val requiredPhrase = "HAPUS SEMUA"
        var confirmPhraseInput by remember(target) { mutableStateOf("") }
        val isPhraseSatisfied = !target.isTotalReset ||
            confirmPhraseInput.trim().equals(requiredPhrase, ignoreCase = true)

        // VFX: Pulsing warning icon animation (respects reduced motion)
        val pulseScale = if (reducedMotion) {
            1f
        } else {
            val warningPulse = rememberInfiniteTransition(label = "warningPulse")
            val animated by warningPulse.animateFloat(
                initialValue = 0.92f,
                targetValue = 1.18f,
                animationSpec = infiniteRepeatable(
                    animation = tween(650, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseScale"
            )
            animated
        }

        AlertDialog(
            onDismissRequest = { if (!uiState.isResettingModule) viewModel.closeResetConfirmDialog() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusDanger,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = target.title,
                        fontWeight = FontWeight.Bold,
                        color = StatusDanger,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = target.confirmationWarning,
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tindakan ini tidak dapat dibatalkan. Pastikan Anda sudah membuat Backup ZIP jika masih membutuhkan data ini.",
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    if (target.isTotalReset) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { viewModel.createBackup(context, database) },
                            enabled = !uiState.isBackingUp && !uiState.isResettingModule,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.6f))
                        ) {
                            if (uiState.isBackingUp) {
                                CircularProgressIndicator(
                                    color = OceanBluePrimary,
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Menyiapkan Backup ZIP...", fontSize = 11.5.sp, color = OceanBluePrimary)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = OceanBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Buat Backup ZIP Dulu",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OceanBluePrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Ketik \"$requiredPhrase\" untuk konfirmasi reset total:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = confirmPhraseInput,
                            onValueChange = { confirmPhraseInput = it },
                            placeholder = { Text(requiredPhrase, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = !uiState.isResettingModule,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StatusDanger,
                                unfocusedBorderColor = BorderStroke
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.performSelectiveReset(target, context, database) {
                            onFactoryResetCompleted()
                        }
                    },
                    enabled = !uiState.isResettingModule && isPhraseSatisfied,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
                ) {
                    if (uiState.isResettingModule) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mereset...", color = Color.White)
                    } else {
                        Text(
                            text = if (target.isTotalReset) "Ya, Reset Total" else "Ya, Reset Menu Ini",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.closeResetConfirmDialog() },
                    enabled = !uiState.isResettingModule
                ) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    // Restore Confirmation Dialog
    if (showRestoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog = false },
            title = { Text("Pulihkan Database Toko?", fontWeight = FontWeight.Bold) },
            text = {
                Text("PERINGATAN: Memulihkan backup akan menimpa data database saat ini dengan isi file cadangan yang dipilih. Lanjutkan?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirmDialog = false
                        selectedRestoreUri?.let { uri ->
                            viewModel.restoreBackup(context, database, uri)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                ) {
                    Text("Pulihkan Sekarang", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (showUserGuideDialog) {
        UserGuideDialog(
            onDismiss = { showUserGuideDialog = false }
        )
    }

    if (showAboutAppDialog) {
        AboutAppDialog(
            versionName = versionName,
            versionCode = versionCode,
            onDismiss = { showAboutAppDialog = false }
        )
    }
}

@Composable
private fun SectionTitle(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
    }
}

@Composable
private fun SettingMenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    trailingIcon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, fontSize = 11.sp, color = TextSecondary, lineHeight = 15.sp)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = OceanBluePrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SelectiveResetItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StatusDanger.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StatusDanger,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.4f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger)
        ) {
            Text("Reset", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusDanger)
        }
    }
}

/**
 * Mini visual preview card untuk pilihan tema (Sistem split 50/50, Terang, Gelap),
 * terinspirasi oleh `ThemeMiniPreview` pada AkasaVrata & SkyFlow.
 */
@Composable
private fun ThemeMiniPreview(mode: String) {
    when (mode.uppercase()) {
        "LIGHT" -> {
            ThemeMiniHalfPreview(
                isDarkPalette = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
            )
        }
        "DARK" -> {
            ThemeMiniHalfPreview(
                isDarkPalette = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            )
        }
        else -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
            ) {
                ThemeMiniHalfPreview(
                    isDarkPalette = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                ThemeMiniHalfPreview(
                    isDarkPalette = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }
        }
    }
}

@Composable
private fun ThemeMiniHalfPreview(
    isDarkPalette: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isDarkPalette) Color(0xFF0F172A) else Color(0xFFF1F5F9)
    val cardColor = if (isDarkPalette) Color(0xFF1E293B) else Color.White
    val primaryBar = if (isDarkPalette) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val titleBar = if (isDarkPalette) Color(0xFFF8FAFC).copy(alpha = 0.85f) else Color(0xFF0F172A).copy(alpha = 0.82f)
    val subBar = if (isDarkPalette) Color.White.copy(alpha = 0.25f) else Color(0xFF94A3B8).copy(alpha = 0.55f)
    val accentDot = if (isDarkPalette) Color(0xFF34D399) else Color(0xFF10B981)

    Column(
        modifier = modifier
            .background(bgColor)
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(primaryBar)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(accentDot)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardColor)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(titleBar)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(subBar)
            )
        }
    }
}
