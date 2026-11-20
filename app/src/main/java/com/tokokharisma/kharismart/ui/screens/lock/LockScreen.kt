package com.tokokharisma.kharismart.ui.screens.lock

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.R
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.KharismartBrandText
import com.tokokharisma.kharismart.ui.components.NumpadView
import com.tokokharisma.kharismart.ui.components.PinDotsView
import com.tokokharisma.kharismart.ui.components.UserAvatarView
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.UserGuideDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.TextTertiary
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    viewModel: LockViewModel,
    onLoginSuccess: (user: User, targetRoute: String, isFastMenu: Boolean) -> Unit,
    onDirectFastMenuLaunch: (targetRoute: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // Intercept back navigation: close PIN sheet if open, or minimize app to home
    BackHandler(enabled = true) {
        if (uiState.showPinSheet) {
            viewModel.closePinSheet()
        } else {
            (context as? Activity)?.moveTaskToBack(true)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.startObservingUsers()
    }

    // Triggered upon successful PIN authentication
    LaunchedEffect(uiState.authenticatedUser) {
        uiState.authenticatedUser?.let { user ->
            onLoginSuccess(user, uiState.pinTargetRoute, uiState.isFastMenuTarget)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundWhite
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        color = OceanBluePrimary,
                        modifier = Modifier.size(44.dp)
                    )
                }

                uiState.isFirstRun -> {
                    FirstRunSetupContent(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }

                else -> {
                    BrimoStyleLockScreenContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onLaunchMonitoring = onDirectFastMenuLaunch
                    )
                }
            }

            // Recovery Dialog (Forgot Admin PIN)
            if (uiState.showRecoveryDialog) {
                RecoveryDialog(
                    uiState = uiState,
                    onDismiss = { viewModel.closeRecoveryDialog() },
                    onCodeChange = { viewModel.onRecoveryCodeChanged(it) },
                    onNewPinChange = { viewModel.onRecoveryNewPinChanged(it) },
                    onSubmit = { viewModel.submitRecovery() }
                )
            }

            // BRImo-style PIN Modal Bottom Sheet (Numpad hidden until requested)
            if (uiState.showPinSheet) {
                PinBottomSheet(
                    uiState = uiState,
                    viewModel = viewModel,
                    onDismiss = { viewModel.closePinSheet() },
                    onForgotPassword = {
                        viewModel.closePinSheet()
                        viewModel.openRecoveryDialog()
                    }
                )
            }
        }
    }
}

/**
 * Modern BRImo-style Lock Screen:
 * - Spacious, welcoming layout with store branding.
 * - Fast Menu grid accessible DIRECTLY without entering PIN.
 * - "Masuk dengan PIN" button to trigger the slide-up PIN modal.
 */
