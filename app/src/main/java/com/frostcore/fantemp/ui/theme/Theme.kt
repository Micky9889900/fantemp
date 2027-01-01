package com.frostcore.fantemp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class FanTempPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardBgAlt: Color,
    val borderCyan: Color,
    val borderPurple: Color,
    val neonCyan: Color,
    val neonBlue: Color,
    val neonPurple: Color,
    val neonPink: Color,
    val statusNormal: Color,
    val statusWarm: Color,
    val statusHot: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val NeonDarkPalette = FanTempPalette(
    bgTop = Color(0xFF060A1D),
    bgBottom = Color(0xFF0B1030),
    cardBg = Color(0xCC0F173B),
    cardBgAlt = Color(0xCC151E4A),
    borderCyan = Color(0xFF22D3EE),
    borderPurple = Color(0xFFA855F7),
    neonCyan = Color(0xFF38E8FF),
    neonBlue = Color(0xFF3B82F6),
    neonPurple = Color(0xFFA855F7),
    neonPink = Color(0xFFEC4899),
    statusNormal = Color(0xFF34D399),
    statusWarm = Color(0xFFFBBF24),
    statusHot = Color(0xFFFB7185),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3C8)
)

val MidnightBluePalette = FanTempPalette(
    bgTop = Color(0xFF040D1A),
    bgBottom = Color(0xFF0A1F38),
    cardBg = Color(0xCC0B223D),
    cardBgAlt = Color(0xCC102D4F),
    borderCyan = Color(0xFF38BDF8),
    borderPurple = Color(0xFF6366F1),
    neonCyan = Color(0xFF38BDF8),
    neonBlue = Color(0xFF2563EB),
    neonPurple = Color(0xFF818CF8),
    neonPink = Color(0xFFF472B6),
    statusNormal = Color(0xFF34D399),
    statusWarm = Color(0xFFFBBF24),
    statusHot = Color(0xFFFB7185),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF93B4D8)
)

val LocalFanTempPalette = staticCompositionLocalOf { NeonDarkPalette }

@Composable
fun FanTempTheme(
    themeMode: String = "neon_dark",
    content: @Composable () -> Unit
) {
    val palette = if (themeMode == "midnight_blue") MidnightBluePalette else NeonDarkPalette
    val scheme = darkColorScheme(
        primary = palette.neonCyan,
        secondary = palette.neonPurple,
        tertiary = palette.neonPink,
        background = palette.bgTop,
        surface = palette.cardBg,
        onPrimary = Color(0xFF04101E),
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary
    )
    CompositionLocalProvider(LocalFanTempPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
