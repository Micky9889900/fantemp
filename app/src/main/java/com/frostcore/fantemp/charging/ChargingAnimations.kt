package com.frostcore.fantemp.charging

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import com.frostcore.fantemp.ui.theme.LocalThemePack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ChargingAnimDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val isFree: Boolean
)

object ChargingAnimCatalog {
    val all: List<ChargingAnimDef> = listOf(
        ChargingAnimDef("reactor_core", "Reactor Core", "Arc-reactor concentric energy rings", true),
        ChargingAnimDef("fan_spin_up", "Fan Spin-Up", "3D Blender fan with velocity aura", true),
        ChargingAnimDef("neon_ring", "Neon Ring", "Orbiting plasma sparks & charge arc", false),
        ChargingAnimDef("liquid_battery", "Liquid Battery", "Sloshing neon dual-wave battery cell", false),
        ChargingAnimDef("cyber_hex_grid", "Cyber Hex Grid", "Pulsing honeycomb energy grid", false),
        ChargingAnimDef("plasma_orb", "Plasma Orb", "Electric tendrils inside an energy sphere", false),
        ChargingAnimDef("matrix_rain", "Matrix Rain", "Cascading digital neon code streams", false),
        ChargingAnimDef("energy_vortex", "Energy Vortex", "Spiraling warp particles & core glow", false)
    )

    fun byId(id: String): ChargingAnimDef = all.firstOrNull { it.id == id } ?: all.first()
}

private val FAN_CHARGING_FRAMES = intArrayOf(
    R.drawable.fan3d_00, R.drawable.fan3d_02, R.drawable.fan3d_04, R.drawable.fan3d_06,
    R.drawable.fan3d_08, R.drawable.fan3d_10, R.drawable.fan3d_12, R.drawable.fan3d_14,
    R.drawable.fan3d_16, R.drawable.fan3d_18, R.drawable.fan3d_20, R.drawable.fan3d_22
)

