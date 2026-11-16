package com.tokokharisma.kharismart.ui.screens.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.DebtRepository
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AboutAppDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AddStaffDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.ResetStaffPinDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.UserGuideDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.backup.BackupRestoreManager
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.ext.toRupiah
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
    val versionName = packageInfo?.versionName ?: "1.8.0"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        packageInfo?.longVersionCode ?: 8L
    } else {
        @Suppress("DEPRECATION")
        packageInfo?.versionCode?.toLong() ?: 8L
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
                    Toast.makeText(context, "File backup berhasil disimpan ke penyimpanan perangkat!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Gagal menyimpan file: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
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
                        Text("Pengaturan Toko & Sistem", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Mode Admin • Toko Kharisma", fontSize = 12.sp, color = OceanBluePrimary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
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
            // ---------------------------------------------------------
            // 1. PENGATURAN IDENTITAS TOKO & STRUK
            // ---------------------------------------------------------
            item {
                SectionHeader(title = "IDENTITAS TOKO & STRUK", icon = Icons.Default.Storefront)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        OutlinedTextField(
                            value = storeNameInput,
                            onValueChange = { storeNameInput = it },
                            label = { Text("Nama Toko (Header Struk)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = storeAddressInput,
                            onValueChange = { storeAddressInput = it },
                            label = { Text("Alamat / Subtitle Struk") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = receiptFooterInput,
                            onValueChange = { receiptFooterInput = it },
                            label = { Text("Pesan Kaki Struk (Footer)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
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
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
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
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Pengaturan Toko", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ---------------------------------------------------------
            // 2. DISASTER RECOVERY (BACKUP & RESTORE ZIP)
            // ---------------------------------------------------------
            item {
                SectionHeader(title = "CADANGKAN & PULIHKAN (DISASTER RECOVERY)", icon = Icons.Default.Backup)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Aplikasi berjalan 100% offline. Simpan file cadangan (.zip) secara berkala ke Flashdisk (OTG) atau Google Drive untuk mencegah kehilangan data jika perangkat rusak.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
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
                                colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                            ) {
                                if (uiState.isBackingUp) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Memproses...", fontSize = 12.sp)
                                } else {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Backup ZIP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SkyBlueContainer)
                                    .padding(10.dp),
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
                                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Simpan", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { BackupRestoreManager.shareBackupZip(context, file) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, OceanBluePrimary),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp)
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
            // 3. EKSPOR DATA KE SPREADSHEET (CSV)
            // ---------------------------------------------------------
            item {
                SectionHeader(title = "EKSPOR LAPORAN SPREADSHEET (.CSV)", icon = Icons.Default.TableChart)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ekspor data pembukuan ke file spreadsheet CSV untuk dibuka di Microsoft Excel, Google Sheets, atau dikirim via WhatsApp.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        // Export Penjualan
                        ExportCsvItem(
                            title = "Ekspor Riwayat Penjualan",
                            subtitle = "Semua struk, item terjual, kasir, laba kotor",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            onClick = {
                                coroutineScope.launch {
                                    val txs = saleRepository.getAllTransactions().first()
                                    val file = CsvExporter.exportTransactionsToCsv(context, txs)
                                    CsvExporter.shareCsvFile(context, file, "Bagikan Laporan Penjualan CSV")
                                }
                            }
                        )

                        // Export Kas
                        ExportCsvItem(
                            title = "Ekspor Buku Kas Keuangan",
                            subtitle = "Biaya operasional, listrik, gaji, pendapatan lain",
                            icon = Icons.Default.MonetizationOn,
                            onClick = {
                                coroutineScope.launch {
                                    val finances = financeRepository.getAllFinance().first()
                                    val file = CsvExporter.exportFinanceToCsv(context, finances)
                                    CsvExporter.shareCsvFile(context, file, "Bagikan Laporan Buku Kas CSV")
                                }
                            }
                        )

                        // Export Piutang
                        ExportCsvItem(
                            title = "Ekspor Buku Hutang & Piutang",
                            subtitle = "Daftar tagihan pelanggan dan status pelunasan",
                            icon = Icons.Default.People,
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
            // 4. MANAJEMEN STAF (STAFF ACCOUNTS)
            // ---------------------------------------------------------
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(title = "MANAJEMEN STAF & KASIR", icon = Icons.Default.People)
                    Button(
                        onClick = { viewModel.openAddStaffDialog() },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Staf", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(uiState.staffList, key = { it.userId }) { staff ->
                StaffCardItem(
                    staff = staff,
                    onResetPin = { viewModel.openResetPinDialog(staff) },
                    onToggleStatus = {
                        if (staff.status == 1) {
                            viewModel.openDeactivateDialog(staff)
                        } else {
                            viewModel.activateStaff(staff.userId)
                        }
                    },
                    onDeleteStaff = { viewModel.confirmDeleteStaff(staff) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ---------------------------------------------------------
            // 5. PANDUAN PENGGUNA & INFORMASI APLIKASI
            // ---------------------------------------------------------
            item {
                SectionHeader(title = "PANDUAN & TENTANG APLIKASI", icon = Icons.Default.Info)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Petunjuk operasional toko bagi pengguna baru dan rincian spesifikasi sistem Kharismart POS.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        // Menu Panduan Pengguna
                        SettingActionItem(
                            title = "Panduan Pengguna Baru",
                            subtitle = "Petunjuk lengkap cara memulai dan mengoperasikan aplikasi",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            onClick = { showUserGuideDialog = true }
                        )

                        // Menu Tentang Aplikasi
                        SettingActionItem(
                            title = "Tentang Aplikasi",
                            subtitle = "Versi $versionName • Spesifikasi sistem, fitur, & lisensi",
                            icon = Icons.Default.Info,
                            onClick = { showAboutAppDialog = true }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ---------------------------------------------------------
            // 6. SETELAN PABRIK (FACTORY RESET)
            // ---------------------------------------------------------
            item {
                SectionHeader(title = "SETELAN PABRIK (FACTORY RESET)", icon = Icons.Default.Warning)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusDanger.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Kembalikan Aplikasi ke Setelan Awal Pabrik",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusDanger
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tindakan ini akan MENGHAPUS SEMUA DATA secara permanen: seluruh katalog produk, foto produk, riwayat transaksi kasir, buku kas, catatan hutang, akun staf, serta setelan toko. Aplikasi akan kembali seperti saat pertama kali diinstal.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.openFactoryResetDialog() },
                            enabled = !uiState.isFactoryResetting,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                        ) {
                            if (uiState.isFactoryResetting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sedang Mereset...", fontSize = 12.sp)
                            } else {
                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kembalikan ke Setelan Pabrik", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Dialogs
    if (uiState.showAddStaffDialog) {
        AddStaffDialog(
            onDismiss = { viewModel.closeAddStaffDialog() },
            onConfirm = { name, username, pin, role ->
                viewModel.addStaff(name, username, pin, role)
            }
        )
    }

    uiState.staffForPinReset?.let { staff ->
        ResetStaffPinDialog(
            user = staff,
            onDismiss = { viewModel.closeResetPinDialog() },
            onConfirm = { newPin ->
                viewModel.resetStaffPin(staff.userId, newPin)
            }
        )
    }

    uiState.staffToDeactivate?.let { staff ->
        AlertDialog(
            onDismissRequest = { viewModel.closeDeactivateDialog() },
            title = { Text("Nonaktifkan Staf?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Staf '${staff.name}' tidak akan bisa login ke aplikasi lagi hingga diaktifkan kembali.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deactivateStaff(staff.userId) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Nonaktifkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeDeactivateDialog() }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    uiState.staffToDelete?.let { staff ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteStaffDialog() },
            title = { Text("Hapus Akun Staf?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Apakah Anda yakin ingin menghapus staf '${staff.name}' (@${staff.username})? Data staf yang belum memiliki riwayat transaksi penjualan akan dihapus permanen dari sistem. Jika staf sudah pernah bertransaksi, akun otomatis dinonaktifkan demi integritas audit pembukuan.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteStaff(staff.userId) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Ya, Hapus Staf", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteStaffDialog() }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (uiState.showFactoryResetDialog) {
        AlertDialog(
            onDismissRequest = { if (!uiState.isFactoryResetting) viewModel.closeFactoryResetDialog() },
            title = { Text("Konfirmasi Setelan Pabrik", fontWeight = FontWeight.Bold, color = StatusDanger) },
            text = {
                Column {
                    Text(
                        text = "PERINGATAN KERAS: Semua data toko, riwayat penjualan, kas, piutang pelanggan, produk, foto, dan akun staf akan dihapus secara permanen dari perangkat ini!",
                        color = StatusDanger,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pastikan Anda sudah mencadangkan (Backup ZIP) jika masih membutuhkan data tersebut. Apakah Anda benar-benar yakin ingin melanjutkan?",
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.performFactoryReset(context, database) {
                            onFactoryResetCompleted()
                        }
                    },
                    enabled = !uiState.isFactoryResetting,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    if (uiState.isFactoryResetting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mereset...", color = Color.White)
                    } else {
                        Text("Hapus Semua & Reset", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.closeFactoryResetDialog() },
                    enabled = !uiState.isFactoryResetting
                ) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (showRestoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog = false },
            title = { Text("Pulihkan Database Toko?", fontWeight = FontWeight.Bold) },
            text = {
                Text("PERINGATAN: Memulihkan backup akan menggantikan data database saat ini dengan isi file backup yang dipilih. Lanjutkan?")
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
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
    }
}

@Composable
private fun SettingActionItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceVariant,
        border = BorderStroke(1.dp, BorderStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
                }
            }

            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ExportCsvItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceVariant,
        border = BorderStroke(1.dp, BorderStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
                }
            }

            Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun StaffCardItem(
    staff: User,
    onResetPin: () -> Unit,
    onToggleStatus: () -> Unit,
    onDeleteStaff: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (staff.role == Role.ADMIN) SkyBlueContainer else SurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (staff.role == Role.ADMIN) OceanBluePrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = staff.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = staff.role.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (staff.role == Role.ADMIN) OceanBluePrimary else TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (staff.role == Role.ADMIN) SkyBlueContainer else SurfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(text = "@${staff.username}", fontSize = 11.sp, color = TextSecondary)
                    }
                }

                // Active / Inactive Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (staff.status == 1) StatusSafe.copy(alpha = 0.12f) else StatusDanger.copy(alpha = 0.12f),
                    contentColor = if (staff.status == 1) StatusSafe else StatusDanger
                ) {
                    Text(
                        text = if (staff.status == 1) "AKTIF" else "NONAKTIF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onResetPin,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderStroke),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.LockReset, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset PIN", fontSize = 11.sp, color = TextSecondary)
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (staff.status == 1) StatusDanger else StatusSafe),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (staff.status == 1) "Nonaktifkan" else "Aktifkan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (staff.status == 1) StatusDanger else StatusSafe
                    )
                }

                if (staff.role != Role.ADMIN) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onDeleteStaff,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, StatusDanger),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Hapus",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusDanger
                        )
                    }
                }
            }
        }
    }
}
