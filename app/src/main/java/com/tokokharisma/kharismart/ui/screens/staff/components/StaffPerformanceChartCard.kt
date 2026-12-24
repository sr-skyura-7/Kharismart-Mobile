package com.tokokharisma.kharismart.ui.screens.staff.components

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
import com.tokokharisma.kharismart.domain.model.CashierPerformanceSummary
import com.tokokharisma.kharismart.ui.components.charts.BarEntry
import com.tokokharisma.kharismart.ui.components.charts.BarGroup
import com.tokokharisma.kharismart.ui.components.charts.BarSeriesLegend
import com.tokokharisma.kharismart.ui.components.charts.ChartPalette
import com.tokokharisma.kharismart.ui.components.charts.GroupedBarChart
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class StaffMetric(val label: String) {
    REVENUE("Omzet"),
    TRANSACTIONS("Transaksi")
}

/**
 * Interactive Bar Chart card comparing cashier/staff sales revenue or transaction count.
 * Shown on the Admin-only StaffManagementScreen.
 */
@Composable
fun StaffPerformanceChartCard(
    performances: List<CashierPerformanceSummary>,
    modifier: Modifier = Modifier
) {
    val active = remember(performances) {
        performances.filter { it.transactionCount > 0 || it.totalRevenue > 0L }
    }
    if (active.isEmpty()) return

    var metric by rememberSaveable { mutableStateOf(StaffMetric.REVENUE) }
    val palette = ChartPalette.colors()
    val revenueColor = OceanBluePrimary
    val txColor = StatusSafe

    val groups = remember(active, metric, palette, revenueColor, txColor) {
        val sorted = when (metric) {
            StaffMetric.REVENUE -> active.sortedByDescending { it.totalRevenue }
            StaffMetric.TRANSACTIONS -> active.sortedByDescending { it.transactionCount }
        }
        sorted.mapIndexed { index, item ->
            val color = if (metric == StaffMetric.REVENUE) {
                if (index == 0) revenueColor else palette[index % (palette.size - 1).coerceAtLeast(1)]
            } else {
                txColor
            }
            BarGroup(
                id = "staff_${item.userId}",
                label = item.userName.substringBefore(" "),
                detailBadge = item.userName,
                entries = listOf(
                    if (metric == StaffMetric.REVENUE) {
                        BarEntry(
                            value = item.totalRevenue.toFloat(),
                            color = color,
                            seriesLabel = "Omzet",
                            formattedValue = "${item.totalRevenue.toRupiah()} (${item.transactionCount} trx)"
                        )
                    } else {
                        BarEntry(
                            value = item.transactionCount.toFloat(),
                            color = color,
                            seriesLabel = "Transaksi",
                            formattedValue = "${item.transactionCount} trx (${item.totalRevenue.toCompactRupiah(includePrefix = true)})"
                        )
                    }
                )
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Performa Kasir & Staf",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BackgroundOffWhite)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    StaffMetric.entries.forEach { tab ->
                        val isSelected = metric == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) OceanBluePrimary else Color.Transparent)
                                .clickable { metric = tab }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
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

            GroupedBarChart(
                groups = groups,
                legend = listOf(
                    BarSeriesLegend(
                        label = if (metric == StaffMetric.REVENUE) "Total Omzet" else "Jumlah Transaksi",
                        color = if (metric == StaffMetric.REVENUE) revenueColor else txColor
                    )
                ),
                chartHeight = 148.dp,
                yAxisFormatter = { v ->
                    if (metric == StaffMetric.REVENUE) v.toCompactRupiah() else "$v"
                }
            )
        }
    }
}
