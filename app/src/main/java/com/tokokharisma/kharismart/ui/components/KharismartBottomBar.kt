package com.tokokharisma.kharismart.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import com.tokokharisma.kharismart.domain.model.Role
import com.tokokharisma.kharismart.ui.navigation.Screen
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.DisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.LocalDisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.LocalEffectiveFontScale
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme
import com.tokokharisma.kharismart.ui.theme.OceanBlueDark
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueLight
import com.tokokharisma.kharismart.ui.theme.SkyBlueWhisper
import com.tokokharisma.kharismart.ui.theme.TABULAR_NUMS_FEATURE
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.rememberPrefersReducedMotion

/**
 * Standard content height of the persistent bottom navigation bar surface.
 * Used for aligning screen content directly to the top boundary line (garis batas).
 */
val BottomBarContentHeight = 68.dp

/**
 * Metrik bottom bar yang dihitung proporsional terhadap effective font scale
 * dan DisplayDensityMode (terinspirasi `getBottomNavScale` di AkasaVrata & SkyFlow).
 * Pada skala 1.0x dan STANDARD, seluruh nilai tepat identik dengan desain asli.
 */
data class BottomBarMetrics(
    val scale: Float,
    val contentHeight: Dp,
    val cradleRadius: Dp,
    val shoulderSpread: Dp,
    val protrusionHeight: Dp,
    val buttonBottomFromBarTop: Dp,
    val pillWidth: Dp,
    val pillHeight: Dp,
    val iconSize: Dp,
    val heroSizeUnselected: Dp,
    val heroSizeSelected: Dp,
    val heroIconUnselected: Dp,
    val heroIconSelected: Dp
)

