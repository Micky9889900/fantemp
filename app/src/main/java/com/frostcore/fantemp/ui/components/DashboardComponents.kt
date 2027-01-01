package com.frostcore.fantemp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.formatTempWhole
import com.frostcore.fantemp.ui.CelebrationEvent
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import kotlin.math.max
import kotlin.math.min

/**
 * Apple Liquid Glass + Mockup Neon Bento Card:
 * - Deep translucent navy glass surface
 * - Custom inner radial glow (e.g., electric blue behind fan/chip, magenta top-right on Storage/Apps)
 * - Crisp top-edge specular Liquid Glass highlight
 * - Multi-stop neon gradient border + springy press scale + light haptic tick
 */
@Composable
fun DashboardGlowCard(
    modifier: Modifier = Modifier,
    borderColors: List<Color> = listOf(Color(0xFF00E5FF), Color(0xFF7B4DFF), Color(0xFFFF2EA6)),
    innerGlowColor: Color = Color(0xFF00B8FF),
    innerGlowCenter: Offset = Offset(0.25f, 0.45f),
    innerGlowAlpha: Float = 0.22f,
    cornerRadius: Dp = 18.dp,
    contentPadding: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 460f),
        label = "bentoScale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = borderColors.first().copy(alpha = 0.28f)),
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else Modifier

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                // Outer neon bloom matching the mockup's luminous aura
                drawRoundRect(
                    brush = Brush.linearGradient(borderColors.map { it.copy(alpha = 0.24f) }),
                    cornerRadius = CornerRadius((cornerRadius + 6.dp).toPx()),
                    topLeft = Offset(-4.dp.toPx(), -1.dp.toPx()),
                    size = Size(size.width + 8.dp.toPx(), size.height + 6.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.linearGradient(borderColors.map { it.copy(alpha = 0.34f) }),
                    cornerRadius = CornerRadius((cornerRadius + 2.dp).toPx()),
                    topLeft = Offset(-1.5.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width + 3.dp.toPx(), size.height + 2.dp.toPx())
                )
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE810183B), Color(0xF2080E27))
                )
            )
            .drawBehind {
                // Inner atmospheric radial glow matching the mockup cards
                val cx = size.width * innerGlowCenter.x
                val cy = size.height * innerGlowCenter.y
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(innerGlowColor.copy(alpha = innerGlowAlpha), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.maxDimension * 0.72f
                    ),
                    center = Offset(cx, cy),
                    radius = size.maxDimension * 0.72f
                )
                // Liquid Glass top specular edge highlight
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.30f),
                            borderColors.first().copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.08f, 1.dp.toPx()),
                    end = Offset(size.width * 0.92f, 1.dp.toPx()),
                    strokeWidth = 1.1.dp.toPx()
                )
            }
            .border(
                width = 1.25.dp,
                brush = Brush.linearGradient(borderColors.map { it.copy(alpha = 0.88f) }),
                shape = shape
            )
            .then(clickMod)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

/**
 * Material 3 Expressive springy shape-morphing glowing pill button matching the mockup.
 */
