package com.tokokharisma.kharismart.utils.camera

/**
 * Multi-frame consecutive match confirmation filter.
 *
 * Enforces that a barcode candidate must be detected consistently across consecutive
 * camera frames (e.g. 2 consecutive frames) within a short time window (e.g. 400ms)
 * before triggering the scan callback.
 *
 * This completely eliminates transient optical hallucinations, camera autofocus artifacts,
 * and fleeting text misreadings.
 *
 * @param requiredConsecutiveMatches Number of consecutive matches needed to confirm (default 2).
 * @param maxFrameIntervalMs Maximum allowable time gap between consecutive detections in ms (default 400ms).
 */
class BarcodeConfirmationFilter(
    private val requiredConsecutiveMatches: Int = 2,
    private val maxFrameIntervalMs: Long = 400L
) {
    private var candidateBarcode: String? = null
    private var consecutiveCount: Int = 0
    private var lastCandidateTime: Long = 0L

    /**
     * Processes a detected barcode candidate.
     * Returns true ONLY when the candidate has matched across [requiredConsecutiveMatches]
     * within [maxFrameIntervalMs].
     */
    @Synchronized
    fun onCandidateDetected(
        barcode: String,
        currentTimeMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (requiredConsecutiveMatches <= 1) {
            return true
        }

        val elapsed = currentTimeMs - lastCandidateTime
        if (elapsed > maxFrameIntervalMs || barcode != candidateBarcode) {
            // New candidate or previous candidate timed out
            candidateBarcode = barcode
            consecutiveCount = 1
            lastCandidateTime = currentTimeMs
            return false
        }

        // Same barcode candidate detected within the valid time window
        consecutiveCount++
        lastCandidateTime = currentTimeMs

        if (consecutiveCount >= requiredConsecutiveMatches) {
            reset()
            return true
        }

        return false
    }

    /**
     * Resets candidate tracking state.
     */
    @Synchronized
    fun reset() {
        candidateBarcode = null
        consecutiveCount = 0
        lastCandidateTime = 0L
    }

    // Read-only helpers for verification
    val currentCandidate: String? get() = candidateBarcode
    val currentCount: Int get() = consecutiveCount
}
