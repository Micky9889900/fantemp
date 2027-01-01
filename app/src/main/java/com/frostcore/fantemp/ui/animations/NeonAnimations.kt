package com.frostcore.fantemp.ui.animations

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalThemePack
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FAN_3D_FRAMES = intArrayOf(
    R.drawable.fan3d_00, R.drawable.fan3d_01, R.drawable.fan3d_02, R.drawable.fan3d_03,
    R.drawable.fan3d_04, R.drawable.fan3d_05, R.drawable.fan3d_06, R.drawable.fan3d_07,
    R.drawable.fan3d_08, R.drawable.fan3d_09, R.drawable.fan3d_10, R.drawable.fan3d_11,
    R.drawable.fan3d_12, R.drawable.fan3d_13, R.drawable.fan3d_14, R.drawable.fan3d_15,
    R.drawable.fan3d_16, R.drawable.fan3d_17, R.drawable.fan3d_18, R.drawable.fan3d_19,
    R.drawable.fan3d_20, R.drawable.fan3d_21, R.drawable.fan3d_22, R.drawable.fan3d_23
)

/**
 * Blender 4.2.5 Cycles 3D spinning pink-blade aluminum heatsink fan with:
 * - Temperature-reactive 3D blade spin speed (8 seamless loop frames)
 * - Swirling electric-blue airflow ribbons matching the mockup
 * - Ice crystal sparkles (Normal) / rising heat shimmer (Hot)
 * - Optional 7-tap Easter egg for Turbo Spin + rainbow sparkle burst
 */
@Composable
fun AnimatedFanSwirlHero(
    status: TempStatus = TempStatus.NORMAL,
    scanning: Boolean = false,
    turboSpin: Boolean = false,
    size: Dp = 152.dp,
    onSevenTapEasterEgg: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "fan3d")

    var tapCount by remember { mutableIntStateOf(0) }

    val primaryGlow by animateColorAsState(
        targetValue = when {
            turboSpin -> Color(0xFFFF49DB)
            status == TempStatus.HOT -> p.statusHot
            status == TempStatus.WARM -> p.statusWarm
            else -> p.neonCyan
        },
        animationSpec = tween(550),
        label = "fanGlow"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = when {
            turboSpin -> p.neonCyan
            status == TempStatus.HOT -> p.statusWarm
            status == TempStatus.WARM -> p.neonPink
            else -> Color(0xFF3A7BFF)
        },
        animationSpec = tween(550),
        label = "fanGlow2"
    )

    // Smooth 3D blade spin via 8 seamless Blender frames
    val frameDurationMs = when {
        turboSpin || scanning -> 240
        status == TempStatus.HOT -> 420
        status == TempStatus.WARM -> 560
        else -> 760
    }
    val framePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(frameDurationMs, easing = LinearEasing)),
        label = "fanFrame"
    )
    val frameIdx = if (reduceMotion) 0 else (framePhase.toInt() % FAN_3D_FRAMES.size)

    val swirlRot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(if (turboSpin || scanning) 1100 else 3600, easing = LinearEasing)
        ),
        label = "swirlRot"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "particlePhase"
    )
    val scanSweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "scanSweep"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "fanPulse"
    )

    val tapMod = if (onSevenTapEasterEgg != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            tapCount += 1
            if (tapCount >= 7) {
                tapCount = 0
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSevenTapEasterEgg()
            }
        }
    } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .then(tapMod),
        contentAlignment = Alignment.Center
    ) {
        // Back electric-blue radial pool + swirling airflow vortex ribbons
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val activePulse = if (reduceMotion) 1f else pulse

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (scanning || turboSpin) 0.56f else 0.36f),
                        secondaryGlow.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.08f * activePulse
                ),
                radius = r * 1.08f * activePulse,
                center = c
            )

            // Layered neon swirling wind ribbons around the 3D heatsink
            val rot = if (reduceMotion) 25f else swirlRot
            for (layer in 0..2) {
                val inset = r * (0.08f + layer * 0.09f)
                val arcSize = Size((r - inset) * 2f, (r - inset) * 1.55f)
                val topLeft = Offset(c.x - arcSize.width / 2f, c.y - arcSize.height / 2f + r * 0.06f)
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            primaryGlow.copy(alpha = 0.72f - layer * 0.16f),
                            secondaryGlow.copy(alpha = 0.55f - layer * 0.12f),
                            Color.Transparent
                        )
                    ),
                    startAngle = rot * (if (layer % 2 == 0) 1f else -0.8f) + layer * 115f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = (3.0f - layer * 0.6f).dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Ice crystal sparkles (Normal) / rising heat sparks (Hot) / Turbo rainbow sparkles
            val count = if (turboSpin) 10 else 6
            for (i in 0 until count) {
                val ang = ((i * (360f / count)) + (if (reduceMotion) 0f else particlePhase * 360f)) * (PI / 180.0)
                val dist = r * (0.82f + 0.12f * sin(i * 1.9f + particlePhase * 6.28f).toFloat())
                val px = c.x + (cos(ang) * dist).toFloat()
                val py = if (status == TempStatus.HOT && !turboSpin) {
                    c.y + r * 0.5f - ((particlePhase + i * 0.18f) % 1f) * r * 1.1f
                } else {
                    c.y + (sin(ang) * dist * 0.85).toFloat()
                }
                val dotColor = if (turboSpin && i % 2 == 0) Color(0xFFFF49DB) else primaryGlow
                drawCircle(color = dotColor.copy(alpha = 0.30f), radius = 4.5.dp.toPx(), center = Offset(px, py))
                drawCircle(color = Color.White.copy(alpha = 0.90f), radius = 1.6.dp.toPx(), center = Offset(px, py))
            }

            if (scanning) {
                val scanInset = r * 0.05f
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, p.neonCyan, Color.White, Color.Transparent)
                    ),
                    startAngle = scanSweep,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(scanInset, scanInset),
                    size = Size(this.size.width - scanInset * 2, this.size.height - scanInset * 2),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // True 3D Blender-rendered spinning fan tinted dynamically to the active ThemePack
        val activePack = LocalThemePack.current
        Image(
            painter = painterResource(id = FAN_3D_FRAMES[frameIdx]),
            contentDescription = "3D spinning cooling fan",
            contentScale = ContentScale.Fit,
            colorFilter = activePack.fanColorFilter(),
            modifier = Modifier
                .fillMaxSize(0.84f)
                .graphicsLayer {
                    val s = if (scanning || turboSpin) 1.05f else 1f
                    scaleX = s
                    scaleY = s
                }
        )
    }
}