fun computeBottomBarMetrics(
    effectiveFontScale: Float,
    densityMode: DisplayDensityMode = DisplayDensityMode.STANDARD
): BottomBarMetrics {
    val safeFontScale = if (effectiveFontScale.isFinite() && effectiveFontScale > 0f) {
        effectiveFontScale
    } else {
        1.0f
    }
    // Piecewise-linear: 0.80->0.90, 1.00->1.00, 1.50->1.16 (plus subtle density multiplier)
    val fontFactor = if (safeFontScale <= 1.0f) {
        val t = ((safeFontScale - 0.80f) / 0.20f).coerceIn(0f, 1f)
        0.90f + t * 0.10f
    } else {
        val t = ((safeFontScale - 1.0f) / 0.50f).coerceIn(0f, 1f)
        1.00f + t * 0.16f
    }
    val scale = (fontFactor * densityMode.componentScale).coerceIn(0.86f, 1.20f)
    return BottomBarMetrics(
        scale = scale,
        contentHeight = (68f * scale).dp,
        cradleRadius = (45f * scale).dp,
        shoulderSpread = (54f * scale).dp,
        protrusionHeight = (44f * scale).dp,
        buttonBottomFromBarTop = (38f * scale).dp,
        pillWidth = (48f * scale).dp,
        pillHeight = (32f * scale).dp,
        iconSize = (22f * scale).dp,
        heroSizeUnselected = (74f * scale).dp,
        heroSizeSelected = (80f * scale).dp,
        heroIconUnselected = (34f * scale).dp,
        heroIconSelected = (36f * scale).dp
    )
}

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
    val reducedMotion = rememberPrefersReducedMotion()

    // Active tab index across the 5 slots: 0=Dashboard, 1=Barang, 2=Kasir, 3=Buku Kas/Piutang, 4=Riwayat
    val activeTabIndex = when (currentRoute) {
        Screen.Dashboard.route -> 0
        Screen.Inventory.route -> 1
        Screen.Pos.route -> 2
        Screen.Finance.route, Screen.DebtLedger.route -> 3
        Screen.History.route -> 4
        else -> -1
    }

    // Read device navigation bar insets dynamically (supports 3-button, gesture, and tablet insets)
    val navBarInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val metrics = computeBottomBarMetrics(
        effectiveFontScale = LocalEffectiveFontScale.current,
        densityMode = LocalDisplayDensityMode.current
    )

    // Mutable holder updated in-place to avoid 1-frame snap-back flicker and extra recompositions
    // while keeping mid-flight tab switches continuous from the live capsule position.
    val bulgeHolder = remember { BulgeAnimHolder(initialIndex = activeTabIndex) }
    val bulgeAnim = remember { Animatable(1f) }

    LaunchedEffect(activeTabIndex, reducedMotion) {
        if (activeTabIndex == -1 || bulgeHolder.restIndex == -1 || reducedMotion) {
            bulgeHolder.snapTo(activeTabIndex)
            bulgeAnim.snapTo(1f)
            return@LaunchedEffect
        }
        if (bulgeHolder.restIndex == activeTabIndex && !bulgeAnim.isRunning && bulgeAnim.value >= 1f) {
            return@LaunchedEffect
        }
        val wasRunning = bulgeAnim.isRunning
        val startSlot = if (wasRunning) bulgeHolder.lastSlot else (bulgeHolder.restIndex + 0.5f)
        val startBulge = if (wasRunning) bulgeHolder.lastBulgeFrac else 0f
        val endSlot = activeTabIndex + 0.5f
        val distanceSlots = abs(endSlot - startSlot)
        if (distanceSlots < 0.01f && !wasRunning) {
            bulgeHolder.snapTo(activeTabIndex)
            bulgeAnim.snapTo(1f)
            return@LaunchedEffect
        }
        val durationMs = (280f + distanceSlots * 35f).roundToInt().coerceIn(315, 420)
        bulgeHolder.fromSlot = startSlot
        bulgeHolder.toSlot = endSlot
        bulgeHolder.startBulgeFrac = startBulge
        bulgeHolder.targetIndex = activeTabIndex
        bulgeHolder.restIndex = activeTabIndex
        bulgeAnim.snapTo(0f)
        bulgeAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
        bulgeHolder.lastSlot = endSlot
        bulgeHolder.lastBulgeFrac = 0f
    }

    // Height of standard bottom bar navigation content (scaled proportionally)
    val contentHeight = metrics.contentHeight
    // Base bar height including device system navigation insets (where the top border line / garis batas sits)
    val baseBarHeight = contentHeight + navBarInsetBottom

    // Circular cradle curve parameters scaled proportionally with hero button
    val cradleRadius = metrics.cradleRadius
    val shoulderSpread = metrics.shoulderSpread
    val cradleCenterY = 0.dp

    // Vertical headroom reserved inside the Canvas above the flat top edge so the circular dome is never clipped
    val bulgeTopPad = (22f * metrics.scale).dp
    val maxBulgeHeight = (14f * metrics.scale).dp
    val domeRadius = (23f * metrics.scale).dp
    val smoothUnionK = (16f * metrics.scale).dp
    val smoothFadeRange = (6f * metrics.scale).dp

    // Single shared circular active indicator geometry (subpixel-aligned with every tab's icon box)
    val circleSize = (36f * metrics.scale).dp
    val indicatorTopPad = (7f * metrics.scale).dp

    // Vertical protrusion height above the flat bar top edge
    val protrusionHeight = metrics.protrusionHeight
    val totalBarHeight = baseBarHeight + protrusionHeight

    // Position of Kasir button above the cradle trough
    val buttonBottomFromBarTop = metrics.buttonBottomFromBarTop
    val buttonBottomPadding = navBarInsetBottom + (contentHeight - buttonBottomFromBarTop)

    val isDark = LocalIsDarkTheme.current
    val barColor = BackgroundWhite
    val barBorderColor = BorderStroke
    var measuredBarWidthPx by remember { mutableFloatStateOf(0f) }

    // Keep as State (not delegated) so fading reads only happen in graphicsLayer (zero recomposition)
    val indicatorAlphaState = animateFloatAsState(
        targetValue = if (activeTabIndex in listOf(0, 1, 3, 4)) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(200),
        label = "slidingCircleAlpha"
    )

    // Pure draw/layout-phase state provider (zero recomposition per animation frame & stable across tab changes)
    // Returns Triple(centerX, bulgeHeight, targetSlotIndex)
    val bulgeStateProvider = remember(bulgeHolder, bulgeAnim, reducedMotion) {
        { widthPx: Float, rowPadPx: Float, maxBulgePx: Float ->
            val safeW = if (widthPx > 1f) widthPx else measuredBarWidthPx.coerceAtLeast(1f)
            val innerW = (safeW - rowPadPx * 2f).coerceAtLeast(1f)
            val slotW = innerW / 5f
            val t = bulgeAnim.value.coerceIn(0f, 1f)
            if (reducedMotion || bulgeHolder.restIndex == -1 || t >= 1f) {
                val restIdx = if (bulgeHolder.restIndex >= 0) bulgeHolder.restIndex else 0
                val restSlot = restIdx + 0.5f
                bulgeHolder.lastSlot = restSlot
                bulgeHolder.lastBulgeFrac = 0f
                val restCx = rowPadPx + slotW * restSlot
                Triple(restCx, 0f, bulgeHolder.restIndex)
            } else {
                // Smooth cubic-out travel synced with bell dome crest (no snap-jump + long tail crawl)
                val easeX = 1f - (1f - t).pow(2.6f)
                val slotPos = bulgeHolder.fromSlot + (bulgeHolder.toSlot - bulgeHolder.fromSlot) * easeX
                val bell = sin(t.pow(0.75f) * PI).toFloat().coerceAtLeast(0f)
                val carry = bulgeHolder.startBulgeFrac * (1f - t) * (1f - t)
                val heightFrac = (carry + bell * (1f - 0.35f * bulgeHolder.startBulgeFrac)).coerceIn(0f, 1f)
                bulgeHolder.lastSlot = slotPos
                bulgeHolder.lastBulgeFrac = heightFrac
                val cx = rowPadPx + slotW * slotPos
                Triple(cx, heightFrac * maxBulgePx, bulgeHolder.targetIndex)
            }
        }
    }

    val density = LocalDensity.current
    val rowPadPx = with(density) { 4.dp.toPx() }
    val maxBulgePx = with(density) { maxBulgeHeight.toPx() }
    val circleSizePx = with(density) { circleSize.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalBarHeight)
            .onSizeChanged { measuredBarWidthPx = it.width.toFloat() },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Custom Canvas extending upward by bulgeTopPad so the smooth-union circular dome morphs freely above the top edge
        ConcaveBottomBarBackground(
            barBackgroundColor = barColor,
            borderColor = barBorderColor,
            cradleRadius = cradleRadius,
            shoulderSpread = shoulderSpread,
            cradleCenterY = cradleCenterY,
            bulgeTopPad = bulgeTopPad,
            maxBulgeHeight = maxBulgeHeight,
            domeRadius = domeRadius,
            smoothUnionK = smoothUnionK,
            smoothFadeRange = smoothFadeRange,
            bulgeStateProvider = bulgeStateProvider,
            isDarkTheme = isDark,
            modifier = Modifier
                .fillMaxWidth()
                .height(baseBarHeight + bulgeTopPad)
                .align(Alignment.BottomCenter)
        )

        // Base Navigation Bar Content Row (anchored to bottom, unaffected by bulgeTopPad)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(baseBarHeight)
                .align(Alignment.BottomCenter)
        ) {
            // Content area excluding system navigation bar insets (padding BEFORE height so full contentHeight is preserved)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navBarInsetBottom)
                    .height(contentHeight)
            ) {
                // Single shared floating PERFECT CIRCLE riding the bulge contour behind the icons
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = indicatorTopPad)
                        .size(circleSize)
                        .graphicsLayer {
                            val realBarW = measuredBarWidthPx
                            if (realBarW <= 1f) {
                                alpha = 0f
                            } else {
                                val (bulgeCx, bulgeHeight, _) = bulgeStateProvider(realBarW, rowPadPx, maxBulgePx)
                                // Also hide subtly when passing right underneath the center KASIR hero button
                                val barCenter = realBarW / 2f
                                val centerClear = (abs(bulgeCx - barCenter) / (circleSizePx * 0.9f)).coerceIn(0f, 1f)
                                translationX = bulgeCx - circleSizePx / 2f
                                translationY = -bulgeHeight * 0.92f
                                alpha = indicatorAlphaState.value * (0.25f + 0.75f * centerClear)
                            }
                        }
                        .clip(CircleShape)
                        .background(SkyBlueContainer)
                        .border(
                            width = 1.dp,
                            color = OceanBluePrimary.copy(alpha = if (isDark) 0.42f else 0.28f),
                            shape = CircleShape
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(contentHeight)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Top
                ) {
                    // 1. Dashboard (Paling Kiri)
                    WhatsAppBottomNavItem(
                        selectedIcon = Icons.Filled.Dashboard,
                        unselectedIcon = Icons.Outlined.Dashboard,
                        label = "Dashboard",
                        slotIndex = 0,
                        isSelected = currentRoute == Screen.Dashboard.route,
                        metrics = metrics,
                        circleSize = circleSize,
                        indicatorTopPad = indicatorTopPad,
                        maxBulgeHeight = maxBulgeHeight,
                        barWidthPxProvider = { measuredBarWidthPx },
                        bulgeStateProvider = bulgeStateProvider,
                        onClick = onNavigateToDashboard,
                        modifier = Modifier.weight(1f)
                    )

                    // 2. Inventaris (Barang)
                    WhatsAppBottomNavItem(
                        selectedIcon = Icons.Filled.Inventory,
                        unselectedIcon = Icons.Outlined.Inventory2,
                        label = "Barang",
                        slotIndex = 1,
                        isSelected = currentRoute == Screen.Inventory.route,
                        metrics = metrics,
                        circleSize = circleSize,
                        indicatorTopPad = indicatorTopPad,
                        maxBulgeHeight = maxBulgeHeight,
                        barWidthPxProvider = { measuredBarWidthPx },
                        bulgeStateProvider = bulgeStateProvider,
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
                        Spacer(modifier = Modifier.size((56f * metrics.scale).dp))
                    }

                    // 4. Slot ke-4: Buku Kas (Admin) atau Buku Piutang (Kasir)
                    if (userRole == Role.CASHIER) {
                        WhatsAppBottomNavItem(
                            selectedIcon = Icons.Filled.AccountBalanceWallet,
                            unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                            label = "Piutang",
                            slotIndex = 3,
                            isSelected = currentRoute == Screen.DebtLedger.route,
                            metrics = metrics,
                            circleSize = circleSize,
                            indicatorTopPad = indicatorTopPad,
                            maxBulgeHeight = maxBulgeHeight,
                            barWidthPxProvider = { measuredBarWidthPx },
                            bulgeStateProvider = bulgeStateProvider,
                            onClick = onNavigateToDebtLedger,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        WhatsAppBottomNavItem(
                            selectedIcon = Icons.Filled.MonetizationOn,
                            unselectedIcon = Icons.Outlined.MonetizationOn,
                            label = "Buku Kas",
                            slotIndex = 3,
                            isSelected = currentRoute == Screen.Finance.route,
                            metrics = metrics,
                            circleSize = circleSize,
                            indicatorTopPad = indicatorTopPad,
                            maxBulgeHeight = maxBulgeHeight,
                            barWidthPxProvider = { measuredBarWidthPx },
                            bulgeStateProvider = bulgeStateProvider,
                            onClick = onNavigateToFinance,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 5. Riwayat Struk
                    WhatsAppBottomNavItem(
                        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
                        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        label = "Riwayat",
                        slotIndex = 4,
                        isSelected = currentRoute == Screen.History.route,
                        metrics = metrics,
                        circleSize = circleSize,
                        indicatorTopPad = indicatorTopPad,
                        maxBulgeHeight = maxBulgeHeight,
                        barWidthPxProvider = { measuredBarWidthPx },
                        bulgeStateProvider = bulgeStateProvider,
                        onClick = onNavigateToHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Enlarged Floating Hero Kasir Button positioned directly above the circular concave curve
        FloatingPosHeroButton(
            isSelected = isPosSelected,
            metrics = metrics,
            onClick = onNavigateToPos,
            cartBadgeCount = cartBadgeCount,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = buttonBottomPadding)
        )
    }
}

/**
 * Custom Canvas drawing for the bottom bar surface combining:
 * - The signature concentric circular concave cradle for the hero `KASIR` button.
 * - A traveling upward dome ("gembung") morphing contour on the left/right wings when
 *   switching tabs (inspired by `BulgingPillNav` in AkasaVrata & SkyFlow).
 * - Multi-pass ambient top shadow in dark mode & crisp hairline border stroke.
 */
@Composable
private fun ConcaveBottomBarBackground(
    barBackgroundColor: Color,
    borderColor: Color,
    cradleRadius: Dp,
    shoulderSpread: Dp,
    cradleCenterY: Dp,
    bulgeTopPad: Dp,
    maxBulgeHeight: Dp,
    domeRadius: Dp,
    smoothUnionK: Dp,
    smoothFadeRange: Dp,
    bulgeStateProvider: (widthPx: Float, rowPadPx: Float, maxBulgePx: Float) -> Triple<Float, Float, Int>,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val rPx = with(density) { cradleRadius.toPx() }
    val spreadPx = with(density) { shoulderSpread.toPx() }
    val cyLocalPx = with(density) { cradleCenterY.toPx() }
    val topPadPx = with(density) { bulgeTopPad.toPx() }
    val maxBulgePx = with(density) { maxBulgeHeight.toPx() }
    val domeRadiusPx = with(density) { domeRadius.toPx() }
    val baseSmoothKPx = with(density) { smoothUnionK.toPx() }
    val smoothFadeRangePx = with(density) { smoothFadeRange.toPx() }.coerceAtLeast(1f)
    val rowPadPx = with(density) { 4.dp.toPx() }
    val shoulderFadePx = with(density) { 14.dp.toPx() }
    val borderWidthPx = with(density) { (if (isDarkTheme) 0.75.dp else 0.5.dp).toPx() }
    val shadowStroke1Px = with(density) { (if (isDarkTheme) 6.dp else 2.dp).toPx() }
    val shadowStroke2Px = with(density) { (if (isDarkTheme) 3.dp else 1.dp).toPx() }

    val borderStroke = remember(borderWidthPx) { Stroke(width = borderWidthPx, cap = StrokeCap.Butt) }
    val shadowStroke1 = remember(shadowStroke1Px) { Stroke(width = shadowStroke1Px, cap = StrokeCap.Butt) }
    val shadowStroke2 = remember(shadowStroke2Px) { Stroke(width = shadowStroke2Px, cap = StrokeCap.Butt) }
    val topPath = remember { Path() }
    val bodyPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val yBase = topPadPx
        val cyPx = yBase + cyLocalPx

        val (bulgeCx, bulgeHeight, _) = bulgeStateProvider(w, rowPadPx, maxBulgePx)
        val hasBulge = bulgeHeight > 0.15f

        // Smooth-union SDF between the flat horizontal bar top (y >= yBase) and a TRUE circular dome
        // (matching AkasaVrata's BulgingPillNav geometry so the crest is plump and genuinely round).
        val fadeLinear = (bulgeHeight / smoothFadeRangePx).coerceIn(0f, 1f)
        val bulgeFade = fadeLinear * fadeLinear * (3f - 2f * fadeLinear)
        val kSmooth = max(0.01f, baseSmoothKPx * sqrt(fadeLinear))
        val domeCy = yBase - bulgeHeight + domeRadiusPx

        // Exact horizontal half-width outside which the smooth-union dome is guaranteed flat at yBase
        val dyAtBase = (domeRadiusPx - bulgeHeight).coerceAtLeast(0f)
        val outerR = domeRadiusPx + kSmooth
        val activeHalfWidth = if (hasBulge) {
            sqrt((outerR * outerR - dyAtBase * dyAtBase).coerceAtLeast(0f)) + 2f
        } else {
            0f
        }
        val activeMinX = bulgeCx - activeHalfWidth
        val activeMaxX = bulgeCx + activeHalfWidth

        fun signedDist(x: Float, y: Float): Float {
            val dLine = yBase - y // < 0 inside bar body, > 0 above top edge
            val dx = x - bulgeCx
            val dy = y - domeCy
            val dCirc = sqrt(dx * dx + dy * dy) - domeRadiusPx // < 0 inside circle
            val hMix = max(kSmooth - abs(dLine - dCirc), 0f) / kSmooth
            return min(dLine, dCirc) - hMix * hMix * kSmooth * 0.25f
        }

        fun topYAt(x: Float, edgeDist: Float): Float {
            if (!hasBulge || x < activeMinX || x > activeMaxX) return yBase
            // Bisect between safe top headroom and yBase to locate the exact smooth-union boundary
            var lo = max(0.75f, yBase - bulgeHeight - kSmooth * 0.6f)
            var hi = yBase
            repeat(8) {
                val mid = (lo + hi) * 0.5f
                if (signedDist(x, mid) < 0f) {
                    hi = mid
                } else {
                    lo = mid
                }
            }
            val rawLift = max(0f, yBase - ((lo + hi) * 0.5f)) * bulgeFade
            // Smoothly blend to 0 before touching the center cradle fillet so the notch stays concentric
            val edgeLinear = (edgeDist / shoulderFadePx).coerceIn(0f, 1f)
            val edgeFade = edgeLinear * edgeLinear * (3f - 2f * edgeLinear)
            return yBase - rawLift * edgeFade
        }

        // Tangent points where circular cradle meets smooth rounded shoulder fillets:
        val sin30 = 0.500000f
        val cos30 = 0.866025f
        val leftJoinX = (cx - spreadPx).coerceAtLeast(0f)
        val rightJoinX = (cx + spreadPx).coerceAtMost(w)
        val xa = cx - cos30 * rPx
        val ya = cyPx + sin30 * rPx
        val xb = cx + cos30 * rPx
        val yb = cyPx + sin30 * rPx
        val ytrough = cyPx + rPx

        val k = 0.35726f * rPx
        val shoulderWidth = spreadPx - cos30 * rPx
        val L1 = shoulderWidth * 0.52f
        val L2 = shoulderWidth * 0.60f

        val domeSteps = 32
        topPath.reset()
        topPath.apply {
            val startY = topYAt(0f, leftJoinX)
            moveTo(0f, startY)

            if (hasBulge && leftJoinX > 0f && activeMaxX > 0f && activeMinX < leftJoinX) {
                val segStart = activeMinX.coerceIn(0f, leftJoinX)
                val segEnd = activeMaxX.coerceIn(0f, leftJoinX)
                if (segStart > 0f) {
                    lineTo(segStart, yBase)
                }
                val segLen = segEnd - segStart
                if (segLen > 0f) {
                    for (i in 1..domeSteps) {
                        val x = segStart + (i.toFloat() / domeSteps) * segLen
                        lineTo(x, topYAt(x, leftJoinX - x))
                    }
                }
                if (segEnd < leftJoinX) {
                    lineTo(leftJoinX, yBase)
                }
            } else {
                lineTo(leftJoinX, yBase)
            }

            // 1. Left smooth shoulder fillet
            cubicTo(
                x1 = cx - spreadPx + L1, y1 = yBase,
                x2 = xa - L2 * sin30, y2 = ya - L2 * cos30,
                x3 = xa, y3 = ya
            )

            // 2. Left circular arc
            cubicTo(
                x1 = xa + k * sin30, y1 = ya + k * cos30,
                x2 = cx - k, y2 = ytrough,
                x3 = cx, y3 = ytrough
            )

            // 3. Right circular arc
            cubicTo(
                x1 = cx + k, y1 = ytrough,
                x2 = xb - k * sin30, y2 = yb + k * cos30,
                x3 = xb, y3 = yb
            )

            // 4. Right smooth shoulder fillet
            cubicTo(
                x1 = xb + L2 * sin30, y1 = yb - L2 * cos30,
                x2 = cx + spreadPx - L1, y2 = yBase,
                x3 = rightJoinX, y3 = yBase
            )

            if (hasBulge && rightJoinX < w && activeMaxX > rightJoinX && activeMinX < w) {
                val segStart = activeMinX.coerceIn(rightJoinX, w)
                val segEnd = activeMaxX.coerceIn(rightJoinX, w)
                if (segStart > rightJoinX) {
                    lineTo(segStart, yBase)
                }
                val segLen = segEnd - segStart
                if (segLen > 0f) {
                    for (i in 1..domeSteps) {
                        val x = segStart + (i.toFloat() / domeSteps) * segLen
                        lineTo(x, topYAt(x, x - rightJoinX))
                    }
                }
                if (segEnd < w) {
                    lineTo(w, yBase)
                }
            } else {
                lineTo(w, yBase)
            }
        }

        // Full enclosed path for the bottom bar body fill
        bodyPath.reset()
        bodyPath.addPath(topPath)
        bodyPath.lineTo(w, h)
        bodyPath.lineTo(0f, h)
        bodyPath.close()

        if (isDarkTheme) {
            drawPath(
                path = topPath,
                color = Color.Black.copy(alpha = 0.18f),
                style = shadowStroke1
            )
            drawPath(
                path = topPath,
                color = Color.Black.copy(alpha = 0.28f),
                style = shadowStroke2
            )
        }

        drawPath(
            path = bodyPath,
            color = barBackgroundColor
        )

        drawPath(
            path = topPath,
            color = if (isDarkTheme) borderColor else borderColor.copy(alpha = 0.35f),
            style = borderStroke
        )
    }
}

/**
 * Standard navigation item whose icon sits inside the shared sliding circle
 * and rides the traveling circular dome contour smoothly via [graphicsLayer].
 */
@Composable
private fun WhatsAppBottomNavItem(
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    slotIndex: Int,
    isSelected: Boolean,
    metrics: BottomBarMetrics,
    circleSize: Dp,
    indicatorTopPad: Dp,
    maxBulgeHeight: Dp,
    barWidthPxProvider: () -> Float,
    bulgeStateProvider: (widthPx: Float, rowPadPx: Float, maxBulgePx: Float) -> Triple<Float, Float, Int>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current
    val maxBulgePx = with(density) { maxBulgeHeight.toPx() }
    val rowPadPx = with(density) { 4.dp.toPx() }
    val targetContentColor = if (isSelected) OceanBluePrimary else TextSecondary
    val contentColor by animateColorAsState(
        targetValue = targetContentColor,
        animationSpec = if (reducedMotion) tween(0) else tween(180),
        label = "navContentColor"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navIconScale"
    )

    Column(
        modifier = modifier
            .height(metrics.contentHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(top = indicatorTopPad),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Icon container subpixel-aligned with the shared sliding CircleShape indicator
        Box(
            modifier = Modifier
                .size(circleSize)
                .graphicsLayer {
                    val realBarW = barWidthPxProvider()
                    val (bulgeCx, bulgeHeight, targetIdx) = bulgeStateProvider(realBarW, rowPadPx, maxBulgePx)
                    val liftY = if (realBarW > 1f && bulgeHeight > 0.05f) {
                        val slotW = ((realBarW - rowPadPx * 2f) / 5f).coerceAtLeast(1f)
                        val iconCx = rowPadPx + slotW * (slotIndex + 0.5f)
                        val dist = abs(bulgeCx - iconCx)
                        val proximity = (1f - dist / (slotW * 0.85f)).coerceIn(0f, 1f)
                        val factor = if (slotIndex == targetIdx) 0.92f else 0.35f
                        -bulgeHeight * proximity * factor
                    } else {
                        0f
                    }
                    translationY = liftY
                },
            contentAlignment = Alignment.Center
        ) {
            val iconVector = if (isSelected) selectedIcon else unselectedIcon
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier
                    .size(metrics.iconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }

        Spacer(modifier = Modifier.height((2f * metrics.scale).dp))

        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Holds traveling bulge animation coordinates outside Compose snapshot state
 * so starting/interrupting transitions never causes a 1-frame snap-back or extra recomposition.
 */
private class BulgeAnimHolder(initialIndex: Int) {
    var restIndex: Int = initialIndex
    var targetIndex: Int = initialIndex
    var fromSlot: Float = if (initialIndex >= 0) initialIndex + 0.5f else 0.5f
    var toSlot: Float = fromSlot
    var lastSlot: Float = fromSlot
    var startBulgeFrac: Float = 0f
    var lastBulgeFrac: Float = 0f

    fun snapTo(index: Int) {
        restIndex = index
        targetIndex = index
        val slot = if (index >= 0) index + 0.5f else 0.5f
        fromSlot = slot
        toSlot = slot
        lastSlot = slot
        startBulgeFrac = 0f
        lastBulgeFrac = 0f
    }
}

/**
 * Enlarged Prominent Floating Kasir Hero Button:
 * - Scales proportionally via [BottomBarMetrics] so it stays balanced across font/density settings.
 * - Uses GPU [graphicsLayer] scaling instead of animating Dp sizes so tab changes never trigger relayout.
 * - Circular shape with PointOfSale icon and "KASIR" label.
 */
@Composable
private fun FloatingPosHeroButton(
    isSelected: Boolean,
    metrics: BottomBarMetrics,
    onClick: () -> Unit,
    cartBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current
    val selectedProgressState = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "heroSelectedProgress"
    )

    val unselectedScale = (metrics.heroSizeUnselected / metrics.heroSizeSelected).coerceIn(0.8f, 1f)
    val iconUnselectedScale = (metrics.heroIconUnselected / metrics.heroIconSelected).coerceIn(0.8f, 1f)
    val anchorShiftPx = with(density) { (metrics.heroSizeSelected - metrics.heroSizeUnselected).toPx() * 0.5f }

    Box(
        modifier = modifier
            .size(metrics.heroSizeSelected)
            .graphicsLayer {
                val p = selectedProgressState.value
                val s = unselectedScale + (1f - unselectedScale) * p
                scaleX = s
                scaleY = s
                // Keep bottom edge anchored to the same baseline as unselected size shrinks
                translationY = (1f - p) * anchorShiftPx
            }
            .shadow(
                elevation = if (isSelected) 10.dp else 6.dp,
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
        val iconModifier = Modifier
            .size(metrics.heroIconSelected)
            .graphicsLayer {
                val p = selectedProgressState.value.coerceIn(0f, 1f)
                val s = iconUnselectedScale + (1f - iconUnselectedScale) * p
                scaleX = s
                scaleY = s
            }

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
                                fontSize = 10.sp,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS_FEATURE)
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "Kasir & POS",
                        tint = contentColor,
                        modifier = iconModifier
                    )
                }
            } else {
                Icon(
                    imageVector = iconVector,
                    contentDescription = "Kasir & POS",
                    tint = contentColor,
                    modifier = iconModifier
                )
            }

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = "KASIR",
                fontSize = if (isSelected) 11.5.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}
