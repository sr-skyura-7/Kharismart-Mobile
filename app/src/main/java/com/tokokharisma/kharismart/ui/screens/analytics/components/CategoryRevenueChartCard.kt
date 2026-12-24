package com.tokokharisma.kharismart.ui.screens.analytics.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DonutLarge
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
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
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class RevenueChartMode(val label: String) {
    DONUT("Donut"),
    BAR("Bar")
}

private const val MAX_DONUT_CATEGORIES = 5

/**
 * Interactive chart visualization card for CategoryRevenueScreen.
 * Switches between Donut (revenue share by category) and Grouped Bar (revenue vs gross profit).
 */
@Composable
fun CategoryRevenueChartCard(
    categories: List<CategoryRevenueAnalytics>,
    totalRevenue: Long,
    modifier: Modifier = Modifier
) {
    var mode by rememberSaveable { mutableStateOf(RevenueChartMode.DONUT) }
    val palette = ChartPalette.colors()
    val revenueColor = OceanBluePrimary
    val profitColor = StatusSafe

    val donutSlices = remember(categories, palette) {
        buildCategoryDonutSlices(categories, palette)
    }

    val barGroups = remember(categories, revenueColor, profitColor) {
        categories.map { cat ->
            BarGroup(
                id = "cat_${cat.categoryId}",
                label = cat.categoryName,
                detailBadge = "Margin ${cat.profitMarginPercentage.toCompactPercent()}",
                entries = listOf(
                    BarEntry(
                        value = cat.totalRevenue.toFloat(),
                        color = revenueColor,
                        seriesLabel = "Omzet",
                        formattedValue = cat.totalRevenue.toRupiah()
                    ),
                    BarEntry(
                        value = cat.totalGrossProfit.coerceAtLeast(0L).toFloat(),
                        color = profitColor,
                        seriesLabel = "Laba Kotor",
                        formattedValue = cat.totalGrossProfit.toRupiah()
                    )
                )
            )
        }
    }

    val barLegend = remember(revenueColor, profitColor) {
        listOf(
            BarSeriesLegend(label = "Omzet", color = revenueColor),
            BarSeriesLegend(label = "Laba Kotor", color = profitColor)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header + Segmented Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (mode == RevenueChartMode.DONUT) {
                            "Kontribusi Omzet Kategori"
                        } else {
                            "Omzet vs Laba Kotor"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (mode == RevenueChartMode.DONUT) {
                            "Ketuk irisan atau daftar untuk rincian"
                        } else {
                            "Perbandingan performa tiap kategori"
                        },
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                ChartModeToggle(
                    selectedMode = mode,
                    onModeSelected = { mode = it }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "revenue_chart_mode"
            ) { activeMode ->
                when (activeMode) {
                    RevenueChartMode.DONUT -> {
                        DonutChart(
                            slices = donutSlices,
                            centerTitle = "Total Omzet",
                            centerValue = totalRevenue.toCompactRupiah(includePrefix = true)
                        )
                    }
                    RevenueChartMode.BAR -> {
                        GroupedBarChart(
                            groups = barGroups,
                            legend = barLegend
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartModeToggle(
    selectedMode: RevenueChartMode,
    onModeSelected: (RevenueChartMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BackgroundOffWhite)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        RevenueChartMode.entries.forEach { mode ->
            val isSelected = selectedMode == mode
            val icon = if (mode == RevenueChartMode.DONUT) Icons.Default.DonutLarge else Icons.Default.BarChart
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) OceanBluePrimary else Color.Transparent)
                    .clickable { onModeSelected(mode) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = if (isSelected) Color.White else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = mode.label,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TextSecondary
                )
            }
        }
    }
}

/**
 * Groups categories beyond top 5 into a single "Lainnya" slice so the donut remains readable.
 */
internal fun buildCategoryDonutSlices(
    categories: List<CategoryRevenueAnalytics>,
    palette: List<Color>,
    maxSlices: Int = MAX_DONUT_CATEGORIES
): List<DonutSlice> {
    val active = categories.filter { it.totalRevenue > 0L }
    if (active.isEmpty()) return emptyList()

    val top = active.take(maxSlices)
    val others = active.drop(maxSlices)
    val result = mutableListOf<DonutSlice>()

    top.forEachIndexed { index, cat ->
        val color = palette[index % (palette.size - 1).coerceAtLeast(1)]
        result.add(
            DonutSlice(
                id = "cat_${cat.categoryId}",
                label = cat.categoryName,
                value = cat.totalRevenue.toFloat(),
                color = color,
                formattedValue = cat.totalRevenue.toRupiah(),
                subtitle = "Margin ${cat.profitMarginPercentage.toCompactPercent()} • ${cat.totalQuantitySold} unit"
            )
        )
    }

    if (others.isNotEmpty()) {
        val otherRevenue = others.sumOf { it.totalRevenue }
        val otherUnits = others.sumOf { it.totalQuantitySold }
        result.add(
            DonutSlice(
                id = "cat_others",
                label = "Lainnya (${others.size} kategori)",
                value = otherRevenue.toFloat(),
                color = palette.last(),
                formattedValue = otherRevenue.toRupiah(),
                subtitle = "$otherUnits unit terjual"
            )
        )
    }

    return result
}
