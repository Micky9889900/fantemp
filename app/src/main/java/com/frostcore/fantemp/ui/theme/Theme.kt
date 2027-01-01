package com.frostcore.fantemp.ui.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

data class FanTempPalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardBgAlt: Color,
    val borderCyan: Color,
    val borderPurple: Color,
    val borderPink: Color,
    val neonCyan: Color,
    val neonBlue: Color,
    val neonPurple: Color,
    val neonPink: Color,
    val statusNormal: Color,
    val statusWarm: Color,
    val statusHot: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val NeonDarkPalette = FanTempPalette(
    bgTop = Color(0xFF040818),
    bgMid = Color(0xFF080E29),
    bgBottom = Color(0xFF05081A),
    cardBg = Color(0xD90D1538),
    cardBgAlt = Color(0xD9141E4C),
    borderCyan = Color(0xFF2CE6FF),
    borderPurple = Color(0xFF9353FF),
    borderPink = Color(0xFFEC4899),
    neonCyan = Color(0xFF38E8FF),
    neonBlue = Color(0xFF3B82F6),
    neonPurple = Color(0xFFA855F7),
    neonPink = Color(0xFFEC4899),
    statusNormal = Color(0xFF2EE6A6),
    statusWarm = Color(0xFFFBBF24),
    statusHot = Color(0xFFFB5C8A),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFA3B3D9),
    textMuted = Color(0xFF6F80AA)
)

val MidnightBluePalette = FanTempPalette(
    bgTop = Color(0xFF030B17),
    bgMid = Color(0xFF071A30),
    bgBottom = Color(0xFF040E1F),
    cardBg = Color(0xD90A1E38),
    cardBgAlt = Color(0xD9102A4C),
    borderCyan = Color(0xFF38BDF8),
    borderPurple = Color(0xFF6366F1),
    borderPink = Color(0xFFF472B6),
    neonCyan = Color(0xFF38BDF8),
    neonBlue = Color(0xFF2563EB),
    neonPurple = Color(0xFF818CF8),
    neonPink = Color(0xFFF472B6),
    statusNormal = Color(0xFF34D399),
    statusWarm = Color(0xFFFBBF24),
    statusHot = Color(0xFFFB7185),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF93B4D8),
    textMuted = Color(0xFF6482A8)
)

val LocalFanTempPalette = staticCompositionLocalOf { NeonDarkPalette }
val LocalThemePack = staticCompositionLocalOf { ThemePacks.CYBER_PINK }
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun FanTempTheme(
    themeMode: String = "neon_dark",
    themePackId: String = "cyber_pink",
    reduceMotionPref: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemRemoveAnim = remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
    val reduceMotion = reduceMotionPref || systemRemoveAnim
    val pack = ThemePacks.byId(themePackId)
    val palette = if (themePackId == "cyber_pink" && themeMode == "midnight_blue") {
        MidnightBluePalette
    } else {
        pack.palette
    }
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
    CompositionLocalProvider(
        LocalFanTempPalette provides palette,
        LocalThemePack provides pack,
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
