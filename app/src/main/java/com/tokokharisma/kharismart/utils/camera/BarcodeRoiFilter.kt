package com.tokokharisma.kharismart.utils.camera

/**
 * Region of Interest (ROI) filtering for the camera barcode scanner.
 * Restricts candidate barcode detections to the central viewfinder reticle overlay,
 * preventing packaging text, background clutter, or neighboring barcodes from being scanned.
 */
object BarcodeRoiFilter {

    /**
     * Checks if the barcode candidate's bounding box is situated inside the central viewfinder box.
     *
     * @param box Bounding box in rotated frame pixel coordinates.
     * @param imageWidth Width of the oriented camera frame in pixels.
     * @param imageHeight Height of the oriented camera frame in pixels.
     * @param horizontalFraction Fraction of frame width covered by the ROI (default 0.65 = 65%).
     * @param verticalFraction Fraction of frame height covered by the ROI (default 0.45 = 45%).
     */
    fun isInsideRoi(
        box: BarcodeBox?,
        imageWidth: Int,
        imageHeight: Int,
        horizontalFraction: Float = 0.65f,
        verticalFraction: Float = 0.45f
    ): Boolean {
        if (box == null || imageWidth <= 0 || imageHeight <= 0) return false

        // Filter out microscopic noise artifacts (< 15 px)
        val minDimension = 15
        if (box.width < minDimension || box.height < minDimension) return false

        // Filter out absurdly oversized full-frame glitch detections
        if (box.width > imageWidth * 0.95f || box.height > imageHeight * 0.90f) return false

        val halfRoiW = (imageWidth * horizontalFraction) / 2f
        val halfRoiH = (imageHeight * verticalFraction) / 2f
        val centerX = imageWidth / 2f
        val centerY = imageHeight / 2f

        val roiLeft = centerX - halfRoiW
        val roiRight = centerX + halfRoiW
        val roiTop = centerY - halfRoiH
        val roiBottom = centerY + halfRoiH

        val bCenterX = box.centerX
        val bCenterY = box.centerY

        // Barcode center point must be inside the central viewfinder reticle
        return bCenterX in roiLeft..roiRight && bCenterY in roiTop..roiBottom
    }

    /**
     * Computes the squared Euclidean distance from the barcode center to the frame center.
     * Used to select the candidate closest to the viewfinder center when multiple candidates exist.
     */
    fun distanceSquaredToCenter(box: BarcodeBox, imageWidth: Int, imageHeight: Int): Float {
        val cx = imageWidth / 2f
        val cy = imageHeight / 2f
        val dx = box.centerX - cx
        val dy = box.centerY - cy
        return dx * dx + dy * dy
    }
}
