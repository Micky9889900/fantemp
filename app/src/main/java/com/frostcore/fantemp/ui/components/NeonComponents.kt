package com.frostcore.fantemp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.domain.formatTempWhole
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun NeonBackground(
    route: String = "home",
    backgroundStyle: String = "auto",
    scrollOffsetPx: () -> Float = { 0f },
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val p = LocalFanTempPalette.current
    val resolvedStyle = if (backgroundStyle == "auto") {
        when (route) {
            "home" -> "galaxy"
            "temperature", "cooler" -> "crystals"
            "battery", "battery_saver" -> "circuit"
            "cpu_ram", "cpu_monitor" -> "portal"
            "storage", "junk_cleaner" -> "wave"
            "gaming_heat", "game_booster" -> "nebula"
            "apps", "app_manager" -> "circuit"
            "security" -> "portal"
            else -> "galaxy"
        }
    } else backgroundStyle

    val (glowA, glowB) = when (resolvedStyle) {
        "crystals", "ice" -> Color(0xFF18E8FF) to Color(0xFF28F0B4)
        "circuit" -> Color(0xFF22D3EE) to Color(0xFF2EE6A6)
        "portal" -> Color(0xFF38BDF8) to Color(0xFFA855F7)
        "wave" -> Color(0xFF6366F1) to Color(0xFFEC4899)
        "nebula" -> Color(0xFFA855F7) to Color(0xFFEC4899)
        else -> Color(0xFF22D3EE) to Color(0xFF9333EA)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgMid, p.bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val parallax = scrollOffsetPx() * 0.14f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowA.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.14f - parallax * 0.4f),
                    radius = w * 0.85f
                ),
                center = Offset(w * 0.18f, h * 0.14f - parallax * 0.4f),
                radius = w * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowB.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * 0.86f, h * 0.48f - parallax * 0.3f),
                    radius = w * 0.80f
                ),
                center = Offset(w * 0.86f, h * 0.48f - parallax * 0.3f),
                radius = w * 0.80f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.neonPink.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.35f, h * 0.88f),
                    radius = w * 0.70f
                ),
                center = Offset(w * 0.35f, h * 0.88f),
                radius = w * 0.70f
            )

            val traceColor = glowA.copy(alpha = 0.11f)
            val traceStroke = 1.dp.toPx()
            val leftTrace = Path().apply {
                moveTo(w * 0.04f, h * 0.06f)
                lineTo(w * 0.04f, h * 0.22f)
                lineTo(w * 0.11f, h * 0.27f)
                lineTo(w * 0.11f, h * 0.42f)
            }
            drawPath(leftTrace, color = traceColor, style = Stroke(width = traceStroke))
            drawCircle(color = glowA.copy(alpha = 0.24f), radius = 2.5.dp.toPx(), center = Offset(w * 0.11f, h * 0.42f))

            val rightTrace = Path().apply {
                moveTo(w * 0.96f, h * 0.12f)
                lineTo(w * 0.96f, h * 0.34f)
                lineTo(w * 0.88f, h * 0.40f)
                lineTo(w * 0.88f, h * 0.62f)
                lineTo(w * 0.94f, h * 0.67f)
            }
            drawPath(rightTrace, color = glowB.copy(alpha = 0.12f), style = Stroke(width = traceStroke))
            drawCircle(color = glowB.copy(alpha = 0.24f), radius = 2.5.dp.toPx(), center = Offset(w * 0.88f, h * 0.40f))

            val stars = listOf(
                Triple(0.12f, 0.08f, 1.3f), Triple(0.32f, 0.05f, 1.0f), Triple(0.68f, 0.09f, 1.5f),
                Triple(0.84f, 0.16f, 1.1f), Triple(0.22f, 0.26f, 1.2f), Triple(0.76f, 0.28f, 1.6f),
                Triple(0.08f, 0.45f, 1.1f), Triple(0.92f, 0.52f, 1.4f), Triple(0.18f, 0.64f, 1.2f),
                Triple(0.64f, 0.58f, 1.0f), Triple(0.82f, 0.74f, 1.5f), Triple(0.28f, 0.82f, 1.3f),
                Triple(0.52f, 0.36f, 0.9f), Triple(0.44f, 0.72f, 1.1f), Triple(0.90f, 0.88f, 1.2f)
            )
            stars.forEachIndexed { idx, (sx, sy, rad) ->
                val depth = if (idx % 2 == 0) 1.0f else 0.55f
                val y = ((h * sy - parallax * depth) % h + h) % h
                val col = if (idx % 3 == 0) glowA else if (idx % 3 == 1) Color.White else glowB
                drawCircle(
                    color = col.copy(alpha = 0.38f),
                    radius = rad.dp.toPx(),
                    center = Offset(w * sx, y)
                )
            }
        }
        content()
    }
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderStart: Color? = null,
    borderEnd: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val shape = RoundedCornerShape(cornerRadius)
    val startColor = borderStart ?: p.borderCyan
    val midColor = p.borderPurple
    val endColor = borderEnd ?: p.borderPink

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null && !reduceMotion) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.34f else 0.14f,
        animationSpec = tween(180),
        label = "card_glow_alpha"
    )
    val borderAlpha = if (pressed && onClick != null) 0.98f else 0.72f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(startColor.copy(alpha = glowAlpha), endColor.copy(alpha = glowAlpha))
                    ),
                    topLeft = Offset(-2.dp.toPx(), -1.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius((cornerRadius + 2.dp).toPx(), (cornerRadius + 2.dp).toPx())
                )
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(p.cardBg, p.cardBgAlt)
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        startColor.copy(alpha = borderAlpha),
                        midColor.copy(alpha = borderAlpha * 0.9f),
                        endColor.copy(alpha = borderAlpha)
                    )
                ),
                shape = shape
            )
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = startColor.copy(alpha = 0.45f)),
                        onClick = onClick
                    )
                } else it
            }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(2.dp).align(Alignment.TopCenter)) {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent)
                ),
                start = Offset(size.width * 0.12f, 1.dp.toPx()),
                end = Offset(size.width * 0.88f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), content = content)
    }
}

