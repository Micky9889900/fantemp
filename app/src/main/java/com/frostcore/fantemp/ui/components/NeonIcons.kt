package com.frostcore.fantemp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion

enum class NeonIconType {
    TEMPERATURE,
    BATTERY,
    CPU,
    STORAGE,
    GAMING,
    APPS,
    SECURITY,
    SETTINGS,
    THERMOMETER,
    SNOWFLAKE,
    ROCKET,
    CLEAN,
    TRASH,
    INFO,
    ALERT,
    FIRE,
    SHIELD_OK
}

fun NeonIconType.toVector(): ImageVector = when (this) {
    NeonIconType.TEMPERATURE, NeonIconType.THERMOMETER -> Icons.Rounded.DeviceThermostat
    NeonIconType.BATTERY -> Icons.Rounded.BatteryChargingFull
    NeonIconType.CPU -> Icons.Rounded.Memory
    NeonIconType.STORAGE -> Icons.Rounded.Storage
    NeonIconType.GAMING -> Icons.Rounded.SportsEsports
    NeonIconType.APPS -> Icons.Rounded.Apps
    NeonIconType.SECURITY -> Icons.Rounded.Security
    NeonIconType.SETTINGS -> Icons.Rounded.Settings
    NeonIconType.SNOWFLAKE -> Icons.Rounded.AcUnit
    NeonIconType.ROCKET -> Icons.Rounded.RocketLaunch
    NeonIconType.CLEAN -> Icons.Rounded.CleaningServices
    NeonIconType.TRASH -> Icons.Rounded.DeleteOutline
    NeonIconType.INFO -> Icons.Rounded.Info
    NeonIconType.ALERT -> Icons.Rounded.NotificationsActive
    NeonIconType.FIRE -> Icons.Rounded.LocalFireDepartment
    NeonIconType.SHIELD_OK -> Icons.Rounded.VerifiedUser
}

@Composable
fun NeonIconType.defaultGradient(): Pair<Color, Color> {
    val p = LocalFanTempPalette.current
    return when (this) {
        NeonIconType.TEMPERATURE, NeonIconType.SNOWFLAKE, NeonIconType.THERMOMETER -> p.neonCyan to p.neonBlue
        NeonIconType.BATTERY -> p.statusNormal to p.neonCyan
        NeonIconType.CPU, NeonIconType.ROCKET -> p.neonCyan to p.neonPurple
        NeonIconType.STORAGE, NeonIconType.CLEAN -> p.neonPurple to p.neonPink
        NeonIconType.GAMING -> p.neonCyan to p.neonPink
        NeonIconType.APPS -> p.neonBlue to p.neonPurple
        NeonIconType.SECURITY, NeonIconType.SHIELD_OK -> p.statusNormal to p.neonBlue
        NeonIconType.SETTINGS -> p.neonCyan to p.neonPurple
        NeonIconType.TRASH -> p.neonPink to p.neonPurple
        NeonIconType.INFO -> p.neonCyan to p.neonBlue
        NeonIconType.ALERT -> p.statusWarm to p.neonPink
        NeonIconType.FIRE -> p.statusWarm to p.neonPink
    }
}

@Composable
fun NeonVectorIcon(
    type: NeonIconType,
    contentDescription: String? = null,
    size: Dp = 24.dp,
    startColor: Color? = null,
    endColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val (defStart, defEnd) = type.defaultGradient()
    val c1 = startColor ?: defStart
    val c2 = endColor ?: defEnd
    val brush = remember(c1, c2) { Brush.linearGradient(listOf(c1, c2)) }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c1.copy(alpha = 0.28f), Color.Transparent),
                        center = center,
                        radius = this.size.maxDimension * 0.72f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = type.toVector(),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithCache {
                    onDrawWithContent {
                        drawContent()
                        drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
                    }
                }
        )
    }
}

@Composable
fun NeonIconTile(
    type: NeonIconType,
    contentDescription: String? = null,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    accentStart: Color? = null,
    accentEnd: Color? = null,
    expandOnEntry: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val reduceMotion = LocalReduceMotion.current
    val (defStart, defEnd) = type.defaultGradient()
    val c1 = accentStart ?: defStart
    val c2 = accentEnd ?: defEnd
    val shape = RoundedCornerShape(cornerRadius)

    val scaleAnim = remember { Animatable(if (expandOnEntry && !reduceMotion) 0.72f else 1f) }
    LaunchedEffect(expandOnEntry, reduceMotion) {
        if (expandOnEntry && !reduceMotion) {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            scaleAnim.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(c1.copy(alpha = 0.28f), c2.copy(alpha = 0.08f), Color.Transparent),
                        center = center,
                        radius = this.size.maxDimension * 0.85f
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF101940), Color(0xFF181B4B))
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(listOf(c1.copy(alpha = 0.92f), p.neonPurple.copy(alpha = 0.82f), c2.copy(alpha = 0.92f))),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent)
                ),
                start = Offset(this.size.width * 0.15f, 1.5.dp.toPx()),
                end = Offset(this.size.width * 0.85f, 1.5.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
        NeonVectorIcon(
            type = type,
            contentDescription = contentDescription,
            size = size * 0.56f,
            startColor = c1,
            endColor = c2,
            modifier = Modifier.padding(2.dp)
        )
    }
}
