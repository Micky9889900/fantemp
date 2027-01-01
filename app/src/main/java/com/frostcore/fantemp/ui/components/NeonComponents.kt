package com.frostcore.fantemp.ui.components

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
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.formatTempWhole
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlin.math.max
import kotlin.math.min

@Composable
fun NeonBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = LocalFanTempPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.neonCyan.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.18f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.neonPurple.copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.35f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.35f)
            )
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
    val shape = RoundedCornerShape(cornerRadius)
    val startColor = borderStart ?: p.borderCyan.copy(alpha = 0.65f)
    val endColor = borderEnd ?: p.borderPurple.copy(alpha = 0.65f)
    val baseMod = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(p.cardBg, p.cardBgAlt)
            )
        )
        .border(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(startColor, endColor)),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(16.dp)
    Column(modifier = baseMod, content = content)
}

@Composable
fun GradientPillButton(
    text: String,
    icon: ImageVector? = null,
    loading: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF00D2FF), Color(0xFF3B82F6), Color(0xFFC026D3))
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.35f), shape)
            .clickable(enabled = !loading, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.4.dp
            )
            Spacer(Modifier.width(10.dp))
        } else if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        if (!loading) {
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TempStatusBadge(status: TempStatus, modifier: Modifier = Modifier) {
    val p = LocalFanTempPalette.current
    val color = when (status) {
        TempStatus.NORMAL -> p.statusNormal
        TempStatus.WARM -> p.statusWarm
        TempStatus.HOT -> p.statusHot
    }
    val icon = when (status) {
        TempStatus.NORMAL -> Icons.Rounded.CheckCircle
        TempStatus.WARM, TempStatus.HOT -> Icons.Rounded.Warning
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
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
fun HeroFanIllustration(
    scanning: Boolean,
    size: Dp = 152.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val infinite = rememberInfiniteTransition(label = "fan_scan")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 900 else 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rot"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().rotate(ringRotation)) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, p.neonCyan, p.neonPurple, p.neonPink, Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = if (scanning) 280f else 180f,
                useCenter = false,
                style = Stroke(width = if (scanning) 5.dp.toPx() else 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Image(
            painter = painterResource(id = R.drawable.hero_fan),
            contentDescription = "FanTemp Monitor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        )
    }
}

@Composable
fun NeonRingGauge(
    progress: Float,
    centerText: String,
    subtitle: String,
    accentStart: Color,
    accentEnd: Color,
    size: Dp = 124.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = Color.White.copy(alpha = 0.1f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(accentStart, accentEnd, accentStart)),
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0.02f, 1f),
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerText, color = p.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = p.textSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun TempLineChart(
    tempsC: List<Float>,
    useFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val points = if (tempsC.size >= 2) tempsC else listOf(tempsC.firstOrNull() ?: 32f, tempsC.firstOrNull() ?: 32f)
    val peakC = points.maxOrNull() ?: 32f
    val latestC = points.lastOrNull() ?: 32f
    val minVal = min(20f, (points.minOrNull() ?: 25f) - 4f)
    val maxVal = max(50f, peakC + 6f)

    Box(modifier = modifier.fillMaxWidth().height(128.dp)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(start = 34.dp, top = 16.dp, end = 14.dp, bottom = 12.dp)) {
            val w = size.width
            val h = size.height
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = h * i / gridSteps
                drawLine(
                    color = Color.White.copy(alpha = 0.10f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            val coords = points.mapIndexed { idx, v ->
                val x = if (points.size <= 1) w else (idx.toFloat() / (points.size - 1)) * w
                val norm = ((v - minVal) / (maxVal - minVal).coerceAtLeast(1f)).coerceIn(0f, 1f)
                val y = h - norm * h
                Offset(x, y)
            }
            val linePath = Path().apply {
                coords.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(p.neonCyan.copy(alpha = 0.30f), p.neonPurple.copy(alpha = 0.04f))
                )
            )
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            coords.forEachIndexed { idx, pt ->
                val isLast = idx == coords.lastIndex
                val isPeak = points[idx] == peakC
                if (isLast || isPeak || points.size <= 10) {
                    drawCircle(
                        color = if (isLast) p.statusNormal else if (isPeak) p.neonPink else p.neonCyan,
                        radius = if (isLast || isPeak) 4.5.dp.toPx() else 2.8.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
        Column(
            modifier = Modifier.align(Alignment.CenterStart).height(128.dp).padding(top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatTempWhole(maxVal, useFahrenheit), color = p.textSecondary, fontSize = 10.sp)
            Text(formatTempWhole((maxVal + minVal) / 2f, useFahrenheit), color = p.textSecondary, fontSize = 10.sp)
            Text(formatTempWhole(minVal, useFahrenheit), color = p.textSecondary, fontSize = 10.sp)
        }
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniPill("Peak ${formatTempWhole(peakC, useFahrenheit)}", p.neonPink)
            MiniPill("Now ${formatTempWhole(latestC, useFahrenheit)}", p.statusNormal)
        }
    }
}

@Composable
private fun MiniPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ToolTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(p.cardBg)
                .border(1.dp, p.borderCyan.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = p.textPrimary)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = p.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(subtitle, color = p.textSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun NeonBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val p = LocalFanTempPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xE60B1333), Color(0xE6141944))))
                .border(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(p.borderCyan.copy(alpha = 0.7f), p.borderPurple.copy(alpha = 0.7f))),
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem("Home", Icons.Rounded.Home, currentRoute == "home") { onNavigate("home") }
            NavTabItem("Tools", Icons.Rounded.Build, currentRoute == "tools") { onNavigate("tools") }
            Spacer(Modifier.width(64.dp))
            NavTabItem("Battery", Icons.Rounded.BatteryChargingFull, currentRoute == "battery") { onNavigate("battery") }
            NavTabItem("Settings", Icons.Rounded.Settings, currentRoute == "settings") { onNavigate("settings") }
        }

        val tempSelected = currentRoute == "temperature"
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A1230))
                .border(
                    width = if (tempSelected) 2.5.dp else 1.8.dp,
                    brush = Brush.linearGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)),
                    shape = CircleShape
                )
                .clickable { onNavigate("temperature") }
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.nav_fan_badge),
                contentDescription = "Temperature Monitor",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val tint = if (selected) p.neonCyan else p.textSecondary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}
