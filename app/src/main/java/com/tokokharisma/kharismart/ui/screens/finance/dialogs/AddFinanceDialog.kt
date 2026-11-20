package com.tokokharisma.kharismart.ui.screens.finance.dialogs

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tokokharisma.kharismart.ui.components.KharismartDatePickerField
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddFinanceDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (type: String, category: String, amount: Long, date: String, notes: String?) -> Unit
) {
    var selectedTypeIndex by remember { mutableIntStateOf(0) } // 0: Expense, 1: Income
    var categoryInput by remember { mutableStateOf("Listrik") }
    var amountInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var notesInput by remember { mutableStateOf("") }

    val expenseCategories = listOf("Listrik", "Gaji Karyawan", "Operasional", "Kebersihan", "Sewa Tempat", "Transport / Bensin", "Perlengkapan Toko", "Prive Pemilik", "Lain-lain")
    val incomeCategories = listOf("Pendapatan Lain-lain", "Bonus / Hadiah", "Penjualan Kardus / Rongsok", "Lain-lain")

    val currentType = if (selectedTypeIndex == 0) "expense" else "income"
    val amountVal = amountInput.toLongOrNull() ?: 0L

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = BackgroundWhite
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Catat Kas Operasional",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Pencatatan pengeluaran & pendapatan manual",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isLoading) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Type Toggle: Pengeluaran vs Pemasukan
                TabRow(
                    selectedTabIndex = selectedTypeIndex,
                    containerColor = SurfaceVariant,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTypeIndex]),
                            color = if (selectedTypeIndex == 0) StatusDanger else StatusSafe,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTypeIndex == 0,
                        onClick = {
                            selectedTypeIndex = 0
                            categoryInput = "Listrik"
                        },
                        text = {
                            Text(
                                text = "Pengeluaran (Biaya)",
                                fontWeight = if (selectedTypeIndex == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTypeIndex == 0) StatusDanger else TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTypeIndex == 1,
                        onClick = {
                            selectedTypeIndex = 1
                            categoryInput = "Pendapatan Lain-lain"
                        },
                        text = {
                            Text(
                                text = "Pemasukan Lain",
                                fontWeight = if (selectedTypeIndex == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTypeIndex == 1) StatusSafe else TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Quick Selection
                Text(
                    text = "Pilih Kategori:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                val categories = if (selectedTypeIndex == 0) expenseCategories else incomeCategories
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEach { cat ->
                        val isSelected = categoryInput == cat
                        val activeColor = if (selectedTypeIndex == 0) StatusDanger else StatusSafe
                        Surface(
                            onClick = { categoryInput = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) activeColor else SurfaceVariant,
                            contentColor = if (isSelected) Color.White else TextPrimary
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category custom text input if needed
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = { categoryInput = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        focusedLabelColor = OceanBluePrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Nominal Amount
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) {
                            amountInput = newValue
                        }
                    },
                    label = { Text("Nominal Uang") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        focusedLabelColor = OceanBluePrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Tanggal Transaksi Kas (Kalender Pop-up)
                KharismartDatePickerField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = "Tanggal Transaksi Kas",
                    placeholder = "Pilih tanggal kas...",
                    allowClear = false
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Notes / Description
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Keterangan Tambahan (Opsional)") },
                    placeholder = { Text("Contoh: Pembayaran token listrik bulan ini") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        focusedLabelColor = OceanBluePrimary
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal", color = TextSecondary)
                    }

                    Button(
                        onClick = {
                            val fullIsoDate = if (dateInput.isNotBlank()) {
                                "${dateInput}T12:00:00Z"
                            } else {
                                Date().toIsoDateString()
                            }
                            onSubmit(currentType, categoryInput, amountVal, fullIsoDate, notesInput)
                        },
                        enabled = !isLoading && categoryInput.isNotBlank() && amountVal > 0,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedTypeIndex == 0) StatusDanger else StatusSafe,
                            contentColor = Color.White
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "Simpan Kas",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
