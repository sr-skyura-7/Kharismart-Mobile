package com.tokokharisma.kharismart.ui.screens.finance.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PieChart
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.FinanceCategorySummary
import com.tokokharisma.kharismart.ui.components.charts.BarEntry
import com.tokokharisma.kharismart.ui.components.charts.BarGroup
import com.tokokharisma.kharismart.ui.components.charts.BarSeriesLegend
import com.tokokharisma.kharismart.ui.components.charts.ChartPalette
import com.tokokharisma.kharismart.ui.components.charts.DonutChart
import com.tokokharisma.kharismart.ui.components.charts.DonutSlice
import com.tokokharisma.kharismart.ui.components.charts.GroupedBarChart
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class FinanceChartTab(val label: String) {
    EXPENSE("Pengeluaran"),
    INCOME("Pemasukan"),
    COMPARE("Banding")
}

private const val MAX_FINANCE_DONUT_SLICES = 5

/**
 * Interactive chart card for FinanceScreen showing category breakdown
 * (using the indexed `finance.category` column) and income vs expense comparison.
 */
@Composable
fun FinanceChartCard(
    monthLabel: String,
    totalIncome: Long,
    totalExpense: Long,
    categorySummaries: List<FinanceCategorySummary>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var activeTab by rememberSaveable { mutableStateOf(FinanceChartTab.EXPENSE) }
    val palette = ChartPalette.colors()
    val incomeColor = StatusSafe
    val expenseColor = StatusDanger

    val expenseSlices = remember(categorySummaries, palette) {
        buildFinanceCategorySlices(categorySummaries, type = "expense", palette = palette)
    }

    val incomeSlices = remember(categorySummaries, palette) {
        buildFinanceCategorySlices(categorySummaries, type = "income", palette = palette)
    }

    val compareGroups = remember(monthLabel, totalIncome, totalExpense, incomeColor, expenseColor) {
        listOf(
            BarGroup(
                id = "fin_income",
                label = "Pemasukan",
                detailBadge = monthLabel,
                entries = listOf(
                    BarEntry(
                        value = totalIncome.coerceAtLeast(0L).toFloat(),
                        color = incomeColor,
                        seriesLabel = "Pemasukan",
                        formattedValue = totalIncome.toRupiah()
                    )
                )
            ),
            BarGroup(
                id = "fin_expense",
                label = "Pengeluaran",
                detailBadge = monthLabel,
                entries = listOf(
                    BarEntry(
                        value = totalExpense.coerceAtLeast(0L).toFloat(),
                        color = expenseColor,
                        seriesLabel = "Pengeluaran",
                        formattedValue = totalExpense.toRupiah()
                    )
                )
            )
        )
    }

    val compareLegend = remember(incomeColor, expenseColor) {
        listOf(
            BarSeriesLegend(label = "Pemasukan", color = incomeColor),
            BarSeriesLegend(label = "Pengeluaran", color = expenseColor)
        )
    }

    val netBalance = totalIncome - totalExpense

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 8.dp),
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
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Column {
                        Text(
                            text = "Analisis Buku Kas",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "$monthLabel • ${categorySummaries.size} kategori",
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

            // Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceVariant)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FinanceChartTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    val (activeBg, activeText) = when (tab) {
                        FinanceChartTab.EXPENSE -> StatusDangerContainer to StatusDangerText
                        FinanceChartTab.INCOME -> StatusSafeContainer to StatusSafeText
                        FinanceChartTab.COMPARE -> SkyBlueContainer to SkyBlueText
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) activeBg else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) activeText else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "finance_chart_tab"
            ) { tab ->
                when (tab) {
                    FinanceChartTab.EXPENSE -> {
                        if (expenseSlices.isEmpty()) {
                            FinanceChartEmptyState("Belum ada pengeluaran tercatat pada periode ini.")
                        } else {
                            DonutChart(
                                slices = expenseSlices,
                                centerTitle = "Pengeluaran",
                                centerValue = totalExpense.toCompactRupiah(includePrefix = true),
                                chartSize = 154.dp,
                                strokeWidth = 22.dp
                            )
                        }
                    }

                    FinanceChartTab.INCOME -> {
                        if (incomeSlices.isEmpty()) {
                            FinanceChartEmptyState("Belum ada pemasukan lain tercatat pada periode ini.")
                        } else {
                            DonutChart(
                                slices = incomeSlices,
                                centerTitle = "Pemasukan",
                                centerValue = totalIncome.toCompactRupiah(includePrefix = true),
                                chartSize = 154.dp,
                                strokeWidth = 22.dp
                            )
                        }
                    }

                    FinanceChartTab.COMPARE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GroupedBarChart(
                                groups = compareGroups,
                                legend = compareLegend,
                                chartHeight = 152.dp
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceVariant)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Selisih Bersih Periode",
                                    fontSize = 11.5.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = netBalance.toRupiah(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (netBalance >= 0L) incomeColor else expenseColor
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

@Composable
private fun FinanceChartEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

internal fun buildFinanceCategorySlices(
    summaries: List<FinanceCategorySummary>,
    type: String,
    palette: List<Color>,
    maxSlices: Int = MAX_FINANCE_DONUT_SLICES
): List<DonutSlice> {
    val filtered = summaries
        .filter { it.type.equals(type, ignoreCase = true) && it.totalAmount > 0L }
        .sortedByDescending { it.totalAmount }

    if (filtered.isEmpty()) return emptyList()

    val top = filtered.take(maxSlices)
    val others = filtered.drop(maxSlices)
    val result = mutableListOf<DonutSlice>()

    top.forEachIndexed { index, item ->
        val color = palette[index % (palette.size - 1).coerceAtLeast(1)]
        result.add(
            DonutSlice(
                id = "fin_${type}_${item.category}",
                label = item.category,
                value = item.totalAmount.toFloat(),
                color = color,
                formattedValue = item.totalAmount.toRupiah(),
                subtitle = "${item.recordCount} catatan"
            )
        )
    }

    if (others.isNotEmpty()) {
        val otherAmount = others.sumOf { it.totalAmount }
        val otherCount = others.sumOf { it.recordCount }
        result.add(
            DonutSlice(
                id = "fin_${type}_others",
                label = "Lainnya (${others.size} kategori)",
                value = otherAmount.toFloat(),
                color = palette.last(),
                formattedValue = otherAmount.toRupiah(),
                subtitle = "$otherCount catatan"
            )
        )
    }

    return result
}
