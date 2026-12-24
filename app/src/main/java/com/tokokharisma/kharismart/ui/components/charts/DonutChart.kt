package com.tokokharisma.kharismart.ui.components.charts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Reusable interactive Donut Chart built with Jetpack Compose Canvas.
 * Supports smooth sweep animation, tap-to-highlight slices, and clickable legend rows.
 */
@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier,
    chartSize: Dp = 176.dp,
    strokeWidth: Dp = 26.dp,
    selectedSliceId: String? = null,
    onSliceSelected: ((String?) -> Unit)? = null
) {
    val positiveSlices = remember(slices) { slices.filter { it.value > 0f } }
    val totalValue = remember(positiveSlices) { positiveSlices.sumOf { it.value.toDouble() }.toFloat() }

    var internalSelectedId by remember { mutableStateOf<String?>(null) }
    val activeSelectedId = if (onSliceSelected != null) selectedSliceId else internalSelectedId
    val setSelected: (String?) -> Unit = { id ->
        val next = if (activeSelectedId == id) null else id
        if (onSliceSelected != null) {
            onSliceSelected(next)
        } else {
            internalSelectedId = next
        }
    }

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(positiveSlices) {
        animationTriggered = true
    }
    val sweepProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )

    val selectedSlice = positiveSlices.find { it.id == activeSelectedId }
    val displayTitle = selectedSlice?.label ?: centerTitle
    val displayValue = selectedSlice?.formattedValue?.ifEmpty { centerValue } ?: centerValue
    val displaySub = selectedSlice?.let { slice ->
        val pct = if (totalValue > 0f) (slice.value / totalValue) * 100f else 0f
        pct.toCompactPercent()
    }

    val trackColor = BorderStroke

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(chartSize)
                    .pointerInput(positiveSlices, totalValue) {
                        detectTapGestures { offset ->
                            if (totalValue <= 0f || positiveSlices.isEmpty()) return@detectTapGestures
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = offset.x - center.x
                            val dy = offset.y - center.y
                            val distance = hypot(dx, dy)
                            val outerRadius = minOf(size.width, size.height) / 2f
                            val innerRadius = outerRadius - strokeWidth.toPx() - 16.dp.toPx()

                            if (distance < innerRadius || distance > outerRadius) {
                                setSelected(null)
                                return@detectTapGestures
                            }

                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            angle = (angle + 90f + 360f) % 360f

                            var cumulative = 0f
                            val tapped = positiveSlices.firstOrNull { slice ->
                                val sweep = (slice.value / totalValue) * 360f
                                val hit = angle >= cumulative && angle <= cumulative + sweep
                                cumulative += sweep
                                hit
                            }
                            setSelected(tapped?.id)
                        }
                    }
            ) {
                val baseStrokePx = strokeWidth.toPx()
                val highlightExtraPx = 6.dp.toPx()
                val inset = (baseStrokePx + highlightExtraPx) / 2f
                val arcSize = Size(
                    width = size.width - inset * 2f,
                    height = size.height - inset * 2f
                )
                val topLeft = Offset(inset, inset)

                // Track ring
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = baseStrokePx, cap = StrokeCap.Butt)
                )

                if (totalValue > 0f) {
                    val gapDegrees = if (positiveSlices.size > 1) 2.2f else 0f
                    var startAngle = -90f
                    positiveSlices.forEach { slice ->
                        val rawSweep = (slice.value / totalValue) * 360f
                        val animatedSweep = (rawSweep - gapDegrees).coerceAtLeast(0.5f) * sweepProgress
                        val isSelected = selectedSlice?.id == slice.id
                        val isDimmed = selectedSlice != null && !isSelected
                        val drawColor = if (isDimmed) slice.color.copy(alpha = 0.28f) else slice.color
                        val drawStroke = if (isSelected) baseStrokePx + highlightExtraPx else baseStrokePx

                        drawArc(
                            color = drawColor,
                            startAngle = startAngle + (gapDegrees / 2f),
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = drawStroke, cap = StrokeCap.Butt)
                        )
                        startAngle += rawSweep
                    }
                }
            }

            // Center Readout
            Column(
                modifier = Modifier.padding(horizontal = strokeWidth + 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayTitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = displayValue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = selectedSlice?.color ?: TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (displaySub != null) {
                    Text(
                        text = displaySub,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = selectedSlice.color,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive Legend List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            positiveSlices.forEach { slice ->
                val pct = if (totalValue > 0f) (slice.value / totalValue) * 100f else 0f
                val isSelected = selectedSlice?.id == slice.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) SurfaceVariant else OceanBluePrimary.copy(alpha = 0f))
                        .clickable { setSelected(slice.id) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = slice.label,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (slice.subtitle.isNotEmpty()) {
                                Text(
                                    text = slice.subtitle,
                                    fontSize = 10.5.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (slice.formattedValue.isNotEmpty()) {
                            Text(
                                text = slice.formattedValue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = pct.toCompactPercent(),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = slice.color
                        )
                    }
                }
            }
        }
    }
}
