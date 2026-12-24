package com.tokokharisma.kharismart.ui.screens.closing

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.ClosingDifferenceStatus
import com.tokokharisma.kharismart.domain.model.DailyClosingPreview
import com.tokokharisma.kharismart.ui.components.KharismartDatePickerField
import com.tokokharisma.kharismart.ui.screens.closing.dialogs.AdminPinVerifyDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke as AppBorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafeContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.export.WhatsAppHelper
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookClosingScreen(
    viewModel: BookClosingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val prefs = remember { StorePreferencesHelper(context) }
    val storeName by prefs.storeName.collectAsState(initial = "TOKO KHARISMA")
    val storeAddress by prefs.storeAddress.collectAsState(initial = "Jl. Raya Kharisma • POS Kharismart")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundOffWhite,
        topBar = {
            Column(modifier = Modifier.background(BackgroundWhite)) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Tutup Buku & Kunci Periode",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Rekap harian, bulanan & arsip terkunci",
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
                )

                TabRow(
                    selectedTabIndex = uiState.selectedTab,
                    containerColor = BackgroundWhite,
                    contentColor = OceanBluePrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                            color = OceanBluePrimary
                        )
                    }
                ) {
                    Tab(
                        selected = uiState.selectedTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Harian", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    )
                    Tab(
                        selected = uiState.selectedTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Bulanan", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    )
                    Tab(
                        selected = uiState.selectedTab == 2,
                        onClick = { viewModel.selectTab(2) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Riwayat", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState.selectedTab) {
            0 -> ClosingFormTab(
                isMonthly = false,
                periodLabel = uiState.selectedDate,
                preview = uiState.preview,
                existingClosing = uiState.existingClosing,
                openingCashInput = uiState.openingCashInput,
                actualCashInput = uiState.actualCashInput,
                notesInput = uiState.notesInput,
                suggestedOpeningCash = uiState.suggestedOpeningCash,
                openingCash = uiState.openingCash,
                expectedCash = uiState.expectedCash,
                cashDifference = uiState.cashDifference,
                differenceStatus = uiState.differenceStatus,
                hasActualCashInput = uiState.hasActualCashInput,
                requiresNotes = uiState.requiresNotes,
                notesErrorMessage = uiState.notesErrorMessage,
                isLoading = uiState.isLoading,
                isSaving = uiState.isSaving,
                storeName = storeName,
                storeAddress = storeAddress,
                onDateChange = viewModel::selectDate,
                onShiftMonth = {},
                onOpeningCashChange = viewModel::onOpeningCashChange,
                onActualCashChange = viewModel::onActualCashChange,
                onFillExpectedClick = viewModel::fillActualCashWithExpected,
                onNotesChange = viewModel::onNotesChange,
                onRequestCloseClick = viewModel::requestCloseBook,
                onViewClosedDetail = viewModel::openClosingDetail,
                onRequestReopen = viewModel::requestReopenClosing,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            1 -> ClosingFormTab(
                isMonthly = true,
                periodLabel = uiState.selectedMonth,
                preview = uiState.monthlyPreview,
                existingClosing = uiState.existingMonthlyClosing,
                openingCashInput = uiState.monthlyOpeningCashInput,
                actualCashInput = uiState.monthlyActualCashInput,
                notesInput = uiState.monthlyNotesInput,
                suggestedOpeningCash = uiState.monthlySuggestedOpeningCash,
                openingCash = uiState.monthlyOpeningCash,
                expectedCash = uiState.monthlyExpectedCash,
                cashDifference = uiState.monthlyCashDifference,
                differenceStatus = uiState.monthlyDifferenceStatus,
                hasActualCashInput = uiState.hasMonthlyActualCashInput,
                requiresNotes = uiState.monthlyRequiresNotes,
                notesErrorMessage = uiState.monthlyNotesErrorMessage,
                isLoading = uiState.isMonthlyLoading,
                isSaving = uiState.isSaving,
                storeName = storeName,
                storeAddress = storeAddress,
                onDateChange = {},
                onShiftMonth = viewModel::shiftMonth,
                onOpeningCashChange = viewModel::onMonthlyOpeningCashChange,
                onActualCashChange = viewModel::onMonthlyActualCashChange,
                onFillExpectedClick = viewModel::fillMonthlyActualCashWithExpected,
                onNotesChange = viewModel::onMonthlyNotesChange,
                onRequestCloseClick = viewModel::requestCloseMonthlyBook,
                onViewClosedDetail = viewModel::openClosingDetail,
                onRequestReopen = viewModel::requestReopenClosing,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            else -> ClosingHistoryTab(
                history = uiState.filteredHistory,
                activeFilter = uiState.historyFilter,
                onFilterChange = viewModel::selectHistoryFilter,
                onExportCsv = {
                    val data = uiState.filteredHistory
                    if (data.isEmpty()) {
                        KharismartNotificationManager.showInfo("Belum ada arsip tutup buku untuk diekspor")
                    } else {
                        val file = CsvExporter.exportBookClosingsToCsv(context, data)
                        CsvExporter.shareCsvFile(context, file, "Ekspor Arsip Tutup Buku")
                    }
                },
                onSelectClosing = viewModel::openClosingDetail,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }

    if (uiState.showEmptyActivityDialog) {
        val isMonthlyAction = uiState.emptyActivityPendingAction == ClosingPinAction.CLOSE_MONTHLY
        val label = if (isMonthlyAction) formatMonthLabel(uiState.selectedMonth) else uiState.selectedDate.toFormattedDate()
        AlertDialog(
            onDismissRequest = viewModel::dismissEmptyActivityDialog,
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = OceanBluePrimary) },
            title = { Text("Belum Ada Aktivitas", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Text(
                    text = "Pada periode $label belum tercatat transaksi, pelunasan piutang, catatan buku kas, maupun restok.\n\nTetap ingin melanjutkan ke otorisasi PIN Admin?",
                    fontSize = 13.5.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmProceedEmptyActivity,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Ya, Lanjutkan") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissEmptyActivityDialog) {
                    Text("Batal", color = TextSecondary)
                }
            },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (uiState.showReopenReasonDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissReopenReasonDialog,
            icon = { Icon(Icons.Default.LockOpen, contentDescription = null, tint = OceanBluePrimary) },
            title = { Text("Buka Kunci Periode", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Membuka kunci memungkinkan perubahan transaksi/buku kas di periode ${uiState.reopenTargetClosing?.periodDate}. Catatan alasan wajib diisi untuk audit.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = uiState.reopenReasonInput,
                        onValueChange = viewModel::onReopenReasonChange,
                        label = { Text("Alasan Buka Kunci (Wajib)") },
                        placeholder = { Text("Misal: koreksi salah input pengeluaran") },
                        isError = uiState.reopenReasonError != null,
                        supportingText = uiState.reopenReasonError?.let { { Text(it, color = StatusDangerText) } },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = AppBorderStroke
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::submitReopenReason,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Lanjut PIN Admin") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissReopenReasonDialog) {
                    Text("Batal", color = TextSecondary)
                }
            },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (uiState.showPinDialog) {
        val (title, subtitle) = when (uiState.pinAction) {
            ClosingPinAction.CLOSE_DAILY -> "Otorisasi PIN Admin" to "Masukkan PIN Admin untuk menyimpan & mengunci tutup buku harian"
            ClosingPinAction.CLOSE_MONTHLY -> "Otorisasi PIN Admin" to "Masukkan PIN Admin untuk menyimpan & mengunci tutup buku bulanan"
            ClosingPinAction.REOPEN -> "Otorisasi Buka Kunci" to "Masukkan PIN Admin untuk membuka kunci periode ${uiState.reopenTargetClosing?.periodDate ?: ""}"
        }
        AdminPinVerifyDialog(
            title = title,
            subtitle = subtitle,
            isVerifying = uiState.isSaving,
            errorMessage = uiState.pinErrorMessage,
            onClearError = viewModel::clearPinError,
            onConfirmPin = viewModel::confirmClosingWithAdminPin,
            onDismiss = viewModel::dismissPinDialog
        )
    }

    uiState.selectedDetailClosing?.let { detail ->
        ClosingDetailDialog(
            closing = detail,
            onPrint = { ReceiptPrinter.printDailyClosing(context, detail, storeName, storeAddress) },
            onShareWhatsApp = { WhatsAppHelper.sendDailyClosingSummary(context, detail, storeName) },
            onReopen = { viewModel.requestReopenClosing(detail) },
            onDismiss = viewModel::dismissClosingDetail
        )
    }
}

@Composable
private fun ClosingFormTab(
    isMonthly: Boolean,
    periodLabel: String,
    preview: DailyClosingPreview,
    existingClosing: BookClosing?,
    openingCashInput: String,
    actualCashInput: String,
    notesInput: String,
    suggestedOpeningCash: Long,
    openingCash: Long,
    expectedCash: Long,
    cashDifference: Long,
    differenceStatus: ClosingDifferenceStatus,
    hasActualCashInput: Boolean,
    requiresNotes: Boolean,
    notesErrorMessage: String?,
    isLoading: Boolean,
    isSaving: Boolean,
    storeName: String,
    storeAddress: String,
    onDateChange: (String) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onOpeningCashChange: (String) -> Unit,
    onActualCashChange: (String) -> Unit,
    onFillExpectedClick: () -> Unit,
    onNotesChange: (String) -> Unit,
    onRequestCloseClick: () -> Unit,
    onViewClosedDetail: (BookClosing) -> Unit,
    onRequestReopen: (BookClosing) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rupiahTransformation = remember { RupiahAmountVisualTransformation() }
    val isLocked = existingClosing?.isLocked == true

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Selector & Lock Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, AppBorderStroke)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isMonthly) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onShiftMonth(-1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan Sebelumnya", tint = OceanBluePrimary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Periode Bulanan", fontSize = 11.sp, color = TextSecondary)
                            Text(formatMonthLabel(periodLabel), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        IconButton(onClick = { onShiftMonth(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan Berikutnya", tint = OceanBluePrimary)
                        }
                    }
                } else {
                    KharismartDatePickerField(
                        value = periodLabel,
                        onValueChange = onDateChange,
                        label = "Tanggal Tutup Buku",
                        allowClear = false
                    )
                }

                when {
                    existingClosing != null && existingClosing.isLocked -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusSafeContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = StatusSafeText, modifier = Modifier.size(20.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Periode ini sudah ditutup & terkunci",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = StatusSafeText
                                    )
                                    Text(
                                        text = "Oleh ${existingClosing.closedByName} • ${existingClosing.closedAt.toFormattedDate()}",
                                        fontSize = 11.5.sp,
                                        color = StatusSafeText.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onViewClosedDetail(existingClosing) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Detail", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { ReceiptPrinter.printDailyClosing(context, existingClosing, storeName, storeAddress) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cetak", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { WhatsAppHelper.sendDailyClosingSummary(context, existingClosing, storeName) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WA", fontSize = 12.sp)
                            }
                        }
                        TextButton(
                            onClick = { onRequestReopen(existingClosing) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp), tint = StatusWarningText)
                            Spacer(Modifier.width(6.dp))
                            Text("Buka Kunci Periode (PIN Admin)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StatusWarningText)
                        }
                    }
                    existingClosing != null && !existingClosing.isLocked -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusWarningContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.LockOpen, contentDescription = null, tint = StatusWarningText, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Periode sedang dibuka ulang", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StatusWarningText)
                                    if (!existingClosing.reopenedReason.isNullOrBlank()) {
                                        Text("Alasan: ${existingClosing.reopenedReason}", fontSize = 11.5.sp, color = StatusWarningText.copy(alpha = 0.9f))
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.EventAvailable, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                            val extra = if (isMonthly) " • ${preview.closedDailyCount} hari sudah tutup buku" else ""
                            Text(
                                text = "${preview.transactionCount} transaksi tercatat$extra • Belum ditutup",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        androidx.compose.animation.Crossfade(
            targetState = isLoading,
            animationSpec = tween(durationMillis = 160),
            label = "closing_content_crossfade"
        ) { loading ->
        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = OceanBluePrimary)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val activeSnap = if (isLocked) existingClosing else null

            // Arus Kas Tunai (Laci)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, AppBorderStroke)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Arus Kas Tunai (Laci)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Text(
                        text = "Pengeluaran operasional & restok otomatis dihitung dari uang kas laci",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                    HorizontalDivider(color = AppBorderStroke.copy(alpha = 0.7f))

                    SummaryRow(if (isMonthly) "Saldo Kas Awal Bulan" else "Modal Awal Laci", activeSnap?.openingCash ?: openingCash)
                    SummaryRow("(+) Penjualan Tunai & DP Kredit", activeSnap?.cashSales ?: preview.cashSales, valueColor = StatusSafeText)
                    SummaryRow("(+) Bayar Piutang Tunai", activeSnap?.cashDebtPayments ?: preview.cashDebtPayments, valueColor = StatusSafeText)
                    SummaryRow("(+) Pemasukan Manual", activeSnap?.incomeTotal ?: preview.incomeTotal, valueColor = StatusSafeText)
                    SummaryRow("(−) Pengeluaran Kas", activeSnap?.expenseTotal ?: preview.expenseTotal, valueColor = StatusDangerText)
                    SummaryRow("(−) Biaya Restok", activeSnap?.restockTotal ?: preview.restockTotal, valueColor = StatusDangerText)

                    HorizontalDivider(color = AppBorderStroke)
                    SummaryRow(
                        label = if (isMonthly) "Saldo Kas Akhir Seharusnya" else "Uang Seharusnya di Laci",
                        amount = activeSnap?.expectedCash ?: expectedCash,
                        isBold = true,
                        valueColor = OceanBluePrimary
                    )
                }
            }

            // Input Rekonsiliasi (editable when unlocked/not closed)
            if (!isLocked) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, AppBorderStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isMonthly) "Kas Tunai Akhir Bulan" else "Hitung Uang Fisik Laci",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = openingCashInput,
                            onValueChange = onOpeningCashChange,
                            label = { Text(if (isMonthly) "Saldo Kas Awal Bulan (Rp)" else "Modal Awal Laci (Rp)") },
                            supportingText = if (suggestedOpeningCash > 0L) {
                                { Text("Disarankan dari saldo akhir periode sebelumnya: ${suggestedOpeningCash.toRupiah()}") }
                            } else null,
                            prefix = { Text("Rp ") },
                            visualTransformation = rupiahTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = AppBorderStroke
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = actualCashInput,
                            onValueChange = onActualCashChange,
                            label = { Text(if (isMonthly) "Kas Tunai Fisik Akhir Bulan (Rp)" else "Uang Tunai Fisik Dihitung (Rp)") },
                            placeholder = { Text("Masukkan hasil hitung uang fisik") },
                            prefix = { Text("Rp ") },
                            visualTransformation = rupiahTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = AppBorderStroke
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onFillExpectedClick) {
                                Text("Samakan dengan hitungan sistem", color = OceanBluePrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (hasActualCashInput) {
                            DifferenceBanner(status = differenceStatus, differenceAmount = cashDifference)
                        }

                        OutlinedTextField(
                            value = notesInput,
                            onValueChange = onNotesChange,
                            label = { Text(if (requiresNotes) "Catatan / Alasan Selisih (Wajib)" else "Catatan (Opsional)") },
                            placeholder = {
                                Text(
                                    if (requiresNotes) "Jelaskan penyebab selisih kurang/lebih..."
                                    else "Misal: setor ke pemilik, uang receh baru, dll."
                                )
                            },
                            isError = notesErrorMessage != null,
                            supportingText = when {
                                notesErrorMessage != null -> { { Text(notesErrorMessage, color = StatusDangerText) } }
                                requiresNotes -> { { Text("Terdapat selisih kas. Wajib isi alasan sebelum menutup buku.") } }
                                else -> null
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = AppBorderStroke
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                existingClosing?.let { closed ->
                    DifferenceBanner(status = closed.differenceStatus, differenceAmount = closed.cashDifference, actualCash = closed.actualCash)
                }
            }

            // Ringkasan Non-Tunai, Piutang & Laba
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, AppBorderStroke)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Non-Tunai, Piutang & Laba", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    HorizontalDivider(color = AppBorderStroke.copy(alpha = 0.7f))

                    SummaryRow("Penjualan QRIS", activeSnap?.qrisSales ?: preview.qrisSales)
                    SummaryRow("Bayar Piutang QRIS", activeSnap?.qrisDebtPayments ?: preview.qrisDebtPayments)
                    val debitVal = activeSnap?.debitSales ?: preview.debitSales
                    if (debitVal > 0L) SummaryRow("Penjualan Debit", debitVal)
                    SummaryRow("Kredit / Kasbon Baru", activeSnap?.creditSales ?: preview.creditSales)
                    if (isMonthly) {
                        SummaryRow(
                            label = "Total Piutang Beredar (Akhir Bulan)",
                            amount = activeSnap?.receivablesSnapshot ?: preview.receivablesSnapshot,
                            valueColor = StatusWarningText
                        )
                    }
                    val priveVal = activeSnap?.priveTotal ?: preview.priveTotal
                    if (priveVal > 0L) SummaryRow("Prive (Non-Kas)", priveVal)
                    HorizontalDivider(color = AppBorderStroke.copy(alpha = 0.7f))
                    SummaryRow("Laba Kotor", activeSnap?.grossProfit ?: preview.grossProfit)
                    SummaryRow(
                        label = "Laba Bersih",
                        amount = activeSnap?.netProfit ?: preview.netProfit,
                        isBold = true,
                        valueColor = if ((activeSnap?.netProfit ?: preview.netProfit) >= 0L) StatusSafeText else StatusDangerText
                    )
                }
            }

            if (!isLocked) {
                Button(
                    onClick = onRequestCloseClick,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isMonthly) "Tutup & Kunci Buku Bulanan (PIN Admin)" else "Tutup & Kunci Buku Harian (PIN Admin)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            }
        }
        }
    }
}

@Composable
private fun ClosingHistoryTab(
    history: List<BookClosing>,
    activeFilter: String?,
    onFilterChange: (String?) -> Unit,
    onExportCsv: () -> Unit,
    onSelectClosing: (BookClosing) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BackgroundWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeFilter == null,
                    onClick = { onFilterChange(null) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = activeFilter == "daily",
                    onClick = { onFilterChange("daily") },
                    label = { Text("Harian") }
                )
                FilterChip(
                    selected = activeFilter == "monthly",
                    onClick = { onFilterChange("monthly") },
                    label = { Text("Bulanan") }
                )
            }
            IconButton(onClick = onExportCsv) {
                Icon(Icons.Default.FileDownload, contentDescription = "Ekspor CSV", tint = OceanBluePrimary)
            }
        }
        HorizontalDivider(color = AppBorderStroke.copy(alpha = 0.7f))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(32.dp))
                    }
                    Text("Belum Ada Riwayat Tutup Buku", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
                    Text(
                        text = "Simpan tutup buku harian atau bulanan agar arsip kas & kunci periode tercatat di sini.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(history, key = { it.closingId }) { closing ->
                    ClosingHistoryCard(closing = closing, onClick = { onSelectClosing(closing) })
                }
            }
        }
    }
}

