package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import com.tokokharisma.kharismart.utils.notification.NotificationEvent
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.StatusDangerContainer
import com.tokokharisma.kharismart.ui.theme.StatusDangerText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusSafeContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafeText
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.StatusWarningContainer
import com.tokokharisma.kharismart.ui.theme.StatusWarningText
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
    val (accentColor, titleTextColor, containerTint, iconVector, defaultTitle) = when (type) {
        NotificationType.SUCCESS -> Quintuple(
            StatusSafe,
            StatusSafeText,
            StatusSafeContainer,
            Icons.Default.CheckCircle,
            "Berhasil"
        )
        NotificationType.ERROR -> Quintuple(
            StatusDanger,
            StatusDangerText,
            StatusDangerContainer,
            Icons.Default.ErrorOutline,
            "Pemberitahuan"
        )
        NotificationType.WARNING -> Quintuple(
            StatusWarning,
            StatusWarningText,
            StatusWarningContainer,
            Icons.Default.WarningAmber,
            "Peringatan"
        )
        NotificationType.INFO -> Quintuple(
            OceanBluePrimary,
            OceanBluePrimary,
            SkyBlueContainer,
            Icons.Default.Info,
            "Informasi"
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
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

            // Textual Content dengan Kontras Tinggi (Inclusive Readability)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = defaultTitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor,
                    maxLines = 1
                )
                Text(
                    text = message,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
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
                        color = titleTextColor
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
 * Drop-in bridge for standard Scaffold snackbarHost with Kharismart branding.
 * Meneruskan panggilan snackbar lokal ke KharismartNotificationManager terpusat sehingga
 * notifikasi dirender secara konsisten di root window aplikasi dan tidak terputus saat navigasi antar-layar.
 */
@Composable
fun KharismartSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val currentData = hostState.currentSnackbarData
    LaunchedEffect(currentData) {
        if (currentData != null) {
            val message = currentData.visuals.message
            val actionLabel = currentData.visuals.actionLabel
            val duration = if (actionLabel != null) 6000L else 3500L
            KharismartNotificationManager.emit(
                message = message,
                actionLabel = actionLabel,
                durationMillis = duration,
                onAction = { currentData.performAction() }
            )
            currentData.dismiss()
        }
    }
}

/**
 * Host notifikasi global aplikasi Kharismart.
 * Diletakkan di root Activity/NavGraph sehingga selalu melayang di posisi paling atas layar fisik (TopCenter),
 * bebas dari pergeseran layout atau dispose saat berpindah layar (persistent cross-screen).
 */
@Composable
fun KharismartGlobalNotificationHost(
    modifier: Modifier = Modifier
) {
    var activeEvent by remember { mutableStateOf<NotificationEvent?>(null) }
    var displayedEvent by remember { mutableStateOf<NotificationEvent?>(null) }

    LaunchedEffect(Unit) {
        KharismartNotificationManager.events.collectLatest { event ->
            activeEvent = event
            displayedEvent = event
            delay(event.durationMillis)
            if (activeEvent?.id == event.id) {
                activeEvent = null
            }
        }
    }

    if (activeEvent != null || displayedEvent != null) {
        Popup(
            alignment = Alignment.TopCenter,
            properties = PopupProperties(
                focusable = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedVisibility(
                    visible = activeEvent != null,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(animationSpec = tween(220)),
                    exit = slideOutVertically(
                        targetOffsetY = { -it },
                        animationSpec = tween(220)
                    ) + fadeOut(animationSpec = tween(180))
                ) {
                    DisposableEffect(Unit) {
                        onDispose {
                            displayedEvent = null
                        }
                    }

                    displayedEvent?.let { event ->
                        KharismartNotificationCard(
                            message = event.message,
                            actionLabel = event.actionLabel,
                            type = event.type ?: detectNotificationType(event.message),
                            onAction = {
                                event.onAction?.invoke()
                                activeEvent = null
                            },
                            onDismiss = {
                                activeEvent = null
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
