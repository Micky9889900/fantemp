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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AnimatedFanSwirlHero(
    status: TempStatus = TempStatus.NORMAL,
    scanning: Boolean = false,
    size: Dp = 158.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current

    val targetGlow = when (status) {
        TempStatus.NORMAL -> p.neonCyan
        TempStatus.WARM -> p.statusWarm
        TempStatus.HOT -> p.statusHot
    }
    val secondaryGlow = when (status) {
        TempStatus.NORMAL -> p.neonPurple
        TempStatus.WARM -> p.neonPink
        TempStatus.HOT -> p.neonPink
    }
    val glowColor by animateColorAsState(
        targetValue = targetGlow,
        animationSpec = tween(600),
        label = "hero_glow_color"
    )
    val glowColor2 by animateColorAsState(
        targetValue = secondaryGlow,
        animationSpec = tween(600),
        label = "hero_glow_color2"
    )

    val cycleDurationMs = when {
        scanning -> 750
        status == TempStatus.HOT -> 1300
        status == TempStatus.WARM -> 2400
        else -> 4800
    }

    val infinite = rememberInfiniteTransition(label = "fan_hero_anim")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == TempStatus.HOT) 2200 else 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val scanSweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_sweep"
    )
    val heroScale by animateFloatAsState(
        targetValue = if (scanning && !reduceMotion) 1.045f else 1f,
        animationSpec = tween(350),
        label = "hero_scale"
    )

    val effectiveAngle = if (reduceMotion) 25f else orbitAngle
    val effectivePhase = if (reduceMotion) 0.35f else particlePhase

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (scanning) 0.42f else 0.30f),
                        glowColor2.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r * 1.04f
                )
            )
            drawCircle(
                color = glowColor.copy(alpha = 0.16f),
                radius = r * 0.90f,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = effectiveAngle }
        ) {
            val inset = 6.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, glowColor.copy(alpha = 0.32f), glowColor2.copy(alpha = 0.28f), Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = if (scanning) 300f else 220f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, glowColor, Color.White.copy(alpha = 0.9f), glowColor2, Color.Transparent)
                ),
                startAngle = 15f,
                sweepAngle = if (scanning) 260f else 155f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp)
                .graphicsLayer { rotationZ = -effectiveAngle * 0.7f }
        ) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, glowColor2.copy(alpha = 0.75f), glowColor.copy(alpha = 0.65f), Color.Transparent)
                ),
                startAngle = 180f,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Image(
            painter = painterResource(id = R.drawable.hero_fan),
            contentDescription = "FanTemp Monitor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .graphicsLayer {
                    scaleX = heroScale
                    scaleY = heroScale
                }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val seeds = listOf(
                Triple(0.14f, 0.22f, 4.5f),
                Triple(0.86f, 0.18f, 3.8f),
                Triple(0.10f, 0.68f, 3.5f),
                Triple(0.90f, 0.64f, 4.2f),
                Triple(0.24f, 0.88f, 3.0f),
                Triple(0.78f, 0.86f, 3.2f)
            )
            seeds.forEachIndexed { idx, (bx, by, radiusPx) ->
                val phase = (effectivePhase + idx * 0.17f) % 1f
                val driftY = if (status == TempStatus.NORMAL) {
                    (sin(phase * 2.0 * PI) * 5.dp.toPx()).toFloat()
                } else {
                    (-phase * 14.dp.toPx())
                }
                val alpha = if (status == TempStatus.NORMAL) {
                    (0.45f + 0.45f * sin(phase * PI)).toFloat()
                } else {
                    (sin(phase * PI) * 0.9f).toFloat()
                }
                val cx = w * bx
                val cy = (h * by + driftY).coerceIn(6f, h - 6f)
                val pr = radiusPx * (density / 2.6f).coerceIn(0.85f, 1.35f)

                if (status == TempStatus.NORMAL) {
                    val path = Path().apply {
                        moveTo(cx, cy - pr * 1.4f)
                        lineTo(cx + pr * 0.9f, cy)
                        lineTo(cx, cy + pr * 1.4f)
                        lineTo(cx - pr * 0.9f, cy)
                        close()
                    }
                    drawCircle(
                        color = p.neonCyan.copy(alpha = alpha * 0.35f),
                        radius = pr * 2.2f,
                        center = Offset(cx, cy)
                    )
                    drawPath(path, color = Color(0xFFB8F7FF).copy(alpha = alpha))
                } else {
                    drawCircle(
                        color = glowColor.copy(alpha = alpha * 0.32f),
                        radius = pr * 2.1f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        radius = pr * 0.7f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        if (scanning && !reduceMotion) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = scanSweep }
            ) {
                val inset = 2.dp.toPx()
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, Color.Transparent, p.neonCyan.copy(alpha = 0.95f), Color.White)
                    ),
                    startAngle = 0f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - inset * 2, this.size.height - inset * 2),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun AnimatedPortalGamepadHero(
    active: Boolean,
    accentColor: Color,
    size: Dp = 122.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "portal_vortex")
    val rot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 2400 else 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vortex_rot"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vortex_pulse"
    )
    val effRot = if (reduceMotion) 30f else rot
    val effPulse = if (reduceMotion) 0.9f else pulse

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.34f * effPulse),
                        p.neonPurple.copy(alpha = 0.16f * effPulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r
                )
            )
            drawOval(
                brush = Brush.linearGradient(listOf(accentColor.copy(alpha = 0.65f), p.neonPink.copy(alpha = 0.55f))),
                topLeft = Offset(4.dp.toPx(), this.size.height * 0.20f),
                size = Size(this.size.width - 8.dp.toPx(), this.size.height * 0.60f),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = effRot }
        ) {
            val inset = 8.dp.toPx()
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, accentColor, p.neonPurple, Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - inset * 2, this.size.height - inset * 2),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        NeonIconTile(
            type = NeonIconType.GAMING,
            contentDescription = "Gaming Heat Log",
            size = 64.dp,
            cornerRadius = 18.dp,
            accentStart = accentColor,
            accentEnd = p.neonPink
        )
    }
}

