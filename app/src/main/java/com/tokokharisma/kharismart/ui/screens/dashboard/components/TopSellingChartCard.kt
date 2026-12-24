package com.tokokharisma.kharismart.ui.screens.dashboard.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.TopSellingProduct
import com.tokokharisma.kharismart.ui.components.charts.ChartPalette
import com.tokokharisma.kharismart.ui.components.charts.HorizontalBarChart
import com.tokokharisma.kharismart.ui.components.charts.HorizontalBarItem
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class TopSellingMetric(val label: String) {
    UNIT("Unit"),
    REVENUE("Omzet")
}

/**
 * Ranked Horizontal Bar Chart card for Top 5 Best-Selling Products on the Dashboard.
 * Matches DashboardScreen's BackgroundWhite + BorderStroke + SkyBlueContainer style.
 */
@Composable
fun TopSellingChartCard(
    products: List<TopSellingProduct>,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) return

    var metric by rememberSaveable { mutableStateOf(TopSellingMetric.UNIT) }
    val palette = ChartPalette.colors()

    val items = remember(products, metric, palette) {
        val sorted = when (metric) {
            TopSellingMetric.UNIT -> products.sortedByDescending { it.totalQuantitySold }
            TopSellingMetric.REVENUE -> products.sortedByDescending { it.totalRevenue }
        }
        sorted.mapIndexed { index, item ->
            val color = palette[index % (palette.size - 1).coerceAtLeast(1)]
            HorizontalBarItem(
                id = "top_${item.productId}",
                label = item.productName,
                value = if (metric == TopSellingMetric.UNIT) {
                    item.totalQuantitySold.toFloat()
                } else {
                    item.totalRevenue.toFloat()
                },
                formattedValue = if (metric == TopSellingMetric.UNIT) {
                    "${item.totalQuantitySold} unit"
                } else {
                    item.totalRevenue.toCompactRupiah(includePrefix = true)
                },
                subtitle = if (metric == TopSellingMetric.UNIT) {
                    "Omzet: ${item.totalRevenue.toRupiah()}"
                } else {
                    "${item.totalQuantitySold} unit terjual"
                },
                color = color
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderStroke))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopSellingMetric.entries.forEach { tab ->
                    val isSelected = metric == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SkyBlueContainer else SurfaceVariant.copy(alpha = 0.55f))
                            .clickable { metric = tab }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tab == TopSellingMetric.UNIT) "Berdasarkan Unit" else "Berdasarkan Omzet",
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) SkyBlueText else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalBarChart(items = items)
        }
    }
}
