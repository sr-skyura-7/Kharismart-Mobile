package com.tokokharisma.kharismart.ui.screens.debts

import androidx.activity.compose.BackHandler
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Debt
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.ui.components.KharismartBottomBar
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.ReceiptDetailsDialog
import com.tokokharisma.kharismart.ui.components.offsetAboveBottomBar
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.debts.components.DebtStatusChartCard
import com.tokokharisma.kharismart.ui.screens.debts.dialogs.AddManualDebtDialog
import com.tokokharisma.kharismart.ui.screens.debts.dialogs.DebtDetailHistoryDialog
import com.tokokharisma.kharismart.ui.screens.debts.dialogs.EditManualDebtDialog
import com.tokokharisma.kharismart.ui.screens.debts.dialogs.PayDebtDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtLedgerScreen(
    viewModel: DebtViewModel,
    saleRepository: SaleRepository,
    currentUser: User,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    onNavigateToPos: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { StorePreferencesHelper(context) }
    val savedLayoutMode by prefs.debtLayoutMode.collectAsState(initial = "CARD")
    var isCardView by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(savedLayoutMode) {
        isCardView = savedLayoutMode != "LIST"
    }

    var debtToDelete by remember { mutableStateOf<Debt?>(null) }
    var selectedTransactionForReceipt by remember { mutableStateOf<TransactionRecord?>(null) }

    BackHandler(enabled = true) {
        onNavigateBack()
    }

    // Show Snackbars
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
                            text = if (currentUser.userId == -1L) "Monitoring Piutang" else "Buku Piutang & Hutang",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (currentUser.userId == -1L) "Pantau saldo & status piutang pelanggan" else "Pengelolaan piutang pelanggan Toko Kharisma",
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
                            val targetCard = !isCardView
                            isCardView = targetCard
                            coroutineScope.launch {
                                prefs.setDebtLayoutMode(if (targetCard) "CARD" else "LIST")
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
                            if (uiState.debts.isEmpty()) {
                                KharismartNotificationManager.showInfo("Tidak ada data piutang untuk diekspor")
                            } else {
                                val file = CsvExporter.exportDebtsToCsv(context, uiState.debts)
                                CsvExporter.shareCsvFile(context, file, "Ekspor Buku Piutang CSV")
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
        },
        floatingActionButton = {
            if (currentUser.role == Role.ADMIN) {
                FloatingActionButton(
                    onClick = { viewModel.openAddManualDialog() },
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.offsetAboveBottomBar()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Piutang",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // 3. Debt List with Dynamic Scrollable Summary & Filters
            if (uiState.debts.isEmpty()) {
                DebtControlsHeader(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                    statusFilter = uiState.statusFilter,
                    onStatusFilterChange = { viewModel.onStatusFilterChange(it) }
                )
                DebtSummaryCards(uiState)
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.HistoryEdu,
                            contentDescription = null,
                            tint = TextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (uiState.searchQuery.isNotBlank()) "Tidak ada piutang dengan nama '${uiState.searchQuery}'" else "Belum ada catatan piutang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                if (isCardView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            DebtControlsHeader(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                                statusFilter = uiState.statusFilter,
                                onStatusFilterChange = { viewModel.onStatusFilterChange(it) }
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            DebtSummaryCards(uiState)
                        }
                        if (uiState.totalCollected > 0L || uiState.totalRemainingReceivables > 0L) {
                            item(span = { GridItemSpan(2) }) {
                                DebtStatusChartCard(
                                    totalCollected = uiState.totalCollected,
                                    totalRemaining = uiState.totalRemainingReceivables
                                )
                            }
                        }
                        items(uiState.debts, key = { it.debtId }) { debt ->
                            DebtGridCardItem(
                                debt = debt,
                                canDeleteManual = currentUser.role == Role.ADMIN && !debt.isFromPos,
                                canEditManual = currentUser.role == Role.ADMIN && !debt.isFromPos,
                                canPay = currentUser.userId != -1L,
                                onPayClick = { viewModel.openPaymentDialog(debt) },
                                onDetailClick = { viewModel.openDetailDialog(debt) },
                                onEditClick = { viewModel.openEditDialog(debt) },
                                onViewReceiptClick = {
                                    debt.transactionId?.let { txId ->
                                        coroutineScope.launch {
                                            val tx = saleRepository.getTransactionByIdDirect(txId)
                                            if (tx != null) {
                                                selectedTransactionForReceipt = tx
                                            }
                                        }
                                    }
                                },
                                onDeleteClick = { debtToDelete = debt }
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 80.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item {
                            DebtControlsHeader(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                                statusFilter = uiState.statusFilter,
                                onStatusFilterChange = { viewModel.onStatusFilterChange(it) }
                            )
                        }
                        item {
                            DebtSummaryCards(uiState)
                        }
                        if (uiState.totalCollected > 0L || uiState.totalRemainingReceivables > 0L) {
                            item {
                                DebtStatusChartCard(
                                    totalCollected = uiState.totalCollected,
                                    totalRemaining = uiState.totalRemainingReceivables
                                )
                            }
                        }
                        items(uiState.debts, key = { it.debtId }) { debt ->
                            DebtListItem(
                                debt = debt,
                                canDeleteManual = currentUser.role == Role.ADMIN && !debt.isFromPos,
                                canEditManual = currentUser.role == Role.ADMIN && !debt.isFromPos,
                                canPay = currentUser.userId != -1L,
                                onPayClick = { viewModel.openPaymentDialog(debt) },
                                onDetailClick = { viewModel.openDetailDialog(debt) },
                                onEditClick = { viewModel.openEditDialog(debt) },
                                onViewReceiptClick = {
                                    debt.transactionId?.let { txId ->
                                        coroutineScope.launch {
                                            val tx = saleRepository.getTransactionByIdDirect(txId)
                                            if (tx != null) {
                                                selectedTransactionForReceipt = tx
                                            }
                                        }
                                    }
                                },
                                onDeleteClick = { debtToDelete = debt }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 60.dp))
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    uiState.selectedDebtForPayment?.let { debt ->
        PayDebtDialog(
            debt = debt,
            paymentsHistory = uiState.selectedDebtPayments,
            onDismiss = { viewModel.closePaymentDialog() },
            onConfirmPayment = { amount, method, notes ->
                viewModel.payDebt(debt.debtId, amount, method, notes)
            }
        )
    }

    uiState.selectedDebtForDetail?.let { debt ->
        DebtDetailHistoryDialog(
            debt = debt,
            paymentsHistory = uiState.selectedDebtPayments,
            canPay = currentUser.userId != -1L,
            onDismiss = { viewModel.closeDetailDialog() },
            onOpenPayment = { viewModel.openPaymentDialog(debt) }
        )
    }

    uiState.selectedDebtForEdit?.let { debt ->
        EditManualDebtDialog(
            debt = debt,
            onDismiss = { viewModel.closeEditDialog() },
            onConfirm = { name, total, due ->
                viewModel.updateManualDebt(debt.debtId, name, total, due)
            }
        )
    }

    if (uiState.showAddManualDialog) {
        AddManualDebtDialog(
            onDismiss = { viewModel.closeAddManualDialog() },
            onConfirm = { name, total, paid, due, notes ->
                viewModel.addManualDebt(name, total, paid, due, notes)
            }
        )
    }

    selectedTransactionForReceipt?.let { tx ->
        ReceiptDetailsDialog(
            transaction = tx,
            onDismiss = { selectedTransactionForReceipt = null }
        )
    }

    debtToDelete?.let { debt ->
        AlertDialog(
            onDismissRequest = { debtToDelete = null },
            title = { Text("Hapus Catatan Piutang", fontWeight = FontWeight.Bold) },
            text = {
                Text("Apakah Anda yakin ingin menghapus catatan piutang manual '${debt.customerName}' sebesar ${debt.totalAmount.toRupiah()}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteManualDebt(debt.debtId)
                        debtToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hapus", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToDelete = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DebtCardItem(
    debt: Debt,
    canDeleteManual: Boolean,
    canPay: Boolean = true,
    onPayClick: () -> Unit,
    onViewReceiptClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Customer Name + Origin Badge + Status Badge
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
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = debt.customerName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (debt.isFromPos) "Dari Kasir (TRX)" else "Manual",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (debt.isFromPos) OceanBluePrimary else TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (debt.isFromPos) SkyBlueContainer else SurfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            if (!debt.dueDate.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Tempo: ${debt.dueDate.toFormattedDate()}",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (debt.isPaid) StatusSafe.copy(alpha = 0.12f) else StatusDanger.copy(alpha = 0.12f),
                    contentColor = if (debt.isPaid) StatusSafe else StatusDanger
                ) {
                    Text(
                        text = if (debt.isPaid) "LUNAS" else "BELUM LUNAS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Amount Details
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
                    Text("Total Tagihan", fontSize = 11.5.sp, color = TextSecondary)
                    Text(debt.totalAmount.toRupiah(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Terbayar", fontSize = 11.5.sp, color = TextSecondary)
                    Text(debt.paidAmount.toRupiah(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = StatusSafeText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Sisa Piutang", fontSize = 11.5.sp, color = TextSecondary)
                    Text(
                        debt.remainingAmount.toRupiah(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.isPaid) StatusSafeText else StatusDangerText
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
                if (canDeleteManual) {
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = StatusDanger)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                if (debt.isFromPos) {
                    OutlinedButton(
                        onClick = onViewReceiptClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OceanBluePrimary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lihat Struk", fontSize = 11.sp, color = OceanBluePrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (!debt.isPaid && canPay) {
                    Button(
                        onClick = onPayClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bayar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtGridCardItem(
    debt: Debt,
    canDeleteManual: Boolean,
    canEditManual: Boolean,
    canPay: Boolean = true,
    onPayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onViewReceiptClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        onClick = onDetailClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Avatar + Status Badge (Lunas / Belum)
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
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (debt.isPaid) StatusSafe.copy(alpha = 0.14f) else StatusDanger.copy(alpha = 0.14f),
                    contentColor = if (debt.isPaid) StatusSafeText else StatusDangerText
                ) {
                    Text(
                        text = if (debt.isPaid) "LUNAS" else "BELUM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.isPaid) StatusSafeText else StatusDangerText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = debt.customerName,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
                text = if (debt.isFromPos) "Dari Kasir (TRX)" else "Catatan Manual",
                fontSize = 10.sp,
                color = if (debt.isFromPos) OceanBluePrimary else TextSecondary,
                maxLines = 1
            )

            if (!debt.dueDate.isNullOrBlank()) {
                Text(
                    text = "Tempo: ${debt.dueDate.toFormattedDate()}",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Sisa Piutang:",
                fontSize = 10.sp,
                color = TextSecondary
            )
            Text(
                text = debt.remainingAmount.toRupiah(),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (debt.isPaid) StatusSafe else StatusDanger,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDetailClick, modifier = Modifier.size(26.dp)) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Riwayat & Detail",
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                if (canEditManual) {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Catatan",
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (debt.isFromPos) {
                    IconButton(onClick = onViewReceiptClick, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = "Lihat Struk",
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (canDeleteManual) {
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus",
                            tint = StatusDanger,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (!debt.isPaid && canPay) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = onPayClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Bayar", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtControlsHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    statusFilter: DebtStatusFilter,
    onStatusFilterChange: (DebtStatusFilter) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari nama pelanggan...", fontSize = 13.sp, color = TextSecondary) },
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

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Status Filter Chips (using clean Surface)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DebtStatusFilter.values().forEach { filter ->
                val isSelected = statusFilter == filter
                val activeColor = when (filter) {
                    DebtStatusFilter.ALL -> OceanBluePrimary
                    DebtStatusFilter.UNPAID -> StatusWarning
                    DebtStatusFilter.PAID -> StatusSafe
                }
                Surface(
                    onClick = { onStatusFilterChange(filter) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) activeColor else SurfaceVariant,
                    contentColor = if (isSelected) Color.White else TextPrimary,
                    border = BorderStroke(1.dp, if (isSelected) activeColor else BorderStroke)
                ) {
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DebtListItem(
    debt: Debt,
    canDeleteManual: Boolean,
    canEditManual: Boolean,
    canPay: Boolean = true,
    onPayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onViewReceiptClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDetailClick)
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
                    imageVector = Icons.Default.Person,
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
                        text = debt.customerName,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (debt.isPaid) StatusSafe.copy(alpha = 0.14f) else StatusDanger.copy(alpha = 0.14f),
                        contentColor = if (debt.isPaid) StatusSafeText else StatusDangerText
                    ) {
                        Text(
                            text = if (debt.isPaid) "LUNAS" else "BELUM LUNAS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (debt.isPaid) StatusSafeText else StatusDangerText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (debt.isFromPos) "Kasir" else "Manual",
                        fontSize = 11.5.sp,
                        color = if (debt.isFromPos) OceanBluePrimary else TextSecondary
                    )
                    if (!debt.dueDate.isNullOrBlank()) {
                        Text(
                            text = " • Tempo: ${debt.dueDate.toFormattedDate()}",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = debt.remainingAmount.toRupiah(),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (debt.isPaid) StatusSafe else StatusDanger
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDetailClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Riwayat & Detail",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (canEditManual) {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Catatan",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (debt.isFromPos) {
                        IconButton(onClick = onViewReceiptClick, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = "Lihat Struk",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (canDeleteManual) {
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus",
                                tint = StatusDanger,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (!debt.isPaid && canPay) {
                        Button(
                            onClick = onPayClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("Bayar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
    }
}

@Composable
private fun DebtSummaryCards(uiState: DebtUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderStroke)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = StatusWarning,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sisa Piutang", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = uiState.totalRemainingReceivables.toRupiah(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.totalRemainingReceivables > 0) StatusDanger else StatusSafe
                )
                Text(
                    text = "Belum terlunasi",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderStroke)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = StatusSafe,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Total Terbayar", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = uiState.totalCollected.toRupiah(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusSafe
                )
                Text(
                    text = "Sudah masuk kas",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