@Composable
fun LiveHeartbeatPulseBar(
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "heartbeat")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hb_phase"
    )
    val effPhase = if (!active || reduceMotion) 0.45f else phase

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val w = size.width
        val midY = size.height / 2f
        val path = Path()
        val steps = 64
        for (i in 0..steps) {
            val frac = i / steps.toFloat()
            val x = frac * w
            val wavePos = ((frac - effPhase) + 1f) % 1f
            val amp = when {
                !active -> 0f
                wavePos in 0.44f..0.47f -> -0.35f
                wavePos in 0.47f..0.50f -> 0.95f
                wavePos in 0.50f..0.53f -> -0.75f
                wavePos in 0.53f..0.56f -> 0.30f
                else -> (sin(wavePos * 6.0 * PI) * 0.06).toFloat()
            }
            val y = midY - amp * (size.height * 0.44f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, accentColor.copy(alpha = 0.35f), accentColor, accentColor.copy(alpha = 0.35f), Color.Transparent)
            ),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, accentColor, Color.White.copy(alpha = 0.9f), accentColor, Color.Transparent)
            ),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AnimatedNeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val animProgress = remember { Animatable(if (reduceMotion) progress.coerceIn(0.03f, 1f) else 0.03f) }
    LaunchedEffect(progress, reduceMotion) {
        val target = progress.coerceIn(0.03f, 1f)
        if (reduceMotion) animProgress.snapTo(target)
        else animProgress.animateTo(target, tween(700, easing = FastOutSlowInEasing))
    }

    val clamped = animProgress.value.coerceIn(0.03f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF0A1230))
            .border(1.dp, p.neonCyan.copy(alpha = 0.40f), RoundedCornerShape(999.dp))
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(p.neonCyan, p.neonBlue, p.neonPurple, p.neonPink)))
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
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            progress.snapTo(1f)
        } else {
            delay((index.coerceAtMost(6) * 45L))
            progress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            val v = progress.value
            alpha = v
            translationY = (1f - v) * 18.dp.toPx()
        }
    ) {
        content()
    }
}
