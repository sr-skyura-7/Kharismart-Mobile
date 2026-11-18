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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.PointOfSale
import com.tokokharisma.kharismart.domain.model.Role
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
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
 * Features:
 * - Dynamic height adjustment adapting to device system navigation bars.
 * - WhatsApp-style click inversion (outlined -> filled + contrast color) for standard tabs.
 * - Proportional Kasir Hero Button:
 *   - Circular hero button with PointOfSale icon and "Kasir" text integrated inside the circle.
 *   - Protrudes dominantly above the bottom bar's top border line.
 *   - Symmetrically balanced with adjacent menu tabs.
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
    cartBadgeCount: Int = 0,
    userRole: String = Role.ADMIN,
    onNavigateToDebtLedger: () -> Unit = {}
) {
    val isPosSelected = currentRoute == Screen.Pos.route

    // Read device navigation bar insets dynamically (supports 3-button, gesture, and tablet insets)
    val navBarInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Comfortable spacious content height (68.dp) + device system navigation insets
    val baseBarHeight = 68.dp + navBarInsetBottom
    // Outer Box height accommodates the protruding DANA-style floating hero button (20.dp above the bar)
    val protrusionHeight = 20.dp
    val totalBarHeight = baseBarHeight + protrusionHeight

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalBarHeight),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Base Navigation Bar Surface (extends to the very bottom of the screen covering system nav area)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(baseBarHeight)
                .align(Alignment.BottomCenter),
            color = BackgroundWhite,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Hanya garis pembatas atas (top hairline divider), tanpa outline di samping maupun di bawah
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    thickness = 1.dp,
                    color = BorderStroke
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = navBarInsetBottom)
                        .align(Alignment.Center),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(horizontal = 4.dp),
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

                        // 3. Kasir Slot (Reserves equal center column space for the floating hero button)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onNavigateToPos
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Invisible placeholder maintaining 5-column symmetry
                            Spacer(modifier = Modifier.size(68.dp))
                        }

                        // 4. Slot ke-4: Buku Kas (Admin) atau Buku Piutang (Kasir)
                        if (userRole == Role.CASHIER) {
                            WhatsAppBottomNavItem(
                                selectedIcon = Icons.Filled.AccountBalanceWallet,
                                unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                                label = "Piutang",
                                isSelected = currentRoute == Screen.DebtLedger.route,
                                onClick = onNavigateToDebtLedger,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            WhatsAppBottomNavItem(
                                selectedIcon = Icons.Filled.MonetizationOn,
                                unselectedIcon = Icons.Outlined.MonetizationOn,
                                label = "Buku Kas",
                                isSelected = currentRoute == Screen.Finance.route,
                                onClick = onNavigateToFinance,
                                modifier = Modifier.weight(1f)
                            )
                        }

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
        }

        // Floating Hero Kasir Button (DANA-style prominent center button)
        FloatingPosHeroButton(
            isSelected = isPosSelected,
            onClick = onNavigateToPos,
            cartBadgeCount = cartBadgeCount,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarInsetBottom + 8.dp)
        )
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
    val pillBgColor = if (isSelected) SkyBlueContainer else Color.Transparent
    val contentColor = if (isSelected) OceanBluePrimary else TextSecondary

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
 * Prominent Floating Kasir Hero Button (DANA Pay reference style):
 * - Substantially enlarged circular hero button with both PointOfSale Icon (30-32dp) and "KASIR" Text label (11.5-12sp) inside the circle.
 * - Sits prominently at the center, protruding ~26dp above the bottom bar top border line.
 * - When Unselected: Soft SkyBlueContainer, outlined PointOfSale icon + bold "KASIR" label, OceanBluePrimary tint.
 * - When Selected: Solid vibrant OceanBlue gradient, crisp pure white filled PointOfSale icon + bold label, elevation.
 */
@Composable
private fun FloatingPosHeroButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    cartBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val buttonSize by animateDpAsState(
        targetValue = if (isSelected) 72.dp else 68.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroButtonSize"
    )

    val iconSize by animateDpAsState(
        targetValue = if (isSelected) 32.dp else 30.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroIconSize"
    )

    val elevation by animateDpAsState(
        targetValue = if (isSelected) 10.dp else 4.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroElevation"
    )

    val ringSize = buttonSize + 6.dp

    Box(
        modifier = modifier
            .size(ringSize)
            .shadow(elevation = elevation, shape = CircleShape)
            .clip(CircleShape)
            .background(BackgroundWhite) // Outer cutout ring matching bar surface
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape)
                .background(
                    if (isSelected) {
                        Brush.verticalGradient(listOf(SkyBlueLight, OceanBluePrimary, OceanBlueDark))
                    } else {
                        Brush.linearGradient(listOf(SkyBlueContainer, SkyBlueContainer))
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else OceanBluePrimary.copy(alpha = 0.4f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val iconVector = if (isSelected) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale
            val contentColor = if (isSelected) Color.White else OceanBluePrimary

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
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
                            tint = contentColor,
                            modifier = Modifier.size(iconSize)
                        )
                    }
                } else {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "Kasir & POS",
                        tint = contentColor,
                        modifier = Modifier.size(iconSize)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "KASIR",
                    fontSize = if (isSelected) 12.sp else 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
