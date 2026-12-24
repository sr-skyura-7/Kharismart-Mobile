package com.tokokharisma.kharismart.ui.screens.menu

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.R
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.components.KharismartBrandText
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.AboutAppDialog
import com.tokokharisma.kharismart.ui.screens.settings.dialogs.UserGuideDialog
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueSoft
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.oceanicToWhiteGradient
import com.tokokharisma.kharismart.utils.ext.toRupiah

/**
 * Dedicated full-page screen accommodating secondary menus and features
 * that are not in the bottom navigation bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreMenuScreen(
    currentUser: User,
    overview: DashboardOverview?,
    onNavigateBack: () -> Unit,
    onNavigateToDebtLedger: () -> Unit,
    onNavigateToStaffManagement: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToRestockPlanner: () -> Unit = {},
    onNavigateToCategoryRevenue: () -> Unit = {},
    onNavigateToBookClosing: () -> Unit = {},
    onLockApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAboutDialog by remember { mutableStateOf(false) }
    var showUserGuideDialog by remember { mutableStateOf(false) }

    val packageInfo = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (_: Exception) {
            null
        }
    }
    val versionName = packageInfo?.versionName ?: "1.13.0"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        packageInfo?.longVersionCode ?: 20L
    } else {
        @Suppress("DEPRECATION")
        packageInfo?.versionCode?.toLong() ?: 20L
    }
    val isDark = LocalIsDarkTheme.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
    ) {
        // Top Gradient Banner (smooth magical transition without gray dead zone)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(brush = oceanicToWhiteGradient())
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDark) SurfaceVariant.copy(alpha = 0.7f)
                                        else Color.White.copy(alpha = 0.22f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = if (isDark) TextPrimary else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Menu & Fitur Toko",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimary else Color.White
                            )
                            Text(
                                text = "Toko Kharisma POS",
                                fontSize = 12.sp,
                                color = if (isDark) SkyBlueSoft else SkyBlueContainer
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Identity & Active User Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) SurfaceWhite else OceanBluePrimary
                    ),
                    border = if (isDark) androidx.compose.foundation.BorderStroke(1.dp, BorderStroke) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isDark) SkyBlueContainer else Color.White.copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_km_logo),
                                    contentDescription = null,
                                    tint = if (isDark) OceanBluePrimary else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    KharismartBrandText(
                                        fontSize = 17.sp,
                                        textColor = if (isDark) TextPrimary else Color.White,
                                        accentColor = if (isDark) SkyBlueSoft else SkyBlueContainer
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "POS",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimary else Color.White
                                    )
                                }
                                Text(
                                    text = "Sistem Kasir Pintar Offline-First",
                                    fontSize = 12.sp,
                                    color = if (isDark) SkyBlueSoft else SkyBlueContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // User Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) SurfaceVariant else Color.White.copy(alpha = 0.15f),
                            border = if (isDark) androidx.compose.foundation.BorderStroke(1.dp, BorderStroke) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) SkyBlueContainer else Color.White
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentUser.name.firstOrNull()?.uppercase() ?: "U",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OceanBluePrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentUser.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (isDark) TextPrimary else Color.White
                                    )
                                    Text(
                                        text = "@${currentUser.username}",
                                        fontSize = 11.5.sp,
                                        color = if (isDark) TextSecondary else SkyBlueContainer
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isDark) OceanBluePrimary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = if (currentUser.role == Role.ADMIN) "ADMIN" else "KASIR",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) OceanBluePrimary else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Section: Fitur & Buku Toko
                Column {
                    Text(
                        text = "FITUR & BUKU TOKO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            // Buku Hutang & Piutang
                            val receivables = overview?.totalReceivables ?: 0L
                            FullPageMenuItem(
                                icon = Icons.Default.Payments,
                                title = "Buku Hutang & Piutang",
                                subtitle = if (receivables > 0)
                                    "${receivables.toRupiah()} belum lunas"
                                else
                                    "Kelola tempo & pelunasan pelanggan",
                                badgeText = if (receivables > 0) "Ada Tagihan" else null,
                                onClick = onNavigateToDebtLedger
                            )

                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                            // Tutup Buku & Kunci Periode (wajib PIN Admin untuk menyimpan/membuka kunci)
                            FullPageMenuItem(
                                icon = Icons.Default.EventAvailable,
                                title = "Tutup Buku & Kunci Periode",
                                subtitle = "Rekap harian, bulanan, & arsip kas (wajib PIN Admin)",
                                onClick = onNavigateToBookClosing
                            )

                            if (currentUser.role == Role.ADMIN) {
                                HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                                // Rencana & Pengadaan Restok
                                val lowStockCount = overview?.lowStockCount ?: 0
                                FullPageMenuItem(
                                    icon = Icons.Default.PlaylistAddCheck,
                                    title = "Rencana & Pengadaan Restok",
                                    subtitle = if (lowStockCount > 0)
                                        "$lowStockCount produk menipis butuh restok"
                                    else
                                        "Daftar belanja restok & analisis alokasi anggaran",
                                    badgeText = if (lowStockCount > 0) "$lowStockCount Menipis" else null,
                                    onClick = onNavigateToRestockPlanner
                                )

                                HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                                // Analisis Pendapatan Kategori
                                FullPageMenuItem(
                                    icon = Icons.Default.Category,
                                    title = "Analisis Pendapatan Kategori",
                                    subtitle = "Laporan omzet, margin keuntungan & kontribusi kategori",
                                    onClick = onNavigateToCategoryRevenue
                                )

                                HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                                // Pengelolaan Staf & Kasir
                                FullPageMenuItem(
                                    icon = Icons.Default.ManageAccounts,
                                    title = "Pengelolaan Staf & Kasir",
                                    subtitle = "Tambah akun staf kasir, atur hak akses, & reset PIN",
                                    onClick = onNavigateToStaffManagement
                                )

                                HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                                // Pengaturan Toko
                                FullPageMenuItem(
                                    icon = Icons.Default.Settings,
                                    title = "Pengaturan Toko",
                                    subtitle = "Profil, struk kasir, target omzet, pajak, backup & reset",
                                    onClick = onNavigateToSettings
                                )
                            }
                        }
                    }
                }

                // 3. Section: Bantuan & Informasi
                Column {
                    Text(
                        text = "BANTUAN & INFORMASI",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            // Panduan Penggunaan
                            FullPageMenuItem(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = "Panduan Penggunaan",
                                subtitle = "Petunjuk alur operasional kasir, stok, & laporan",
                                onClick = { showUserGuideDialog = true }
                            )

                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.7f), thickness = 0.8.dp)

                            // Tentang Aplikasi
                            FullPageMenuItem(
                                icon = Icons.Default.Info,
                                title = "Tentang Aplikasi",
                                subtitle = "Kharismart POS v$versionName • Informasi sistem & pengembang",
                                onClick = { showAboutDialog = true }
                            )
                        }
                    }
                }

                // 4. Section: Akses Sesi
                Column {
                    Text(
                        text = "AKSES SESI",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        // Kunci Aplikasi
                        FullPageMenuItem(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "Kunci Aplikasi",
                            subtitle = "Keluar dari sesi saat ini & kunci layar dengan PIN keamanan",
                            iconColor = StatusDanger,
                            onClick = onLockApp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Footer
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kharismart POS Mobile v$versionName",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Offline First • Toko Kharisma",
                        fontSize = 11.sp,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Dialogs
    if (showUserGuideDialog) {
        UserGuideDialog(onDismiss = { showUserGuideDialog = false })
    }

    if (showAboutDialog) {
        AboutAppDialog(
            versionName = versionName,
            versionCode = versionCode,
            onDismiss = { showAboutDialog = false }
        )
    }
}

@Composable
private fun FullPageMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    iconColor: Color = OceanBluePrimary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (iconColor == StatusDanger) StatusDanger.copy(alpha = 0.12f) else SkyBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (iconColor == StatusDanger) StatusDanger else TextPrimary
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StatusWarningContainer,
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = StatusWarning,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
