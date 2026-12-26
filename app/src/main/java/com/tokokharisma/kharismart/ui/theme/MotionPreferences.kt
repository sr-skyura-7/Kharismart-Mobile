package com.tokokharisma.kharismart.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Mengecek preferensi "Remove animations" / Animator duration scale perangkat Android.
 * Digunakan untuk menonaktifkan animasi non-esensial (counter, shimmer, pulse, spring pill)
 * sesuai praktik aksesibilitas seperti `prefers-reduced-motion` pada AkasaVrata & SkyFlow.
 */
fun isReducedMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}

@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReducedMotionEnabled(context) }
}