/**
 * Confetti & neon particle celebration overlay (honest milestones only, zero ads).
 */
@Composable
fun NeonConfettiBurst(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    if (!active || reduceMotion) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1800, easing = FastOutSlowInEasing))
    }
    val colors = remember {
        listOf(Color(0xFF00E5FF), Color(0xFFFF2EA6), Color(0xFF28F0B4), Color(0xFF9D4DFF), Color(0xFFFFC145))
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - t).coerceIn(0f, 1f)
        val cx = size.width / 2f
        val cy = size.height * 0.30f
        for (i in 0 until 28) {
            val angle = (i * 13.7f) * (PI / 180.0)
            val speed = 0.25f + (i % 5) * 0.14f
            val dx = (cos(angle) * size.width * speed * t).toFloat()
            val dy = (sin(angle) * size.height * speed * t + t * t * size.height * 0.35f).toFloat()
            drawCircle(
                color = colors[i % colors.size].copy(alpha = alpha * 0.9f),
                radius = (3.5f + (i % 3) * 1.5f).dp.toPx(),
                center = Offset(cx + dx, cy + dy)
            )
        }
    }
}

@Composable
fun AnimatedPortalGamepadHero(
    active: Boolean,
    accentColor: Color? = null,
    size: Dp = 118.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "portal")
    val ringRot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (active) 2400 else 6500, easing = LinearEasing)),
        label = "portalRot"
    )
    val bob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "portalBob"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (active) p.neonPink else p.neonPurple).copy(alpha = 0.35f),
                        p.neonCyan.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            val oval = Size(this.size.width * 0.92f, this.size.height * 0.56f)
            val topLeft = Offset((this.size.width - oval.width) / 2f, (this.size.height - oval.height) / 2f)
            drawOval(
                brush = Brush.linearGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)),
                topLeft = topLeft,
                size = oval,
                style = Stroke(width = 2.dp.toPx())
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(Color.Transparent, p.neonCyan, p.neonPink, Color.Transparent)),
                startAngle = if (reduceMotion) 0f else ringRot,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
                size = Size(this.size.width - 16.dp.toPx(), this.size.height - 16.dp.toPx()),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        NeonIconTile(
            type = NeonIconType.GAMING,
            size = size * 0.50f,
            accentStart = if (active) p.neonPink else p.neonCyan,
            accentEnd = p.neonPurple,
            modifier = Modifier.graphicsLayer {
                translationY = if (reduceMotion) 0f else bob
            }
        )
    }
}

@Composable
fun LiveHeartbeatPulseBar(
    active: Boolean,
    accent: Color? = null,
    accentColor: Color? = null,
    height: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val color = accentColor ?: accent ?: if (active) p.neonCyan else p.neonPurple.copy(alpha = 0.72f)
    val infinite = rememberInfiniteTransition(label = "pulse")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (active) 1300 else 2800, easing = LinearEasing)),
        label = "pulsePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val midY = size.height / 2f
        val path = Path()
        val steps = 60
        val shift = if (reduceMotion) 0.45f else phase
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = t * w
            val rel = ((t - shift + 1f) % 1f)
            val amp = when {
                rel < 0.04f -> sin(rel / 0.04f * PI).toFloat() * 0.25f
                rel < 0.08f -> -sin((rel - 0.04f) / 0.04f * PI).toFloat() * 0.35f
                rel < 0.13f -> sin((rel - 0.08f) / 0.05f * PI).toFloat() * 0.95f
                rel < 0.18f -> -sin((rel - 0.13f) / 0.05f * PI).toFloat() * 0.65f
                rel < 0.24f -> sin((rel - 0.18f) / 0.06f * PI).toFloat() * 0.30f
                else -> 0f
            }
            val y = midY - amp * (size.height * 0.44f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = 0.32f), color.copy(alpha = 0.32f), Color.Transparent)),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color, Color.White, color, Color.Transparent)),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AnimatedNeonProgressBar(
    progress: Float,
    accentStart: Color = Color(0xFF00E5FF),
    accentEnd: Color = Color(0xFFFF2EA6),
    accentColor: Color? = null,
    height: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(if (reduceMotion) 0 else 750, easing = FastOutSlowInEasing),
        label = "neonBar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(if (accentColor != null) listOf(accentColor, accentEnd) else listOf(accentStart, accentEnd)))
        )
    }
}

@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            anim.snapTo(1f)
        } else {
            delay((index * 55L).coerceAtMost(320L))
            anim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            alpha = anim.value
            translationY = (1f - anim.value) * 20f
        }
    ) {
        content()
    }
}