@Composable
fun GradientPillButton(
    text: String,
    iconType: NeonIconType? = null,
    icon: ImageVector? = null,
    accentStart: Color? = null,
    accentEnd: Color? = null,
    loading: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val c1 = accentStart ?: Color(0xFF14D4FF)
    val cMid = Color(0xFF5B5BFF)
    val c2 = accentEnd ?: Color(0xFFE039D5)
    val shape = RoundedCornerShape(999.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(c1.copy(alpha = 0.24f), c2.copy(alpha = 0.24f))),
                    topLeft = Offset(-3.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width + 6.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius(999f, 999f)
                )
            }
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(c1, cMid, c2)))
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF9DF7FF), Color.White.copy(alpha = 0.55f), Color(0xFFFFA6F6))
                ),
                shape = shape
            )
            .clickable(
                enabled = !loading,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.48f
                ),
                cornerRadius = CornerRadius(999f, 999f)
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    color = Color.White,
                    strokeWidth = 2.4.dp
                )
                Spacer(Modifier.width(10.dp))
            } else if (iconType != null) {
                Icon(
                    imageVector = iconType.toVector(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
            if (!loading) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AnimatedTempText(
    tempC: Float,
    useFahrenheit: Boolean,
    fontSize: TextUnit = 38.sp,
    color: Color = LocalFanTempPalette.current.textPrimary,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val animatedTemp by animateFloatAsState(
        targetValue = tempC,
        animationSpec = if (reduceMotion) tween(0) else tween(520, easing = FastOutSlowInEasing),
        label = "temp_count"
    )
    Text(
        text = formatTemp(animatedTemp, useFahrenheit),
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        modifier = modifier
    )
}

@Composable
fun TempStatusBadge(
    status: TempStatus,
    popTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val color by animateColorAsState(
        targetValue = when (status) {
            TempStatus.NORMAL -> p.statusNormal
            TempStatus.WARM -> p.statusWarm
            TempStatus.HOT -> p.statusHot
        },
        animationSpec = tween(350),
        label = "badge_color"
    )
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(popTrigger) {
        if (popTrigger > 0 && !reduceMotion) {
            popScale.snapTo(0.76f)
            popScale.animateTo(
                1f,
                spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
            )
        }
    }
    val icon = when (status) {
        TempStatus.NORMAL -> Icons.Rounded.CheckCircle
        TempStatus.WARM, TempStatus.HOT -> Icons.Rounded.Warning
    }
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = status.label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun NeonRingGauge(
    progress: Float,
    targetPercent: Int? = null,
    centerText: String? = null,
    subtitle: String,
    accentStart: Color,
    accentEnd: Color,
    size: Dp = 132.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val target = progress.coerceIn(0.03f, 1f)
    val sweepAnim = remember { Animatable(if (reduceMotion) target else 0f) }

    LaunchedEffect(target, reduceMotion) {
        if (reduceMotion) sweepAnim.snapTo(target)
        else sweepAnim.animateTo(target, tween(850, easing = FastOutSlowInEasing))
    }

    val displayedText = if (targetPercent != null) {
        val ratio = if (target > 0f) (sweepAnim.value / target).coerceIn(0f, 1f) else 1f
        "${(targetPercent * ratio).roundToInt()}%"
    } else {
        centerText ?: "${(sweepAnim.value * 100f).roundToInt()}%"
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val strokePx = 10.dp.toPx()
            val glowStrokePx = 18.dp.toPx()
            val sweepDeg = 360f * sweepAnim.value

            drawArc(
                color = Color.White.copy(alpha = 0.08f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(accentStart.copy(alpha = 0.28f), accentEnd.copy(alpha = 0.28f), accentStart.copy(alpha = 0.28f))),
                startAngle = -90f,
                sweepAngle = sweepDeg,
                useCenter = false,
                style = Stroke(width = glowStrokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(accentStart, accentEnd, accentStart)),
                startAngle = -90f,
                sweepAngle = sweepDeg,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = displayedText,
                color = p.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                color = p.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun TempLineChart(
    tempsC: List<Float>,
    useFahrenheit: Boolean,
    timestampsMs: List<Long> = emptyList(),
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val points = if (tempsC.size >= 2) tempsC else listOf(tempsC.firstOrNull() ?: 32f, tempsC.firstOrNull() ?: 32f)
    val peakC = points.maxOrNull() ?: 32f
    val latestC = points.lastOrNull() ?: 32f
    val minVal = min(20f, (points.minOrNull() ?: 25f) - 4f)
    val maxVal = max(50f, peakC + 6f)

    val drawProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(points.size, reduceMotion) {
        if (reduceMotion) {
            drawProgress.snapTo(1f)
        } else {
            drawProgress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        }
    }

    var selectedIdx by remember(points.size) { mutableIntStateOf(-1) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(136.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x55080E26))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .pointerInput(points) {
                detectTapGestures { offset ->
                    val leftPad = 38.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val usable = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val frac = ((offset.x - leftPad) / usable).coerceIn(0f, 1f)
                    val idx = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                    selectedIdx = if (selectedIdx == idx) -1 else idx
                }
            }
            .pointerInput(points) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, _ ->
                        val leftPad = 38.dp.toPx()
                        val rightPad = 14.dp.toPx()
                        val usable = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val frac = ((change.position.x - leftPad) / usable).coerceIn(0f, 1f)
                        selectedIdx = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                    }
                )
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 38.dp, top = 26.dp, end = 14.dp, bottom = 14.dp)
        ) {
            val w = size.width
            val h = size.height
            for (i in 0..3) {
                val y = h * i / 3f
                drawLine(
                    color = Color.White.copy(alpha = 0.09f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (i in 1..3) {
                val x = w * i / 4f
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, v ->
                val x = if (points.size <= 1) w else (idx.toFloat() / (points.size - 1)) * w
                val norm = ((v - minVal) / (maxVal - minVal).coerceAtLeast(1f)).coerceIn(0f, 1f)
                val y = h - norm * h
                Offset(x, y)
            }

            val visibleMaxX = w * drawProgress.value
            val visibleCoords = mutableListOf<Offset>()
            for (i in coords.indices) {
                val pt = coords[i]
                if (pt.x <= visibleMaxX) {
                    visibleCoords.add(pt)
                } else {
                    if (i > 0) {
                        val prev = coords[i - 1]
                        val seg = (pt.x - prev.x).coerceAtLeast(0.001f)
                        val t = ((visibleMaxX - prev.x) / seg).coerceIn(0f, 1f)
                        visibleCoords.add(Offset(visibleMaxX, prev.y + (pt.y - prev.y) * t))
                    }
                    break
                }
            }

            if (visibleCoords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(visibleCoords.first().x, visibleCoords.first().y)
                    for (i in 1 until visibleCoords.size) {
                        val prev = visibleCoords[i - 1]
                        val curr = visibleCoords[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(visibleCoords.last().x, h)
                    lineTo(visibleCoords.first().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(p.neonCyan.copy(alpha = 0.28f), p.neonPurple.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(p.neonCyan.copy(alpha = 0.35f), p.neonPurple.copy(alpha = 0.35f), p.neonPink.copy(alpha = 0.35f))),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            val peakIndex = points.indices.maxByOrNull { points[it] } ?: 0
            coords.forEachIndexed { idx, pt ->
                if (pt.x <= visibleMaxX + 1f) {
                    val isPeak = idx == peakIndex
                    val isLast = idx == coords.lastIndex
                    val isSel = idx == selectedIdx
                    val dotColor = when {
                        isSel -> Color.White
                        isPeak -> p.neonPink
                        isLast -> p.statusNormal
                        else -> p.neonCyan
                    }
                    if (isPeak || isLast || isSel) {
                        drawCircle(color = dotColor.copy(alpha = 0.32f), radius = 7.dp.toPx(), center = pt)
                    }
                    drawCircle(
                        color = dotColor,
                        radius = if (isPeak || isLast || isSel) 4.dp.toPx() else 2.5.dp.toPx(),
                        center = pt
                    )
                }
            }

            if (selectedIdx in coords.indices) {
                val pt = coords[selectedIdx]
                drawLine(
                    color = p.neonCyan.copy(alpha = 0.65f),
                    start = Offset(pt.x, 0f),
                    end = Offset(pt.x, h),
                    strokeWidth = 1.2.dp.toPx()
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp, top = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatTempWhole(maxVal, useFahrenheit), color = p.textMuted, fontSize = 9.sp)
            Spacer(Modifier.height(24.dp))
            Text(formatTempWhole((maxVal + minVal) / 2f, useFahrenheit), color = p.textMuted, fontSize = 9.sp)
            Spacer(Modifier.height(24.dp))
            Text(formatTempWhole(minVal, useFahrenheit), color = p.textMuted, fontSize = 9.sp)
        }

        if (selectedIdx in points.indices) {
            val selTemp = points[selectedIdx]
            val ageLabel = if (selectedIdx in timestampsMs.indices) {
                val mins = ((System.currentTimeMillis() - timestampsMs[selectedIdx]) / 60_000L).coerceAtLeast(0L)
                if (mins == 0L) "Just now" else "${mins}m ago"
            } else {
                val stepsAgo = points.lastIndex - selectedIdx
                if (stepsAgo == 0) "Now" else "-${stepsAgo} pt"
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xEE0F1B44))
                    .border(1.dp, p.neonCyan.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatTemp(selTemp, useFahrenheit)} · $ageLabel",
                    color = p.textPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChartBadge("Peak ${formatTempWhole(peakC, useFahrenheit)}", p.neonPink)
                ChartBadge("Now ${formatTempWhole(latestC, useFahrenheit)}", p.statusNormal)
            }
        }
    }
}

@Composable
private fun ChartBadge(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    iconType: NeonIconType? = null,
    onBack: (() -> Unit)? = null
) {
    val p = LocalFanTempPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC111A3E))
                    .border(1.dp, p.borderCyan.copy(alpha = 0.5f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = p.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = p.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.2).sp
            )
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = p.textSecondary, fontSize = 12.sp)
            }
        }
        if (iconType != null) {
            Spacer(Modifier.width(10.dp))
            NeonIconTile(
                type = iconType,
                contentDescription = title,
                size = 42.dp,
                cornerRadius = 13.dp,
                expandOnEntry = true
            )
        }
    }
}

@Composable
fun NeonBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "navFan")
    val centerRot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "navFanRot"
    )

    val tempSelected = currentRoute == "temperature"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .height(74.dp)
    ) {
        // Mockup dark frosted glass bar with bright cyan->violet->magenta top rim glow
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE10193C), Color(0xFA070B1E))
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            p.neonCyan.copy(alpha = 0.85f),
                            p.neonPurple.copy(alpha = 0.80f),
                            p.neonPink.copy(alpha = 0.85f)
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            MockupNavItem(
                label = "Home",
                icon = Icons.Rounded.Home,
                selected = currentRoute == "home",
                onClick = { onNavigate("home") },
                modifier = Modifier.weight(1f)
            )
            MockupNavItem(
                label = "Tools",
                icon = Icons.Rounded.Build,
                selected = currentRoute == "tools" || currentRoute in setOf("battery", "cpu_ram", "storage", "apps", "security", "gaming_heat", "settings"),
                onClick = { onNavigate("tools") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(68.dp))
            MockupNavItem(
                label = "Reports",
                icon = Icons.Rounded.BarChart,
                selected = currentRoute == "reports",
                onClick = { onNavigate("reports") },
                modifier = Modifier.weight(1f)
            )
            MockupNavItem(
                label = androidx.compose.ui.res.stringResource(R.string.nav_wallpapers),
                icon = Icons.Rounded.Wallpaper,
                selected = currentRoute == "wallpapers",
                onClick = { onNavigate("wallpapers") },
                modifier = Modifier.weight(1f)
            )
        }

        // Raised glowing center 3D Blender Fan button (exact mockup centerpiece)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-8).dp)
                .size(64.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (tempSelected) p.neonCyan else Color(0xFF3A8BFF)).copy(alpha = 0.52f),
                                p.neonPink.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.78f
                        )
                    )
                }
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF15255B), Color(0xFF070D24))))
                .clickable { onNavigate("temperature") },
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
                    .graphicsLayer { rotationZ = if (reduceMotion) 0f else centerRot }
            ) {
                drawCircle(
                    brush = Brush.sweepGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink, p.neonCyan)),
                    style = Stroke(width = if (tempSelected) 2.8.dp.toPx() else 2.2.dp.toPx())
                )
            }
            Image(
                painter = painterResource(id = R.drawable.fan3d_00),
                contentDescription = "Temperature Monitor",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            )
        }
    }
}

@Composable
private fun MockupNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else Color(0xFF8FA6D4),
        animationSpec = tween(220),
        label = "navTint"
    )
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (selected) Modifier.background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x661C8DFF), Color(0x181C8DFF), Color.Transparent)
                    )
                ) else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) p.neonCyan else tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = tint,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
