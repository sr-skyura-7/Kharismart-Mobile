package com.tokokharisma.kharismart.ui.screens.inventory.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Product
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestockDialog(
    product: Product,
    onDismiss: () -> Unit,
    onSubmit: (quantity: Int, newCostPrice: Long?, notes: String?, expiryDate: String?) -> Unit
) {
    var quantityText by remember { mutableStateOf("") }
    var costPriceText by remember { mutableStateOf(product.costPrice.toString()) }
    var notesText by remember { mutableStateOf("") }
    var expiryDateText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val qty = quantityText.toIntOrNull() ?: 0
    val costPrice = costPriceText.toLongOrNull() ?: product.costPrice
    val totalCost = qty * costPrice
    val newStockTotal = product.stock + qty

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "Restock Masuk", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = product.name, fontSize = 14.sp, color = TextSecondary)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = SkyBlueContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Stok saat ini: ${product.stock} ${product.baseUnit}", fontSize = 13.sp, color = SkyBlueText, fontWeight = FontWeight.Medium)
                        if (qty > 0) Text("-> Menjadi: $newStockTotal", fontSize = 13.sp, color = StatusSafe, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Jumlah Masuk (${product.baseUnit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                )

                OutlinedTextField(
                    value = costPriceText,
                    onValueChange = { costPriceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Modal Baru per ${product.baseUnit} (Rp)") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold) },
                    visualTransformation = RupiahAmountVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                )

                if (product.trackExpiry) {
                    OutlinedTextField(
                        value = expiryDateText,
                        onValueChange = { expiryDateText = it },
                        label = { Text("Tgl Kedaluwarsa Batch (Opsional)") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal", tint = OceanBluePrimary)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                    )
                }

                if (qty > 0) {
                    Text("Total Pembelian Toko: ${totalCost.toRupiah()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OceanBluePrimary)
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Catatan / Suplier (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OceanBluePrimary, unfocusedBorderColor = BorderStroke)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (qty > 0) {
                        onSubmit(qty, costPriceText.toLongOrNull(), notesText.ifBlank { null }, if (product.trackExpiry) expiryDateText.trim().ifBlank { null } else null)
                    }
                },
                enabled = qty > 0,
                colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary, contentColor = Color.White)
            ) { Text("Simpan Restock", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
                            expiryDateText = sdf.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) { DatePicker(state = datePickerState) }
    }
}
