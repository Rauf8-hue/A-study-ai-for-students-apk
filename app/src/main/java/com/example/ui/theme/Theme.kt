package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun LumenTheme(
    presetName: String = "Lumen Cyber Neon",
    themeMode: String = "Dark",
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (themeMode.lowercase()) {
        "light" -> false
        "system" -> systemInDark
        else -> true // default Dark
    }

    val preset = ThemePresets.getPresetByName(presetName)
    val colorScheme = ThemePresets.buildColorScheme(preset, isDark)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
