package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.ui.theme.WindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowLayoutTest {

    @Test
    fun fromWidthDp_classifiesCompactMediumAndExpandedCorrectly() {
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidthDp(360))
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidthDp(599))
        assertFalse(WindowWidthClass.COMPACT.isTabletOrWider)
        assertFalse(WindowWidthClass.COMPACT.useNavigationRail)

        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(600))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(839))
        assertTrue(WindowWidthClass.MEDIUM.isTabletOrWider)
        assertFalse(WindowWidthClass.MEDIUM.useNavigationRail)

        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidthDp(840))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidthDp(1280))
        assertTrue(WindowWidthClass.EXPANDED.isTabletOrWider)
        assertTrue(WindowWidthClass.EXPANDED.useNavigationRail)
    }
}
