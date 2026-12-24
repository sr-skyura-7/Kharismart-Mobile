package com.tokokharisma.kharismart.ui.screens.inventory.restock.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.ui.components.charts.BarEntry
import com.tokokharisma.kharismart.ui.components.charts.BarGroup
import com.tokokharisma.kharismart.ui.components.charts.BarSeriesLegend
import com.tokokharisma.kharismart.ui.components.charts.ChartPalette
import com.tokokharisma.kharismart.ui.components.charts.DonutChart
import com.tokokharisma.kharismart.ui.components.charts.DonutSlice
import com.tokokharisma.kharismart.ui.components.charts.GroupedBarChart
import com.tokokharisma.kharismart.ui.components.charts.toCompactPercent
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

@Composable
fun CategoryAnalysisCard(
    categoryAnalysis: List<CategoryRestockAnalysis>,
    totalPlanCost: Long,
    budgetLimit: Long?,
    availableCash: Long,
    modifier: Modifier = Modifier
) {
    val isExceedingCash = totalPlanCost > availableCash && availableCash > 0
    val isExceedingBudget = budgetLimit != null && budgetLimit > 0 && totalPlanCost > budgetLimit

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Analisis Pengeluaran per Kategori",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${categoryAnalysis.size} Kategori dalam Rencana Restok",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Financial Safety Warnings
            if (isExceedingCash) {
                Surface(
                    color = StatusDangerContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusDanger,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Peringatan Saldo Kas Toko!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusDanger
                            )
                            Text(
                                text = "Estimasi belanja (${totalPlanCost.toRupiah()}) melebihi kas riil toko (${availableCash.toRupiah()}). Kurangi kuantitas pada kategori berputar lambat agar kas tidak minus.",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            } else if (isExceedingBudget) {
                Surface(
                    color = StatusWarningContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Melebihi Plafon Anggaran Belanja",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusWarning
                            )
                            Text(
                                text = "Total rencana belanja (${totalPlanCost.toRupiah()}) melampaui plafon yang Anda pasang (${budgetLimit!!.toRupiah()}).",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Category Breakdown Items
            if (categoryAnalysis.isEmpty()) {
                Text(
                    text = "Belum ada item belanja untuk dianalisis.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                RestockCategoryChartSection(
                    categoryAnalysis = categoryAnalysis,
                    totalPlanCost = totalPlanCost
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categoryAnalysis.forEach { item ->
                        CategoryBreakdownItem(item = item)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Smart Advisor Footer
                Surface(
                    color = BackgroundOffWhite,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tips Cerdas: Utamakan modal untuk kategori dengan label Perputaran Cepat guna memastikan perputaran kas tetap lancar.",
                            fontSize = 11.5.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownItem(item: CategoryRestockAnalysis) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(BackgroundOffWhite)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.categoryName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = TextPrimary
                )
                Text(
                    text = "${item.itemCount} macam item • ${item.totalQuantity} unit",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.totalCost.toRupiah(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = OceanBluePrimary
                )
                Text(
                    text = "${String.format("%.1f", item.costSharePercentage)}% dari total belanja",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Progress Bar for Budget Share
        LinearProgressIndicator(
            progress = (item.costSharePercentage / 100f).coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (item.isOverbudgetRisk) StatusWarning else OceanBluePrimary,
            trackColor = BorderStroke
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Tags & Insights
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (item.salesRevenue30Days > 0) {
                Text(
                    text = "Omzet 30hr: ${item.salesRevenue30Days.toRupiah()} (${String.format("%.1f", item.salesSharePercentage)}%)",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Belum ada penjualan 30hr terakhir",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (item.isFastMoving) {
                    Surface(
                        color = StatusSafe.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = StatusSafeText,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Perputaran Cepat",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusSafeText
                            )
                        }
                    }
                }

                if (item.isOverbudgetRisk) {
                    Surface(
                        color = StatusWarningContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = StatusWarningText,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Alokasi Tinggi (Omzet Rendah)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusWarningText
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class RestockChartMode(val label: String) {
    DONUT("Alokasi"),
    COMPARE("Banding")
}

@Composable
private fun RestockCategoryChartSection(
    categoryAnalysis: List<CategoryRestockAnalysis>,
    totalPlanCost: Long
) {
    var mode by rememberSaveable { mutableStateOf(RestockChartMode.DONUT) }
    val palette = ChartPalette.colors()
    val allocColor = OceanBluePrimary
    val salesColor = StatusSafe

    val donutSlices = remember(categoryAnalysis, palette) {
        buildRestockDonutSlices(categoryAnalysis, palette)
    }

    val compareGroups = remember(categoryAnalysis, allocColor, salesColor) {
        categoryAnalysis.sortedByDescending { it.costSharePercentage }.map { cat ->
            BarGroup(
                id = "restock_${cat.categoryName}",
                label = cat.categoryName,
                detailBadge = if (cat.isOverbudgetRisk) "Alokasi Tinggi" else if (cat.isFastMoving) "Cepat" else "",
                entries = listOf(
                    BarEntry(
                        value = cat.costSharePercentage.coerceAtLeast(0f),
                        color = allocColor,
                        seriesLabel = "Alokasi",
                        formattedValue = cat.costSharePercentage.toCompactPercent()
                    ),
                    BarEntry(
                        value = cat.salesSharePercentage.coerceAtLeast(0f),
                        color = salesColor,
                        seriesLabel = "Omzet 30hr",
                        formattedValue = cat.salesSharePercentage.toCompactPercent()
                    )
                )
            )
        }
    }

    val compareLegend = remember(allocColor, salesColor) {
        listOf(
            BarSeriesLegend(label = "% Alokasi Belanja", color = allocColor),
            BarSeriesLegend(label = "% Omzet 30 Hari", color = salesColor)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BackgroundOffWhite)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (mode == RestockChartMode.DONUT) "Proporsi Modal Restok" else "Alokasi vs Omzet (%)",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(BackgroundWhite)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                RestockChartMode.entries.forEach { tab ->
                    val isSelected = mode == tab
                    val icon = if (tab == RestockChartMode.DONUT) Icons.Default.DonutLarge else Icons.Default.BarChart
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) OceanBluePrimary else Color.Transparent)
                            .clickable { mode = tab }
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) Color.White else TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "restock_chart_mode"
        ) { activeMode ->
            when (activeMode) {
                RestockChartMode.DONUT -> {
                    DonutChart(
                        slices = donutSlices,
                        centerTitle = "Total Belanja",
                        centerValue = totalPlanCost.toCompactRupiah(includePrefix = true),
                        chartSize = 156.dp,
                        strokeWidth = 22.dp
                    )
                }
                RestockChartMode.COMPARE -> {
                    GroupedBarChart(
                        groups = compareGroups,
                        legend = compareLegend,
                        chartHeight = 148.dp,
                        yAxisFormatter = { "$it%" }
                    )
                }
            }
        }
    }
}

internal fun buildRestockDonutSlices(
    categories: List<CategoryRestockAnalysis>,
    palette: List<Color>,
    maxSlices: Int = 5
): List<DonutSlice> {
    val active = categories.filter { it.totalCost > 0L }.sortedByDescending { it.totalCost }
    if (active.isEmpty()) return emptyList()

    val top = active.take(maxSlices)
    val others = active.drop(maxSlices)
    val result = mutableListOf<DonutSlice>()

    top.forEachIndexed { index, cat ->
        val color = palette[index % (palette.size - 1).coerceAtLeast(1)]
        result.add(
            DonutSlice(
                id = "restock_${cat.categoryName}",
                label = cat.categoryName,
                value = cat.totalCost.toFloat(),
                color = color,
                formattedValue = cat.totalCost.toRupiah(),
                subtitle = "${cat.totalQuantity} unit • ${cat.itemCount} macam"
            )
        )
    }

    if (others.isNotEmpty()) {
        val otherCost = others.sumOf { it.totalCost }
        val otherQty = others.sumOf { it.totalQuantity }
        result.add(
            DonutSlice(
                id = "restock_others",
                label = "Lainnya (${others.size} kategori)",
                value = otherCost.toFloat(),
                color = palette.last(),
                formattedValue = otherCost.toRupiah(),
                subtitle = "$otherQty unit"
            )
        )
    }

    return result
}
