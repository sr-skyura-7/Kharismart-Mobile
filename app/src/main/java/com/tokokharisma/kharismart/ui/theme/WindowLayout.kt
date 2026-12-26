package com.tokokharisma.kharismart.ui.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * Klasifikasi lebar layar mengikuti konvensi Material 3 & breakpoint AkasaVrata/SkyFlow:
 * - COMPACT: ponsel potret (< 600dp)
 * - MEDIUM: ponsel lanskap / tablet kecil (600dp..839dp)
 * - EXPANDED: tablet / layar kasir lebar (>= 840dp) — mengaktifkan collapsible sidebar/rail.
 */
enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    val isTabletOrWider: Boolean
        get() = this != COMPACT

    val useNavigationRail: Boolean
        get() = this == EXPANDED

    companion object {
        const val MEDIUM_MIN_DP = 600
        const val EXPANDED_MIN_DP = 840

        fun fromWidthDp(widthDp: Int): WindowWidthClass = when {
            widthDp >= EXPANDED_MIN_DP -> EXPANDED
            widthDp >= MEDIUM_MIN_DP -> MEDIUM
            else -> COMPACT
        }
    }
}

val LocalWindowWidthClass = compositionLocalOf { WindowWidthClass.COMPACT }
