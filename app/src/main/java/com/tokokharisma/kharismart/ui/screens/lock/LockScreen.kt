package com.tokokharisma.kharismart.ui.screens.lock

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.NumpadView
import com.tokokharisma.kharismart.ui.components.PinDotsView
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
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.TextTertiary

@Composable
fun LockScreen(
    viewModel: LockViewModel,
    onLoginSuccess: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startObservingUsers()
    }

    LaunchedEffect(uiState.authenticatedUser) {
        uiState.authenticatedUser?.let { user ->
            onLoginSuccess(user)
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
                        modifier = Modifier.size(48.dp)
                    )
                }

                uiState.isFirstRun -> {
                    FirstRunSetupContent(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }

                else -> {
                    LockScreenMainContent(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }

            // Recovery Dialog
            if (uiState.showRecoveryDialog) {
                RecoveryDialog(
                    uiState = uiState,
                    onDismiss = { viewModel.closeRecoveryDialog() },
                    onCodeChange = { viewModel.onRecoveryCodeChanged(it) },
                    onNewPinChange = { viewModel.onRecoveryNewPinChanged(it) },
                    onSubmit = { viewModel.submitRecovery() }
                )
            }
        }
    }
}

@Composable
private fun LockScreenMainContent(
    uiState: LockUiState,
    viewModel: LockViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo Icon
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Kharismart",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Point of Sale Toko Kharisma",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // User Selection chips (if active staff exists)
            if (uiState.activeUsers.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    items(uiState.activeUsers, key = { it.userId }) { user ->
                        val isSelected = uiState.selectedUser?.userId == user.userId
                        UserChip(
                            user = user,
                            isSelected = isSelected,
                            onClick = { viewModel.selectUser(user) }
                        )
                    }
                }
            }

            val selectedUser = uiState.selectedUser
            if (selectedUser != null) {
                val userRole = if (selectedUser.role == Role.ADMIN) "Admin" else "Kasir"
                Text(
                    text = "Login sebagai ${selectedUser.name} ($userRole)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            } else {
                Text(
                    text = "Pilih profil pengguna untuk login",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OceanBluePrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PIN Dots Indicator
            PinDotsView(
                pinLength = uiState.enteredPin.length,
                maxDigits = 6,
                isError = uiState.isPinError || uiState.isLockedOut
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Error or Lockout Banner
            AnimatedVisibility(
                visible = uiState.errorMessage != null || uiState.isLockedOut,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    color = StatusDangerContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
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
                            fontSize = 13.sp,
                            color = StatusDanger,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Ergonomic Numpad
        NumpadView(
            onDigitClick = { viewModel.onDigitEntered(it) },
            onDeleteClick = { viewModel.onDeleteDigit() },
            onSubmitClick = { viewModel.onSubmitPin() },
            enabled = !uiState.isLockedOut,
            showSubmit = uiState.enteredPin.length in 4..6,
            modifier = Modifier.fillMaxWidth(0.95f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Footer Actions
        TextButton(
            onClick = { viewModel.openRecoveryDialog() },
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = "Lupa PIN Admin?",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = OceanBluePrimary
            )
        }
    }
}

@Composable
private fun UserChip(
    user: User,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) OceanBluePrimary else SurfaceVariant,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = if (isSelected) Color.White else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = user.name,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) Color.White else TextPrimary
            )
        }
    }
}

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
            text = "Selamat Datang di Kharismart",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Inisialisasi Akun Admin Utama",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        when (uiState.setupStep) {
            SetupStep.ENTER_DETAILS -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundOffWhite),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Profil Toko & Admin",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = uiState.setupAdminName,
                            onValueChange = { viewModel.onSetupNameChanged(it) },
                            label = { Text("Nama Pemilik / Admin") },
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

                        if (uiState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = StatusDanger,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = { viewModel.proceedToPinSetup() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OceanBluePrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Lanjut ke Pembuatan PIN", fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }

            SetupStep.ENTER_PIN, SetupStep.CONFIRM_PIN -> {
                val isConfirm = uiState.setupStep == SetupStep.CONFIRM_PIN
                val currentPin = if (isConfirm) uiState.setupPinConfirm else uiState.setupPin

                Text(
                    text = if (isConfirm) "Konfirmasi PIN 6-Digit" else "Buat PIN Admin 6-Digit",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = if (isConfirm) "Masukkan kembali PIN yang sama" else "Gunakan angka yang mudah diingat pemilik toko",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                PinDotsView(
                    pinLength = currentPin.length,
                    maxDigits = 6,
                    isError = uiState.errorMessage != null
                )

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = StatusDanger,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                NumpadView(
                    onDigitClick = { viewModel.onSetupPinDigitEntered(it) },
                    onDeleteClick = { viewModel.onSetupPinDelete() },
                    modifier = Modifier.fillMaxWidth(0.95f)
                )
            }

            SetupStep.SHOW_RECOVERY_CODE -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundOffWhite),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderStroke))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "KODE PEMULIHAN ADMIN",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Catat atau simpan kode ini! Anda akan membutuhkannya untuk mereset PIN jika suatu saat lupa.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Recovery Code Box
                        Surface(
                            color = SkyBlueContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OceanBluePrimary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.setupRecoveryCode,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OceanBluePrimary,
                                contentColor = Color.White
                            ),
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White
                )
            ) {
                Text("Reset PIN", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
