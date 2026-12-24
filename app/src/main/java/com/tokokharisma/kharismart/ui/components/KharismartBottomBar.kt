package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueWhisper
import com.tokokharisma.kharismart.ui.theme.TextSecondary

/**
 * Standard content height of the persistent bottom navigation bar surface.
 * Used for aligning screen content directly to the top boundary line (garis batas).
 */
val BottomBarContentHeight = 68.dp

/**
 * Current base height of the persistent bottom navigation bar (0.dp on non-tab routes).
 * Use inside scrollable list bottom padding/spacers so content clears the bottom bar at rest.
 */
val LocalBottomBarBaseHeight = compositionLocalOf { 0.dp }

/**
 * Lambda returning the bottom bar visibility progress (0f = hidden, 1f = visible).
 * Read only inside layout/placement (`offset { }`) or draw (`graphicsLayer { }`) phases
 * to avoid recomposing screens on every animation frame.
 */
val LocalBottomBarVisibility = compositionLocalOf<() -> Float> { { 0f } }

/**
 * Smoothly shifts floating controls (FABs, cart bars) upward above the bottom bar
 * in the placement phase only (zero recomposition, zero re-measure of sibling lists).
 */
@Composable
fun Modifier.offsetAboveBottomBar(): Modifier {
    val baseHeight = LocalBottomBarBaseHeight.current
    val visibility = LocalBottomBarVisibility.current
    val baseHeightPx = with(LocalDensity.current) { baseHeight.toPx() }
    return this.offset {
        IntOffset(0, -(baseHeightPx * visibility()).roundToInt())
    }
}

/**
 * Persistent Bottom Navigation Bar for Kharismart POS.
 * Features:
 * - Lengkungan melengkung halus konsentris yang mengikuti bentuk lingkaran icon/menu kasir.
 * - Margin lengkungan dikurangi 2-3 dp (cradleRadius 45dp) agar jarak ke tombol kasir pas dan tidak terlalu jauh.
 * - Tampilan layar diatur agar menempel tepat pada garis batas (boundary line).
 * - Transisi bahu lengkungan halus (C1 continuous Bezier fillets) tanpa sudut tajam.
 * - Ukuran menu kasir hero (74dp - 80dp) yang dominan dan ergonomis.
 * - Dynamic height adjustment adapting to device system navigation bars.
 * - WhatsApp-style click inversion (outlined -> filled + contrast color) for standard tabs.
 * - Fully responsive, theme-aware, and hardware accelerated without convex path limitations.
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

    // Height of standard bottom bar navigation content
    val contentHeight = BottomBarContentHeight
    // Base bar height including device system navigation insets (where the top border line / garis batas sits)
    val baseBarHeight = contentHeight + navBarInsetBottom

    // Circular cradle curve parameters:
    // cradleRadius is set to 45.dp (reduced by 3.dp from 48.dp) so the margin is 2-3 dp tighter and closer to the button.
    val cradleRadius = 45.dp
    val shoulderSpread = 54.dp
    val cradleCenterY = 0.dp

    // Vertical protrusion height above the flat bar top edge
    val protrusionHeight = 44.dp
    val totalBarHeight = baseBarHeight + protrusionHeight

    // Position of Kasir button: bottom sits at 38.dp from the flat top line (7.dp above the 45.dp cradle trough)
    val buttonBottomFromBarTop = 38.dp
    val buttonBottomPadding = navBarInsetBottom + (contentHeight - buttonBottomFromBarTop)

    val isDark = isSystemInDarkTheme()
    val barColor = BackgroundWhite
    val barBorderColor = BorderStroke

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalBarHeight),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Base Navigation Bar Container with Circular Concave Center
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(baseBarHeight)
                .align(Alignment.BottomCenter)
        ) {
            // Custom Canvas rendering the circular cradle notch with smooth fillets
            ConcaveBottomBarBackground(
                barBackgroundColor = barColor,
                borderColor = barBorderColor,
                cradleRadius = cradleRadius,
                shoulderSpread = shoulderSpread,
                cradleCenterY = cradleCenterY,
                isDarkTheme = isDark,
                modifier = Modifier.matchParentSize()
            )

            // Content row for 4 primary tabs + center empty slot
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navBarInsetBottom)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(contentHeight)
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

                    // 3. Kasir Slot (Reserves equal center column space for the enlarged floating hero button)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(contentHeight)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onNavigateToPos
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Spacer(modifier = Modifier.size(56.dp))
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

        // Enlarged Floating Hero Kasir Button positioned directly above the circular concave curve
        FloatingPosHeroButton(
            isSelected = isPosSelected,
            onClick = onNavigateToPos,
            cartBadgeCount = cartBadgeCount,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = buttonBottomPadding)
        )
    }
}

/**
 * Custom Canvas drawing for the bottom bar surface with a smooth circular cradle.
 * Features:
 * - Perfectly smooth, non-sharp shoulder fillets transitioning from the horizontal bar top into the cradle.
 * - Circular arc segment following the exact round contour of the Kasir button.
 * - Multi-pass ambient top shadow outlining the curved contour.
 * - Solid theme-aware surface fill.
 * - Crisp 1dp hairline border stroke along the entire top curved contour.
 */
