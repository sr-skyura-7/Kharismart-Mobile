package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.ShoppingCart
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.TextSecondary

/**
 * WhatsApp-style persistent Bottom Navigation Bar for Kharismart POS.
 * Inverts fill and color upon selection:
 * - Unselected: Outlined icon, neutral color, transparent background
 * - Selected: Solid filled icon, contrast brand color, capsule pill background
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

            // 3. Kasir & POS
            WhatsAppBottomNavItem(
                selectedIcon = Icons.Filled.ShoppingCart,
                unselectedIcon = Icons.Outlined.ShoppingCart,
                label = "Kasir",
                isSelected = currentRoute == Screen.Pos.route,
                onClick = onNavigateToPos,
                badgeCount = cartBadgeCount,
                modifier = Modifier.weight(1f)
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

@Composable
private fun WhatsAppBottomNavItem(
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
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

            if (badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = OceanBluePrimary,
                            contentColor = Color.White
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = iconVector,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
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
