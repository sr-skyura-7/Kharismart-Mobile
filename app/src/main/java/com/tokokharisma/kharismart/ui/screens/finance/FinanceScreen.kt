package com.tokokharisma.kharismart.ui.screens.finance

import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.FinanceRecord
import com.tokokharisma.kharismart.ui.components.LocalBottomBarBaseHeight
import com.tokokharisma.kharismart.ui.components.offsetAboveBottomBar
import com.tokokharisma.kharismart.ui.screens.finance.components.FinanceChartCard
import com.tokokharisma.kharismart.ui.screens.finance.dialogs.AddFinanceDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.export.CsvExporter
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onNavigateToPos: () -> Unit = {},
    onNavigateToDebtLedger: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToBookClosing: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { StorePreferencesHelper(context) }
    val savedLayoutMode by prefs.financeLayoutMode.collectAsState(initial = null)
    var localLayoutMode by rememberSaveable { mutableStateOf<String?>(null) }
    val isCardView = (localLayoutMode ?: savedLayoutMode) != "LIST"

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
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
                            text = "Buku Kas & Pengeluaran",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Pencatatan kas operasional toko",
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
                    IconButton(onClick = onNavigateToBookClosing) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = "Tutup Buku Harian",
                            tint = OceanBluePrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            val targetMode = if (isCardView) "LIST" else "CARD"
                            localLayoutMode = targetMode
                            coroutineScope.launch {
                                prefs.setFinanceLayoutMode(targetMode)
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
                            if (uiState.records.isEmpty()) {
                                KharismartNotificationManager.showInfo("Tidak ada data kas untuk diekspor")
                            } else {
                                val file = CsvExporter.exportFinanceToCsv(context, uiState.records)
                                CsvExporter.shareCsvFile(context, file, "Ekspor Buku Kas (${uiState.monthDisplayLabel})")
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
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = OceanBluePrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.offsetAboveBottomBar()
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Catat Kas", tint = Color.White, modifier = Modifier.size(26.dp))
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
            // Records List with Dynamic Scrollable Summary & Filters
            val isInitialLoading = uiState.isLoading || savedLayoutMode == null
            Crossfade(
                targetState = isInitialLoading,
                animationSpec = tween(durationMillis = 140),
                label = "finance_content_crossfade",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { loading ->
            when {
                loading -> {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
                uiState.records.isEmpty() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                FinanceControlsHeader(uiState = uiState, viewModel = viewModel)
                FinanceSummaryHeader(
                    monthLabel = uiState.monthDisplayLabel,
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    netBalance = uiState.netBalance,
                    allTimeNetBalance = uiState.allTimeNetBalance
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = TextSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum ada catatan kas untuk ${uiState.monthDisplayLabel}",
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tekan tombol + di bawah untuk mencatat kas operasional",
                            fontSize = 12.sp,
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            FinanceControlsHeader(uiState = uiState, viewModel = viewModel)
                        }
                        item(span = { GridItemSpan(2) }) {
                            FinanceSummaryHeader(
                                monthLabel = uiState.monthDisplayLabel,
                                totalIncome = uiState.totalIncome,
                                totalExpense = uiState.totalExpense,
                                netBalance = uiState.netBalance,
                                allTimeNetBalance = uiState.allTimeNetBalance
                            )
                        }
                        if (uiState.totalIncome > 0L || uiState.totalExpense > 0L) {
                            item(span = { GridItemSpan(2) }) {
                                FinanceChartCard(
                                    monthLabel = uiState.monthDisplayLabel,
                                    totalIncome = uiState.totalIncome,
                                    totalExpense = uiState.totalExpense,
                                    categorySummaries = uiState.categorySummaries
                                )
                            }
                        }
                        items(uiState.records, key = { it.financeId }) { record ->
                            FinanceRecordCardItem(
                                record = record,
                                onDelete = { viewModel.deleteFinance(record.financeId) }
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 80.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item {
                            FinanceControlsHeader(uiState = uiState, viewModel = viewModel)
                        }
                        item {
                            FinanceSummaryHeader(
                                monthLabel = uiState.monthDisplayLabel,
                                totalIncome = uiState.totalIncome,
                                totalExpense = uiState.totalExpense,
                                netBalance = uiState.netBalance,
                                allTimeNetBalance = uiState.allTimeNetBalance
                            )
                        }
                        if (uiState.totalIncome > 0L || uiState.totalExpense > 0L) {
                            item {
                                FinanceChartCard(
                                    monthLabel = uiState.monthDisplayLabel,
                                    totalIncome = uiState.totalIncome,
                                    totalExpense = uiState.totalExpense,
                                    categorySummaries = uiState.categorySummaries
                                )
                            }
                        }
                        items(uiState.records, key = { it.financeId }) { record ->
                            FinanceRecordListItem(
                                record = record,
                                onDelete = { viewModel.deleteFinance(record.financeId) }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(LocalBottomBarBaseHeight.current + 80.dp))
                        }
                    }
                }
                }
            }
            }
        }
    }

    if (uiState.isAddDialogOpen) {
        AddFinanceDialog(
            isLoading = uiState.isLoading,
            onDismiss = { viewModel.dismissAddDialog() },
            onSubmit = { type, category, amount, date, notes ->
                viewModel.addFinance(type, category, amount, date, notes)
            }
        )
    }
}

