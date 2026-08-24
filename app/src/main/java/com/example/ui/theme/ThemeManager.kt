package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

data class ThemePreset(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkCard: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightCard: Color
)

object ThemePresets {
    val CYBER_NEON = ThemePreset(
        name = "Lumen Cyber Neon",
        primary = LumenGold,
        secondary = LumenCyan,
        darkBackground = Color(0xFF0B0F19),
        darkSurface = Color(0xFF111827),
        darkCard = Color(0xFF1E293B),
        lightBackground = Color(0xFFF8FAFC),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFF1F5F9)
    )

    val DEEP_SPACE_BLUE = ThemePreset(
        name = "Deep Space Blue",
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFF818CF8),
        darkBackground = Color(0xFF030712),
        darkSurface = Color(0xFF0B1329),
        darkCard = Color(0xFF13203C),
        lightBackground = Color(0xFFF0F9FF),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFE0F2FE)
    )

    val EMERALD_SCHOLAR = ThemePreset(
        name = "Emerald Scholar",
        primary = Color(0xFF10B981),
        secondary = Color(0xFF34D399),
        darkBackground = Color(0xFF041711),
        darkSurface = Color(0xFF08261C),
        darkCard = Color(0xFF0F3B2C),
        lightBackground = Color(0xFFF0FDF4),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFDCFCE7)
    )

    val SUNSET_CRIMSON = ThemePreset(
        name = "Sunset Crimson",
        primary = Color(0xFFFB7185),
        secondary = Color(0xFFFBBF24),
        darkBackground = Color(0xFF14070A),
        darkSurface = Color(0xFF260D13),
        darkCard = Color(0xFF3B151F),
        lightBackground = Color(0xFFFFF1F2),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFFFE4E6)
    )

    val MIDNIGHT_AMOLED = ThemePreset(
        name = "Midnight AMOLED",
        primary = Color(0xFFFBBF24),
        secondary = Color(0xFFE2E8F0),
        darkBackground = Color(0xFF000000),
        darkSurface = Color(0xFF0A0A0A),
        darkCard = Color(0xFF141414),
        lightBackground = Color(0xFFF8FAFC),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFE2E8F0)
    )

    val MINIMALIST_SLATE = ThemePreset(
        name = "Minimalist Slate",
        primary = Color(0xFF818CF8),
        secondary = Color(0xFF94A3B8),
        darkBackground = Color(0xFF0F172A),
        darkSurface = Color(0xFF1E293B),
        darkCard = Color(0xFF334155),
        lightBackground = Color(0xFFF8FAFC),
        lightSurface = Color(0xFFFFFFFF),
        lightCard = Color(0xFFF1F5F9)
    )

    val ALL_PRESETS = listOf(
        CYBER_NEON,
        DEEP_SPACE_BLUE,
        EMERALD_SCHOLAR,
        SUNSET_CRIMSON,
        MIDNIGHT_AMOLED,
        MINIMALIST_SLATE
    )

    fun getPresetByName(name: String): ThemePreset {
        return ALL_PRESETS.find { it.name.equals(name, ignoreCase = true) } ?: CYBER_NEON
    }

    fun buildColorScheme(preset: ThemePreset, isDark: Boolean): ColorScheme {
        return if (isDark) {
            darkColorScheme(
                primary = preset.primary,
                onPrimary = preset.darkBackground,
                primaryContainer = preset.darkCard,
                onPrimaryContainer = preset.primary,
                secondary = preset.secondary,
                onSecondary = preset.darkBackground,
                secondaryContainer = preset.darkCard,
                onSecondaryContainer = Color(0xFFF8FAFC),
                tertiary = LumenViolet,
                background = preset.darkBackground,
                onBackground = Color(0xFFF8FAFC),
                surface = preset.darkSurface,
                onSurface = Color(0xFFF8FAFC),
                surfaceVariant = preset.darkCard,
                onSurfaceVariant = Color(0xFF94A3B8),
                outline = Color(0xFF334155),
                error = LumenError
            )
        } else {
            lightColorScheme(
                primary = preset.primary,
                onPrimary = Color.White,
                primaryContainer = preset.lightCard,
                onPrimaryContainer = Color(0xFF0F172A),
                secondary = preset.secondary,
                onSecondary = Color.White,
                secondaryContainer = preset.lightCard,
                onSecondaryContainer = Color(0xFF0F172A),
                tertiary = LumenViolet,
                background = preset.lightBackground,
                onBackground = Color(0xFF0F172A),
                surface = preset.lightSurface,
                onSurface = Color(0xFF0F172A),
                surfaceVariant = preset.lightCard,
                onSurfaceVariant = Color(0xFF475569),
                outline = Color(0xFFCBD5E1),
                error = LumenError
            )
        }
    }
}
