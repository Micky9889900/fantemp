package com.frostcore.fantemp.ui.animations

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

/**
 * Animated neon fan hero using the sliced swirl, glow ring, and hero fan artwork.
 * Rotates faster while actively reading sensors.
 */
@Composable
fun AnimatedFanSwirlHero(
    scanning: Boolean,
    size: Dp = 154.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val infinite = rememberInfiniteTransition(label = "fan_swirl_hero")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 850 else 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rot"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 600 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        // Rotating neon glow ring asset
        Image(
            painter = painterResource(id = R.drawable.fx_ring_glow),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .rotate(ringRotation)
                .alpha(glowPulse)
        )
        // Subtle neon sweep arc
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp).rotate(-ringRotation)) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, p.neonCyan, p.neonPurple, p.neonPink, Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = if (scanning) 290f else 170f,
                useCenter = false,
                style = Stroke(width = if (scanning) 4.5.dp.toPx() else 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        // Hero fan art
        Image(
            painter = painterResource(id = R.drawable.hero_fan),
            contentDescription = "FanTemp Monitor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .scale(if (scanning) 1.03f else 1.0f)
        )
    }
}

/**
 * Animated portal / vortex glow effect with pulsing opacity.
 */
@Composable
fun AnimatedPortalGlow(
    @DrawableRes fxRes: Int = R.drawable.fx_swirl_blue,
    active: Boolean = true,
    size: Dp = 136.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "portal_glow")
    val rot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3200 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "portal_rot"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "portal_pulse"
    )
    Image(
        painter = painterResource(id = fxRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .rotate(rot)
            .alpha(pulse)
    )
}

/**
 * Subtle crystal shimmer decoration from the sliced ice crystals asset.
 */
@Composable
fun AnimatedCrystalSparkle(
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val infinite = rememberInfiniteTransition(label = "crystal_sparkle")
    val alpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crystal_alpha"
    )
    Image(
        painter = painterResource(id = R.drawable.fx_crystals_wide),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(alpha)
    )
}

/**
 * Glowing neon progress bar styled with the cyan-purple-pink gradient.
 */
@Composable
fun AnimatedNeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val infinite = rememberInfiniteTransition(label = "bar_pulse")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_alpha"
    )
    val clamped = progress.coerceIn(0.03f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF0A1230))
            .border(1.dp, p.neonCyan.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(p.neonCyan, p.neonBlue, p.neonPurple, p.neonPink)))
                .alpha(glowAlpha)
        )
    }
}
