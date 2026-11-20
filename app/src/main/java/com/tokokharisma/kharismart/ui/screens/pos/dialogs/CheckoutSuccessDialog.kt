package com.tokokharisma.kharismart.ui.screens.pos.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CheckoutSuccessDialog(
    transaction: TransactionRecord,
    onNewTransaction: () -> Unit,
    onPrintReceipt: (() -> Unit)? = null,
    onShareReceipt: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onNewTransaction) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            color = BackgroundWhite
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Success Badge with Celebratory VFX
                CelebratorySuccessBadge()

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Transaksi Berhasil!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = transaction.receiptNo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OceanBluePrimary
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Receipt Summary Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ReceiptRow(
                            label = "Metode",
                            value = when (transaction.method.lowercase()) {
                                "cash" -> "TUNAI"
                                "debit" -> "DEBIT"
                                "qris" -> "QRIS"
                                "credit" -> "KREDIT"
                                "prive" -> "PRIVE (PRIBADI)"
                                else -> transaction.method.uppercase()
                            }
                        )
                        ReceiptRow(label = "Total Item", value = "${transaction.items.sumOf { it.quantity }} item")
                        if (transaction.discount > 0) {
                            ReceiptRow(label = "Diskon", value = "-${transaction.discount.toRupiah()}")
                        }
                        ReceiptRow(label = "Total Tagihan", value = transaction.total.toRupiah(), isBold = true)

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = BorderStroke
                        )

                        ReceiptRow(label = "Dibayar", value = transaction.paid.toRupiah())
                        if (transaction.method.lowercase() == "cash") {
                            ReceiptRow(
                                label = "Kembalian",
                                value = transaction.changeDue.toRupiah(),
                                valueColor = StatusSafe,
                                isBold = true
                            )
                        } else if (transaction.method.lowercase() == "credit") {
                            val remaining = transaction.total - transaction.paid
                            ReceiptRow(
                                label = "Sisa Hutang",
                                value = remaining.toRupiah(),
                                isBold = true
                            )
                        } else if (transaction.method.lowercase() == "prive") {
                            ReceiptRow(
                                label = "Modal (HPP)",
                                value = transaction.totalCost.toRupiah()
                            )
                            ReceiptRow(
                                label = "Status",
                                value = "Selesai (Non-Kas)",
                                valueColor = Color(0xFF7C3AED),
                                isBold = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons: Minimalist & Harmonious 2-tier layout
                if (onShareReceipt != null || onPrintReceipt != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        onShareReceipt?.let { shareAction ->
                            OutlinedButton(
                                onClick = shareAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderStroke),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SurfaceVariant.copy(alpha = 0.6f),
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bagikan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                        }

                        onPrintReceipt?.let { printAction ->
                            OutlinedButton(
                                onClick = printAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderStroke),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SurfaceVariant.copy(alpha = 0.6f),
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = OceanBluePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cetak Struk", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Button(
                    onClick = onNewTransaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                ) {
                    Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Selesai & Transaksi Baru", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor
        )
    }
}

@Composable
private fun CelebratorySuccessBadge() {
    val scale = remember { Animatable(0.2f) }
    val ringScale = remember { Animatable(0.5f) }
    val ringAlpha = remember { Animatable(0.85f) }
    val particlesProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        ringScale.animateTo(1.7f, tween(650))
    }

    LaunchedEffect(Unit) {
        ringAlpha.animateTo(0f, tween(650))
    }

    LaunchedEffect(Unit) {
        particlesProgress.animateTo(1f, tween(750))
    }

    val safeColor = StatusSafe
    val primaryColor = OceanBluePrimary

    Box(
        modifier = Modifier.size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        // Celebratory sparkles / confetti canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val p = particlesProgress.value
            val particleColors = listOf(
                safeColor,
                primaryColor,
                Color(0xFFF59E0B),
                Color(0xFF10B981),
                Color(0xFF3B82F6),
                Color(0xFFFBBF24)
            )

            // 8 radiating celebratory sparkle particles
            for (i in 0 until 8) {
                val angle = (i * 45.0) * (Math.PI / 180.0)
                val distance = 26.dp.toPx() + (p * 20.dp.toPx())
                val x = center.x + (cos(angle) * distance).toFloat()
                val y = center.y + (sin(angle) * distance).toFloat()
                val radius = (4.dp.toPx() * (1f - (p * 0.7f))).coerceAtLeast(1f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                drawCircle(
                    color = particleColors[i % particleColors.size].copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }

            // Expanding ripple halo ring
            if (ringAlpha.value > 0.01f) {
                drawCircle(
                    color = safeColor.copy(alpha = ringAlpha.value * 0.35f),
                    radius = (30.dp.toPx() * ringScale.value),
                    center = center
                )
            }
        }

        // Animated Badge
        Box(
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(CircleShape)
                .background(StatusSafe.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = StatusSafe,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}
