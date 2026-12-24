package com.tokokharisma.kharismart.ui.screens.history

import androidx.activity.compose.BackHandler
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.ReceiptDetailsDialog
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.PriveCapsuleBg
import com.tokokharisma.kharismart.ui.theme.PriveCapsuleText
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    currentUser: User,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    onNavigateToPos: () -> Unit = {},
    onNavigateToDebtLedger: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { StorePreferencesHelper(context) }
    val savedLayoutMode by prefs.historyLayoutMode.collectAsState(initial = null)
    var localLayoutMode by rememberSaveable { mutableStateOf<String?>(null) }
    val isCardView = (localLayoutMode ?: savedLayoutMode) != "LIST"

    BackHandler(enabled = true) {
        onNavigateBack()
    }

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
                            text = if (currentUser.role == Role.CASHIER) "Riwayat Transaksi Hari Ini" else "Riwayat Penjualan & Transaksi",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (currentUser.role == Role.CASHIER) "Mode Kasir • Pembatasan akses harian" else "Mode Admin • Semua periode",
                            fontSize = 12.sp,
                            color = if (currentUser.role == Role.CASHIER) OceanBluePrimary else TextSecondary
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
                            val targetMode = if (isCardView) "LIST" else "CARD"
                            localLayoutMode = targetMode
                            coroutineScope.launch {
                                prefs.setHistoryLayoutMode(targetMode)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isCardView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (isCardView) "Beralih ke Tampilan List" else "Beralih ke Tampilan Card",
                            tint = OceanBluePrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            if (uiState.transactions.isEmpty()) {
                                KharismartNotificationManager.showInfo("Tidak ada data transaksi untuk diekspor")
                            } else {
                                val file = CsvExporter.exportTransactionsToCsv(context, uiState.transactions)
                                CsvExporter.shareCsvFile(context, file, "Ekspor Riwayat Penjualan CSV")
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Ekspor CSV",
                            tint = OceanBluePrimary
                        )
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
                .padding(horizontal = 16.dp)
        ) {
            // 3. Transaction List with Dynamic Scrollable Summary & Filters
            val isInitialLoading = uiState.isLoading || savedLayoutMode == null
            Crossfade(
                targetState = isInitialLoading,
                animationSpec = tween(durationMillis = 140),
                label = "history_content_crossfade",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { loading ->
            when {
                loading -> {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
                uiState.transactions.isEmpty() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                HistoryControlsHeader(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                    selectedPeriod = uiState.selectedPeriod,
                    onPeriodChange = { viewModel.onPeriodChange(it) },
                    selectedFilter = uiState.selectedFilter,
                    onFilterChange = { viewModel.onFilterChange(it) },
                    isAdmin = currentUser.role == Role.ADMIN
                )
                HistorySummaryHeaderCard(uiState)
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = TextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (uiState.searchQuery.isNotBlank()) "Tidak ada transaksi yang cocok" else "Belum ada transaksi di periode ini",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
                }
                }
                else -> {
                if (isCardView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            HistoryControlsHeader(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                                selectedPeriod = uiState.selectedPeriod,
                                onPeriodChange = { viewModel.onPeriodChange(it) },
                                selectedFilter = uiState.selectedFilter,
                                onFilterChange = { viewModel.onFilterChange(it) },
                                isAdmin = currentUser.role == Role.ADMIN
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            HistorySummaryHeaderCard(uiState)
                        }
                        items(uiState.transactions, key = { it.transactionId }) { transaction ->
                            TransactionGridCardItem(
                                transaction = transaction,
                                onClick = { viewModel.selectTransaction(transaction) }
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 30.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item {
                            HistoryControlsHeader(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                                selectedPeriod = uiState.selectedPeriod,
                                onPeriodChange = { viewModel.onPeriodChange(it) },
                                selectedFilter = uiState.selectedFilter,
                                onFilterChange = { viewModel.onFilterChange(it) },
                                isAdmin = currentUser.role == Role.ADMIN
                            )
                        }
                        item {
                            HistorySummaryHeaderCard(uiState)
                        }
                        items(uiState.transactions, key = { it.transactionId }) { transaction ->
                            TransactionListItem(
                                transaction = transaction,
                                onClick = { viewModel.selectTransaction(transaction) }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 30.dp))
                        }
                    }
                }
                }
            }
            }
        }
    }

    // Receipt Dialog with "SALINAN STRUK / REPRINT", Retur, & Void actions
    uiState.selectedTransaction?.let { tx ->
        val canVoid = currentUser.role == Role.ADMIN && tx.status == "completed"
        val canReturn = !tx.isVoided && tx.status != "returned" && tx.method.lowercase() != "prive"
        ReceiptDetailsDialog(
            transaction = tx,
            canVoid = canVoid,
            canReturn = canReturn,
            returns = uiState.selectedTransactionReturns,
            onVoidClick = { viewModel.openVoidDialog() },
            onReturnClick = { viewModel.openReturnDialog() },
            onDismiss = { viewModel.clearSelectedTransaction() }
        )

        if (uiState.showVoidDialog) {
            VoidTransactionDialog(
                transaction = tx,
                isProcessing = uiState.isProcessingAction,
                onDismiss = { viewModel.dismissVoidDialog() },
                onConfirm = { reason, refundDebtCash ->
                    viewModel.confirmVoidTransaction(reason, refundDebtCash)
                }
            )
        }

        if (uiState.showReturnDialog) {
            ReturnTransactionDialog(
                transaction = tx,
                returnedQuantities = uiState.returnedQuantities,
                isProcessing = uiState.isProcessingAction,
                onDismiss = { viewModel.dismissReturnDialog() },
                onConfirm = { items, refundMethod, reason, notes ->
                    viewModel.confirmReturnItems(items, refundMethod, reason, notes)
                }
            )
        }
    }
}

