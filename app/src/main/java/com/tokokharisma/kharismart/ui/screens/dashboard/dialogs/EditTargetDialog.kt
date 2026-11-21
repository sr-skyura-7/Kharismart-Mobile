package com.tokokharisma.kharismart.ui.screens.dashboard.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toRupiah

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditTargetDialog(
    currentTarget: Long,
    onDismiss: () -> Unit,
    onSaveTarget: (Long) -> Unit
) {
    var targetInput by remember { mutableStateOf(currentTarget.toString()) }
    val targetVal = targetInput.toLongOrNull() ?: 0L

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = BackgroundWhite
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Ubah Target Omset Bulanan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Tetapkan target omset penjualan Toko Kharisma",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { newValue ->
                        val digits = newValue.filter { it.isDigit() }
                        targetInput = digits
                    },
                    label = { Text("Target Omset (Rp)") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold) },
                    visualTransformation = RupiahAmountVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        focusedLabelColor = OceanBluePrimary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Target Suggestion Chips
                Text(
                    text = "Saran Target:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(5_000_000L, 10_000_000L, 15_000_000L, 25_000_000L, 50_000_000L).forEach { amount ->
                        val isSelected = targetVal == amount
                        Surface(
                            onClick = { targetInput = amount.toString() },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) OceanBluePrimary else SkyBlueContainer,
                            contentColor = if (isSelected) Color.White else OceanBluePrimary
                        ) {
                            Text(
                                text = amount.toRupiah(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else OceanBluePrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal", color = TextSecondary)
                    }

                    Button(
                        onClick = { onSaveTarget(targetVal) },
                        enabled = targetVal > 0,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OceanBluePrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
