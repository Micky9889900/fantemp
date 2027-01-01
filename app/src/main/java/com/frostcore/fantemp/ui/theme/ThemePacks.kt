package com.frostcore.fantemp.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import kotlin.math.cos
import kotlin.math.sin

data class ThemePack(
    val id: String,
    val name: String,
    val tagline: String,
    val isFree: Boolean,
    val palette: FanTempPalette,
    val fanHueShiftDeg: Float,
    val bubbleAccentArgb: Int,
    val widgetBgArgb: Int,
    val widgetBorderArgb: Int,
    val widgetAccentArgb: Int,
    val chargingPrimary: Color,
    val chargingSecondary: Color,
    val mazeAccent: Color,
    val pairedWallpaperId: String
) {
    /** Runtime hue-rotation ColorFilter for the 24-frame Blender 3D fan. */
    fun fanColorFilter(): ColorFilter? {
        if (fanHueShiftDeg == 0f) return null
        val rad = Math.toRadians(fanHueShiftDeg.toDouble())
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        val lumR = 0.213f
        val lumG = 0.715f
        val lumB = 0.072f
        val mat = floatArrayOf(
            lumR + c * (1 - lumR) + s * (-lumR), lumG + c * (-lumG) + s * (-lumG), lumB + c * (-lumB) + s * (1 - lumB), 0f, 0f,
            lumR + c * (-lumR) + s * (0.143f),   lumG + c * (1 - lumG) + s * (0.140f), lumB + c * (-lumB) + s * (-0.283f), 0f, 0f,
            lumR + c * (-lumR) + s * (-(1 - lumR)), lumG + c * (-lumG) + s * (lumG), lumB + c * (1 - lumB) + s * (lumB), 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        return ColorFilter.colorMatrix(ColorMatrix(mat))
    }
}

object ThemePacks {
    val CYBER_PINK = ThemePack(
        id = "cyber_pink",
        name = "Cyber Pink",
        tagline = "Signature cyan, violet & hot magenta neon",
        isFree = true,
        palette = NeonDarkPalette,
        fanHueShiftDeg = 0f,
        bubbleAccentArgb = 0xFF00E5FF.toInt(),
        widgetBgArgb = 0xEE0B1230.toInt(),
        widgetBorderArgb = 0xFF2CE6FF.toInt(),
        widgetAccentArgb = 0xFFEC4899.toInt(),
        chargingPrimary = Color(0xFF00E5FF),
        chargingSecondary = Color(0xFFFF2EA6),
        mazeAccent = Color(0xFF00E5FF),
        pairedWallpaperId = "wp_06"
    )

    val ICE_BLUE = ThemePack(
        id = "ice_blue",
        name = "Ice Blue",
        tagline = "Crisp glacial cyan & deep arctic sapphire",
        isFree = true,
        palette = FanTempPalette(
            bgTop = Color(0xFF030B18),
            bgMid = Color(0xFF061B33),
            bgBottom = Color(0xFF040F20),
            cardBg = Color(0xD9091F3D),
            cardBgAlt = Color(0xD90E2B52),
            borderCyan = Color(0xFF67E8F9),
            borderPurple = Color(0xFF38BDF8),
            borderPink = Color(0xFF0EA5E9),
            neonCyan = Color(0xFF67E8F9),
            neonBlue = Color(0xFF38BDF8),
            neonPurple = Color(0xFF60A5FA),
            neonPink = Color(0xFF22D3EE),
            statusNormal = Color(0xFF34D399),
            statusWarm = Color(0xFFFBBF24),
            statusHot = Color(0xFFFB7185),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFA5D8F3),
            textMuted = Color(0xFF6489A8)
        ),
        fanHueShiftDeg = -115f,
        bubbleAccentArgb = 0xFF67E8F9.toInt(),
        widgetBgArgb = 0xEE071A33.toInt(),
        widgetBorderArgb = 0xFF67E8F9.toInt(),
        widgetAccentArgb = 0xFF38BDF8.toInt(),
        chargingPrimary = Color(0xFF67E8F9),
        chargingSecondary = Color(0xFF38BDF8),
        mazeAccent = Color(0xFF67E8F9),
        pairedWallpaperId = "wp_14"
    )

    val MATRIX_GREEN = ThemePack(
        id = "matrix_green",
        name = "Matrix Green",
        tagline = "Terminal emerald & digital rain green",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF020C06),
            bgMid = Color(0xFF051A0D),
            bgBottom = Color(0xFF030F08),
            cardBg = Color(0xD9072011),
            cardBgAlt = Color(0xD90B2E18),
            borderCyan = Color(0xFF00FF88),
            borderPurple = Color(0xFF10B981),
            borderPink = Color(0xFF34D399),
            neonCyan = Color(0xFF00FF88),
            neonBlue = Color(0xFF10B981),
            neonPurple = Color(0xFF059669),
            neonPink = Color(0xFF6EE7B7),
            statusNormal = Color(0xFF00FF88),
            statusWarm = Color(0xFFFACC15),
            statusHot = Color(0xFFF87171),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFF86EFAC),
            textMuted = Color(0xFF4B8A68)
        ),
        fanHueShiftDeg = -195f,
        bubbleAccentArgb = 0xFF00FF88.toInt(),
        widgetBgArgb = 0xEE04180C.toInt(),
        widgetBorderArgb = 0xFF00FF88.toInt(),
        widgetAccentArgb = 0xFF10B981.toInt(),
        chargingPrimary = Color(0xFF00FF88),
        chargingSecondary = Color(0xFF10B981),
        mazeAccent = Color(0xFF00FF88),
        pairedWallpaperId = "wp_11"
    )

    val SYNTHWAVE_SUNSET = ThemePack(
        id = "synthwave_sunset",
        name = "Synthwave Sunset",
        tagline = "Outrun orange horizon & retro magenta",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF12051F),
            bgMid = Color(0xFF210935),
            bgBottom = Color(0xFF140622),
            cardBg = Color(0xD9230D3C),
            cardBgAlt = Color(0xD930124F),
            borderCyan = Color(0xFFFF9E3D),
            borderPurple = Color(0xFFFF3D9A),
            borderPink = Color(0xFFA855F7),
            neonCyan = Color(0xFFFF9E3D),
            neonBlue = Color(0xFFFF5E7E),
            neonPurple = Color(0xFFC026D3),
            neonPink = Color(0xFFFF2EA6),
            statusNormal = Color(0xFF2EE6A6),
            statusWarm = Color(0xFFFFB74D),
            statusHot = Color(0xFFFF4D6D),
            textPrimary = Color(0xFFFFF7ED),
            textSecondary = Color(0xFFF3B8DF),
            textMuted = Color(0xFF9F6BA0)
        ),
        fanHueShiftDeg = 48f,
        bubbleAccentArgb = 0xFFFF9E3D.toInt(),
        widgetBgArgb = 0xEE1F0933.toInt(),
        widgetBorderArgb = 0xFFFF9E3D.toInt(),
        widgetAccentArgb = 0xFFFF2EA6.toInt(),
        chargingPrimary = Color(0xFFFF9E3D),
        chargingSecondary = Color(0xFFFF2EA6),
        mazeAccent = Color(0xFFFF9E3D),
        pairedWallpaperId = "wp_05"
    )

    val GOLD_ELITE = ThemePack(
        id = "gold_elite",
        name = "Gold Elite",
        tagline = "Obsidian black & brushed championship gold",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF0C0A05),
            bgMid = Color(0xFF191408),
            bgBottom = Color(0xFF0E0B05),
            cardBg = Color(0xD91E180B),
            cardBgAlt = Color(0xD9292110),
            borderCyan = Color(0xFFFFD54F),
            borderPurple = Color(0xFFF59E0B),
            borderPink = Color(0xFFFFB300),
            neonCyan = Color(0xFFFFD54F),
            neonBlue = Color(0xFFF59E0B),
            neonPurple = Color(0xFFD97706),
            neonPink = Color(0xFFFFE082),
            statusNormal = Color(0xFF34D399),
            statusWarm = Color(0xFFFFD54F),
            statusHot = Color(0xFFF87171),
            textPrimary = Color(0xFFFFFBEB),
            textSecondary = Color(0xFFEBD296),
            textMuted = Color(0xFF968052)
        ),
        fanHueShiftDeg = 92f,
        bubbleAccentArgb = 0xFFFFD54F.toInt(),
        widgetBgArgb = 0xEE171207.toInt(),
        widgetBorderArgb = 0xFFFFD54F.toInt(),
        widgetAccentArgb = 0xFFF59E0B.toInt(),
        chargingPrimary = Color(0xFFFFD54F),
        chargingSecondary = Color(0xFFF59E0B),
        mazeAccent = Color(0xFFFFD54F),
        pairedWallpaperId = "wp_09"
    )

    val BLOOD_RED_GAMER = ThemePack(
        id = "blood_red_gamer",
        name = "Blood Red Gamer",
        tagline = "Aggressive esports crimson & carbon black",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF120407),
            bgMid = Color(0xFF21070D),
            bgBottom = Color(0xFF140508),
            cardBg = Color(0xD9240A12),
            cardBgAlt = Color(0xD9330E19),
            borderCyan = Color(0xFFFF2E55),
            borderPurple = Color(0xFFDC2626),
            borderPink = Color(0xFFFF6B6B),
            neonCyan = Color(0xFFFF3358),
            neonBlue = Color(0xFFEF4444),
            neonPurple = Color(0xFFB91C1C),
            neonPink = Color(0xFFFF6B81),
            statusNormal = Color(0xFF34D399),
            statusWarm = Color(0xFFFBBF24),
            statusHot = Color(0xFFFF2E55),
            textPrimary = Color(0xFFFFF1F2),
            textSecondary = Color(0xFFFDA4AF),
            textMuted = Color(0xFF9F5A66)
        ),
        fanHueShiftDeg = 32f,
        bubbleAccentArgb = 0xFFFF3358.toInt(),
        widgetBgArgb = 0xEE1F070D.toInt(),
        widgetBorderArgb = 0xFFFF3358.toInt(),
        widgetAccentArgb = 0xFFEF4444.toInt(),
        chargingPrimary = Color(0xFFFF3358),
        chargingSecondary = Color(0xFFFF6B6B),
        mazeAccent = Color(0xFFFF3358),
        pairedWallpaperId = "wp_04"
    )

    val TOXIC_LIME = ThemePack(
        id = "toxic_lime",
        name = "Toxic Lime",
        tagline = "Radioactive chartreuse & electric teal",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF070F04),
            bgMid = Color(0xFF102108),
            bgBottom = Color(0xFF081205),
            cardBg = Color(0xD913260A),
            cardBgAlt = Color(0xD91B360E),
            borderCyan = Color(0xFFB6FF00),
            borderPurple = Color(0xFF22C55E),
            borderPink = Color(0xFF00F5D4),
            neonCyan = Color(0xFFB6FF00),
            neonBlue = Color(0xFF84CC16),
            neonPurple = Color(0xFF22C55E),
            neonPink = Color(0xFF00F5D4),
            statusNormal = Color(0xFFB6FF00),
            statusWarm = Color(0xFFFACC15),
            statusHot = Color(0xFFFB7185),
            textPrimary = Color(0xFFF7FEE7),
            textSecondary = Color(0xFFBEF264),
            textMuted = Color(0xFF6B8E42)
        ),
        fanHueShiftDeg = -162f,
        bubbleAccentArgb = 0xFFB6FF00.toInt(),
        widgetBgArgb = 0xEE0E1E07.toInt(),
        widgetBorderArgb = 0xFFB6FF00.toInt(),
        widgetAccentArgb = 0xFF00F5D4.toInt(),
        chargingPrimary = Color(0xFFB6FF00),
        chargingSecondary = Color(0xFF00F5D4),
        mazeAccent = Color(0xFFB6FF00),
        pairedWallpaperId = "wp_10"
    )

    val AMOLED_BLACK = ThemePack(
        id = "amoled_black",
        name = "AMOLED Black",
        tagline = "True #000000 OLED black with razor cyan edge",
        isFree = false,
        palette = FanTempPalette(
            bgTop = Color(0xFF000000),
            bgMid = Color(0xFF000000),
            bgBottom = Color(0xFF000000),
            cardBg = Color(0xEE080A10),
            cardBgAlt = Color(0xEE0E121D),
            borderCyan = Color(0xFF00E5FF),
            borderPurple = Color(0xFF38BDF8),
            borderPink = Color(0xFFA855F7),
            neonCyan = Color(0xFF00E5FF),
            neonBlue = Color(0xFF38BDF8),
            neonPurple = Color(0xFFA855F7),
            neonPink = Color(0xFFEC4899),
            statusNormal = Color(0xFF2EE6A6),
            statusWarm = Color(0xFFFBBF24),
            statusHot = Color(0xFFFB5C8A),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF94A3B8),
            textMuted = Color(0xFF64748B)
        ),
        fanHueShiftDeg = 0f,
        bubbleAccentArgb = 0xFF00E5FF.toInt(),
        widgetBgArgb = 0xF5000000.toInt(),
        widgetBorderArgb = 0xFF00E5FF.toInt(),
        widgetAccentArgb = 0xFF38BDF8.toInt(),
        chargingPrimary = Color(0xFF00E5FF),
        chargingSecondary = Color(0xFFA855F7),
        mazeAccent = Color(0xFF00E5FF),
        pairedWallpaperId = "wp_08"
    )

    val all: List<ThemePack> = listOf(
        CYBER_PINK,
        ICE_BLUE,
        MATRIX_GREEN,
        SYNTHWAVE_SUNSET,
        GOLD_ELITE,
        BLOOD_RED_GAMER,
        TOXIC_LIME,
        AMOLED_BLACK
    )

    fun byId(id: String): ThemePack = all.firstOrNull { it.id == id } ?: CYBER_PINK
}
