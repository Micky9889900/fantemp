package com.frostcore.fantemp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.AnimatedTempText
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.NeonVectorIcon
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlin.math.abs

@Composable
fun HomeScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples: List<TempSampleEntity>,
    onCheckTemperature: () -> Unit,
    onOpenRoute: (String) -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.checkGeneration) {
        if (uiState.checkGeneration > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

    val chartPoints = if (samples.size >= 2) {
        samples.takeLast(16).map { it.batteryTempC }
    } else {
        listOf(uiState.battery.tempC - 0.6f, uiState.battery.tempC)
    }
    val chartTimes = if (samples.size >= 2) {
        samples.takeLast(16).map { it.timestampMs }
    } else emptyList()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF101B44), Color(0xFF1D174E))))
                            .border(
                                1.2.dp,
                                Brush.linearGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)),
                                RoundedCornerShape(13.dp)
                            )
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.nav_fan_badge),
                            contentDescription = "FanTemp",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "FanTemp",
                            color = p.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        )
                        Text(
                            text = "Monitor your phone's temperature",
                            color = p.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                NeonIconTile(
                    type = NeonIconType.SETTINGS,
                    contentDescription = "Settings",
                    size = 42.dp,
                    cornerRadius = 13.dp,
                    modifier = Modifier.clickable { onOpenRoute("settings") }
                )
            }
        }

        // Main Hero Card
        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(
                    cornerRadius = 22.dp,
                    borderStart = p.neonCyan,
                    borderEnd = p.neonPink
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedFanSwirlHero(
                            status = uiState.tempStatus,
                            scanning = uiState.isCheckingTemp,
                            size = 138.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Battery Temp",
                                color = p.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            AnimatedTempText(
                                tempC = uiState.battery.tempC,
                                useFahrenheit = settings.useFahrenheit,
                                fontSize = 36.sp
                            )

                            val delta = uiState.deltaFromLastC
                            if (delta != null && abs(delta) >= 0.1f) {
                                val deltaVal = if (settings.useFahrenheit) delta * 9f / 5f else delta
                                val unit = if (settings.useFahrenheit) "°F" else "°C"
                                val arrow = if (deltaVal > 0) "↑" else "↓"
                                val chipColor = if (deltaVal > 0) p.statusWarm else p.neonCyan
                                Text(
                                    text = String.format("%s %.1f%s vs last", arrow, abs(deltaVal), unit),
                                    color = chipColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(chipColor.copy(alpha = 0.15f))
                                        .border(1.dp, chipColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }

                            TempStatusBadge(
                                status = uiState.tempStatus,
                                popTrigger = uiState.checkGeneration
                            )

                            if (uiState.cpuTempC != null) {
                                Text(
                                    text = "CPU ${formatTemp(uiState.cpuTempC, settings.useFahrenheit)}",
                                    color = p.neonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    TempLineChart(
                        tempsC = chartPoints,
                        modifier = Modifier.height(114.dp),
                        useFahrenheit = settings.useFahrenheit,
                        timestampsMs = chartTimes
                    )

                    Spacer(Modifier.height(12.dp))

                    GradientPillButton(
                        text = if (uiState.isCheckingTemp) "Reading Sensors..." else "Check Temperature",
                        iconType = NeonIconType.THERMOMETER,
                        loading = uiState.isCheckingTemp,
                        onClick = onCheckTemperature
                    )
                }
            }
        }

        // Health Score & Daily Streak Row
        item {
            StaggeredEntrance(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeonGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        borderStart = p.statusNormal,
                        borderEnd = p.neonCyan
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NeonVectorIcon(
                                type = NeonIconType.SHIELD_OK,
                                size = 24.dp,
                                startColor = p.statusNormal,
                                endColor = p.neonCyan
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Health Score", color = p.textSecondary, fontSize = 11.sp)
                                Text(
                                    "${uiState.healthScore}/100",
                                    color = p.textPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    NeonGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        borderStart = p.neonPink,
                        borderEnd = p.neonPurple
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NeonVectorIcon(
                                type = NeonIconType.FIRE,
                                size = 24.dp,
                                startColor = p.statusWarm,
                                endColor = p.neonPink
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Daily Streak", color = p.textSecondary, fontSize = 11.sp)
                                Text(
                                    "${settings.streakCount} ${if (settings.streakCount == 1) "day" else "days"}",
                                    color = p.textPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "Device Monitors",
                color = p.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Quick Monitor Tiles (2x3 + Security)
        item {
            StaggeredEntrance(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickMonitorTile(
                            title = "Temperature",
                            value = formatTemp(uiState.battery.tempC, settings.useFahrenheit),
                            subtitle = "History & alerts",
                            iconType = NeonIconType.TEMPERATURE,
                            borderStart = p.neonCyan,
                            borderEnd = p.neonBlue,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("temperature") }

                        QuickMonitorTile(
                            title = "Battery",
                            value = "${uiState.battery.levelPct}%",
                            subtitle = uiState.battery.statusLabel,
                            iconType = NeonIconType.BATTERY,
                            borderStart = p.statusNormal,
                            borderEnd = p.neonCyan,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("battery") }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickMonitorTile(
                            title = "CPU & RAM",
                            value = "${uiState.cpuRam.ramUsedPct}% RAM",
                            subtitle = "${uiState.cpuRam.coreCount} cores live",
                            iconType = NeonIconType.CPU,
                            borderStart = p.neonBlue,
                            borderEnd = p.neonPurple,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("cpu_ram") }

                        QuickMonitorTile(
                            title = "Storage",
                            value = "${formatBytes(uiState.storage.freeBytes)} free",
                            subtitle = "${uiState.storage.usedPct}% used",
                            iconType = NeonIconType.STORAGE,
                            borderStart = p.neonPurple,
                            borderEnd = p.neonPink,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("storage") }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickMonitorTile(
                            title = "Gaming Heat",
                            value = if (uiState.gamingSession.isRunning) "Logging..." else "Session Log",
                            subtitle = "Track play temps",
                            iconType = NeonIconType.GAMING,
                            borderStart = p.neonCyan,
                            borderEnd = p.neonPink,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("gaming_heat") }

                        QuickMonitorTile(
                            title = "Apps",
                            value = "App Manager",
                            subtitle = "Size & info",
                            iconType = NeonIconType.APPS,
                            borderStart = p.neonBlue,
                            borderEnd = p.neonPurple,
                            modifier = Modifier.weight(1f)
                        ) { onOpenRoute("apps") }
                    }

                    NeonGlassCard(
                        cornerRadius = 18.dp,
                        borderStart = p.statusNormal,
                        borderEnd = p.neonCyan,
                        onClick = { onOpenRoute("security") }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonIconTile(
                                type = NeonIconType.SECURITY,
                                contentDescription = "Security Check",
                                size = 44.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Security Check", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Permission & install source audit (not an antivirus)", color = p.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMonitorTile(
    title: String,
    value: String,
    subtitle: String,
    iconType: NeonIconType,
    borderStart: Color,
    borderEnd: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalFanTempPalette.current
    NeonGlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        borderStart = borderStart,
        borderEnd = borderEnd,
        onClick = onClick
    ) {
        NeonIconTile(
            type = iconType,
            contentDescription = title,
            size = 44.dp,
            accentStart = borderStart,
            accentEnd = borderEnd
        )
        Spacer(Modifier.height(10.dp))
        Text(title, color = p.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = p.textMuted, fontSize = 11.sp)
    }
}
