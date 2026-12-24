package com.tokokharisma.kharismart.ui.screens.inventory.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.ui.components.charts.BarEntry
import com.tokokharisma.kharismart.ui.components.charts.BarGroup
import com.tokokharisma.kharismart.ui.components.charts.BarSeriesLegend
import com.tokokharisma.kharismart.ui.components.charts.DonutChart
import com.tokokharisma.kharismart.ui.components.charts.DonutSlice
import com.tokokharisma.kharismart.ui.components.charts.GroupedBarChart
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class InventoryChartTab(val label: String) {
    STOCK_HEALTH("Status Stok"),
    CAPITAL_VALUE("Modal Stok")
}

/**
 * Collapsible analytics chart card for InventoryScreen.
 * - Status Stok (Donut): visible to all roles (Aman vs Menipis vs Habis).
 * - Modal Stok (Bar): visible ONLY to Admin because it exposes costPrice-based asset value.
 */
@Composable
fun InventoryAnalyticsChartCard(
    products: List<Product>,
    isAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) return

    var expanded by rememberSaveable { mutableStateOf(false) }
    var activeTab by rememberSaveable { mutableStateOf(InventoryChartTab.STOCK_HEALTH) }
    val safeColor = StatusSafe
    val warningColor = StatusWarning
    val dangerColor = StatusDanger
    val primaryColor = OceanBluePrimary

    val healthCounts = remember(products) { countStockHealth(products) }
    val healthSlices = remember(healthCounts, safeColor, warningColor, dangerColor) {
        buildStockHealthSlices(healthCounts, safeColor, warningColor, dangerColor)
    }

    val capitalByCategory = remember(products, isAdmin) {
        if (isAdmin) buildCategoryStockCapital(products) else emptyList()
    }
    val totalCapitalValue = remember(capitalByCategory) { capitalByCategory.sumOf { it.second } }

    val capitalGroups = remember(capitalByCategory, primaryColor) {
        capitalByCategory.take(8).map { (catName, value) ->
            BarGroup(
                id = "cap_$catName",
                label = catName,
                detailBadge = "Modal Tertahan",
                entries = listOf(
                    BarEntry(
                        value = value.toFloat(),
                        color = primaryColor,
                        seriesLabel = "Nilai Stok",
                        formattedValue = value.toRupiah()
                    )
                )
            )
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.DonutLarge,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (isAdmin) "Grafik Stok & Nilai Modal" else "Grafik Status Stok",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${healthCounts.safe} Aman • ${healthCounts.low} Menipis • ${healthCounts.out} Habis",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Tutup grafik" else "Buka grafik",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    if (isAdmin) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BackgroundOffWhite)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            InventoryChartTab.entries.forEach { tab ->
                                val isSelected = activeTab == tab
                                val icon = if (tab == InventoryChartTab.STOCK_HEALTH) Icons.Default.DonutLarge else Icons.Default.BarChart
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) OceanBluePrimary else Color.Transparent)
                                        .clickable { activeTab = tab }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = if (isSelected) Color.White else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextSecondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    val effectiveTab = if (isAdmin) activeTab else InventoryChartTab.STOCK_HEALTH
                    AnimatedContent(
                        targetState = effectiveTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "inventory_chart_tab"
                    ) { tab ->
                        when (tab) {
                            InventoryChartTab.STOCK_HEALTH -> {
                                DonutChart(
                                    slices = healthSlices,
                                    centerTitle = "Total SKU",
                                    centerValue = "${products.size} produk",
                                    chartSize = 154.dp,
                                    strokeWidth = 22.dp
                                )
                            }
                            InventoryChartTab.CAPITAL_VALUE -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GroupedBarChart(
                                        groups = capitalGroups,
                                        legend = listOf(BarSeriesLegend("Nilai Modal Stok", primaryColor)),
                                        chartHeight = 154.dp
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BackgroundOffWhite)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Total Nilai Modal Stok",
                                            fontSize = 11.5.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = totalCapitalValue.toCompactRupiah(includePrefix = true),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryColor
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
}

data class StockHealthCounts(
    val safe: Int,
    val low: Int,
    val out: Int
)

internal fun countStockHealth(products: List<Product>): StockHealthCounts {
    var safe = 0
    var low = 0
    var out = 0
    products.forEach { p ->
        when {
            p.stock <= 0 -> out++
            p.stock <= p.minStock -> low++
            else -> safe++
        }
    }
    return StockHealthCounts(safe = safe, low = low, out = out)
}

internal fun buildStockHealthSlices(
    counts: StockHealthCounts,
    safeColor: Color,
    warningColor: Color,
    dangerColor: Color
): List<DonutSlice> = buildList {
    if (counts.safe > 0) {
        add(
            DonutSlice(
                id = "stock_safe",
                label = "Stok Aman",
                value = counts.safe.toFloat(),
                color = safeColor,
                formattedValue = "${counts.safe} SKU"
            )
        )
    }
    if (counts.low > 0) {
        add(
            DonutSlice(
                id = "stock_low",
                label = "Stok Menipis",
                value = counts.low.toFloat(),
                color = warningColor,
                formattedValue = "${counts.low} SKU"
            )
        )
    }
    if (counts.out > 0) {
        add(
            DonutSlice(
                id = "stock_out",
                label = "Stok Habis",
                value = counts.out.toFloat(),
                color = dangerColor,
                formattedValue = "${counts.out} SKU"
            )
        )
    }
}

internal fun buildCategoryStockCapital(products: List<Product>): List<Pair<String, Long>> {
    return products
        .filter { it.stock > 0 && it.costPrice > 0L }
        .groupBy { it.categoryName.ifBlank { "Tanpa Kategori" } }
        .map { (catName, list) ->
            catName to list.sumOf { it.stock.toLong() * it.costPrice }
        }
        .sortedByDescending { it.second }
}