@Composable
private fun ClosingHistoryCard(
    closing: BookClosing,
    onClick: () -> Unit
) {
    val (badgeBg, badgeText, badgeLabel) = when (closing.differenceStatus) {
        ClosingDifferenceStatus.MATCH -> Triple(StatusSafeContainer, StatusSafeText, "Sesuai")
        ClosingDifferenceStatus.SHORTAGE -> Triple(StatusDangerContainer, StatusDangerText, "Kurang ${kotlin.math.abs(closing.cashDifference).toRupiah()}")
        ClosingDifferenceStatus.SURPLUS -> Triple(SkyBlueContainer, SkyBlueText, "Lebih ${closing.cashDifference.toRupiah()}")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, AppBorderStroke)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (closing.isMonthly) SkyBlueContainer else SurfaceVariant
                        ) {
                            Text(
                                text = if (closing.isMonthly) "BULANAN" else "HARIAN",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (closing.isMonthly) SkyBlueText else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (closing.isLocked) StatusSafeContainer else StatusWarningContainer
                        ) {
                            Text(
                                text = if (closing.isLocked) "TERKUNCI" else "DIBUKA ULANG",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (closing.isLocked) StatusSafeText else StatusWarningText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (closing.isMonthly) formatMonthLabel(closing.periodDate) else closing.periodDate.toFormattedDate(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${closing.transactionCount} trx • Admin: ${closing.closedByName}",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = badgeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = AppBorderStroke.copy(alpha = 0.6f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Kas Fisik", fontSize = 11.sp, color = TextSecondary)
                    Text(closing.actualCash.toRupiah(), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Laba Bersih", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        closing.netProfit.toRupiah(),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (closing.netProfit >= 0L) StatusSafeText else StatusDangerText
                    )
                }
            }
        }
    }
}

