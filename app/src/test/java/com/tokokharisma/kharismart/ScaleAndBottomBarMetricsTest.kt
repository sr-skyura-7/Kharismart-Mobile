package com.tokokharisma.kharismart

import androidx.compose.ui.unit.dp
import com.tokokharisma.kharismart.ui.components.computeBottomBarMetrics
import com.tokokharisma.kharismart.ui.theme.AppScaleConfig
import com.tokokharisma.kharismart.ui.theme.DisplayDensityMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScaleAndBottomBarMetricsTest {

    @Test
    fun clampFontScaleMultiplier_respectsBoundsAndSteps() {
        assertEquals(0.80f, AppScaleConfig.clampFontScaleMultiplier(0.50f), 0.001f)
        assertEquals(1.35f, AppScaleConfig.clampFontScaleMultiplier(1.80f), 0.001f)
        assertEquals(1.00f, AppScaleConfig.clampFontScaleMultiplier(Float.NaN), 0.001f)
        assertEquals(1.15f, AppScaleConfig.clampFontScaleMultiplier(1.14f), 0.001f)
        assertEquals(1.20f, AppScaleConfig.clampFontScaleMultiplier(1.18f), 0.001f)
    }

    @Test
    fun clampEffectiveFontScale_capsCombinedSystemAndAppScale() {
        assertEquals(1.50f, AppScaleConfig.clampEffectiveFontScale(1.3f, 1.30f), 0.001f)
        assertTrue(AppScaleConfig.isEffectiveScaleClamped(1.3f, 1.30f))
        assertEquals(1.15f, AppScaleConfig.clampEffectiveFontScale(1.0f, 1.15f), 0.001f)
        assertFalse(AppScaleConfig.isEffectiveScaleClamped(1.0f, 1.15f))
        assertEquals(0.80f, AppScaleConfig.clampEffectiveFontScale(0.85f, 0.80f), 0.001f)
        assertTrue(AppScaleConfig.isEffectiveScaleClamped(0.85f, 0.80f))
    }

    @Test
    fun bottomBarMetrics_matchesExactBaselineAtDefault() {
        val m = computeBottomBarMetrics(1.0f, DisplayDensityMode.STANDARD)
        assertEquals(1.0f, m.scale, 0.001f)
        assertEquals(68.dp, m.contentHeight)
        assertEquals(45.dp, m.cradleRadius)
        assertEquals(48.dp, m.pillWidth)
        assertEquals(74.dp, m.heroSizeUnselected)
        assertEquals(80.dp, m.heroSizeSelected)
    }

    @Test
    fun bottomBarMetrics_scalesProportionallyAndClamps() {
        val small = computeBottomBarMetrics(0.80f, DisplayDensityMode.COMPACT)
        val large = computeBottomBarMetrics(1.50f, DisplayDensityMode.COMFORTABLE)

        assertTrue(small.scale in 0.86f..0.95f)
        assertTrue(small.contentHeight < 68.dp)

        assertTrue(large.scale in 1.10f..1.20f)
        assertTrue(large.contentHeight > 68.dp)
        assertTrue(large.heroSizeSelected > 80.dp)
    }
}
