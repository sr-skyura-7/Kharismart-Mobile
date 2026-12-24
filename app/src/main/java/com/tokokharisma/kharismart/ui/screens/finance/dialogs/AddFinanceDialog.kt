package com.tokokharisma.kharismart.ui.screens.finance.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tokokharisma.kharismart.ui.components.KharismartDatePickerField
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toIsoDateString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddFinanceDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (type: String, category: String, amount: Long, date: String, notes: String?) -> Unit
) {
    var selectedTypeIndex by remember { mutableIntStateOf(0) } // 0: Expense, 1: Income
    var categoryInput by remember { mutableStateOf("Listrik") }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var notesInput by remember { mutableStateOf("") }

    val expenseCategories = listOf("Listrik", "Gaji Karyawan", "Operasional Toko", "Kebersihan", "Sewa Tempat", "Transport / Bensin", "Perlengkapan Toko", "Prive Pemilik", "Lain-lain")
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

                // Category Pop-up Trigger Card
                val activeColor = if (selectedTypeIndex == 0) StatusDanger else StatusSafe
                val activeBg = if (selectedTypeIndex == 0) StatusDanger.copy(alpha = 0.08f) else StatusSafe.copy(alpha = 0.08f)
                val catIcon = getFinanceCategoryIcon(categoryInput)

                Surface(
                    onClick = { showCategoryPicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = activeBg,
                    border = BorderStroke(1.dp, activeColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(activeColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = activeColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Kategori ${if (selectedTypeIndex == 0) "Pengeluaran" else "Pemasukan"}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = categoryInput.ifBlank { "Pilih Kategori" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = activeColor,
                            contentColor = Color.White
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Pilih",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Pilih Kategori",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // If "Lain-lain" or custom name typed, show textfield to customize
                val isCustomCategory = categoryInput == "Lain-lain" ||
                    categoryInput !in (if (selectedTypeIndex == 0) expenseCategories else incomeCategories)
                if (isCustomCategory) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = if (categoryInput == "Lain-lain") "" else categoryInput,
                        onValueChange = { categoryInput = it },
                        label = { Text("Ketik Nama Kategori Kas") },
                        placeholder = {
                            Text(
                                if (selectedTypeIndex == 0)
                                    "Contoh: Beli ATK kantor, Uang makan..."
                                else
                                    "Contoh: Penjualan kardus/rongsok, Bonus supplier..."
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = activeColor,
                            focusedLabelColor = activeColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Nominal Amount
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { newValue ->
                        val digits = newValue.filter { it.isDigit() }
                        amountInput = digits
                    },
                    label = { Text("Nominal Uang") },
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
                    placeholder = {
                        Text(
                            if (selectedTypeIndex == 0)
                                "Contoh: Pembayaran token listrik bulan ini"
                            else
                                "Contoh: Uang hasil penjualan kardus bekas minyak goreng"
                        )
                    },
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

    // Category Picker Pop-up Dialog
    if (showCategoryPicker) {
        val categories = if (selectedTypeIndex == 0) expenseCategories else incomeCategories
        val activeColor = if (selectedTypeIndex == 0) StatusDanger else StatusSafe

        Dialog(onDismissRequest = { showCategoryPicker = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                color = BackgroundWhite
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Pilih Kategori ${if (selectedTypeIndex == 0) "Pengeluaran" else "Pemasukan"}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tap untuk memilih kategori secara instan",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { showCategoryPicker = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = categoryInput == cat
                            val icon = getFinanceCategoryIcon(cat)
                            Card(
                                onClick = {
                                    categoryInput = cat
                                    showCategoryPicker = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) activeColor.copy(alpha = 0.12f) else SurfaceVariant.copy(alpha = 0.6f)
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) activeColor else com.tokokharisma.kharismart.ui.theme.BorderStroke
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) activeColor else activeColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else activeColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = cat,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) activeColor else TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getFinanceCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        "Listrik" -> Icons.Default.Bolt
        "Gaji Karyawan" -> Icons.Default.People
        "Operasional Toko" -> Icons.Default.Storefront
        "Kebersihan" -> Icons.Default.CleaningServices
        "Sewa Tempat" -> Icons.Default.Apartment
        "Transport / Bensin" -> Icons.Default.LocalGasStation
        "Perlengkapan Toko" -> Icons.Default.ShoppingBag
        "Prive Pemilik" -> Icons.Default.AccountBalanceWallet
        "Pendapatan Lain-lain" -> Icons.Default.Payments
        "Bonus / Hadiah" -> Icons.Default.CardGiftcard
        "Penjualan Kardus / Rongsok" -> Icons.Default.Inventory2
        else -> Icons.Default.EditNote
    }
}