@Composable
private fun ConcaveBottomBarBackground(
    barBackgroundColor: Color,
    borderColor: Color,
    cradleRadius: Dp,
    shoulderSpread: Dp,
    cradleCenterY: Dp,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val rPx = with(density) { cradleRadius.toPx() }
    val spreadPx = with(density) { shoulderSpread.toPx() }
    val cyPx = with(density) { cradleCenterY.toPx() }
    val borderWidthPx = with(density) { (if (isDarkTheme) 0.75.dp else 0.5.dp).toPx() }
    val shadowStroke1Px = with(density) { (if (isDarkTheme) 6.dp else 2.dp).toPx() }
    val shadowStroke2Px = with(density) { (if (isDarkTheme) 3.dp else 1.dp).toPx() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Tangent points where circular cradle meets smooth rounded shoulder fillets:
        // cos(30 deg) = 0.866025, sin(30 deg) = 0.500000
        val sin30 = 0.500000f
        val cos30 = 0.866025f
        val xa = cx - cos30 * rPx
        val ya = cyPx + sin30 * rPx
        val xb = cx + cos30 * rPx
        val yb = cyPx + sin30 * rPx
        val ytrough = cyPx + rPx

        // Circular arc Bezier control factor: k = (4/3) * tan(15 deg) * rPx (standard circular arc approximation)
        val k = 0.35726f * rPx

        // Smooth shoulder fillet control handle lengths:
        val shoulderWidth = spreadPx - cos30 * rPx
        val L1 = shoulderWidth * 0.52f
        val L2 = shoulderWidth * 0.60f

        val topPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(cx - spreadPx, 0f)

            // 1. Left smooth shoulder fillet (tangent to horizontal line at start, tangent to circle at end)
            cubicTo(
                x1 = cx - spreadPx + L1, y1 = 0f,
                x2 = xa - L2 * sin30, y2 = ya - L2 * cos30,
                x3 = xa, y3 = ya
            )

            // 2. Left circular arc (exactly follows the circular Kasir button contour down to the trough)
            cubicTo(
                x1 = xa + k * sin30, y1 = ya + k * cos30,
                x2 = cx - k, y2 = ytrough,
                x3 = cx, y3 = ytrough
            )

            // 3. Right circular arc (symmetric circular contour from trough up to right shoulder)
            cubicTo(
                x1 = cx + k, y1 = ytrough,
                x2 = xb - k * sin30, y2 = yb + k * cos30,
                x3 = xb, y3 = yb
            )

            // 4. Right smooth shoulder fillet (symmetric transition back into horizontal line)
            cubicTo(
                x1 = xb + L2 * sin30, y1 = yb - L2 * cos30,
                x2 = cx + spreadPx - L1, y2 = 0f,
                x3 = cx + spreadPx, y3 = 0f
            )

            lineTo(w, 0f)
        }

        // Full enclosed path for the bottom bar body fill
        val bodyPath = Path().apply {
            addPath(topPath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        // In dark theme, draw subtle ambient top shadow for depth.
        // In light theme, skip drawing black shadow stroke along the topPath to prevent dark bleeding and thick border appearance.
        if (isDarkTheme) {
            val shadowAlpha1 = 0.18f
            val shadowAlpha2 = 0.28f
            drawPath(
                path = topPath,
                color = Color.Black.copy(alpha = shadowAlpha1),
                style = Stroke(width = shadowStroke1Px, cap = StrokeCap.Butt)
            )
            drawPath(
                path = topPath,
                color = Color.Black.copy(alpha = shadowAlpha2),
                style = Stroke(width = shadowStroke2Px, cap = StrokeCap.Butt)
            )
        }

        // Draw solid background surface
        drawPath(
            path = bodyPath,
            color = barBackgroundColor
        )

        // Draw top hairline border stroke
        drawPath(
            path = topPath,
            color = if (isDarkTheme) borderColor else borderColor.copy(alpha = 0.35f),
            style = Stroke(width = borderWidthPx, cap = StrokeCap.Butt)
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
                .width(48.dp)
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
 * Enlarged Prominent Floating Kasir Hero Button:
 * - Enlarged size (74dp unselected / 80dp selected) for maximum accessibility, prominence, and ergonomics.
 * - Circular shape with PointOfSale icon (34-36dp) and "KASIR" label (12.5-13.5sp ExtraBold).
 * - Positioned proudly above the circular cradle curve with uniform clearance.
 * - When Unselected: Soft SkyBlueContainer gradient, OceanBluePrimary tint, 2dp border, 6dp shadow.
 * - When Selected: Solid vibrant OceanBlue gradient, crisp pure white icon + bold label, 2.5dp border, 10dp glowing shadow.
 */
@Composable
private fun FloatingPosHeroButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    cartBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val buttonSize by animateDpAsState(
        targetValue = if (isSelected) 80.dp else 74.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroButtonSize"
    )

    val iconSize by animateDpAsState(
        targetValue = if (isSelected) 36.dp else 34.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroIconSize"
    )

    val elevation by animateDpAsState(
        targetValue = if (isSelected) 10.dp else 6.dp,
        animationSpec = tween(durationMillis = 200),
        label = "heroElevation"
    )

    Box(
        modifier = modifier
            .size(buttonSize)
            .shadow(
                elevation = elevation,
                shape = CircleShape,
                spotColor = if (isSelected) OceanBluePrimary else Color.Black.copy(alpha = 0.22f),
                ambientColor = if (isSelected) OceanBluePrimary else Color.Black.copy(alpha = 0.12f)
            )
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    Brush.verticalGradient(listOf(SkyBlueLight, OceanBluePrimary, OceanBlueDark))
                } else {
                    Brush.verticalGradient(listOf(SkyBlueWhisper, SkyBlueContainer))
                }
            )
            .border(
                width = if (isSelected) 2.5.dp else 2.dp,
                color = if (isSelected) Color.White.copy(alpha = 0.95f) else OceanBluePrimary.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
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
                                fontSize = 10.5.sp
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
                fontSize = if (isSelected) 13.5.sp else 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