@Composable
private fun FinanceControlsHeader(
    uiState: FinanceUiState,
    viewModel: FinanceViewModel
) {
    var showPeriodMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }

    val currentMonthStr = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    val isCurrentMonth = uiState.selectedMonthPrefix == currentMonthStr
    val isAllTime = uiState.selectedMonthPrefix == null
    val periodLabel = if (isAllTime) "Semua Waktu" else uiState.monthDisplayLabel

    val (typeLabel, typeAccent) = when (uiState.selectedFilter) {
        "expense" -> "Pengeluaran" to StatusDanger
        "income" -> "Pemasukan" to StatusSafe
        else -> "Semua" to OceanBluePrimary
    }
    val hasTypeFilter = uiState.selectedFilter != "all"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Trigger 1: 1-tap Month Stepper (tap center label for Bulan Ini / Semua Waktu)
        Box(modifier = Modifier.weight(1.25f)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isAllTime) SkyBlueContainer else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isAllTime) OceanBluePrimary else BorderStroke
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                if (isAllTime) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { showPeriodMenu = true }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Semua Waktu",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OceanBluePrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Pilih periode",
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { viewModel.goToPreviousMonth() },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Bulan Sebelumnya",
                                tint = TextPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showPeriodMenu = true }
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = periodLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { viewModel.goToNextMonth() },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Bulan Berikutnya",
                                tint = TextPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            DropdownMenu(
                expanded = showPeriodMenu,
                onDismissRequest = { showPeriodMenu = false },
                containerColor = SurfaceWhite
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Bulan Ini",
                            fontSize = 13.5.sp,
                            fontWeight = if (isCurrentMonth) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrentMonth) OceanBluePrimary else TextPrimary
                        )
                    },
                    trailingIcon = {
                        if (isCurrentMonth) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                        }
                    },
                    onClick = {
                        viewModel.goToCurrentMonth()
                        showPeriodMenu = false
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Semua Waktu",
                            fontSize = 13.5.sp,
                            fontWeight = if (isAllTime) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAllTime) OceanBluePrimary else TextPrimary
                        )
                    },
                    trailingIcon = {
                        if (isAllTime) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                        }
                    },
                    onClick = {
                        viewModel.selectAllTime()
                        showPeriodMenu = false
                    }
                )
            }
        }

        // Trigger 2: Jenis Catatan Dropdown
        Box(modifier = Modifier.weight(0.75f)) {
            Surface(
                onClick = { showTypeMenu = true },
                shape = RoundedCornerShape(12.dp),
                color = if (hasTypeFilter) typeAccent.copy(alpha = 0.12f) else SurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (hasTypeFilter) typeAccent else BorderStroke
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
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
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = null,
                            tint = if (hasTypeFilter) typeAccent else OceanBluePrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = typeLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasTypeFilter) typeAccent else TextPrimary,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Pilih jenis catatan",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showTypeMenu,
                onDismissRequest = { showTypeMenu = false },
                containerColor = SurfaceWhite
            ) {
                listOf(
                    Triple("all", "Semua Catatan", OceanBluePrimary),
                    Triple("expense", "Pengeluaran", StatusDanger),
                    Triple("income", "Pemasukan Lain", StatusSafe)
                ).forEach { (key, label, color) ->
                    val selected = uiState.selectedFilter == key
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = label,
                                fontSize = 13.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) color else TextPrimary
                            )
                        },
                        trailingIcon = {
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            viewModel.setFilter(key)
                            showTypeMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceSummaryHeader(
    monthLabel: String,
    totalIncome: Long,
    totalExpense: Long,
    netBalance: Long,
    allTimeNetBalance: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariant.copy(alpha = 0.6f)),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RINGKASAN KAS • ${monthLabel.uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OceanBluePrimary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Periode Aktif",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OceanBluePrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Income
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = null, tint = StatusSafe, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Pemasukan", fontSize = 12.sp, color = TextSecondary)
                    }
                    Text(text = totalIncome.toRupiah(), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = StatusSafe)
                }

                // Expense
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Pengeluaran", fontSize = 12.sp, color = TextSecondary)
                    }
                    Text(text = totalExpense.toRupiah(), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = StatusDanger)
                }

                // Net Balance
                Column {
                    Text(text = "Selisih Kas", fontSize = 12.sp, color = TextSecondary)
                    Text(
                        text = (if (netBalance >= 0) "+" else "") + netBalance.toRupiah(),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (netBalance >= 0) OceanBluePrimary else StatusDanger
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderStroke.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            // All-time balance drawer footnote
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Saldo Kas Berjalan Toko:",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
                Text(
                    text = allTimeNetBalance.toRupiah(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (allTimeNetBalance >= 0) TextPrimary else StatusDanger
                )
            }
        }
    }
}

