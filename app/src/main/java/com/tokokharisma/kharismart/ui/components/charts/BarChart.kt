package com.tokokharisma.kharismart.ui.components.charts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.TextTertiary

/**
 * Reusable interactive Bar Chart supporting both single and grouped bars.
 * Includes Y-axis compact rupiah labels, dashed gridlines, animated bars,
 * horizontal scrolling for many groups, and tap-to-inspect detail callout.
 */
@Composable
fun GroupedBarChart(
    groups: List<BarGroup>,
    legend: List<BarSeriesLegend>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 184.dp,
    yAxisFormatter: (Long) -> String = { it.toCompactRupiah() }
) {
    val maxValue = remember(groups) {
        val rawMax = groups.flatMap { it.entries }.maxOfOrNull { it.value } ?: 0f
        if (rawMax <= 0f) 1f else rawMax * 1.12f
    }

    var selectedGroupId by remember(groups) { mutableStateOf<String?>(null) }
    val selectedGroup = groups.find { it.id == selectedGroupId }

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(groups) {
        animationTriggered = true
    }
    val growthProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "bar_growth"
    )

    val gridColor = BorderStroke
    val scrollState = rememberScrollState()
    val seriesCount = groups.maxOfOrNull { it.entries.size } ?: 1
    val groupWidth: Dp = when {
        seriesCount >= 2 -> 64.dp
        else -> 48.dp
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Series Legend
        if (legend.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                legend.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(item.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Selected Bar Detail Banner (interactive)
        if (selectedGroup != null) {
            Surface(
                color = SurfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedGroup.label,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedGroup.detailBadge.isNotEmpty()) {
                            Text(
                                text = selectedGroup.detailBadge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        selectedGroup.entries.forEach { entry ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(entry.color)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${entry.seriesLabel}: ${entry.formattedValue}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Ketuk batang untuk melihat rincian nominal",
                fontSize = 11.sp,
                color = TextTertiary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Chart Area: Y-Axis Labels + Horizontally Scrollable Bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Y-Axis Column
            Column(
                modifier = Modifier
                    .width(46.dp)
                    .height(chartHeight),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                val steps = 3
                for (i in steps downTo 0) {
                    val tickValue = ((maxValue / steps) * i).toLong()
                    Text(
                        text = yAxisFormatter(tickValue),
                        fontSize = 10.sp,
                        color = TextTertiary,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }

            // Bars + Gridlines
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState)
            ) {
                val totalWidth = (groupWidth * groups.size).coerceAtLeast(220.dp)

                Column(modifier = Modifier.width(totalWidth)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(chartHeight)
                    ) {
                        // Horizontal Dashed Gridlines
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val steps = 3
                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            for (i in 0..steps) {
                                val y = (size.height / steps) * i
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = if (i == steps) 1.5.dp.toPx() else 1.dp.toPx(),
                                    pathEffect = if (i == steps) null else dashEffect
                                )
                            }
                        }

                        // Bar Groups Row
                        Row(
                            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            groups.forEach { group ->
                                val isSelected = selectedGroup?.id == group.id
                                val isDimmed = selectedGroup != null && !isSelected

                                Box(
                                    modifier = Modifier
                                        .width(groupWidth)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (isSelected) SurfaceVariant.copy(alpha = 0.6f)
                                            else SurfaceVariant.copy(alpha = 0f)
                                        )
                                        .clickable {
                                            selectedGroupId = if (isSelected) null else group.id
                                        },
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight()
                                            .padding(horizontal = 8.dp)
                                    ) {
                                        val count = group.entries.size.coerceAtLeast(1)
                                        val gap = 4.dp.toPx()
                                        val barWidth = ((size.width - gap * (count - 1)) / count)
                                            .coerceAtLeast(6.dp.toPx())
                                            .coerceAtMost(22.dp.toPx())
                                        val totalBarsWidth = barWidth * count + gap * (count - 1)
                                        var startX = (size.width - totalBarsWidth) / 2f

                                        group.entries.forEach { entry ->
                                            val ratio = (entry.value / maxValue).coerceIn(0f, 1f)
                                            val barHeight = (size.height * ratio * growthProgress)
                                                .coerceAtLeast(if (entry.value > 0f) 2.dp.toPx() else 0f)
                                            val drawColor = if (isDimmed) entry.color.copy(alpha = 0.30f) else entry.color

                                            if (barHeight > 0f) {
                                                drawRoundRect(
                                                    color = drawColor,
                                                    topLeft = Offset(startX, size.height - barHeight),
                                                    size = Size(barWidth, barHeight),
                                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                                )
                                            }
                                            startX += barWidth + gap
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // X-Axis Labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        groups.forEach { group ->
                            val isSelected = selectedGroup?.id == group.id
                            Text(
                                text = group.label,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) TextPrimary else TextSecondary,
                                maxLines = 2,
                                lineHeight = 12.sp,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .width(groupWidth)
                                    .padding(horizontal = 2.dp)
                                    .clickable {
                                        selectedGroupId = if (isSelected) null else group.id
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
