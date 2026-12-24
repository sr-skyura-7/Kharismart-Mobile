package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.domain.model.TransactionReturn
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toFormattedDate
import com.tokokharisma.kharismart.utils.ext.toRupiah
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper
import com.tokokharisma.kharismart.utils.printer.ReceiptPrinter

@Composable
fun ReceiptDetailsDialog(
    transaction: TransactionRecord,
    onDismiss: () -> Unit,
    canVoid: Boolean = false,
    canReturn: Boolean = false,
    returns: List<TransactionReturn> = emptyList(),
    onVoidClick: (() -> Unit)? = null,
    onReturnClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val prefs = remember { StorePreferencesHelper(context) }
    val storeName by prefs.storeName.collectAsState(initial = "TOKO KHARISMA")
    val storeAddress by prefs.storeAddress.collectAsState(initial = "Jl. Raya Kharisma • POS Kharismart")
    val receiptFooter by prefs.receiptFooter.collectAsState(initial = "Terima kasih atas kunjungan Anda")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            color = BackgroundWhite
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SkyBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Salinan Struk Belanja",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = transaction.receiptNo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OceanBluePrimary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Printable Receipt Canvas
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                    border = BorderStroke(1.dp, com.tokokharisma.kharismart.ui.theme.BorderStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // STATUS / REPRINT WATERMARK
                        if (transaction.isVoided) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.5.dp, StatusDanger, RoundedCornerShape(6.dp))
                                    .background(StatusDanger.copy(alpha = 0.14f))
                                    .padding(vertical = 5.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "TRANSAKSI VOID / BATAL${if (!transaction.voidReason.isNullOrBlank()) "\nAlasan: ${transaction.voidReason}" else ""}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusDanger,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        } else if (transaction.hasReturn) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.5.dp, StatusWarning.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .background(StatusWarning.copy(alpha = 0.12f))
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (transaction.status == "returned") "DIKEMBALIKAN PENUH / RETUR" else "RETUR SEBAGIAN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusWarningText
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // REPRINT WATERMARK / STAMP PER PRD 3.6
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.5.dp, StatusDanger.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .background(StatusDanger.copy(alpha = 0.08f))
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "--- SALINAN STRUK / REPRINT ---",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusDanger,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = storeName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = storeAddress,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = com.tokokharisma.kharismart.ui.theme.BorderStroke)

                        // Meta details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Waktu:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                            Text(transaction.date.toFormattedDate(), fontSize = 11.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kasir:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                            Text(transaction.cashierName.ifBlank { "Staff" }, fontSize = 11.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Metode:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                            Text(
                                when (transaction.method.lowercase()) {
                                    "cash" -> "TUNAI"
                                    "debit" -> "DEBIT"
                                    "qris" -> "QRIS"
                                    "credit" -> "KREDIT / HUTANG"
                                    "prive" -> "PRIVE / PRIBADI"
                                    else -> transaction.method.uppercase()
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (transaction.method.lowercase() == "prive") Color(0xFF7C3AED) else OceanBluePrimary,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = com.tokokharisma.kharismart.ui.theme.BorderStroke)

                        // Items list
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 140.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(transaction.items) { item ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    val unitTag = if (item.unitName.isNotBlank() && (item.conversionQty > 1 || item.unitName != "pcs")) " ${item.unitName}" else ""
                                    val wholesaleTag = if (item.isWholesale) " [Grosir]" else ""
                                    Text(
                                        text = "${item.productName}$wholesaleTag",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.quantity}$unitTag x ${item.price.toRupiah()}",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = item.subtotal.toRupiah(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = com.tokokharisma.kharismart.ui.theme.BorderStroke)

                        // Totals
                        if (transaction.discount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Diskon:", fontSize = 11.sp, color = StatusDanger, fontFamily = FontFamily.Monospace)
                                Text("- ${transaction.discount.toRupiah()}", fontSize = 11.sp, color = StatusDanger, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Tagihan:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFamily = FontFamily.Monospace)
                            Text(transaction.total.toRupiah(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFamily = FontFamily.Monospace)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Nominal Bayar:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                            Text(transaction.paid.toRupiah(), fontSize = 11.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                        }

                        if (transaction.method.lowercase() == "cash") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Kembalian:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                Text(transaction.changeDue.toRupiah(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusSafe, fontFamily = FontFamily.Monospace)
                            }
                        } else if (transaction.method.lowercase() == "credit") {
                            val remaining = transaction.total - transaction.paid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sisa Piutang:", fontSize = 11.sp, color = StatusDanger, fontFamily = FontFamily.Monospace)
                                Text(remaining.toRupiah(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusDanger, fontFamily = FontFamily.Monospace)
                            }
                        } else if (transaction.method.lowercase() == "prive") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Modal (HPP):", fontSize = 11.sp, color = Color(0xFF7C3AED), fontFamily = FontFamily.Monospace)
                                Text(transaction.totalCost.toRupiah(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED), fontFamily = FontFamily.Monospace)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Status Kas:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                Text("Rp 0 (Prive Non-Kas)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusSafe, fontFamily = FontFamily.Monospace)
                            }
                        }

                        if (!transaction.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Catatan: ${transaction.notes}",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (returns.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = com.tokokharisma.kharismart.ui.theme.BorderStroke)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Riwayat Retur (${returns.size}):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusWarningText,
                                modifier = Modifier.fillMaxWidth()
                            )
                            returns.forEach { ret ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "• ${ret.date.toFormattedDate()} (${ret.reason})",
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "-${ret.refundAmount.toRupiah()}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusDanger
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = receiptFooter,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                if ((canReturn && onReturnClick != null) || (canVoid && onVoidClick != null)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (canReturn && onReturnClick != null) {
                            OutlinedButton(
                                onClick = onReturnClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusWarning),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusWarningText)
                            ) {
                                Text("Retur Barang", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (canVoid && onVoidClick != null) {
                            OutlinedButton(
                                onClick = onVoidClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusDanger),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger)
                            ) {
                                Text("Void / Batal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            ReceiptPrinter.shareReceiptText(
                                context = context,
                                transaction = transaction,
                                isReprint = true,
                                storeName = storeName,
                                storeAddress = storeAddress,
                                footerText = receiptFooter
                            )
                        },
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

                    Button(
                        onClick = {
                            ReceiptPrinter.printReceipt(
                                context = context,
                                transaction = transaction,
                                isReprint = true,
                                storeName = storeName,
                                storeAddress = storeAddress,
                                footerText = receiptFooter
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak Struk", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                ) {
                    Text("Tutup", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