@Composable
private fun FinanceRecordCardItem(
    record: FinanceRecord,
    onDelete: () -> Unit
) {
    val isExpense = record.isExpense
    val themeColor = if (isExpense) StatusDanger else StatusSafe

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Icon + Badge Jenis (Masuk / Keluar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(themeColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpense) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                val badgeTextColor = if (isExpense) StatusDangerText else StatusSafeText
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = themeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isExpense) "KELUAR" else "MASUK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category & Tanggal
            Text(
                text = record.category,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
                text = formatIsoToReadable(record.date),
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1
            )

            if (!record.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record.notes,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))

            // Amount & Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = (if (isExpense) "- " else "+ ") + record.amount.toRupiah(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = themeColor,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = TextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceRecordListItem(
    record: FinanceRecord,
    onDelete: () -> Unit
) {
    val isExpense = record.isExpense
    val themeColor = if (isExpense) StatusDanger else StatusSafe

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge Mini
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(themeColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isExpense) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = themeColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = record.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimary
                    )
                    val badgeTextColor = if (isExpense) StatusDangerText else StatusSafeText
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = themeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (isExpense) "KELUAR" else "MASUK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (!record.notes.isNullOrBlank()) {
                    Text(
                        text = record.notes,
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                Text(
                    text = formatIsoToReadable(record.date),
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount & Delete
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = (if (isExpense) "- " else "+ ") + record.amount.toRupiah(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = themeColor
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = TextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
    }
}

private fun formatIsoToReadable(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
        val date = parser.parse(isoDate)
        if (date != null) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(date)
        } else {
            isoDate
        }
    } catch (_: Exception) {
        isoDate
    }
}
