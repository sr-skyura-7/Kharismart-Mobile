package com.tokokharisma.kharismart.utils.camera

/**
 * Representation of a raw barcode candidate detected in a camera frame.
 */
data class ScannedBarcodeCandidate(
    val rawValue: String?,
    val format: Int,
    val box: BarcodeBox?
)

/**
 * Evaluates all barcode candidates detected in a frame, applying:
 * 1. String sanity & whitespace trimming
 * 2. Format & checksum integrity validation ([BarcodeValidator])
 * 3. Region of Interest containment ([BarcodeRoiFilter])
 * 4. Closest distance to viewfinder center prioritization
 */
object BarcodeCandidateSelector {

    fun selectBestCandidate(
        candidates: List<ScannedBarcodeCandidate>,
        imageWidth: Int,
        imageHeight: Int,
        horizontalFraction: Float = 0.65f,
        verticalFraction: Float = 0.45f
    ): String? {
        var bestCandidate: String? = null
        var minDistanceSq = Float.MAX_VALUE

        for (candidate in candidates) {
            val raw = candidate.rawValue?.trim() ?: continue
            if (!BarcodeValidator.isValidBarcode(raw, candidate.format)) {
                continue
            }

            val box = candidate.box ?: continue
            if (!BarcodeRoiFilter.isInsideRoi(
                    box = box,
                    imageWidth = imageWidth,
                    imageHeight = imageHeight,
                    horizontalFraction = horizontalFraction,
                    verticalFraction = verticalFraction
                )
            ) {
                continue
            }

            val distSq = BarcodeRoiFilter.distanceSquaredToCenter(box, imageWidth, imageHeight)
            if (distSq < minDistanceSq) {
                minDistanceSq = distSq
                bestCandidate = raw
            }
        }

        return bestCandidate
    }
}
