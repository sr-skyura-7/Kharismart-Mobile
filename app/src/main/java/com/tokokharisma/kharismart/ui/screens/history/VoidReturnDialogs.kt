package com.tokokharisma.kharismart.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.ReturnItemRequest
import com.tokokharisma.kharismart.domain.model.TransactionRecord
import com.tokokharisma.kharismart.ui.theme.BorderStroke as ThemeBorder
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

@Composable
fun VoidTransactionDialog(
    transaction: TransactionRecord,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reason: String, refundDebtPaymentsToCash: Boolean) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var refundDebtCash by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Void / Batalkan Transaksi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = StatusDanger
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Transaksi ${transaction.receiptNo} (${transaction.total.toRupiah()}) akan ditandai VOID. Semua stok barang akan dikembalikan otomatis, namun nomor struk tetap tersimpan untuk audit.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan pembatalan (wajib)") },
                    placeholder = { Text("Contoh: Salah input jumlah barang") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StatusDanger,
                        unfocusedBorderColor = ThemeBorder
                    )
                )

                if (transaction.method.lowercase() == "credit") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = refundDebtCash,
                            onCheckedChange = { refundDebtCash = it }
                        )
                        Text(
                            text = "Catat pengembalian DP/cicilan piutang (jika ada) sebagai pengeluaran kas",
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason.trim(), refundDebtCash) },
                enabled = reason.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
            ) {
                Text(if (isProcessing) "Memproses..." else "Void Transaksi", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isProcessing) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun ReturnTransactionDialog(
    transaction: TransactionRecord,
    returnedQuantities: Map<Long, Int>,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (items: List<ReturnItemRequest>, refundMethod: String, reason: String, notes: String?) -> Unit
) {
    val qtyMap = remember { mutableStateMapOf<Long, Int>() }
    val restockMap = remember {
        mutableStateMapOf<Long, Boolean>().apply {
            transaction.items.forEach { put(it.itemId, true) }
        }
    }
    var reason by remember { mutableStateOf("") }
    var refundMethod by remember { mutableStateOf(if (transaction.method.lowercase() == "credit") "debt_adjustment" else "cash") }

    val returnableItems = transaction.items.map { item ->
        val already = returnedQuantities[item.itemId] ?: 0
        val maxQty = (item.quantity - already).coerceAtLeast(0)
        item to maxQty
    }

    val totalRefundEstimate = returnableItems.sumOf { (item, _) ->
        val qty = qtyMap[item.itemId] ?: 0
        qty * item.price
    }.coerceAtMost(transaction.total)

    val hasSelection = totalRefundEstimate > 0L || returnableItems.any { (qtyMap[it.first.itemId] ?: 0) > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Retur Barang",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusWarningText
                )
                Text(
                    text = transaction.receiptNo,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(returnableItems, key = { it.first.itemId }) { (item, maxQty) ->
                        val currentQty = qtyMap[item.itemId] ?: 0
                        val restock = restockMap[item.itemId] ?: true

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceVariant,
                            border = BorderStroke(1.dp, ThemeBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Sisa retur: $maxQty ${item.unitName} @${item.price.toRupiah()}",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { if (currentQty > 0) qtyMap[item.itemId] = currentQty - 1 },
                                            enabled = currentQty > 0
                                        ) { Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                                        Text(
                                            text = "$currentQty",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OceanBluePrimary
                                        )
                                        TextButton(
                                            onClick = { if (currentQty < maxQty) qtyMap[item.itemId] = currentQty + 1 },
                                            enabled = currentQty < maxQty
                                        ) { Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                                    }
                                }
                                if (currentQty > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = restock,
                                            onCheckedChange = { restockMap[item.itemId] = it }
                                        )
                                        Text(
                                            text = if (restock) "Kembalikan ke stok rak" else "Barang rusak (tidak masuk stok)",
                                            fontSize = 11.5.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = ThemeBorder)

                Text("Pengembalian Dana:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val methods = buildList {
                        add("cash" to "Tunai")
                        add("qris" to "QRIS")
                        if (transaction.method.lowercase() == "credit") {
                            add("debt_adjustment" to "Potong Piutang")
                        }
                    }
                    methods.forEach { (key, label) ->
                        val selected = refundMethod == key
                        Surface(
                            onClick = { refundMethod = key },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) OceanBluePrimary else SurfaceVariant,
                            border = BorderStroke(1.dp, if (selected) OceanBluePrimary else ThemeBorder)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) Color.White else TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan retur (wajib)") },
                    placeholder = { Text("Contoh: Kemasan rusak / tukar rasa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Estimasi Refund:", fontSize = 12.sp, color = TextSecondary)
                    Text(
                        text = totalRefundEstimate.toRupiah(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusDanger
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val requests = returnableItems.mapNotNull { (item, _) ->
                        val q = qtyMap[item.itemId] ?: 0
                        if (q <= 0) null else ReturnItemRequest(
                            transactionItemId = item.itemId,
                            productId = item.productId,
                            quantityToReturn = q,
                            conversionQty = item.conversionQty,
                            unitName = item.unitName,
                            unitPrice = item.price,
                            restock = restockMap[item.itemId] ?: true
                        )
                    }
                    onConfirm(requests, refundMethod, reason.trim(), null)
                },
                enabled = hasSelection && reason.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = StatusWarning)
            ) {
                Text(if (isProcessing) "Memproses..." else "Simpan Retur", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isProcessing) {
                Text("Batal")
            }
        }
    )
}