@Composable
private fun DifferenceBanner(
    status: ClosingDifferenceStatus,
    differenceAmount: Long,
    actualCash: Long? = null
) {
    val (bg, fg, icon, title) = when (status) {
        ClosingDifferenceStatus.MATCH -> Quad(StatusSafeContainer, StatusSafeText, Icons.Default.CheckCircle, "Sesuai (Selisih Rp 0)")
        ClosingDifferenceStatus.SHORTAGE -> Quad(StatusDangerContainer, StatusDangerText, Icons.Default.Warning, "Selisih Kurang: ${kotlin.math.abs(differenceAmount).toRupiah()}")
        ClosingDifferenceStatus.SURPLUS -> Quad(SkyBlueContainer, SkyBlueText, Icons.Default.Info, "Selisih Lebih: ${differenceAmount.toRupiah()}")
    }

    Surface(shape = RoundedCornerShape(12.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = fg)
                if (actualCash != null) {
                    Text(text = "Uang fisik laci tercatat: ${actualCash.toRupiah()}", fontSize = 11.5.sp, color = fg.copy(alpha = 0.85f))
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun SummaryRow(
    label: String,
    amount: Long,
    isBold: Boolean = false,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 14.sp else 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) TextPrimary else TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = amount.toRupiah(),
            fontSize = if (isBold) 14.5.sp else 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun ClosingDetailDialog(
    closing: BookClosing,
    onPrint: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onReopen: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (closing.isMonthly) "Detail Tutup Buku Bulanan" else "Detail Tutup Buku Harian",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (closing.isMonthly) formatMonthLabel(closing.periodDate) else closing.periodDate.toFormattedDate(),
                            fontSize = 12.5.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                    }
                }

                DifferenceBanner(
                    status = closing.differenceStatus,
                    differenceAmount = closing.cashDifference,
                    actualCash = closing.actualCash
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Status: ${if (closing.isLocked) "TERKUNCI" else "DIBUKA ULANG"}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (closing.isLocked) StatusSafeText else StatusWarningText)
                        Text("Ditutup oleh: ${closing.closedByName}", fontSize = 12.sp, color = TextSecondary)
                        Text("Waktu tutup: ${closing.closedAt.toFormattedDate()}", fontSize = 12.sp, color = TextSecondary)
                        Text("Jumlah transaksi: ${closing.transactionCount} transaksi", fontSize = 12.sp, color = TextSecondary)
                        if (!closing.reopenedReason.isNullOrBlank()) {
                            Text("Alasan buka kunci: ${closing.reopenedReason}", fontSize = 12.sp, color = StatusWarningText)
                        }
                    }
                }

                HorizontalDivider(color = AppBorderStroke)
                SummaryRow("Modal Awal", closing.openingCash)
                SummaryRow("(+) Penjualan Tunai & DP", closing.cashSales, valueColor = StatusSafeText)
                SummaryRow("(+) Bayar Utang Tunai", closing.cashDebtPayments, valueColor = StatusSafeText)
                SummaryRow("(+) Pemasukan Manual", closing.incomeTotal, valueColor = StatusSafeText)
                SummaryRow("(−) Pengeluaran Kas", closing.expenseTotal, valueColor = StatusDangerText)
                SummaryRow("(−) Biaya Restok", closing.restockTotal, valueColor = StatusDangerText)
                HorizontalDivider(color = AppBorderStroke)
                SummaryRow("Uang Seharusnya", closing.expectedCash, isBold = true, valueColor = OceanBluePrimary)
                SummaryRow("Uang Fisik", closing.actualCash, isBold = true)

                HorizontalDivider(color = AppBorderStroke)
                SummaryRow("Penjualan QRIS", closing.qrisSales)
                SummaryRow("Bayar Utang QRIS", closing.qrisDebtPayments)
                if (closing.debitSales > 0L) SummaryRow("Penjualan Debit", closing.debitSales)
                SummaryRow("Kredit / Kasbon Baru", closing.creditSales)
                if (closing.isMonthly) SummaryRow("Total Piutang Beredar", closing.receivablesSnapshot, valueColor = StatusWarningText)
                if (closing.priveTotal > 0L) SummaryRow("Prive (Non-Kas)", closing.priveTotal)
                HorizontalDivider(color = AppBorderStroke)
                SummaryRow("Laba Kotor", closing.grossProfit)
                SummaryRow(
                    "Laba Bersih",
                    closing.netProfit,
                    isBold = true,
                    valueColor = if (closing.netProfit >= 0L) StatusSafeText else StatusDangerText
                )

                if (!closing.notes.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Catatan: ${closing.notes}", fontSize = 12.sp, color = TextPrimary, modifier = Modifier.padding(10.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onPrint, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cetak")
                    }
                    Button(
                        onClick = onShareWhatsApp,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kirim WA")
                    }
                }

                if (closing.isLocked) {
                    TextButton(
                        onClick = onReopen,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp), tint = StatusWarningText)
                        Spacer(Modifier.width(6.dp))
                        Text("Buka Kunci Periode (PIN Admin)", color = StatusWarningText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private fun formatMonthLabel(monthStr: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM", Locale.US)
        val date = input.parse(monthStr) ?: return monthStr
        SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(date)
    } catch (_: Exception) {
        monthStr
    }
}
