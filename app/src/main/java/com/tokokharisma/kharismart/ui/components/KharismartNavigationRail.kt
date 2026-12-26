package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.R
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TABULAR_NUMS_FEATURE
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.rememberPrefersReducedMotion

private data class RailNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

/**
 * Sidebar/NavigationRail collapsible untuk layar tablet/landscape (`>= 840dp`),
 * terinspirasi oleh `SidebarSlidingNav` pada AkasaVrata & SkyFlow.
 */
@Composable
fun KharismartNavigationRail(
    currentRoute: String,
    currentUser: User,
    collapsed: Boolean,
    cartBadgeCount: Int,
    onToggleCollapse: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToPos: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToFinance: () -> Unit,
    onNavigateToDebtLedger: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLockApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val railWidth by animateDpAsState(
        targetValue = if (collapsed) 74.dp else 232.dp,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "navigationRailWidth"
    )

    val items = remember(currentUser.role, cartBadgeCount) {
        buildList {
            add(
                RailNavItem(
                    route = Screen.Dashboard.route,
                    label = "Dashboard",
                    selectedIcon = Icons.Filled.Dashboard,
                    unselectedIcon = Icons.Outlined.Dashboard
                )
            )
            add(
                RailNavItem(
                    route = Screen.Pos.route,
                    label = "Kasir & POS",
                    selectedIcon = Icons.Filled.PointOfSale,
                    unselectedIcon = Icons.Outlined.PointOfSale,
                    badgeCount = cartBadgeCount
                )
            )
            add(
                RailNavItem(
                    route = Screen.Inventory.route,
                    label = "Barang & Stok",
                    selectedIcon = Icons.Filled.Inventory,
                    unselectedIcon = Icons.Outlined.Inventory2
                )
            )
            if (currentUser.role == Role.CASHIER) {
                add(
                    RailNavItem(
                        route = Screen.DebtLedger.route,
                        label = "Buku Piutang",
                        selectedIcon = Icons.Filled.AccountBalanceWallet,
                        unselectedIcon = Icons.Outlined.AccountBalanceWallet
                    )
                )
            } else {
                add(
                    RailNavItem(
                        route = Screen.Finance.route,
                        label = "Buku Kas",
                        selectedIcon = Icons.Filled.MonetizationOn,
                        unselectedIcon = Icons.Outlined.MonetizationOn
                    )
                )
            }
            add(
                RailNavItem(
                    route = Screen.History.route,
                    label = "Riwayat Struk",
                    selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
                    unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong
                )
            )
            if (currentUser.role == Role.ADMIN) {
                add(
                    RailNavItem(
                        route = Screen.Settings.route,
                        label = "Pengaturan",
                        selectedIcon = Icons.Filled.Settings,
                        unselectedIcon = Icons.Outlined.Settings
                    )
                )
            }
        }
    }

    val routeActions = mapOf(
        Screen.Dashboard.route to onNavigateToDashboard,
        Screen.Pos.route to onNavigateToPos,
        Screen.Inventory.route to onNavigateToInventory,
        Screen.Finance.route to onNavigateToFinance,
        Screen.DebtLedger.route to onNavigateToDebtLedger,
        Screen.History.route to onNavigateToHistory,
        Screen.Settings.route to onNavigateToSettings
    )

    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(railWidth)
                .fillMaxHeight()
                .background(BackgroundWhite)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (collapsed) 10.dp else 12.dp, vertical = 12.dp)
        ) {
            // Header: klik logo untuk buka saat collapsed, klik '<' untuk tutup saat expanded
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (collapsed) {
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleCollapse)
                    } else {
                        Modifier.weight(1f)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_km_logo),
                            contentDescription = if (collapsed) "Buka Sidebar" else "Kharismart",
                            tint = OceanBluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = !collapsed,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(100))
                    ) {
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                text = "Kharismart",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "POS Offline",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (!collapsed) {
                    IconButton(
                        onClick = onToggleCollapse,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Tutup Sidebar",
                            tint = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = BorderStroke)
            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable navigation items
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val onClick = routeActions[item.route] ?: {}
                    RailItemRow(
                        item = item,
                        isSelected = isSelected,
                        collapsed = collapsed,
                        reducedMotion = reducedMotion,
                        onClick = onClick
                    )
                }
            }

            HorizontalDivider(color = BorderStroke)
            Spacer(modifier = Modifier.height(10.dp))

            // Footer kompak: user info + lock button
            if (collapsed) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SkyBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser.name.firstOrNull()?.uppercase() ?: "K",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary
                        )
                    }
                    IconButton(
                        onClick = onLockApp,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StatusDanger.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Kunci Aplikasi",
                            tint = StatusDanger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, BorderStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SkyBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.name.firstOrNull()?.uppercase() ?: "K",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (currentUser.role == Role.ADMIN) "Admin" else "Kasir",
                                fontSize = 10.5.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = onLockApp,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Kunci Aplikasi",
                                tint = StatusDanger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Crisp divider separating rail from screen content
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(BorderStroke)
        )
    }
}

@Composable
private fun RailItemRow(
    item: RailNavItem,
    isSelected: Boolean,
    collapsed: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) SkyBlueContainer else Color.Transparent,
        animationSpec = if (reducedMotion) tween(0) else tween(180),
        label = "railItemBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) OceanBluePrimary else TextSecondary,
        animationSpec = if (reducedMotion) tween(0) else tween(180),
        label = "railItemContent"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) OceanBluePrimary.copy(alpha = 0.28f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start
    ) {
        if (!collapsed && isSelected) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(OceanBluePrimary)
            )
            Spacer(modifier = Modifier.width(9.dp))
        } else if (!collapsed) {
            Spacer(modifier = Modifier.width(12.dp))
        }

        if (item.badgeCount > 0) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = OceanBluePrimary,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                        )
                    }
                }
            ) {
                Icon(
                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
        } else {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
        }

        if (!collapsed) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = item.label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) OceanBluePrimary else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 10.dp)
            )
        }
    }
}
