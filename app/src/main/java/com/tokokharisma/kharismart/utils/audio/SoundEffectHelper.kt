package com.tokokharisma.kharismart.utils.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.tokokharisma.kharismart.R

/**
 * Sound effect utility for Kharismart POS.
 * Uses high-fidelity, pleasant audio assets played via Android SoundPool:
 * - Barcode scan / product add to cart (Clean laser scanner beep: ~75ms)
 * - Successful checkout & debt payment (Sparkling 3-note fintech payment chime: ~700ms)
 * - Error / invalid barcode / stock alert (Gentle soft double-bloop alert: ~320ms)
 */
object SoundEffectHelper {

    @Volatile
    var isEnabled: Boolean = true

    private var soundPool: SoundPool? = null
    private var beepSoundId: Int = 0
    private var successSoundId: Int = 0
    private var errorSoundId: Int = 0

    @Volatile
    private var isBeepLoaded: Boolean = false
    @Volatile
    private var isSuccessLoaded: Boolean = false
    @Volatile
    private var isErrorLoaded: Boolean = false

    /**
     * Initializes SoundPool and preloads sound effect assets into memory.
     */
    fun init(context: Context) {
        try {
            if (soundPool != null) return

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(audioAttributes)
                .build()

            soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    when (sampleId) {
                        beepSoundId -> isBeepLoaded = true
                        successSoundId -> isSuccessLoaded = true
                        errorSoundId -> isErrorLoaded = true
                    }
                }
            }

            val appContext = context.applicationContext ?: context
            beepSoundId = soundPool?.load(appContext, R.raw.beep_scanner, 1) ?: 0
            successSoundId = soundPool?.load(appContext, R.raw.success_checkout, 1) ?: 0
            errorSoundId = soundPool?.load(appContext, R.raw.error_alert, 1) ?: 0
        } catch (_: Throwable) {
            // Graceful fallback for JVM test environments or devices without sound output
        }
    }

    private fun ensureInitialized() {
        if (soundPool == null) {
            try {
                val app = com.tokokharisma.kharismart.KharismartApp.instance
                init(app)
            } catch (_: Throwable) {}
        }
    }

    /**
     * Crisp retail supermarket scanner beep (~75ms).
     * Used for barcode scanning and tapping a product to add to cart.
     */
    fun playBeep() {
        if (!isEnabled) return
        try {
            ensureInitialized()
            if (beepSoundId != 0 && isBeepLoaded) {
                soundPool?.play(beepSoundId, 0.9f, 0.9f, 1, 0, 1.0f)
            }
        } catch (_: Throwable) {}
    }

    /**
     * Sparkling 3-note ascending fintech payment chime (~700ms).
     * Used for successful sale checkout and debt payment completion.
     */
    fun playSuccessChime() {
        if (!isEnabled) return
        try {
            ensureInitialized()
            if (successSoundId != 0 && isSuccessLoaded) {
                soundPool?.play(successSoundId, 0.95f, 0.95f, 1, 0, 1.0f)
            }
        } catch (_: Throwable) {}
    }

    /**
     * Gentle, non-aggressive double-bloop alert (~320ms).
     * Used for invalid barcode, out of stock attempts, or incorrect PIN.
     */
    fun playErrorAlert() {
        if (!isEnabled) return
        try {
            ensureInitialized()
            if (errorSoundId != 0 && isErrorLoaded) {
                soundPool?.play(errorSoundId, 0.85f, 0.85f, 1, 0, 1.0f)
            }
        } catch (_: Throwable) {}
    }

    fun release() {
        try {
            soundPool?.release()
            soundPool = null
            beepSoundId = 0
            successSoundId = 0
            errorSoundId = 0
            isBeepLoaded = false
            isSuccessLoaded = false
            isErrorLoaded = false
        } catch (_: Throwable) {}
    }
}