@Composable
fun ChargingAnimationCanvas(
    animId: String,
    batteryPct: Int,
    tempC: Float,
    useFahrenheit: Boolean,
    statusLabel: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val pack = LocalThemePack.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "chgAnim")
    // Battery-friendly smooth cycle (4.2s per revolution)
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "chgPhase"
    )
    val phase = if (reduceMotion) 0.25f else t
    val primary = pack.chargingPrimary
    val secondary = pack.chargingSecondary
    val pctFrac = (batteryPct.coerceIn(0, 100)) / 100f

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF040715), pack.palette.bgMid, Color(0xFF040715)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.36f

            // Ambient radial backdrop
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.22f), secondary.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.9f
                ),
                radius = r * 1.9f,
                center = Offset(cx, cy)
            )

            when (animId) {
                "reactor_core" -> {
                    // Rings start outside the center text block (battery % + temperature line) so no arc crosses it.
                    val ringBase = if (compact) 1.16f else 1.02f
                    val ringStep = if (compact) 0.08f else 0.09f
                    for (k in 0..3) {
                        val rr = r * (ringBase + k * ringStep)
                        val start = (phase * 360f * (if (k % 2 == 0) 1f else -1.3f)) + k * 45f
                        drawArc(
                            color = if (k % 2 == 0) primary else secondary,
                            startAngle = start,
                            sweepAngle = 110f + k * 15f,
                            useCenter = false,
                            topLeft = Offset(cx - rr, cy - rr),
                            size = Size(rr * 2, rr * 2),
                            style = Stroke(width = (5f - k * 0.7f).dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    // Outer charge progress ring
                    val progR = r * (ringBase + 3 * ringStep + 0.09f)
                    drawArc(
                        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                        startAngle = -90f,
                        sweepAngle = 360f * pctFrac,
                        useCenter = false,
                        topLeft = Offset(cx - progR, cy - progR),
                        size = Size(progR * 2, progR * 2),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                "neon_ring" -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 12.dp.toPx())
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(primary, secondary, Color(0xFF56FFD0), primary)),
                        startAngle = -90f,
                        sweepAngle = 360f * pctFrac,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Orbiting plasma sparks
                    for (i in 0 until 8) {
                        val ang = (phase * 2f * PI + i * PI / 4.0).toFloat()
                        val sx = cx + cos(ang) * (r * 1.16f)
                        val sy = cy + sin(ang) * (r * 1.16f)
                        drawCircle(
                            color = if (i % 2 == 0) primary else secondary,
                            radius = (3f + (i % 3) * 1.4f).dp.toPx(),
                            center = Offset(sx, sy)
                        )
                    }
                }
                "liquid_battery" -> {
                    val bw = r * 1.15f
                    val bh = r * 1.95f
                    val left = cx - bw / 2f
                    val top = cy - bh / 2f
                    // Battery cap
                    drawRoundRect(
                        color = primary.copy(alpha = 0.7f),
                        topLeft = Offset(cx - bw * 0.24f, top - 10.dp.toPx()),
                        size = Size(bw * 0.48f, 10.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    // Liquid level wave
                    val fillH = bh * pctFrac.coerceAtLeast(0.12f)
                    val waveY = top + bh - fillH
                    val path = Path().apply {
                        moveTo(left + 4f, top + bh - 4f)
                        lineTo(left + 4f, waveY)
                        val steps = 20
                        for (i in 0..steps) {
                            val fx = i / steps.toFloat()
                            val x = left + 4f + fx * (bw - 8f)
                            val y = waveY + sin(fx * 2f * PI + phase * 2f * PI).toFloat() * 7.dp.toPx()
                            lineTo(x, y)
                        }
                        lineTo(left + bw - 4f, top + bh - 4f)
                        close()
                    }
                    drawPath(path, brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.85f), secondary.copy(alpha = 0.75f))))
                    // Glass outline
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(primary, secondary)),
                        topLeft = Offset(left, top),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(18.dp.toPx()),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                "cyber_hex_grid" -> {
                    val hexR = r * 0.28f
                    for (row in -2..2) {
                        for (col in -2..2) {
                            val hx = cx + col * hexR * 1.65f + (if (row % 2 != 0) hexR * 0.82f else 0f)
                            val hy = cy + row * hexR * 1.45f
                            val dist = kotlin.math.hypot(hx - cx, hy - cy) / (r * 1.5f)
                            val pulse = (0.5f + 0.5f * sin(phase * 2f * PI - dist * 5f).toFloat()).coerceIn(0.15f, 1f)
                            val pth = Path()
                            for (v in 0..5) {
                                val a = (v * 60.0 + 30.0) * PI / 180.0
                                val px = hx + cos(a).toFloat() * hexR * 0.82f
                                val py = hy + sin(a).toFloat() * hexR * 0.82f
                                if (v == 0) pth.moveTo(px, py) else pth.lineTo(px, py)
                            }
                            pth.close()
                            drawPath(
                                pth,
                                color = (if ((row + col) % 2 == 0) primary else secondary).copy(alpha = pulse * 0.65f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
                "plasma_orb" -> {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(secondary.copy(alpha = 0.5f), primary.copy(alpha = 0.2f), Color.Transparent)),
                        radius = r * 1.05f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    for (i in 0 until 7) {
                        val baseA = (i * (2f * PI / 7f) + phase * 2f * PI).toFloat()
                        val pth = Path().apply {
                            moveTo(cx, cy)
                            for (step in 1..5) {
                                val frac = step / 5f
                                val jitter = sin(phase * 6f * PI + i * 2.1 + step * 1.9).toFloat() * 14f
                                val a = baseA + jitter * 0.015f
                                lineTo(cx + cos(a) * r * frac, cy + sin(a) * r * frac)
                            }
                        }
                        drawPath(pth, color = if (i % 2 == 0) primary else secondary, style = Stroke(width = 2.4.dp.toPx()))
                    }
                }
                "matrix_rain" -> {
                    val cols = 12
                    val colW = size.width / cols
                    for (c in 0 until cols) {
                        val x = c * colW + colW * 0.5f
                        val offset = ((phase * 1.4f + (c * 0.17f)) % 1f) * size.height
                        for (seg in 0 until 7) {
                            val y = (offset - seg * 16.dp.toPx() + size.height) % size.height
                            val alpha = (1f - seg / 7f) * 0.72f
                            drawRoundRect(
                                color = (if (seg == 0) Color.White else primary).copy(alpha = alpha),
                                topLeft = Offset(x - 2.dp.toPx(), y),
                                size = Size(4.dp.toPx(), 10.dp.toPx()),
                                cornerRadius = CornerRadius(2.dp.toPx())
                            )
                        }
                    }
                    drawCircle(
                        color = primary.copy(alpha = 0.55f),
                        radius = r * 0.85f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                "energy_vortex" -> {
                    for (arm in 0 until 5) {
                        val startA = (arm * 2f * PI / 5f + phase * 2f * PI).toFloat()
                        val pth = Path()
                        for (s in 0..24) {
                            val frac = s / 24f
                            val rad = r * 1.25f * (1f - frac * 0.75f)
                            val ang = startA + frac * 3.4f
                            val px = cx + cos(ang) * rad
                            val py = cy + sin(ang) * rad
                            if (s == 0) pth.moveTo(px, py) else pth.lineTo(px, py)
                        }
                        drawPath(
                            pth,
                            color = (if (arm % 2 == 0) primary else secondary).copy(alpha = 0.78f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                else -> {
                    // fan_spin_up aura rings
                    for (k in 0..2) {
                        val rr = r * (0.95f + k * 0.16f)
                        drawArc(
                            color = (if (k % 2 == 0) primary else secondary).copy(alpha = 0.7f - k * 0.18f),
                            startAngle = phase * 360f * (if (k % 2 == 0) 1f else -1f) + k * 60f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(cx - rr, cy - rr),
                            size = Size(rr * 2, rr * 2),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Center Telemetry (or 3D Fan for fan_spin_up)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)
        ) {
            if (animId == "fan_spin_up") {
                val fIdx = ((phase * FAN_CHARGING_FRAMES.size).toInt()).coerceIn(0, FAN_CHARGING_FRAMES.lastIndex)
                Image(
                    painter = painterResource(id = FAN_CHARGING_FRAMES[fIdx]),
                    contentDescription = null,
                    colorFilter = pack.fanColorFilter(),
                    modifier = Modifier.size(if (compact) 58.dp else 118.dp)
                )
            }
            Text(
                text = "$batteryPct%",
                color = Color.White,
                fontSize = if (compact) 20.sp else 40.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "${formatTemp(tempC, useFahrenheit)} · $statusLabel",
                color = primary,
                fontSize = if (compact) 9.sp else 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
