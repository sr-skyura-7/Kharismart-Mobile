package com.tokokharisma.kharismart.ui.screens.dashboard.components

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.DailyRevenuePoint
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.domain.model.PaymentMethodSummary
import com.tokokharisma.kharismart.ui.components.charts.BarEntry
import com.tokokharisma.kharismart.ui.components.charts.BarGroup
import com.tokokharisma.kharismart.ui.components.charts.BarSeriesLegend
import com.tokokharisma.kharismart.ui.components.charts.ChartPalette
import com.tokokharisma.kharismart.ui.components.charts.DonutChart
import com.tokokharisma.kharismart.ui.components.charts.DonutSlice
import com.tokokharisma.kharismart.ui.components.charts.GroupedBarChart
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

private enum class DashboardChartTab(val label: String) {
    TREND_7D("Omzet 7 Hr"),
    PAYMENT("Metode"),
    CASHFLOW("Arus Kas")
}

/**
 * Interactive analytics card styled to match Kharismart Dashboard's
 * clean BackgroundWhite + BorderStroke + SkyBlueContainer design language.
 */
@Composable
fun DashboardAnalyticsChartCard(
    overview: DashboardOverview,
    last7Days: List<DailyRevenuePoint>,
    paymentMethods: List<PaymentMethodSummary>,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(DashboardChartTab.TREND_7D) }
    val palette = ChartPalette.colors()
    val revenueColor = OceanBluePrimary
    val profitColor = StatusSafe
    val expenseColor = StatusDanger
    val restockColor = StatusWarning

    val total7dRevenue = remember(last7Days) { last7Days.sumOf { it.totalRevenue } }
    val total7dProfit = remember(last7Days) { last7Days.sumOf { it.totalGrossProfit } }
    val total7dTx = remember(last7Days) { last7Days.sumOf { it.transactionCount } }
    val totalPaymentRevenue = remember(paymentMethods) { paymentMethods.sumOf { it.totalRevenue } }
    val totalPaymentTx = remember(paymentMethods) { paymentMethods.sumOf { it.transactionCount } }
    val totalInflow = overview.totalCashFromSales + overview.totalDebtPayments + overview.totalIncome
    val totalOutflow = overview.totalExpense + overview.totalRestockCost
    val hasCashflow = (totalInflow + totalOutflow) > 0L

    val trendGroups = remember(last7Days, revenueColor, profitColor) {
        last7Days.map { day ->
            BarGroup(
                id = "day_${day.isoDate}",
                label = day.shortLabel,
                detailBadge = "${day.fullLabel} • ${day.transactionCount} trx",
                entries = listOf(
                    BarEntry(
                        value = day.totalRevenue.toFloat(),
                        color = revenueColor,
                        seriesLabel = "Omzet",
                        formattedValue = day.totalRevenue.toRupiah()
                    ),
                    BarEntry(
                        value = day.totalGrossProfit.coerceAtLeast(0L).toFloat(),
                        color = profitColor,
                        seriesLabel = "Laba",
                        formattedValue = day.totalGrossProfit.toRupiah()
                    )
                )
            )
        }
    }

    val trendLegend = remember(revenueColor, profitColor) {
        listOf(
            BarSeriesLegend(label = "Omzet", color = revenueColor),
            BarSeriesLegend(label = "Laba Kotor", color = profitColor)
        )
    }

    val paymentSlices = remember(paymentMethods, palette) {
        buildPaymentMethodSlices(paymentMethods, palette)
    }

    val cashflowGroups = remember(overview, revenueColor, profitColor, expenseColor, restockColor) {
        listOf(
            BarGroup(
                id = "cf_sales",
                label = "Jual",
                detailBadge = "Uang Masuk",
                entries = listOf(
                    BarEntry(
                        value = overview.totalCashFromSales.coerceAtLeast(0L).toFloat(),
                        color = profitColor,
                        seriesLabel = "Penjualan",
                        formattedValue = overview.totalCashFromSales.toRupiah()
                    )
                )
            ),
            BarGroup(
                id = "cf_debt",
                label = "Cicilan",
                detailBadge = "Uang Masuk",
                entries = listOf(
                    BarEntry(
                        value = overview.totalDebtPayments.coerceAtLeast(0L).toFloat(),
                        color = revenueColor,
                        seriesLabel = "Bayar Kasbon",
                        formattedValue = overview.totalDebtPayments.toRupiah()
                    )
                )
            ),
            BarGroup(
                id = "cf_inc",
                label = "Lainnya",
                detailBadge = "Uang Masuk",
                entries = listOf(
                    BarEntry(
                        value = overview.totalIncome.coerceAtLeast(0L).toFloat(),
                        color = profitColor.copy(alpha = 0.78f),
                        seriesLabel = "Pemasukan Lain",
                        formattedValue = overview.totalIncome.toRupiah()
                    )
                )
            ),
            BarGroup(
                id = "cf_exp",
                label = "Beban",
                detailBadge = "Uang Keluar",
                entries = listOf(
                    BarEntry(
                        value = overview.totalExpense.coerceAtLeast(0L).toFloat(),
                        color = expenseColor,
                        seriesLabel = "Operasional",
                        formattedValue = overview.totalExpense.toRupiah()
                    )
                )
            ),
            BarGroup(
                id = "cf_restock",
                label = "Restok",
                detailBadge = "Uang Keluar",
                entries = listOf(
                    BarEntry(
                        value = overview.totalRestockCost.coerceAtLeast(0L).toFloat(),
                        color = restockColor,
                        seriesLabel = "Belanja Restok",
                        formattedValue = overview.totalRestockCost.toRupiah()
                    )
                )
            )
        )
    }

    val cashflowLegend = remember(profitColor, expenseColor, restockColor) {
        listOf(
            BarSeriesLegend(label = "Masuk", color = profitColor),
            BarSeriesLegend(label = "Operasional", color = expenseColor),
            BarSeriesLegend(label = "Restok", color = restockColor)
        )
    }

    val (headlineLabel, headlineValue, headlineSub, headlineIcon, headlineTint) = when (activeTab) {
        DashboardChartTab.TREND_7D -> HeadlineMeta(
            label = "OMZET 7 HARI TERAKHIR",
            value = total7dRevenue.toRupiah(),
            subtitle = "$total7dTx trx • Laba ${total7dProfit.toCompactRupiah(includePrefix = true)}",
            icon = Icons.Default.BarChart,
            tint = OceanBluePrimary
        )
        DashboardChartTab.PAYMENT -> HeadlineMeta(
            label = "METODE PEMBAYARAN",
            value = totalPaymentRevenue.toRupiah(),
            subtitle = "$totalPaymentTx total transaksi tercatat",
            icon = Icons.Default.Payments,
            tint = OceanBluePrimary
        )
        DashboardChartTab.CASHFLOW -> HeadlineMeta(
            label = "ARUS KAS TOKO",
            value = (totalInflow - totalOutflow).toRupiah(),
            subtitle = "Masuk ${totalInflow.toCompactRupiah(includePrefix = true)} • Keluar ${totalOutflow.toCompactRupiah(includePrefix = true)}",
            icon = Icons.Default.AccountBalanceWallet,
            tint = if (totalInflow >= totalOutflow) StatusSafe else StatusDanger
        )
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
            // Hero Metric Header (matches PhysicalCashDrawerCard rhythm)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(headlineTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = headlineIcon,
                        contentDescription = null,
                        tint = headlineTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headlineLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Text(
                        text = headlineValue,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = headlineSub,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Refined Soft Underline/Pill Tabs (matches SkyBlueContainer brand tokens)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardChartTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SkyBlueContainer else SurfaceVariant.copy(alpha = 0.55f))
                            .clickable { activeTab = tab }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) SkyBlueText else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = BorderStroke
            )

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "dashboard_chart_tab"
            ) { tab ->
                when (tab) {
                    DashboardChartTab.TREND_7D -> {
                        if (total7dRevenue <= 0L) {
                            DashboardChartEmptyState(
                                message = "Belum ada penjualan dalam 7 hari terakhir."
                            )
                        } else {
                            GroupedBarChart(
                                groups = trendGroups,
                                legend = trendLegend,
                                chartHeight = 152.dp
                            )
                        }
                    }

                    DashboardChartTab.PAYMENT -> {
                        if (paymentSlices.isEmpty()) {
                            DashboardChartEmptyState(
                                message = "Belum ada transaksi untuk analisis metode pembayaran."
                            )
                        } else {
                            DonutChart(
                                slices = paymentSlices,
                                centerTitle = "Total Omzet",
                                centerValue = totalPaymentRevenue.toCompactRupiah(includePrefix = true),
                                chartSize = 156.dp,
                                strokeWidth = 22.dp
                            )
                        }
                    }

                    DashboardChartTab.CASHFLOW -> {
                        if (!hasCashflow) {
                            DashboardChartEmptyState(
                                message = "Belum ada pergerakan kas untuk dibandingkan."
                            )
                        } else {
                            GroupedBarChart(
                                groups = cashflowGroups,
                                legend = cashflowLegend,
                                chartHeight = 152.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HeadlineMeta(
    val label: String,
    val value: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tint: Color
)

@Composable
private fun DashboardChartEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant.copy(alpha = 0.45f))
            .padding(16.dp),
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

internal fun buildPaymentMethodSlices(
    methods: List<PaymentMethodSummary>,
    palette: List<Color>
): List<DonutSlice> {
    val active = methods.filter { it.totalRevenue > 0L }
    if (active.isEmpty()) return emptyList()

    return active.mapIndexed { index, item ->
        DonutSlice(
            id = "method_${item.method}",
            label = item.label,
            value = item.totalRevenue.toFloat(),
            color = palette[index % palette.size],
            formattedValue = item.totalRevenue.toRupiah(),
            subtitle = "${item.transactionCount} transaksi"
        )
    }
}
