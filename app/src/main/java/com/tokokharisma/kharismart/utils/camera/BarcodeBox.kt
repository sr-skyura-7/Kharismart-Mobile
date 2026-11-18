package com.tokokharisma.kharismart.utils.camera

/**
 * Geometric bounding box for a detected barcode candidate.
 * Decoupled from android.graphics.Rect so that geometric and ROI logic can be
 * thoroughly verified in pure JVM unit tests without Android mock overhead.
 */
data class BarcodeBox(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = kotlin.math.abs(right - left)
    val height: Int get() = kotlin.math.abs(bottom - top)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}
