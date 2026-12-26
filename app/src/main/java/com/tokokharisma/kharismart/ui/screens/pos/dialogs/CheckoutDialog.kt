package com.tokokharisma.kharismart.ui.screens.pos.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tokokharisma.kharismart.ui.components.KharismartDatePickerField
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toRupiah
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutDialog(
    totalAmount: Long,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirmCheckout: (method: String, paidAmount: Long, customerName: String?, dueDate: String?, notes: String?) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Tunai, 1: Debit, 2: QRIS, 3: Kredit

    // Cash state
    var cashPaidInput by remember { mutableStateOf(totalAmount.toString()) }
    val cashPaid = cashPaidInput.toLongOrNull() ?: 0L
    val changeDue = cashPaid - totalAmount

    // Debit state
    var selectedDebitBank by remember { mutableStateOf("") }
    var debitApprovalCode by remember { mutableStateOf("") }
    var debitConfirmed by remember { mutableStateOf(false) }

    // QRIS state
    var qrisConfirmed by remember { mutableStateOf(false) }

    // Credit state
    var customerName by remember { mutableStateOf("") }
    var dpAmountInput by remember { mutableStateOf("0") }
    val dpAmount = dpAmountInput.toLongOrNull() ?: 0L
    var dueDate by remember { mutableStateOf("") }
    var creditNotes by remember { mutableStateOf("") }

    // Prive state
    var priveTakerName by remember { mutableStateOf("Anak Admin") }
    var priveNotes by remember { mutableStateOf("") }

    val isDarkTheme = LocalIsDarkTheme.current
    val priveBannerBg = if (isDarkTheme) Color(0xFF241432) else Color(0xFFF5F3FF)
    val priveBannerBorder = if (isDarkTheme) Color(0xFF6B21A8).copy(alpha = 0.45f) else Color(0xFFDDD6FE)
    val priveTitleColor = if (isDarkTheme) Color(0xFFDDD6FE) else Color(0xFF6D28D9)
    val priveSubtitleColor = if (isDarkTheme) Color(0xFFC4B5FD) else Color(0xFF5B21B6)
    val priveAccentColor = if (isDarkTheme) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    val priveButtonBg = if (isDarkTheme) Color(0xFF6D28D9) else Color(0xFF7C3AED).copy(alpha = 0.92f)

    // Common notes
    var generalNotes by remember { mutableStateOf("") }

    val tabs = listOf("Tunai", "Debit", "QRIS", "Kredit", "Prive")

    Dialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(24.dp)),
            color = BackgroundWhite,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Top Header (Fixed)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pembayaran Kasir",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Pilih metode pembayaran pelanggan",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isLoading) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Content Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Grand Total Banner
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (selectedTab == 4) priveBannerBorder else BorderStroke,
                                RoundedCornerShape(16.dp)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedTab == 4) priveBannerBg else SkyBlueContainer
                        )
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (selectedTab == 4) "TOTAL NILAI BARANG (HARGA TOKO)" else "TOTAL TAGIHAN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedTab == 4) priveTitleColor else OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = totalAmount.toRupiah(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selectedTab == 4) priveTitleColor else OceanBluePrimary
                        )
                        if (selectedTab == 4) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tagihan Kasir: Rp 0 (Prive Non-Kas)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = priveSubtitleColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Method Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceVariant,
                    edgePadding = 6.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = if (selectedTab == 4) priveAccentColor else OceanBluePrimary,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = {
                                if (selectedTab != index) {
                                    selectedTab = index
                                    when (index) {
                                        0 -> SoundEffectHelper.playCashTabSelected()
                                        1 -> SoundEffectHelper.playDebitTabSelected()
                                        2 -> SoundEffectHelper.playDebitTabSelected()
                                        else -> SoundEffectHelper.playQuantityIncrease()
                                    }
                                }
                            },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) (if (index == 4) priveAccentColor else OceanBluePrimary) else TextSecondary
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tab Content
                when (selectedTab) {
                    0 -> {
                        // --- 1. TUNAI (CASH) ---
                        Column {
                            OutlinedTextField(
                                value = cashPaidInput,
                                onValueChange = { newValue ->
                                    val digits = newValue.filter { it.isDigit() }
                                    cashPaidInput = digits
                                },
                                label = { Text("Jumlah Uang Diterima") },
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

                            // Quick Amount Suggestion Chips
                            Text(
                                text = "Saran Uang Cepat:",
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
                                QuickChip(
                                    label = "Uang Pas (${totalAmount.toRupiah()})",
                                    isSelected = cashPaidInput == totalAmount.toString()
                                ) {
                                    SoundEffectHelper.playCashTabSelected()
                                    cashPaidInput = totalAmount.toString()
                                }

                                val nearest10k = ((totalAmount + 9999) / 10000) * 10000
                                if (nearest10k > totalAmount) {
                                    QuickChip(
                                        label = nearest10k.toRupiah(),
                                        isSelected = cashPaidInput == nearest10k.toString()
                                    ) {
                                        SoundEffectHelper.playCashTabSelected()
                                        cashPaidInput = nearest10k.toString()
                                    }
                                }

                                val nearest50k = ((totalAmount + 49999) / 50000) * 50000
                                if (nearest50k > totalAmount && nearest50k != nearest10k) {
                                    QuickChip(
                                        label = nearest50k.toRupiah(),
                                        isSelected = cashPaidInput == nearest50k.toString()
                                    ) {
                                        SoundEffectHelper.playCashTabSelected()
                                        cashPaidInput = nearest50k.toString()
                                    }
                                }

                                listOf(20_000L, 50_000L, 100_000L, 200_000L).forEach { bill ->
                                    if (bill >= totalAmount && bill != totalAmount && bill != nearest10k && bill != nearest50k) {
                                        QuickChip(
                                            label = bill.toRupiah(),
                                            isSelected = cashPaidInput == bill.toString()
                                        ) {
                                            SoundEffectHelper.playCashTabSelected()
                                            cashPaidInput = bill.toString()
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Change calculation display
                            if (changeDue >= 0) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = StatusSafe.copy(alpha = 0.12f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Kembalian:",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StatusSafe
                                        )
                                        Text(
                                            text = changeDue.toRupiah(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusSafe
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = StatusDanger.copy(alpha = 0.12f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Uang Kurang:",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StatusDanger
                                        )
                                        Text(
                                            text = (-changeDue).toRupiah(),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusDanger
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // --- 2. DEBIT (KARTU DEBIT / EDC) ---
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderStroke, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(OceanBluePrimary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CreditCard,
                                            contentDescription = null,
                                            tint = OceanBluePrimary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Pembayaran Kartu Debit / EDC",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Gesek atau tap kartu debit pelanggan pada mesin EDC kasir",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Nominal Tagihan: ${totalAmount.toRupiah()}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OceanBluePrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Pilih Bank Mesin EDC (Opsional):",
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
                                listOf("BCA", "Mandiri", "BRI", "BNI", "Lainnya").forEach { bank ->
                                    val isSelected = selectedDebitBank == bank
                                    Surface(
                                        onClick = {
                                            SoundEffectHelper.playDebitTabSelected()
                                            selectedDebitBank = if (isSelected) "" else bank
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) OceanBluePrimary else SkyBlueContainer,
                                        contentColor = if (isSelected) Color.White else OceanBluePrimary
                                    ) {
                                        Text(
                                            text = bank,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else OceanBluePrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = debitApprovalCode,
                                onValueChange = { debitApprovalCode = it },
                                label = { Text("No. Referensi / Approval Code EDC (Opsional)") },
                                placeholder = { Text("Contoh: 123456") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OceanBluePrimary,
                                    focusedLabelColor = OceanBluePrimary
                                )
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        SoundEffectHelper.playDebitTabSelected()
                                        debitConfirmed = !debitConfirmed
                                    }
                                    .background(if (debitConfirmed) SkyBlueContainer else SurfaceVariant),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = debitConfirmed,
                                        onCheckedChange = {
                                            SoundEffectHelper.playDebitTabSelected()
                                            debitConfirmed = it
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = OceanBluePrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Transaksi EDC telah disetujui & struk EDC tercetak",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (debitConfirmed) OceanBluePrimary else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        // --- 3. QRIS ---
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderStroke, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(70.dp)
                                            .clip(CircleShape)
                                            .background(OceanBluePrimary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.QrCode2,
                                            contentDescription = null,
                                            tint = OceanBluePrimary,
                                            modifier = Modifier.size(44.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "QRIS Toko Kharisma",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "NMID: ID1020030405060",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tunjukkan QRIS kasir pada pelanggan senilai ${totalAmount.toRupiah()}",
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Mandatory Verification Checkbox per PRD BR-09
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        SoundEffectHelper.playDebitTabSelected()
                                        qrisConfirmed = !qrisConfirmed
                                    }
                                    .background(if (qrisConfirmed) SkyBlueContainer else SurfaceVariant),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = qrisConfirmed,
                                        onCheckedChange = {
                                            SoundEffectHelper.playDebitTabSelected()
                                            qrisConfirmed = it
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = OceanBluePrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Dana sudah masuk ke m-banking / aplikasi pembayaran",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (qrisConfirmed) OceanBluePrimary else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        // --- 4. KREDIT / HUTANG ---
                        Column {
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text("Nama Pelanggan (Wajib)") },
                                placeholder = { Text("Contoh: Bu Rina Warung") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OceanBluePrimary,
                                    focusedLabelColor = OceanBluePrimary
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = dpAmountInput,
                                onValueChange = { newValue ->
                                    val digits = newValue.filter { it.isDigit() }
                                    dpAmountInput = digits
                                },
                                label = { Text("Bayar di Muka / DP (Opsional)") },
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

                            // Credit calculation preview
                            val actualDp = dpAmount.coerceIn(0L, totalAmount)
                            val remainingDebt = totalAmount - actualDp

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = StatusWarning.copy(alpha = 0.12f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Uang Muka (DP):", fontSize = 13.sp, color = TextSecondary)
                                        Text(text = actualDp.toRupiah(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Sisa Hutang Tercatat:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = StatusWarning)
                                        Text(text = remainingDebt.toRupiah(), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = StatusWarning)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Due date quick chips
                            Text(
                                text = "Jatuh Tempo (Opsional):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(7 to "1 Minggu", 14 to "2 Minggu", 30 to "1 Bulan").forEach { (days, label) ->
                                    val dateStr = getFutureDateFormatted(days)
                                    val isSelected = dueDate == dateStr
                                    Surface(
                                        onClick = {
                                            SoundEffectHelper.playQuantityIncrease()
                                            dueDate = if (isSelected) "" else dateStr
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) OceanBluePrimary else SurfaceVariant,
                                        contentColor = if (isSelected) Color.White else TextPrimary
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Date picker field with calendar popup on click
                            KharismartDatePickerField(
                                value = dueDate,
                                onValueChange = { dueDate = it },
                                label = "Pilih Tanggal Jatuh Tempo",
                                placeholder = "Klik untuk buka kalender...",
                                allowClear = true
                            )
                        }
                    }

                    4 -> {
                        // --- 5. PRIVE / KONSUMSI PRIBADI ---
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderStroke, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(priveAccentColor.copy(alpha = if (isDarkTheme) 0.22f else 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = priveAccentColor,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Prive / Pengambilan Pribadi",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Barang diambil oleh keluarga atau admin atas izin. Stok toko terpotong otomatis, HPP dicatat, tanpa uang tunai di laci kasir.",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = if (isDarkTheme) SurfaceVariant else BackgroundWhite,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDarkTheme) priveBannerBorder else BorderStroke)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Uang Masuk Kasir: ",
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "Rp 0 (Non-Tunai)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = priveAccentColor
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Pengambil Barang:",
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
                                listOf("Anak Admin", "Owner / Admin", "Keluarga", "Konsumsi Toko").forEach { chip ->
                                    val isSelected = priveTakerName == chip
                                    Surface(
                                        onClick = {
                                            SoundEffectHelper.playQuantityIncrease()
                                            priveTakerName = chip
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) priveButtonBg else SurfaceVariant,
                                        contentColor = if (isSelected) Color.White else TextPrimary,
                                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                                    ) {
                                        Text(
                                            text = chip,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = priveTakerName,
                                onValueChange = { priveTakerName = it },
                                label = { Text("Nama Pengambil / Penerima *") },
                                placeholder = { Text("Misal: Anak Admin (Denis)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = priveAccentColor,
                                    focusedLabelColor = priveAccentColor
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = priveNotes,
                                onValueChange = { priveNotes = it },
                                label = { Text("Keterangan Tambahan (Opsional)") },
                                placeholder = { Text("Misal: Bekal sekolah / camilan") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = priveAccentColor,
                                    focusedLabelColor = priveAccentColor
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // General Notes Field
                OutlinedTextField(
                    value = generalNotes,
                    onValueChange = { generalNotes = it },
                    label = { Text("Catatan Transaksi (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        focusedLabelColor = OceanBluePrimary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
            } // End of Scrollable Content Body

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Buttons (Fixed at bottom)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal", color = TextSecondary)
                    }

                    val canConfirm = when (selectedTab) {
                        0 -> cashPaid >= totalAmount && !isLoading
                        1 -> debitConfirmed && !isLoading
                        2 -> qrisConfirmed && !isLoading
                        3 -> customerName.isNotBlank() && !isLoading
                        4 -> priveTakerName.isNotBlank() && !isLoading
                        else -> false
                    }

                    Button(
                        onClick = {
                            when (selectedTab) {
                                0 -> onConfirmCheckout("cash", cashPaid, null, null, generalNotes)
                                1 -> {
                                    val debitNotes = buildString {
                                        if (selectedDebitBank.isNotBlank()) append("Bank: $selectedDebitBank. ")
                                        if (debitApprovalCode.isNotBlank()) append("Ref: $debitApprovalCode. ")
                                        if (generalNotes.isNotBlank()) append(generalNotes)
                                    }.trim()
                                    onConfirmCheckout("debit", totalAmount, null, null, debitNotes.ifBlank { null })
                                }
                                2 -> onConfirmCheckout("qris", totalAmount, null, null, generalNotes)
                                3 -> onConfirmCheckout("credit", dpAmount.coerceIn(0L, totalAmount), customerName, dueDate, generalNotes)
                                4 -> onConfirmCheckout("prive", 0L, priveTakerName.trim(), null, priveNotes.ifBlank { generalNotes.ifBlank { null } })
                            }
                        },
                        enabled = canConfirm,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedTab == 4) priveButtonBg else OceanBluePrimary,
                            contentColor = Color.White,
                            disabledContainerColor = SurfaceVariant
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Selesaikan Tunai"
                                    1 -> "Selesaikan Debit"
                                    2 -> "Selesaikan QRIS"
                                    3 -> "Catat Hutang"
                                    4 -> "Catat Prive (Selesai)"
                                    else -> "Selesaikan"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickChip(
    label: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) OceanBluePrimary else SkyBlueContainer,
        contentColor = if (isSelected) Color.White else OceanBluePrimary
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else OceanBluePrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

private fun getFutureDateFormatted(daysAhead: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysAhead)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(cal.time)
}
