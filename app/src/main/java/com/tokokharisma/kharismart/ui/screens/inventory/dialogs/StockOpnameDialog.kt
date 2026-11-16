package com.tokokharisma.kharismart.ui.screens.inventory.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary

@Composable
fun StockOpnameDialog(
    product: Product,
    onDismiss: () -> Unit,
    onSubmit: (actualStock: Int, reason: String) -> Unit
) {
    var actualStockText by remember { mutableStateOf(product.stock.toString()) }
    var reasonText by remember { mutableStateOf("") }

    val actualStock = actualStockText.toIntOrNull()
    val difference = if (actualStock != null) actualStock - product.stock else 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Stock Opname (Penyesuaian Fisik)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = SkyBlueContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Stok Sistem: ${product.stock}",
                                fontSize = 13.sp,
                                color = SkyBlueText,
                                fontWeight = FontWeight.Medium
                            )
                            if (actualStock != null) {
                                val diffColor = when {
                                    difference > 0 -> StatusSafe
                                    difference < 0 -> StatusDanger
                                    else -> SkyBlueText
                                }
                                val diffText = when {
                                    difference > 0 -> "+$difference (Surplus)"
                                    difference < 0 -> "$difference (Hilang/Rusak)"
                                    else -> "Sesuai"
                                }
                                Text(
                                    text = "Selisih: $diffText",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = diffColor
                                )
                            }
                        }
                        Text(
                            text = "*Stock opname hanya menyesuaikan kuantitas fisik dan tidak dihitung sebagai beban pengeluaran kas.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = actualStockText,
                    onValueChange = { actualStockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Jumlah Stok Fisik Riil") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )

                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Alasan Penyesuaian (Wajib)") },
                    placeholder = { Text("Misal: Rusak basah, kadaluarsa, selisih hitung") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (actualStock != null && actualStock >= 0 && reasonText.isNotBlank()) {
                        onSubmit(actualStock, reasonText.trim())
                    }
                },
                enabled = actualStock != null && actualStock >= 0 && reasonText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White
                )
            ) {
                Text("Simpan Penyesuaian", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
