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
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.KharismartTheme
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

            val appFontScaleMultiplier by app.preferencesHelper.fontScale.collectAsState(initial = 1.0f)
            val soundEffectsEnabled by app.preferencesHelper.soundEffectsEnabled.collectAsState(initial = true)

            LaunchedEffect(soundEffectsEnabled) {
                SoundEffectHelper.isEnabled = soundEffectsEnabled
            }

            val currentDensity = LocalDensity.current
            val customDensity = Density(
                density = currentDensity.density,
                fontScale = currentDensity.fontScale * appFontScaleMultiplier
            )

            CompositionLocalProvider(LocalDensity provides customDensity) {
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
