package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.theme.BorderStroke as ThemeBorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper

/**
 * Reusable user avatar that displays:
 * 1. User photo if available and file exists.
 * 2. Initials (e.g. "AF", "HK") inside a styled circle if photo is absent.
 * Optionally displays a small camera badge or handles tap to change photo.
 */
@Composable
fun UserAvatarView(
    user: User?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val photoFile = remember(user?.photo) {
        ImageStorageHelper.getPhotoFile(context, user?.photo)
    }

    val clickableModifier = if (onClick != null) {
        modifier.clip(CircleShape).clickable(onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = clickableModifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (photoFile != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoFile)
                    .crossfade(true)
                    .build(),
                contentDescription = user?.name ?: "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.5.dp, ThemeBorderStroke, CircleShape)
            )
        } else {
            val initials = remember(user?.name) {
                val name = user?.name?.trim() ?: "User"
                val parts = name.split("\\s+".toRegex()).filter { it.isNotBlank() }
                when {
                    parts.isEmpty() -> "U"
                    parts.size == 1 -> parts[0].take(2).uppercase()
                    else -> "${parts[0].first()}${parts[1].first()}".uppercase()
                }
            }
            val isAdmin = user?.role == Role.ADMIN
            val bg = if (isAdmin) SkyBlueContainer else SurfaceVariant
            val textColor = if (isAdmin) OceanBluePrimary else TextSecondary
            val fontSize = (size.value * 0.38f).coerceAtLeast(10f).sp

            Surface(
                shape = CircleShape,
                color = bg,
                border = BorderStroke(1.5.dp, ThemeBorderStroke),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = initials,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }

        if (showCameraBadge) {
            val badgeSize = (size.value * 0.36f).coerceIn(14f, 22f).dp
            val iconSize = (badgeSize.value * 0.6f).dp
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(OceanBluePrimary)
                    .border(1.dp, Color.White, CircleShape)
                    .align(Alignment.BottomEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Ganti Foto",
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}
