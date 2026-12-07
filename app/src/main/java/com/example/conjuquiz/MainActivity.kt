package com.example.conjuquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.conjuquiz.navigation.AppNavigation
import com.example.conjuquiz.ui.theme.ConjuQuizTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // TODO: save this setting so it persists between launches
            var theme by rememberSaveable { mutableStateOf("System default") }

            // turns the picked theme into dark/light/system default
            val darkTheme = when (theme) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme()
            }

            ConjuQuizTheme(darkTheme = darkTheme) {
                // the theme state lives here and is passed down to the Settings screen, so
                // changing it there recolors the whole app
                AppNavigation(
                    theme = theme,
                    onThemeChange = { theme = it }
                )
            }
        }
    }
}