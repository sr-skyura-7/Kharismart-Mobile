package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextTertiary

@Composable
fun NumpadView(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onSubmitClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    showSubmit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in keys) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                for (digit in row) {
                    NumpadKey(
                        text = digit,
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onDigitClick(digit) }
                    )
                }
            }
        }

        // Bottom row: Backspace / Clear, 0, Submit or Empty
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            // Delete / Backspace Key
            NumpadActionKey(
                enabled = enabled,
                modifier = Modifier.weight(1f),
                onClick = onDeleteClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Hapus",
                    tint = if (enabled) TextPrimary else TextTertiary,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Zero Key
            NumpadKey(
                text = "0",
                enabled = enabled,
                modifier = Modifier.weight(1f),
                onClick = { onDigitClick("0") }
            )

            // Submit Key or Empty Placeholder
            if (showSubmit && onSubmitClick != null) {
                NumpadActionKey(
                    enabled = enabled,
                    backgroundColor = if (enabled) OceanBluePrimary else SurfaceVariant,
                    modifier = Modifier.weight(1f),
                    onClick = onSubmitClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Masuk",
                        tint = if (enabled) Color.White else TextTertiary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Box(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NumpadKey(
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = OceanBluePrimary.copy(alpha = 0.2f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceVariant.copy(alpha = if (enabled) 0.8f else 0.4f),
        tonalElevation = 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) TextPrimary else TextTertiary
            )
        }
    }
}

@Composable
private fun NumpadActionKey(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceVariant.copy(alpha = if (enabled) 0.8f else 0.4f),
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = OceanBluePrimary.copy(alpha = 0.2f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        tonalElevation = 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
