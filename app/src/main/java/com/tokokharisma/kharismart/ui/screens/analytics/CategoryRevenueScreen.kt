package com.tokokharisma.kharismart.ui.screens.analytics

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.tokokharisma.kharismart.domain.model.AnalyticsPeriod
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.KharismartSnackbarHost
import com.tokokharisma.kharismart.ui.screens.analytics.components.CategoryRevenueChartCard
import com.tokokharisma.kharismart.ui.screens.analytics.components.CategoryRevenueItem
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryRevenueScreen(
    viewModel: CategoryRevenueViewModel,
    currentUser: User?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundOffWhite,
        snackbarHost = { KharismartSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Analisis Pendapatan Kategori",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Laporan performa omzet & margin penjualan",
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
                    IconButton(onClick = { viewModel.openExportDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan Laporan",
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
        ) {
            // Period Filter Bar
            Surface(
                color = BackgroundWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AnalyticsPeriod.values()) { period ->
                        val isSelected = uiState.selectedPeriod == period
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setPeriod(period) },
                            label = { Text(period.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanBluePrimary,
                                selectedLabelColor = Color.White,
                                containerColor = BackgroundOffWhite,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OceanBluePrimary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Summary Cards Grid
                    item {
                        RevenueMetricsSummary(
                            totalRevenue = uiState.totalRevenue,
                            totalGrossProfit = uiState.totalGrossProfit,
                            averageMargin = uiState.averageMarginPercentage,
                            topCategory = uiState.topCategory
                        )
                    }

                    // Interactive Donut / Bar Chart
                    val activeCategories = uiState.categoryList.filter { it.totalRevenue > 0 }
                    if (activeCategories.isNotEmpty() && uiState.totalRevenue > 0L) {
                        item {
                            CategoryRevenueChartCard(
                                categories = activeCategories,
                                totalRevenue = uiState.totalRevenue
                            )
                        }
                    }

                    // Section Title
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Peringkat Omzet Kategori (${uiState.categoryList.size})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Periode: ${uiState.selectedPeriod.label}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Empty State or List
                    if (uiState.categoryList.isEmpty() || uiState.totalRevenue == 0L) {
                        item {
                            EmptyRevenueState()
                        }
                    } else {
                        itemsIndexed(
                            uiState.categoryList.filter { it.totalRevenue > 0 },
                            key = { _, cat -> "cat_${cat.categoryId}" }
                        ) { index, cat ->
                            CategoryRevenueItem(
                                item = cat,
                                rank = index + 1
                            )
                        }
                    }
                }
            }
        }
    }

    // Export & Share Dialog
    if (uiState.showExportDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeExportDialog() },
            title = {
                Text(
                    text = "Laporan Pendapatan Kategori",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
            },
            text = {
                Surface(
                    color = BackgroundOffWhite,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = uiState.exportShareText,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Laporan Pendapatan Kategori", uiState.exportShareText)
                            clipboard.setPrimaryClip(clip)
                            viewModel.closeExportDialog()
                            KharismartNotificationManager.showSuccess("Laporan disalin ke clipboard!")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salin")
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, uiState.exportShareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Bagikan Laporan Pendapatan")
                            context.startActivity(shareIntent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kirim WA")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeExportDialog() }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun RevenueMetricsSummary(
    totalRevenue: Long,
    totalGrossProfit: Long,
    averageMargin: Float,
    topCategory: com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics?
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Baris 1: Total Omzet & Total Laba Kotor
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Total Omzet
            MetricCard(
                title = "Total Omzet",
                value = totalRevenue.toRupiah(),
                subtitle = "Semua Kategori",
                icon = Icons.Default.MonetizationOn,
                iconColor = OceanBluePrimary,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // Total Laba Kotor
            MetricCard(
                title = "Laba Kotor",
                value = totalGrossProfit.toRupiah(),
                subtitle = "Keuntungan Bruto",
                icon = Icons.Default.TrendingUp,
                iconColor = StatusSafe,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Baris 2: Rata-rata Margin & Kategori Teratas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Rata-rata Margin
            MetricCard(
                title = "Rata-rata Margin",
                value = String.format(Locale("id", "ID"), "%.1f%%", averageMargin),
                subtitle = "Rasio Laba Kotor",
                icon = Icons.Default.Percent,
                iconColor = OceanBluePrimary,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // Juara Kategori
            MetricCard(
                title = "Kategori Teratas",
                value = topCategory?.categoryName ?: "-",
                subtitle = if (topCategory != null && topCategory.totalRevenue > 0) {
                    "${String.format(Locale("id", "ID"), "%.1f%%", topCategory.revenueContributionPercentage)} Kontribusi"
                } else {
                    "Belum Ada Penjualan"
                },
                icon = Icons.Default.EmojiEvents,
                iconColor = Color(0xFFFFB300),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 11.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column {
                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyRevenueState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SkyBlueContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                tint = OceanBluePrimary,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Belum Ada Transaksi Penjualan",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Belum ada riwayat penjualan pada periode yang dipilih. Data pendapatan akan muncul otomatis saat kasir melakukan transaksi.",
            fontSize = 12.5.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp
        )
    }
}
