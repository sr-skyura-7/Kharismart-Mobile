package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant

@Composable
fun PinDotsView(
    pinLength: Int,
    maxDigits: Int = 6,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    // VFX: Horizontal shake animation on error
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError) {
        if (isError) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 380
                    0f at 0
                    (-14f) at 40
                    14f at 80
                    (-11f) at 130
                    11f at 180
                    (-7f) at 230
                    7f at 280
                    (-3f) at 330
                    0f at 380
                }
            )
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    Row(
        modifier = modifier.graphicsLayer { translationX = shakeOffset.value },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until maxDigits) {
            val isFilled = i < pinLength
            val dotColor by animateColorAsState(
                targetValue = when {
                    isError -> StatusDanger
                    isFilled -> OceanBluePrimary
                    else -> SurfaceVariant
                },
                label = "dotColor"
            )
            val dotSize by animateDpAsState(
                targetValue = if (isFilled || isError) 16.dp else 14.dp,
                label = "dotSize"
            )

            Box(
                modifier = Modifier
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                // VFX: Danger glow ring behind dot when error
                if (isError) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(StatusDanger.copy(alpha = 0.2f))
                    )
                }
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(dotColor)
                        .then(
                            if (!isFilled && !isError) {
                                Modifier.border(1.5.dp, BorderStroke, CircleShape)
                            } else Modifier
                        )
                )
            }
        }
    }
}
