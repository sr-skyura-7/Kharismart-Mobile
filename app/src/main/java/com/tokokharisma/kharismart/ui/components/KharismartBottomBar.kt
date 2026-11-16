package com.tokokharisma.kharismart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary

/**
 * Persistent Bottom Navigation Bar for Kharismart POS.
 * Stays visible across all main screens (Dashboard, Barang, Kasir, Buku Kas, Riwayat).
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
        shadowElevation = 12.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Dashboard (Paling Kiri)
            BottomMenuItem(
                icon = Icons.Default.Dashboard,
                label = "Dashboard",
                isSelected = currentRoute == Screen.Dashboard.route,
                onClick = onNavigateToDashboard,
                modifier = Modifier.weight(1f)
            )

            // 2. Inventaris (Barang)
            BottomMenuItem(
                icon = Icons.Default.Inventory,
                label = "Barang",
                isSelected = currentRoute == Screen.Inventory.route,
                onClick = onNavigateToInventory,
                modifier = Modifier.weight(1f)
            )

            // 3. Kasir & POS (Center Hero Button)
            CenterPosHeroButton(
                isSelected = currentRoute == Screen.Pos.route,
                cartBadgeCount = cartBadgeCount,
                onClick = onNavigateToPos,
                modifier = Modifier.weight(1.2f)
            )

            // 4. Buku Kas
            BottomMenuItem(
                icon = Icons.Default.MonetizationOn,
                label = "Buku Kas",
                isSelected = currentRoute == Screen.Finance.route,
                onClick = onNavigateToFinance,
                modifier = Modifier.weight(1f)
            )

            // 5. Riwayat Struk
            BottomMenuItem(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                label = "Riwayat",
                isSelected = currentRoute == Screen.History.route,
                onClick = onNavigateToHistory,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomMenuItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) SkyBlueContainer else SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) OceanBluePrimary else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) OceanBluePrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CenterPosHeroButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    cartBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isSelected) {
                            listOf(SkyBlueLight, OceanBluePrimary, OceanBlueDark)
                        } else {
                            listOf(SkyBlueLight.copy(alpha = 0.85f), OceanBluePrimary, OceanBlueDark)
                        }
                    )
                )
                .border(
                    width = if (isSelected) 3.dp else 2.dp,
                    color = if (isSelected) Color.White else SkyBlueContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (cartBadgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = Color.White,
                            contentColor = OceanBluePrimary
                        ) {
                            Text(text = cartBadgeCount.toString(), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Kasir & POS",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Kasir & POS",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "KASIR",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = OceanBluePrimary
        )
    }
}
