package com.tokokharisma.kharismart.ui.screens.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.tokokharisma.kharismart.ui.screens.staff.dialogs.EditStaffDialog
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
                            text = "$activeStaff staf aktif dari total $totalStaff terdaftar",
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
                actions = {
                    IconButton(
                        onClick = { viewModel.openAddStaffDialog() },
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SkyBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Tambah Staf",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Clean Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(OceanBluePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ManageAccounts,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hak Akses & Akun Kasir",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "Kelola PIN login kasir dan status aktif akun toko",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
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
                StaffItemCard(
                    staff = staff,
                    onEditStaff = { viewModel.openEditStaffDialog(staff) },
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
                Spacer(modifier = Modifier.height(30.dp))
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

    uiState.staffToEdit?.let { staff ->
        EditStaffDialog(
            user = staff,
            onDismiss = { viewModel.closeEditStaffDialog() },
            onConfirm = { name, username, role ->
                viewModel.updateStaff(staff.userId, name, username, role)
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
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
private fun StaffItemCard(
    staff: User,
    onEditStaff: () -> Unit,
    onResetPin: () -> Unit,
    onToggleStatus: () -> Unit,
    onDeleteStaff: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isAdmin = staff.role == Role.ADMIN
    val isActive = staff.status == 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, BorderStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Initial Avatar + Details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isAdmin) SkyBlueContainer else SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = staff.name.firstOrNull()?.uppercase() ?: "S",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = if (isAdmin) OceanBluePrimary else TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = staff.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isAdmin) SkyBlueContainer else SurfaceVariant
                        ) {
                            Text(
                                text = staff.role.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdmin) OceanBluePrimary else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "@${staff.username}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = " • ",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isActive) StatusSafe else StatusDanger)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isActive) "Aktif" else "Nonaktif",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isActive) StatusSafe else StatusDanger
                        )
                    }
                }
            }

            // Right: 3-dots Context Menu
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu Tindakan Staf",
                        tint = TextSecondary
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(BackgroundWhite)
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit Data Staf", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEditStaff()
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Reset PIN", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = null,
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onResetPin()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isActive) "Nonaktifkan Akun" else "Aktifkan Akun",
                                fontSize = 13.sp,
                                color = if (isActive) StatusDanger else StatusSafe
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isActive) StatusDanger else StatusSafe,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleStatus()
                        }
                    )

                    if (!isAdmin) {
                        DropdownMenuItem(
                            text = { Text("Hapus Staf", fontSize = 13.sp, color = StatusDanger) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    tint = StatusDanger,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteStaff()
                            }
                        )
                    }
                }
            }
        }
    }
}
