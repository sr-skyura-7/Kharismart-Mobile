package com.tokokharisma.kharismart.ui.screens.debts.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.components.charts.DonutChart
import com.tokokharisma.kharismart.ui.components.charts.DonutSlice
import com.tokokharisma.kharismart.ui.components.charts.toCompactPercent
import com.tokokharisma.kharismart.ui.components.charts.toCompactRupiah
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

/**
 * Collapsible Donut Chart card showing paid vs remaining receivables ratio.
 */
@Composable
fun DebtStatusChartCard(
    totalCollected: Long,
    totalRemaining: Long,
    modifier: Modifier = Modifier
) {
    val totalAll = totalCollected + totalRemaining
    if (totalAll <= 0L) return

    var expanded by rememberSaveable { mutableStateOf(true) }
    val safeColor = StatusSafe
    val warningColor = StatusWarning
    val collectedPct = (totalCollected.toFloat() / totalAll.toFloat()) * 100f

    val slices = remember(totalCollected, totalRemaining, safeColor, warningColor) {
        buildDebtStatusSlices(
            totalCollected = totalCollected,
            totalRemaining = totalRemaining,
            paidColor = safeColor,
            unpaidColor = warningColor
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DonutLarge,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Grafik Status Piutang",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Rasio tertagih: ${collectedPct.toCompactPercent()}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Sembunyikan grafik" else "Tampilkan grafik",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    DonutChart(
                        slices = slices,
                        centerTitle = "Total Piutang",
                        centerValue = totalAll.toCompactRupiah(includePrefix = true),
                        chartSize = 154.dp,
                        strokeWidth = 22.dp
                    )
                }
            }
        }
    }
}

internal fun buildDebtStatusSlices(
    totalCollected: Long,
    totalRemaining: Long,
    paidColor: Color,
    unpaidColor: Color
): List<DonutSlice> {
    return buildList {
        if (totalCollected > 0L) {
            add(
                DonutSlice(
                    id = "debt_paid",
                    label = "Sudah Terbayar",
                    value = totalCollected.toFloat(),
                    color = paidColor,
                    formattedValue = totalCollected.toRupiah()
                )
            )
        }
        if (totalRemaining > 0L) {
            add(
                DonutSlice(
                    id = "debt_unpaid",
                    label = "Sisa Belum Lunas",
                    value = totalRemaining.toFloat(),
                    color = unpaidColor,
                    formattedValue = totalRemaining.toRupiah()
                )
            )
        }
    }
}
