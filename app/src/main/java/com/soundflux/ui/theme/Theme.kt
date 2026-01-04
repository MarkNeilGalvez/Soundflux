package com.soundflux.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class SoundFluxThemeStyle {
    Aurora,
    Midnight,
    Sunset
}

data class NeonThemeData(
    val name: String,
    val primaryGradient: List<Color>,
    val accentGradient: List<Color>,
    val backgroundGradient: List<Color>,
    val glowColor: Color,
    val glassBackground: Color,
    val glassBorder: Color,
    val borderGradient: List<Color>
)

private val DefaultNeonPalette = NeonThemeData(
    name = "Aurora",
    primaryGradient = listOf(NeonCyan, NeonBlue),
    accentGradient = listOf(NeonMagenta, NeonPeach),
    backgroundGradient = listOf(DeepSpace, CosmicTeal),
    glowColor = NeonCyan.copy(alpha = 0.75f),
    glassBackground = GlassSurfaceDark,
    glassBorder = GlassStroke,
    borderGradient = listOf(NeonBlue, NeonCyan)
)

private val LocalNeonTheme = staticCompositionLocalOf { DefaultNeonPalette }

object SoundFluxThemeExtras {
    val neon: NeonThemeData
        @Composable
        @ReadOnlyComposable
        get() = LocalNeonTheme.current
}

@Composable
fun SoundFluxTheme(
    themeStyle: SoundFluxThemeStyle = SoundFluxThemeStyle.Aurora,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val neonPalette = remember(themeStyle, darkTheme) {
        themeStyle.palette(darkTheme)
    }
    val colorScheme = remember(neonPalette, darkTheme) {
        neonColorScheme(neonPalette, darkTheme)
    }

    CompositionLocalProvider(LocalNeonTheme provides neonPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

private fun SoundFluxThemeStyle.palette(darkTheme: Boolean): NeonThemeData {
    val base = when (this) {
        SoundFluxThemeStyle.Aurora -> NeonThemeData(
            name = "Aurora",
            primaryGradient = listOf(NeonCyan, NeonBlue),
            accentGradient = listOf(NeonMagenta, NeonPeach),
            backgroundGradient = listOf(DeepSpace, CosmicTeal),
            glowColor = NeonCyan.copy(alpha = 0.8f),
            glassBackground = GlassSurfaceDark,
            glassBorder = NeonCyan.copy(alpha = 0.45f),
            borderGradient = listOf(NeonBlue, NeonGreen)
        )

        SoundFluxThemeStyle.Midnight -> NeonThemeData(
            name = "Midnight",
            primaryGradient = listOf(NeonPurple, NeonMagenta),
            accentGradient = listOf(NeonCyan, NeonGreen),
            backgroundGradient = listOf(MidnightPlum, DeepSpace),
            glowColor = NeonPurple.copy(alpha = 0.85f),
            glassBackground = GlassSurfaceDark,
            glassBorder = NeonPurple.copy(alpha = 0.45f),
            borderGradient = listOf(NeonPurple, NeonCyan)
        )

        SoundFluxThemeStyle.Sunset -> NeonThemeData(
            name = "Sunset",
            primaryGradient = listOf(NeonMagenta, NeonPeach, NeonAmber),
            accentGradient = listOf(NeonPurple, NeonBlue),
            backgroundGradient = listOf(SolarDusk, MidnightPlum),
            glowColor = NeonPeach.copy(alpha = 0.75f),
            glassBackground = GlassSurfaceDark,
            glassBorder = NeonPeach.copy(alpha = 0.5f),
            borderGradient = listOf(NeonPeach, NeonAmber)
        )
    }

    return if (darkTheme) {
        base
    } else {
        base.copy(
            glassBackground = GlassSurfaceLight,
            glowColor = base.glowColor.copy(alpha = 0.55f)
        )
    }
}

private fun neonColorScheme(
    palette: NeonThemeData,
    darkTheme: Boolean
): ColorScheme {
    val primary = palette.primaryGradient.first()
    val tertiary = palette.primaryGradient.last()
    val secondary = palette.accentGradient.first()
    val accent = palette.accentGradient.last()

    return if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF05010A),
            secondary = secondary,
            onSecondary = Color.Black,
            tertiary = tertiary,
            onTertiary = Color(0xFF05010A),
            background = palette.backgroundGradient.first(),
            onBackground = Color(0xFFEFF7FF),
            surface = palette.backgroundGradient.last(),
            onSurface = Color(0xFFF5F8FF),
            surfaceVariant = palette.glassBackground,
            onSurfaceVariant = Color.White,
            outline = palette.glassBorder,
            primaryContainer = accent,
            onPrimaryContainer = Color.White,
            secondaryContainer = secondary.copy(alpha = 0.8f),
            onSecondaryContainer = Color.White
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color(0xFF0C0514),
            secondary = tertiary,
            onSecondary = Color.White,
            tertiary = primary,
            onTertiary = Color.White,
            background = palette.backgroundGradient.last().copy(alpha = 0.9f),
            onBackground = Color(0xFF05030B),
            surface = Color.White.copy(alpha = 0.92f),
            onSurface = Color(0xFF060213),
            surfaceVariant = palette.glassBackground,
            onSurfaceVariant = Color(0xFF1A0A30),
            outline = palette.glassBorder,
            primaryContainer = accent.copy(alpha = 0.85f),
            onPrimaryContainer = Color(0xFF07020F),
            secondaryContainer = tertiary.copy(alpha = 0.8f),
            onSecondaryContainer = Color.White
        )
    }
}