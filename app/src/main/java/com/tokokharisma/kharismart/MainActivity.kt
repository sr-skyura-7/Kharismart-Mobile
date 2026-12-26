package com.tokokharisma.kharismart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tokokharisma.kharismart.ui.navigation.KharismartNavGraph
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel
import com.tokokharisma.kharismart.ui.theme.AppScaleConfig
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.DisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.KharismartTheme
import com.tokokharisma.kharismart.ui.theme.LocalAppFontScaleMultiplier
import com.tokokharisma.kharismart.ui.theme.LocalDisplayDensityMode
import com.tokokharisma.kharismart.ui.theme.LocalEffectiveFontScale
import com.tokokharisma.kharismart.ui.theme.LocalHideSensitiveAmounts
import com.tokokharisma.kharismart.ui.theme.LocalWindowWidthClass
import com.tokokharisma.kharismart.ui.theme.WindowWidthClass
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper

class MainActivity : ComponentActivity() {

    private val lockViewModel: LockViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as KharismartApp
                return LockViewModel(app.userRepository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as KharismartApp

        setContent {
            val darkModeOption by app.preferencesHelper.darkModeOption.collectAsState(initial = null)
            val resolvedDarkModeOption = darkModeOption ?: return@setContent
            val isDarkTheme = when (resolvedDarkModeOption) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            val rawFontScaleMultiplier by app.preferencesHelper.fontScale.collectAsState(initial = AppScaleConfig.DEFAULT_FONT_SCALE)
            val appFontScaleMultiplier = AppScaleConfig.clampFontScaleMultiplier(rawFontScaleMultiplier)
            val displayDensityKey by app.preferencesHelper.displayDensityMode.collectAsState(initial = DisplayDensityMode.STANDARD.key)
            val displayDensityMode = DisplayDensityMode.fromKey(displayDensityKey)
            val hideSensitiveAmounts by app.preferencesHelper.hideSensitiveAmounts.collectAsState(initial = false)
            val windowWidthClass = WindowWidthClass.fromWidthDp(LocalConfiguration.current.screenWidthDp)
            val soundEffectsEnabled by app.preferencesHelper.soundEffectsEnabled.collectAsState(initial = true)

            LaunchedEffect(soundEffectsEnabled) {
                SoundEffectHelper.isEnabled = soundEffectsEnabled
            }

            val currentDensity = LocalDensity.current
            val effectiveFontScale = AppScaleConfig.clampEffectiveFontScale(
                systemFontScale = currentDensity.fontScale,
                appMultiplier = appFontScaleMultiplier
            )
            val customDensity = Density(
                density = currentDensity.density,
                fontScale = effectiveFontScale
            )

            CompositionLocalProvider(
                LocalDensity provides customDensity,
                LocalAppFontScaleMultiplier provides appFontScaleMultiplier,
                LocalEffectiveFontScale provides effectiveFontScale,
                LocalDisplayDensityMode provides displayDensityMode,
                LocalHideSensitiveAmounts provides hideSensitiveAmounts,
                LocalWindowWidthClass provides windowWidthClass
            ) {
                KharismartTheme(darkTheme = isDarkTheme) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BackgroundWhite)
                            .imePadding()
                    ) {
                        KharismartNavGraph(lockViewModel = lockViewModel)
                        com.tokokharisma.kharismart.ui.components.KharismartGlobalNotificationHost()
                    }
                }
            }
        }
    }
}
