package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary

enum class NotificationType {
    SUCCESS,
    ERROR,
    WARNING,
    INFO
}

/**
 * Mendeteksi tipe notifikasi dari pesan teks untuk menentukan warna tema, icon, dan judul.
 */
fun detectNotificationType(message: String): NotificationType {
    val lower = message.lowercase()
    return when {
        lower.contains("gagal") || lower.contains("error") || lower.contains("tidak valid") ||
                lower.contains("salah") || lower.contains("ditolak") -> NotificationType.ERROR

        lower.contains("peringatan") || lower.contains("menipis") || lower.contains("melebihi") ||
                lower.contains("kurang") || lower.contains("habis") -> NotificationType.WARNING

        lower.contains("berhasil") || lower.contains("sukses") || lower.contains("ditambahkan") ||
                lower.contains("disimpan") || lower.contains("selesai") || lower.contains("diperbarui") ||
                lower.contains("dikosongkan") || lower.contains("tercatat") -> NotificationType.SUCCESS

        else -> NotificationType.INFO
    }
}

/**
 * Tampilan kartu notifikasi popup modern dan informatif khas tema Kharismart.
 */
@Composable
fun KharismartNotificationCard(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    type: NotificationType = detectNotificationType(message),
    modifier: Modifier = Modifier
) {
    val (accentColor, containerTint, iconVector, defaultTitle) = when (type) {
        NotificationType.SUCCESS -> Quadruple(
            StatusSafe,
            StatusSafe.copy(alpha = 0.14f),
            Icons.Default.CheckCircle,
            "Berhasil"
        )
        NotificationType.ERROR -> Quadruple(
            StatusDanger,
            StatusDanger.copy(alpha = 0.14f),
            Icons.Default.ErrorOutline,
            "Pemberitahuan"
        )
        NotificationType.WARNING -> Quadruple(
            StatusWarning,
            StatusWarning.copy(alpha = 0.16f),
            Icons.Default.WarningAmber,
            "Peringatan"
        )
        NotificationType.INFO -> Quadruple(
            OceanBluePrimary,
            SkyBlueContainer,
            Icons.Default.Info,
            "Informasi"
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = BackgroundWhite,
        shadowElevation = 8.dp,
        tonalElevation = 4.dp,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Illuminated Circle Icon Badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Textual Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = defaultTitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1
                )
                Text(
                    text = message,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            // Optional Action or Dismiss
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.width(6.dp))
                TextButton(
                    onClick = onAction,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = actionLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = accentColor
                    )
                }
            } else if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Drop-in replacement for standard Scaffold snackbarHost with Kharismart branding.
 */
@Composable
fun KharismartSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data: SnackbarData ->
        KharismartNotificationCard(
            message = data.visuals.message,
            actionLabel = data.visuals.actionLabel,
            onAction = { data.performAction() },
            onDismiss = { data.dismiss() }
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
