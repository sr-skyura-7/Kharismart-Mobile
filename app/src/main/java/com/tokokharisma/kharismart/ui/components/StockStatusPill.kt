package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.StatusWarningText

enum class StockStatus {
    SAFE,
    RUNNING_LOW,
    OUT_OF_STOCK;

    companion object {
        fun fromStock(stock: Int, minStock: Int): StockStatus {
            return when {
                stock <= 0 -> OUT_OF_STOCK
                stock <= minStock -> RUNNING_LOW
                else -> SAFE
            }
        }
    }
}

@Composable
fun StockStatusPill(
    stock: Int,
    minStock: Int,
    modifier: Modifier = Modifier
) {
    val status = StockStatus.fromStock(stock, minStock)
    val (label, bgColor, textColor, dotColor) = when (status) {
        StockStatus.SAFE -> Quadruple("Aman", StatusSafeContainer, StatusSafeText, StatusSafe)
        StockStatus.RUNNING_LOW -> Quadruple("Menipis", StatusWarningContainer, StatusWarningText, StatusWarning)
        StockStatus.OUT_OF_STOCK -> Quadruple("Habis", StatusDangerContainer, StatusDangerText, StatusDanger)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$label ($stock)",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