@Composable
private fun BrimoStyleLockScreenContent(
    uiState: LockUiState,
    viewModel: LockViewModel,
    onLaunchMonitoring: (String) -> Unit
) {
    var showUserGuideDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // CENTER SECTION: Kharismart KM Logo with Aesthetic Concentric Visual Graphic Background
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer subtle atmospheric ring
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(OceanBluePrimary.copy(alpha = 0.05f))
                )
                // Middle concentric ring
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(OceanBluePrimary.copy(alpha = 0.09f))
                )
                // Main Branded Icon Squircle with KM Monogram
                Surface(
                    modifier = Modifier.size(82.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = OceanBluePrimary,
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_km_logo),
                            contentDescription = "Logo Kharismart KM",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            KharismartBrandText(
                fontSize = 28.sp,
                textColor = TextPrimary,
                accentColor = OceanBluePrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Point of Sale & Manajemen Toko",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // BOTTOM SECTION: Fast Menu in a Row directly ABOVE the Login Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Fast Menu Row (Berderet di atas tombol login)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FastMenuItem(
                    label = "Cek Stok",
                    icon = Icons.Default.Inventory,
                    onClick = { onLaunchMonitoring(Screen.Inventory.route) }
                )
                FastMenuItem(
                    label = "Piutang",
                    icon = Icons.Default.Payments,
                    onClick = { onLaunchMonitoring(Screen.DebtLedger.route) }
                )
                FastMenuItem(
                    label = "Riwayat",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    onClick = { onLaunchMonitoring(Screen.History.route) }
                )
                FastMenuItem(
                    label = "Panduan",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    onClick = { showUserGuideDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Login Button
            Button(
                onClick = { viewModel.openPinSheet(Screen.Dashboard.route, isFastMenu = false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Masuk dengan PIN",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Akses Penuh Kasir, Dashboard & Pengaturan",
                fontSize = 11.5.sp,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )

            TextButton(
                onClick = { viewModel.openRecoveryDialog() },
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = "Lupa PIN Admin?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = OceanBluePrimary
                )
            }
        }
    }

    if (showUserGuideDialog) {
        UserGuideDialog(
            onDismiss = { showUserGuideDialog = false }
        )
    }
}

/**
 * Minimalist, aesthetic, circular interactive item for Fast Menu in a horizontal row.
 */
@Composable
private fun FastMenuItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = SurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
            modifier = Modifier.size(54.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

/**
 * Modal Bottom Sheet containing the Numpad & PIN Verification (BRImo-style).
 * Only shown when user taps "Masuk dengan PIN" or an auth-protected action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinBottomSheet(
    uiState: LockUiState,
    viewModel: LockViewModel,
    onDismiss: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BackgroundWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Verifikasi PIN",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (uiState.pinTargetRoute == Screen.Dashboard.route) "Akses Dashboard & Keuangan" else "Buka akses toko",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // User Selection within Sheet
            if (uiState.activeUsers.isNotEmpty()) {
                UserProfileSelectionCard(
                    selectedUser = uiState.selectedUser,
                    users = uiState.activeUsers,
                    onSelectUser = { viewModel.selectUser(it) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PIN Dots Indicator
            PinDotsView(
                pinLength = uiState.enteredPin.length,
                maxDigits = 6,
                isError = uiState.isPinError || uiState.isLockedOut
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Error or Lockout Banner
            AnimatedVisibility(
                visible = uiState.errorMessage != null || uiState.isLockedOut,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    color = StatusDangerContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.errorMessage ?: "",
                            fontSize = 12.sp,
                            color = StatusDanger,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ergonomic Numpad
            NumpadView(
                onDigitClick = { viewModel.onDigitEntered(it) },
                onDeleteClick = { viewModel.onDeleteDigit() },
                onSubmitClick = { viewModel.onSubmitPin() },
                enabled = !uiState.isLockedOut,
                showSubmit = uiState.enteredPin.length in 4..6,
                modifier = Modifier.fillMaxWidth(0.95f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Lupa PIN Admin?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = OceanBluePrimary
                )
            }
        }
    }
}

/**
 * Kartu pemilihan profil pengguna ringkas (compact):
 * - Icon profil / avatar di samping kiri (inisial jika belum ada foto, atau foto jika ada - murni tampilan tanpa opsi edit).
 * - Nama dan role di tengah secara ringkas.
 * - Tombol dropdown di samping kanan untuk memilih profil pengguna.
 */
@Composable
private fun UserProfileSelectionCard(
    selectedUser: User?,
    users: List<User>,
    onSelectUser: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .widthIn(min = 200.dp, max = 240.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            // Icon profil di samping kiri container
            UserAvatarView(
                user = selectedUser,
                size = 28.dp,
                showCameraBadge = false,
                onClick = null,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            // Info Pengguna (Nama & Role tepat di TENGAH container tanpa badge)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 46.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = selectedUser?.name ?: "Pilih Profil",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedUser != null) TextPrimary else TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val roleLabel = when (selectedUser?.role) {
                    Role.ADMIN -> "Administrator"
                    Role.CASHIER -> "Kasir"
                    else -> "Pilih staf"
                }
                Text(
                    text = roleLabel,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Pemilihan profil: tombol dropdown tepat di KANAN container
            Box(
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedUser == null) OceanBluePrimary else SkyBlueLight.copy(alpha = 0.6f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (selectedUser == null) OceanBluePrimary else OceanBluePrimary.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.clickable { dropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedUser == null) "Pilih" else "Ganti",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedUser == null) Color.White else OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Pilih Profil",
                            tint = if (selectedUser == null) Color.White else OceanBluePrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier
                        .widthIn(max = 210.dp)
                        .background(BackgroundWhite)
                ) {
                    users.forEach { user ->
                        val isSelected = selectedUser?.userId == user.userId
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    UserAvatarView(
                                        user = user,
                                        size = 28.dp,
                                        showCameraBadge = false,
                                        onClick = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.name,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) OceanBluePrimary else TextPrimary
                                        )
                                        Text(
                                            text = if (user.role == Role.ADMIN) "Administrator" else "Kasir",
                                            fontSize = 10.5.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Terpilih",
                                            tint = OceanBluePrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelectUser(user)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * First Run Setup Screen for Admin initial PIN & Recovery Code.
 */
@Composable
private fun FirstRunSetupContent(
    uiState: LockUiState,
    viewModel: LockViewModel
) {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(SkyBlueContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = OceanBluePrimary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Inisialisasi Toko Kharisma",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Buat akun Pemilik Toko (Admin) dan PIN Utama",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (uiState.setupStep) {
                    SetupStep.ENTER_DETAILS -> {
                        Text(
                            text = "Langkah 1: Identitas Admin",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = uiState.setupAdminName,
                            onValueChange = { viewModel.onSetupNameChanged(it) },
                            label = { Text("Nama Pemilik Toko") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.setupAdminUsername,
                            onValueChange = { viewModel.onSetupUsernameChanged(it) },
                            label = { Text("Username Login") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { viewModel.proceedToPinSetup() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Lanjut Buat PIN", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    SetupStep.ENTER_PIN -> {
                        Text(
                            text = "Langkah 2: Buat PIN (4-6 Digit)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        PinDotsView(
                            pinLength = uiState.setupPin.length,
                            maxDigits = 6,
                            isError = uiState.isPinError
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        NumpadView(
                            onDigitClick = { viewModel.onSetupPinDigitEntered(it) },
                            onDeleteClick = { viewModel.onSetupPinDelete() },
                            onSubmitClick = { viewModel.proceedToConfirmPin() },
                            showSubmit = uiState.setupPin.length in 4..6,
                            modifier = Modifier.fillMaxWidth(0.95f)
                        )
                    }

                    SetupStep.CONFIRM_PIN -> {
                        Text(
                            text = "Langkah 3: Konfirmasi PIN Anda",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OceanBluePrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        PinDotsView(
                            pinLength = uiState.setupPinConfirm.length,
                            maxDigits = 6,
                            isError = uiState.isPinError
                        )

                        if (uiState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.errorMessage,
                                color = StatusDanger,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        NumpadView(
                            onDigitClick = { viewModel.onSetupPinDigitEntered(it) },
                            onDeleteClick = { viewModel.onSetupPinDelete() },
                            onSubmitClick = { viewModel.proceedToShowRecoveryCode() },
                            showSubmit = uiState.setupPinConfirm.length in 4..6,
                            modifier = Modifier.fillMaxWidth(0.95f)
                        )
                    }

                    SetupStep.SHOW_RECOVERY_CODE -> {
                        Text(
                            text = "KODE PEMULIHAN ADMIN (PENTING)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusDanger
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Simpan kode ini dengan aman di catatan Anda. Kode ini adalah satu-satunya cara mereset PIN Admin jika Anda lupa.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SkyBlueContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.setupRecoveryCode,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = SkyBlueText,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(uiState.setupRecoveryCode))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Salin Kode",
                                        tint = OceanBluePrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.finishAdminSetup() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Saya Sudah Menyimpan Kode & Mulai", fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Recovery Dialog when admin forgets PIN.
 */
@Composable
private fun RecoveryDialog(
    uiState: LockUiState,
    onDismiss: () -> Unit,
    onCodeChange: (String) -> Unit,
    onNewPinChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Pemulihan PIN Admin",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Masukkan Kode Pemulihan (Recovery Code) yang diberikan saat awal inisialisasi aplikasi.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = uiState.recoveryCodeInput,
                    onValueChange = onCodeChange,
                    label = { Text("Kode Pemulihan (KHARISMA-XXXX-XXXX)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )

                OutlinedTextField(
                    value = uiState.recoveryNewPin,
                    onValueChange = onNewPinChange,
                    label = { Text("PIN Baru (4-6 Digit)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke
                    )
                )

                if (uiState.recoveryErrorMessage != null) {
                    Text(
                        text = uiState.recoveryErrorMessage,
                        color = StatusDanger,
                        fontSize = 13.sp
                    )
                }

                if (uiState.recoverySuccessMessage != null) {
                    Text(
                        text = uiState.recoverySuccessMessage,
                        color = StatusSafe,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = OceanBluePrimary)
            ) {
                Text("Reset PIN", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
        containerColor = BackgroundWhite
    )
}
