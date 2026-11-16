package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.TextSecondary

/**
 * Persistent Bottom Navigation Bar for Kharismart POS.
 * Features WhatsApp-style click inversion (outlined -> filled + contrast color)
 * with a highlighted, distinctive hero button for the primary POS & Cashier feature.
 */
@Composable
fun KharismartBottomBar(
    currentRoute: String,
    onNavigateToDashboard: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToPos: () -> Unit,
    onNavigateToFinance: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    cartBadgeCount: Int = 0
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BackgroundWhite,
        shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Dashboard (Paling Kiri)
            WhatsAppBottomNavItem(
                selectedIcon = Icons.Filled.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard,
                label = "Dashboard",
                isSelected = currentRoute == Screen.Dashboard.route,
                onClick = onNavigateToDashboard,
                modifier = Modifier.weight(1f)
            )

            // 2. Inventaris (Barang)
            WhatsAppBottomNavItem(
                selectedIcon = Icons.Filled.Inventory,
                unselectedIcon = Icons.Outlined.Inventory2,
                label = "Barang",
                isSelected = currentRoute == Screen.Inventory.route,
                onClick = onNavigateToInventory,
                modifier = Modifier.weight(1f)
            )

            // 3. Kasir & POS (Fitur Utama, Paling Mencolok dengan Icon Khusus PointOfSale & Efek Klik Inverted)
            CenterPosHeroNavItem(
                isSelected = currentRoute == Screen.Pos.route,
                onClick = onNavigateToPos,
                cartBadgeCount = cartBadgeCount,
                modifier = Modifier.weight(1.15f)
            )

            // 4. Buku Kas
            WhatsAppBottomNavItem(
                selectedIcon = Icons.Filled.MonetizationOn,
                unselectedIcon = Icons.Outlined.MonetizationOn,
                label = "Buku Kas",
                isSelected = currentRoute == Screen.Finance.route,
                onClick = onNavigateToFinance,
                modifier = Modifier.weight(1f)
            )

            // 5. Riwayat Struk
            WhatsAppBottomNavItem(
                selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
                unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                label = "Riwayat",
                isSelected = currentRoute == Screen.History.route,
                onClick = onNavigateToHistory,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Standard WhatsApp-style navigation item:
 * - Unselected: Outlined icon, neutral color, transparent background
 * - Selected: Solid filled icon, contrast brand color, capsule pill background
 */
@Composable
private fun WhatsAppBottomNavItem(
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBgColor by animateColorAsState(
        targetValue = if (isSelected) SkyBlueContainer else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "pillBgColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) OceanBluePrimary else TextSecondary,
        animationSpec = tween(durationMillis = 200),
        label = "contentColor"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // WhatsApp-style Pill Capsule
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(pillBgColor),
            contentAlignment = Alignment.Center
        ) {
            val iconVector = if (isSelected) selectedIcon else unselectedIcon
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Prominent Kasir & POS Hero item:
 * - Distinctive PointOfSale (cash register) icon
 * - Visual prominence: stands out prominently from standard tabs
 * - Preserves click inversion effect:
 *   - Unselected: Soft SkyBlueContainer, outlined PointOfSale icon, OceanBluePrimary tint
 *   - Selected: Solid OceanBlue gradient container, crisp white filled PointOfSale icon, elevation
 */
@Composable
private fun CenterPosHeroNavItem(
    isSelected: Boolean,
    onClick: () -> Unit,
    cartBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val containerSize by animateDpAsState(
        targetValue = if (isSelected) 46.dp else 42.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroContainerSize"
    )

    val iconSize by animateDpAsState(
        targetValue = if (isSelected) 24.dp else 22.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroIconSize"
    )

    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroElevation"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(containerSize)
                .shadow(elevation = elevation, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    if (isSelected) {
                        Brush.verticalGradient(listOf(SkyBlueLight, OceanBluePrimary, OceanBlueDark))
                    } else {
                        Brush.linearGradient(listOf(SkyBlueContainer, SkyBlueContainer))
                    }
                )
                .border(
                    width = if (isSelected) 2.dp else 1.5.dp,
                    color = if (isSelected) Color.White else OceanBluePrimary.copy(alpha = 0.5f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val iconVector = if (isSelected) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale
            val iconTint = if (isSelected) Color.White else OceanBluePrimary

            if (cartBadgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = if (isSelected) Color.White else OceanBluePrimary,
                            contentColor = if (isSelected) OceanBluePrimary else Color.White
                        ) {
                            Text(
                                text = if (cartBadgeCount > 99) "99+" else cartBadgeCount.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "Kasir & POS",
                        tint = iconTint,
                        modifier = Modifier.size(iconSize)
                    )
                }
            } else {
                Icon(
                    imageVector = iconVector,
                    contentDescription = "Kasir & POS",
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "KASIR",
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            color = OceanBluePrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
