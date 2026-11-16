package com.tokokharisma.kharismart.utils.audio

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Sound effect utility for Kharismart POS.
 * Provides subtle, satisfying audio feedback for key operational actions:
 * - Barcode scan / product add to cart (Crisp scanner beep)
 * - Successful checkout & debt payment (Ascending success chime)
 * - Error / invalid barcode / stock alert (Warning buzz)
 */
object SoundEffectHelper {

    private var toneGenerator: ToneGenerator? = null

    @Volatile
    var isEnabled: Boolean = true

    init {
        initToneGenerator()
    }

    private fun initToneGenerator() {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (_: Throwable) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_SYSTEM, 85)
            } catch (_: Throwable) {}
        }
    }

    /**
     * Crisp retail supermarket scanner beep (70ms).
     * Used for barcode scanning and tapping a product to add to cart.
     */
    fun playBeep() {
        if (!isEnabled) return
        try {
            if (toneGenerator == null) initToneGenerator()
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
        } catch (_: Throwable) {}
    }

    /**
     * Joyful, pleasant success chime (180ms).
     * Used for successful sale checkout and debt payment completion.
     */
    fun playSuccessChime() {
        if (!isEnabled) return
        try {
            if (toneGenerator == null) initToneGenerator()
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } catch (_: Throwable) {}
    }

    /**
     * Rejection / alert buzz tone (160ms).
     * Used for invalid barcode, out of stock attempts, or incorrect PIN.
     */
    fun playErrorAlert() {
        if (!isEnabled) return
        try {
            if (toneGenerator == null) initToneGenerator()
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 160)
        } catch (_: Throwable) {}
    }
}
