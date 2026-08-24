package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LumenGold,
    onPrimary = LumenDarkBackground,
    primaryContainer = LumenDarkSurfaceCardElevated,
    onPrimaryContainer = LumenGoldLight,
    secondary = LumenCyan,
    onSecondary = LumenDarkBackground,
    secondaryContainer = LumenIndigo,
    onSecondaryContainer = LumenTextPrimaryDark,
    tertiary = LumenViolet,
    background = LumenDarkBackground,
    onBackground = LumenTextPrimaryDark,
    surface = LumenDarkSurface,
    onSurface = LumenTextPrimaryDark,
    surfaceVariant = LumenDarkSurfaceCard,
    onSurfaceVariant = LumenTextSecondaryDark,
    outline = LumenDarkBorder,
    error = LumenError
)

private val LightColorScheme = lightColorScheme(
    primary = LumenGoldDark,
    onPrimary = LumenLightSurface,
    primaryContainer = LumenGoldLight,
    onPrimaryContainer = LumenGoldDark,
    secondary = LumenCyanDark,
    onSecondary = LumenLightSurface,
    secondaryContainer = LumenLightSurfaceCardElevated,
    onSecondaryContainer = LumenTextPrimaryLight,
    tertiary = LumenViolet,
    background = LumenLightBackground,
    onBackground = LumenTextPrimaryLight,
    surface = LumenLightSurface,
    onSurface = LumenTextPrimaryLight,
    surfaceVariant = LumenLightSurfaceCard,
    onSurfaceVariant = LumenTextSecondaryLight,
    outline = LumenLightBorder,
    error = LumenError
)

@Composable
fun LumenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep Lumen signature brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
