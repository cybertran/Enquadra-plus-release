package com.cybertran.enquadraplus

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.cybertran.enquadraplus.ui.EnquadraApp
import com.cybertran.enquadraplus.ui.LaunchFramingOverlay
import com.cybertran.enquadraplus.ui.theme.AppThemePreference
import com.cybertran.enquadraplus.ui.theme.EnquadraTheme
import com.cybertran.enquadraplus.ui.theme.ThemePreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Institutional header/status bar stays legible in both appearance modes.
        // System contrast still applies to navigation bars where supported.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.rgb(19, 38, 62)),
        )

        setContent {
            var preference by remember {
                mutableStateOf(ThemePreferences.get(applicationContext))
            }
            var showLaunchOverlay by remember {
                mutableStateOf(!ThemePreferences.hasSeenLaunchAnimation(applicationContext))
            }
            val darkAppearance = when (preference) {
                AppThemePreference.SYSTEM -> isSystemInDarkTheme()
                AppThemePreference.LIGHT -> false
                AppThemePreference.DARK -> true
            }
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !darkAppearance
                window.statusBarColor = if (showLaunchOverlay) {
                    Color.rgb(19, 38, 62)
                } else if (darkAppearance) {
                    Color.rgb(20, 35, 56)
                } else {
                    Color.rgb(32, 59, 97)
                }
            }
            EnquadraTheme(preference = preference) {
                Box(modifier = Modifier.fillMaxSize()) {
                    EnquadraApp(
                        themePreference = preference,
                        onThemePreferenceChange = { newPreference ->
                            ThemePreferences.set(applicationContext, newPreference)
                            preference = newPreference
                        },
                    )
                    if (showLaunchOverlay) {
                        LaunchFramingOverlay(
                            onFinished = {
                                ThemePreferences.markLaunchAnimationSeen(applicationContext)
                                showLaunchOverlay = false
                            },
                        )
                    }
                }
            }
        }
    }
}
