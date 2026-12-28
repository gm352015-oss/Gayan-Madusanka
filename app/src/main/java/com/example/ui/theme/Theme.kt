package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemePreset(val id: String, val label: String) {
    CYBER_CYAN("cyber_cyan", "Cyber Cyan"),
    STEALTH_TEAL("stealth_teal", "Stealth Teal"),
    SOLAR_AMBER("solar_amber", "Solar Nova")
}

@Immutable
data class EscapeAccentColors(
    val accent: Color = ElectricCyan,
    val accentContainer: Color = ElectricCyanContainer,
    val secondary: Color = CyberPurple,
    val secondaryContainer: Color = CyberPurpleContainer,
    val success: Color = EmeraldSuccess,
    val successContainer: Color = EmeraldContainer,
    val warning: Color = AmberWarning,
    val warningContainer: Color = AmberContainer,
    val penalty: Color = SoftRedPenalty,
    val penaltyContainer: Color = SoftRedContainer,
    val good: Color = BlueGood,
    val glassSurface: Color = ObsidianSurfaceGlass,
    val cardBorder: Color = ObsidianBorder,
    val voidBg: Color = ObsidianVoid,
    val bg: Color = ObsidianBg,
    val surfaceHigh: Color = ObsidianSurfaceHigh
)

val LocalEscapeColors = staticCompositionLocalOf { EscapeAccentColors() }

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TheGreatEscapeTheme(
    preset: AppThemePreset = AppThemePreset.CYBER_CYAN,
    content: @Composable () -> Unit
) {
    val primaryAccent = when (preset) {
        AppThemePreset.CYBER_CYAN -> ElectricCyan
        AppThemePreset.STEALTH_TEAL -> StealthAccent
        AppThemePreset.SOLAR_AMBER -> SolarAccent
    }
    val secondaryAccent = when (preset) {
        AppThemePreset.CYBER_CYAN -> CyberPurple
        AppThemePreset.STEALTH_TEAL -> StealthSecondary
        AppThemePreset.SOLAR_AMBER -> SolarSecondary
    }
    val primaryContainer = when (preset) {
        AppThemePreset.CYBER_CYAN -> ElectricCyanContainer
        AppThemePreset.STEALTH_TEAL -> Color(0xFF0A2E2B)
        AppThemePreset.SOLAR_AMBER -> Color(0xFF332108)
    }
    val secondaryContainer = when (preset) {
        AppThemePreset.CYBER_CYAN -> CyberPurpleContainer
        AppThemePreset.STEALTH_TEAL -> Color(0xFF1D2246)
        AppThemePreset.SOLAR_AMBER -> Color(0xFF3A1228)
    }

    val colorScheme = darkColorScheme(
        primary = primaryAccent,
        onPrimary = TextOnAccent,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primaryAccent,
        secondary = secondaryAccent,
        onSecondary = TextPrimary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = secondaryAccent,
        tertiary = EmeraldSuccess,
        onTertiary = TextOnAccent,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = EmeraldSuccess,
        background = ObsidianBg,
        onBackground = TextPrimary,
        surface = ObsidianSurface,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianSurfaceHigh,
        onSurfaceVariant = TextSecondary,
        outline = ObsidianBorder,
        outlineVariant = Color(0xFF1B273C),
        error = SoftRedPenalty,
        onError = Color(0xFF280608),
        errorContainer = SoftRedContainer,
        onErrorContainer = SoftRedPenalty
    )

    val escapeColors = EscapeAccentColors(
        accent = primaryAccent,
        accentContainer = primaryContainer,
        secondary = secondaryAccent,
        secondaryContainer = secondaryContainer
    )

    CompositionLocalProvider(LocalEscapeColors provides escapeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