@Composable
private fun HistoryControlsHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedPeriod: HistoryPeriod,
    onPeriodChange: (HistoryPeriod) -> Unit,
    selectedFilter: HistoryFilter,
    onFilterChange: (HistoryFilter) -> Unit,
    isAdmin: Boolean
) {
    var showFilterMenu by remember { mutableStateOf(false) }
    val hasActiveFilter = selectedFilter != HistoryFilter.ALL

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari nomor struk (TRX-...) atau catatan...", fontSize = 13.sp, color = TextSecondary) },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextSecondary)
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus pencarian", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OceanBluePrimary,
                unfocusedBorderColor = BorderStroke
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Full-Width Segmented Period Control (Admin only per PRD 3.6)
        if (isAdmin) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceVariant)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                HistoryPeriod.entries.forEach { period ->
                    val isSelected = selectedPeriod == period
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) OceanBluePrimary else Color.Transparent)
                            .clickable { onPeriodChange(period) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            // Informational banner for Cashier
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SkyBlueContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = OceanBlueDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Akun Kasir hanya dapat melihat riwayat struk penjualan hari ini.",
                    fontSize = 11.sp,
                    color = OceanBlueDark,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Status & Payment Method Filter Trigger (matching Category Picker card style)
        val visual = historyFilterVisual(selectedFilter)
        Surface(
            onClick = { showFilterMenu = true },
            shape = RoundedCornerShape(12.dp),
            color = if (hasActiveFilter) visual.container else SurfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, if (hasActiveFilter) visual.accent else BorderStroke),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (hasActiveFilter) visual.accent else SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = null,
                            tint = if (hasActiveFilter) Color.White else OceanBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (hasActiveFilter) selectedFilter.label else "Semua Status & Metode",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasActiveFilter) visual.text else TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = if (hasActiveFilter) visual.subtitle else "Tunai, QRIS, Debit, Kredit, Retur, Void",
                            fontSize = 10.5.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasActiveFilter) visual.accent.copy(alpha = 0.15f) else SkyBlueContainer,
                    border = BorderStroke(
                        1.dp,
                        if (hasActiveFilter) visual.accent.copy(alpha = 0.35f) else OceanBluePrimary.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Pilih",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasActiveFilter) visual.text else OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Pilih filter",
                            tint = if (hasActiveFilter) visual.text else OceanBluePrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        if (showFilterMenu) {
            HistoryFilterBottomSheet(
                selectedFilter = selectedFilter,
                onFilterSelected = onFilterChange,
                onDismiss = { showFilterMenu = false }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun TransactionCardItem(
    transaction: TransactionRecord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Receipt No + Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = transaction.receiptNo,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = transaction.date.toFormattedDate(),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Payment Method Badge
                val (methodBg, methodColor, methodText) = when {
                    transaction.isVoided -> Triple(StatusDanger.copy(alpha = 0.14f), StatusDanger, "VOID")
                    transaction.hasReturn -> Triple(StatusWarning.copy(alpha = 0.18f), StatusWarningText, "RETUR")
                    transaction.method.lowercase() == "cash" -> Triple(StatusSafe.copy(alpha = 0.12f), StatusSafeText, "TUNAI")
                    transaction.method.lowercase() == "debit" -> Triple(SkyBlueContainer, OceanBluePrimary, "DEBIT")
                    transaction.method.lowercase() == "qris" -> Triple(SkyBlueContainer, OceanBluePrimary, "QRIS")
                    transaction.method.lowercase() == "credit" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarningText, "KREDIT")
                    transaction.method.lowercase() == "prive" -> Triple(PriveCapsuleBg, PriveCapsuleText, "PRIVE")
                    else -> Triple(SurfaceVariant, TextPrimary, transaction.method.uppercase())
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = methodBg,
                    contentColor = methodColor
                ) {
                    Text(
                        text = methodText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body Row: Items summary, Cashier, and Total
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceVariant)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val totalQty = transaction.items.sumOf { it.quantity }
                    Text(
                        text = "$totalQty barang • ${transaction.items.size} jenis",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Kasir: ${transaction.cashierName.ifBlank { "Staff" }}",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (transaction.method.lowercase() == "prive") {
                        Text("Modal (HPP)", fontSize = 11.5.sp, color = TextSecondary)
                        Text(
                            text = transaction.totalCost.toRupiah(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7C3AED)
                        )
                    } else {
                        Text("Total Belanja", fontSize = 11.5.sp, color = TextSecondary)
                        Text(
                            text = transaction.total.toRupiah(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Footer action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, OceanBluePrimary),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Lihat & Cetak Struk", fontSize = 11.sp, color = OceanBluePrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TransactionGridCardItem(
    transaction: TransactionRecord,
    onClick: () -> Unit
) {
    val (methodBg, methodColor, methodText) = when {
        transaction.isVoided -> Triple(StatusDanger.copy(alpha = 0.14f), StatusDanger, "VOID")
        transaction.hasReturn -> Triple(StatusWarning.copy(alpha = 0.18f), StatusWarningText, "RETUR")
        transaction.method.lowercase() == "cash" -> Triple(StatusSafe.copy(alpha = 0.14f), StatusSafeText, "TUNAI")
        transaction.method.lowercase() == "debit" -> Triple(SkyBlueContainer, OceanBluePrimary, "DEBIT")
        transaction.method.lowercase() == "qris" -> Triple(SkyBlueContainer, OceanBluePrimary, "QRIS")
        transaction.method.lowercase() == "credit" -> Triple(StatusWarning.copy(alpha = 0.16f), StatusWarningText, "KREDIT")
        transaction.method.lowercase() == "prive" -> Triple(PriveCapsuleBg, PriveCapsuleText, "PRIVE")
        else -> Triple(SurfaceVariant, TextPrimary, transaction.method.uppercase())
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Icon struk + Metode Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = methodBg,
                    contentColor = methodColor
                ) {
                    Text(
                        text = methodText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = methodColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = transaction.receiptNo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
                text = transaction.date.toFormattedDate(),
                fontSize = 11.5.sp,
                color = TextSecondary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            val totalQty = transaction.items.sumOf { it.quantity }
            Text(
                text = "$totalQty barang • Kasir: ${transaction.cashierName.ifBlank { "Staff" }}",
                fontSize = 11.5.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))

            val displayAmount = if (transaction.method.lowercase() == "prive") transaction.totalCost else transaction.total
            val displayColor = if (transaction.method.lowercase() == "prive") PriveCapsuleText else OceanBluePrimary
            Text(
                text = displayAmount.toRupiah(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = displayColor,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
                text = "Ketuk untuk struk",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TransactionListItem(
    transaction: TransactionRecord,
    onClick: () -> Unit
) {
    val (methodBg, methodColor, methodText) = when {
        transaction.isVoided -> Triple(StatusDanger.copy(alpha = 0.14f), StatusDanger, "VOID")
        transaction.hasReturn -> Triple(StatusWarning.copy(alpha = 0.18f), StatusWarningText, "RETUR")
        transaction.method.lowercase() == "cash" -> Triple(StatusSafe.copy(alpha = 0.12f), StatusSafe, "TUNAI")
        transaction.method.lowercase() == "debit" -> Triple(SkyBlueContainer, OceanBluePrimary, "DEBIT")
        transaction.method.lowercase() == "qris" -> Triple(SkyBlueContainer, OceanBluePrimary, "QRIS")
        transaction.method.lowercase() == "credit" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarningText, "KREDIT")
        transaction.method.lowercase() == "prive" -> Triple(PriveCapsuleBg, PriveCapsuleText, "PRIVE")
        else -> Triple(SurfaceVariant, TextPrimary, transaction.method.uppercase())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.receiptNo,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = methodBg,
                        contentColor = methodColor
                    ) {
                        Text(
                            text = methodText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = methodColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                val totalQty = transaction.items.sumOf { it.quantity }
                Text(
                    text = "${transaction.date.toFormattedDate()} • $totalQty barang",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val displayAmount = if (transaction.method.lowercase() == "prive") transaction.totalCost else transaction.total
                val displayColor = if (transaction.method.lowercase() == "prive") PriveCapsuleText else OceanBluePrimary
                Text(
                    text = displayAmount.toRupiah(),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = displayColor
                )
                Text(
                    text = "Lihat struk",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }
        }
        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
    }
}

@Composable
private fun HistorySummaryHeaderCard(uiState: HistoryUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderStroke)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Jumlah Transaksi", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${uiState.totalCount} Struk",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        Card(
            modifier = Modifier.weight(1.2f),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderStroke)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Total Omset Periode", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = uiState.totalRevenue.toRupiah(),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = OceanBluePrimary
                )
            }
        }
    }
}
