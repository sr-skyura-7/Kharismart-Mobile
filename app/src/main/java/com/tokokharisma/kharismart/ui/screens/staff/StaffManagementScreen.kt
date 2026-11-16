package com.tokokharisma.kharismart.ui.screens.staff

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AddStaffDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.ResetStaffPinDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffManagementScreen(
    viewModel: StaffViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Feedback snackbars
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val totalStaff = uiState.staffList.size
    val activeStaff = uiState.staffList.count { it.status == 1 }
    val cashierCount = uiState.staffList.count { it.role == Role.CASHIER }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pengelolaan Staf & Kasir",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Akses kasir & manajemen PIN • Toko Kharisma",
                            fontSize = 12.sp,
                            color = OceanBluePrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddStaffDialog() },
                containerColor = OceanBluePrimary,
                contentColor = Color.White,
                icon = { Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Tambah Staf", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Quick Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatItem(label = "Total Staf", value = totalStaff.toString())
                        StatDivider()
                        StatItem(label = "Kasir", value = cashierCount.toString())
                        StatDivider()
                        StatItem(label = "Aktif", value = activeStaff.toString(), valueColor = StatusSafe)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DAFTAR AKUN STAF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Text(
                        text = "$totalStaff Akun Terdaftar",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            items(uiState.staffList, key = { it.userId }) { staff ->
                StaffManagementCard(
                    staff = staff,
                    onResetPin = { viewModel.openResetPinDialog(staff) },
                    onToggleStatus = {
                        if (staff.status == 1) {
                            viewModel.openDeactivateDialog(staff)
                        } else {
                            viewModel.activateStaff(staff.userId)
                        }
                    },
                    onDeleteStaff = { viewModel.confirmDeleteStaff(staff) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp)) // Extra space for FAB
            }
        }
    }

    // Dialogs
    if (uiState.showAddStaffDialog) {
        AddStaffDialog(
            onDismiss = { viewModel.closeAddStaffDialog() },
            onConfirm = { name, username, pin, role ->
                viewModel.addStaff(name, username, pin, role)
            }
        )
    }

    uiState.staffForPinReset?.let { staff ->
        ResetStaffPinDialog(
            user = staff,
            onDismiss = { viewModel.closeResetPinDialog() },
            onConfirm = { newPin ->
                viewModel.resetStaffPin(staff.userId, newPin)
            }
        )
    }

    uiState.staffToDeactivate?.let { staff ->
        AlertDialog(
            onDismissRequest = { viewModel.closeDeactivateDialog() },
            title = { Text("Nonaktifkan Staf?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Staf '${staff.name}' tidak akan bisa login ke aplikasi lagi hingga diaktifkan kembali.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deactivateStaff(staff.userId) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Nonaktifkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeDeactivateDialog() }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    uiState.staffToDelete?.let { staff ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteStaffDialog() },
            title = { Text("Hapus Akun Staf?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Apakah Anda yakin ingin menghapus staf '${staff.name}' (@${staff.username})? Data staf yang belum memiliki riwayat transaksi penjualan akan dihapus permanen dari sistem. Jika staf sudah pernah bertransaksi, akun otomatis dinonaktifkan demi integritas audit pembukuan.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteStaff(staff.userId) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Ya, Hapus Staf", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteStaffDialog() }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(BorderStroke)
    )
}

@Composable
private fun StaffManagementCard(
    staff: User,
    onResetPin: () -> Unit,
    onToggleStatus: () -> Unit,
    onDeleteStaff: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (staff.role == Role.ADMIN) SkyBlueContainer else SurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (staff.role == Role.ADMIN) OceanBluePrimary else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = staff.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = staff.role.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (staff.role == Role.ADMIN) OceanBluePrimary else TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (staff.role == Role.ADMIN) SkyBlueContainer else SurfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(text = "@${staff.username}", fontSize = 12.sp, color = TextSecondary)
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (staff.status == 1) StatusSafe.copy(alpha = 0.12f) else StatusDanger.copy(alpha = 0.12f),
                    contentColor = if (staff.status == 1) StatusSafe else StatusDanger
                ) {
                    Text(
                        text = if (staff.status == 1) "AKTIF" else "NONAKTIF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onResetPin,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderStroke),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LockReset,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset PIN", fontSize = 11.sp, color = TextSecondary)
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (staff.status == 1) StatusDanger else StatusSafe),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (staff.status == 1) "Nonaktifkan" else "Aktifkan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (staff.status == 1) StatusDanger else StatusSafe
                    )
                }

                if (staff.role != Role.ADMIN) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onDeleteStaff,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, StatusDanger),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = StatusDanger,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Hapus",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusDanger
                        )
                    }
                }
            }
        }
    }
}