@Composable
fun MockupPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    showChevron: Boolean = true,
    height: Dp = 32.dp,
    fontSize: TextUnit = 11.sp,
    gradientColors: List<Color> = listOf(Color(0xFF00AEFF), Color(0xFF3E5BFF), Color(0xFFB52BFF))
) {
    val reduceMotion = LocalReduceMotion.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 460f),
        label = "pillScale"
    )
    val morphRadius by animateDpAsState(
        targetValue = if (pressed && !reduceMotion) 10.dp else 999.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "pillMorph"
    )
    val shape = RoundedCornerShape(morphRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                drawRoundRect(
                    brush = Brush.horizontalGradient(gradientColors.map { it.copy(alpha = 0.42f) }),
                    cornerRadius = CornerRadius(height.toPx()),
                    topLeft = Offset(-1.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width + 2.dp.toPx(), size.height + 2.dp.toPx())
                )
            }
            .clip(shape)
            .background(Brush.horizontalGradient(gradientColors))
            .drawBehind {
                // Liquid Glass top sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)
                    ),
                    cornerRadius = CornerRadius(height.toPx()),
                    size = Size(size.width, size.height * 0.48f)
                )
            }
            .border(0.85.dp, Color.White.copy(alpha = 0.38f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showChevron) {
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * 3D Blender Fan Logo surrounded by a glowing XP Level Progress Ring!
 */
@Composable
fun FanLevelLogo(
    level: Int,
    levelProgress: Float,
    size: Dp = 46.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val sweepAnim = remember { Animatable(if (reduceMotion) levelProgress else 0f) }
    LaunchedEffect(levelProgress, reduceMotion) {
        if (reduceMotion) sweepAnim.snapTo(levelProgress)
        else sweepAnim.animateTo(levelProgress.coerceIn(0.05f, 1f), tween(900, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                style = Stroke(width = stroke)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink, p.neonCyan)),
                startAngle = -90f,
                sweepAngle = 360f * sweepAnim.value,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Image(
            painter = painterResource(id = R.drawable.fan3d_00),
            contentDescription = "FanTemp Level $level",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF00B8FF), Color(0xFFA83BFF))))
                .border(0.6.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                .padding(horizontal = 4.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = "Lv.$level",
                color = Color.White,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Compact glowing mini temperature curve matching the mockup's Temperature card.
 */
@Composable
fun MiniTempSparkChart(
    tempsC: List<Float>,
    useFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val points = if (tempsC.size >= 2) tempsC.takeLast(8) else listOf(30f, 32f, 34f, 38f, 41f, 36f, 32.4f)
    val peakC = points.maxOrNull() ?: 40f
    val nowC = points.lastOrNull() ?: 32f
    val minVal = min(20f, (points.minOrNull() ?: 25f) - 4f)
    val maxVal = max(55f, peakC + 6f)

    Box(modifier = modifier.fillMaxWidth().height(56.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 4.dp, top = 18.dp, end = 4.dp, bottom = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            for (i in 0..2) {
                val y = h * i / 2f
                drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, y), Offset(w, y), 0.7.dp.toPx())
            }
            val coords = points.mapIndexed { idx, v ->
                val x = if (points.size == 1) w / 2f else w * idx / (points.size - 1f)
                val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                Offset(x, h * (1f - norm))
            }
            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val midX = (p0.x + p1.x) / 2f
                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }
            drawPath(
                fillPath,
                Brush.verticalGradient(listOf(p.neonCyan.copy(alpha = 0.28f), Color.Transparent))
            )
            drawPath(
                linePath,
                Brush.horizontalGradient(listOf(Color(0xFF00C2FF), p.neonCyan, Color(0xFF38F8B8))),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val peakIdx = points.indices.maxByOrNull { points[it] } ?: 0
            val pk = coords[peakIdx]
            drawCircle(Color.White, 2.8.dp.toPx(), pk)
            drawCircle(p.neonCyan, 2.6.dp.toPx(), coords.last())
        }
        // Peak & Now micro-chips matching the mockup
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC24305A))
                    .border(0.7.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(formatTempWhole(peakC, useFahrenheit), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC0A4B58))
                    .border(0.7.dp, Color(0xFF28F0B4), RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(formatTempWhole(nowC, useFahrenheit), color = Color(0xFF56FFD0), fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Ascending glowing emerald-to-cyan signal bars matching the mockup Battery card.
 */
@Composable
fun MiniSignalBars(
    filledBars: Int = 5,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val heights = listOf(6.dp, 9.dp, 12.dp, 15.dp, 18.dp)
        heights.forEachIndexed { idx, h ->
            val active = idx < filledBars
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (active) Brush.verticalGradient(listOf(Color(0xFF00F0FF), Color(0xFF28F08A)))
                        else Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x22FFFFFF)))
                    )
            )
        }
    }
}

/**
 * Small crisp green check row matching Storage, Gaming Heat, and Security Check cards.
 */
@Composable
fun MiniCheckRow(
    text: String,
    accent: Color = Color(0xFF28F09C)
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = text,
            color = Color(0xFFD2E0FF),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Celebration toast banner with 3D badge flip & zero ads.
 */
@Composable
fun CelebrationOverlayCard(
    event: CelebrationEvent,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val flipAnim = remember(event.id) { Animatable(if (reduceMotion) 0f else 180f) }
    LaunchedEffect(event.id, reduceMotion) {
        if (!reduceMotion) {
            flipAnim.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = 260f))
        }
    }

    DashboardGlowCard(
        modifier = modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFF28F0B4), Color(0xFF00E5FF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFF28F0B4),
        innerGlowAlpha = 0.28f,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer { rotationY = flipAnim.value }
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFFF2EA6)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = event.subtitle,
                    color = Color(0xFFBBD0FF),
                    fontSize = 11.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss",
                tint = Color(0xFF9CB4E0),
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onDismiss)
            )
        }
    }
}
