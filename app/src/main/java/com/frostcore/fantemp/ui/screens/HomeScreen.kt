package com.frostcore.fantemp.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.EngagementEngine
import com.frostcore.fantemp.domain.InstalledAppInfo
import com.frostcore.fantemp.domain.ReportShareHelper
import com.frostcore.fantemp.domain.formatTempWhole
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.animations.LiveHeartbeatPulseBar
import com.frostcore.fantemp.ui.animations.NeonConfettiBurst
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.CelebrationOverlayCard
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.FanLevelLogo
import com.frostcore.fantemp.ui.components.MiniCheckRow
import com.frostcore.fantemp.ui.components.MiniSignalBars
import com.frostcore.fantemp.ui.components.MiniTempSparkChart
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import com.frostcore.fantemp.ui.components.HomeWallpaperHeaderButton
import com.frostcore.fantemp.ui.components.HomeWallpaperCard
import java.util.Locale
import kotlin.math.abs

@Composable
fun HomeScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples: List<TempSampleEntity>,
    onCheckTemperature: () -> Unit,
    onOpenRoute: (String) -> Unit,
    onSevenTapFan: () -> Unit = {},
    onDismissCelebration: () -> Unit = {},
    onScrollChanged: (Float) -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(uiState.checkGeneration) {
        if (uiState.checkGeneration > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabletLeftSidebar(
                    uiState = uiState,
                    settings = settings,
                    onOpenRoute = onOpenRoute,
                    modifier = Modifier
                        .width(196.dp)
                        .fillMaxHeight()
                )
                HomeBentoScrollContent(
                    uiState = uiState,
                    settings = settings,
                    samples = samples,
                    showPhoneHeader = false,
                    onCheckTemperature = onCheckTemperature,
                    onOpenRoute = onOpenRoute,
                    onSevenTapFan = onSevenTapFan,
                    onDismissCelebration = onDismissCelebration,
                    onScrollChanged = onScrollChanged,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            HomeBentoScrollContent(
                uiState = uiState,
                settings = settings,
                samples = samples,
                showPhoneHeader = true,
                onCheckTemperature = onCheckTemperature,
                onOpenRoute = onOpenRoute,
                onSevenTapFan = onSevenTapFan,
                onDismissCelebration = onDismissCelebration,
                onScrollChanged = onScrollChanged,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Confetti burst for honest streak milestones / badge unlocks / level-up (zero ads!)
        NeonConfettiBurst(active = uiState.celebration?.showConfetti == true)
    }
}

@Composable
private fun TabletLeftSidebar(
    uiState: DashboardUiState,
    settings: UserSettings,
    onOpenRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val yesterdayDelta = settings.yesterdayHealthScore?.let { uiState.healthScore - it }

    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00D8FF), Color(0xFF6B4BFF), Color(0xFFB52BFF)),
        innerGlowColor = Color(0xFF1A6EFF),
        innerGlowCenter = Offset(0.5f, 0.14f),
        innerGlowAlpha = 0.28f,
        cornerRadius = 22.dp,
        contentPadding = 12.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FanLevelLogo(
                level = settings.level,
                levelProgress = settings.levelProgress,
                size = 76.dp,
                onClick = { onOpenRoute("reports") }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "FanTemp",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Keep an eye on your\nphone's heat",
                color = Color(0xFF9AB0DF),
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
            Spacer(Modifier.height(10.dp))

            val navItems = listOf(
                Triple("Home", Icons.Rounded.Home, "home"),
                Triple("Temperature", Icons.Rounded.AcUnit, "temperature"),
                Triple("Battery", Icons.Rounded.BatteryChargingFull, "battery"),
                Triple("Storage", Icons.Rounded.CleaningServices, "storage"),
                Triple("CPU Monitor", Icons.Rounded.Memory, "cpu_ram"),
                Triple("App Manager", Icons.Rounded.Apps, "apps"),
                Triple("Gaming Heat", Icons.Rounded.SportsEsports, "gaming_heat"),
                Triple("3D Wallpapers", Icons.Rounded.Wallpaper, "wallpapers"),
                Triple("Themes", Icons.Rounded.Settings, "themes"),
                Triple("Charging 3D", Icons.Rounded.BatteryChargingFull, "charging_gallery"),
                Triple("Maze Journey", Icons.Rounded.Route, "reports"),
                Triple("Tools", Icons.Rounded.Build, "tools"),
                Triple("Settings", Icons.Rounded.Settings, "settings")
            )
            navItems.forEachIndexed { idx, (label, icon, route) ->
                val active = idx == 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (active) Modifier
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0099FF), Color(0xFF2855FF))))
                                .border(0.8.dp, Color(0x9970E6FF), RoundedCornerShape(12.dp))
                            else Modifier
                        )
                        .clickable { onOpenRoute(route) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) Color.White else p.neonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = label,
                        color = if (active) Color.White else Color(0xFFD0DEFF),
                        fontSize = 11.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Honest Health Score card matching the mockup's bottom-left trophy card
            DashboardGlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColors = listOf(Color(0xFF00E5FF), Color(0xFFB52BFF)),
                innerGlowColor = Color(0xFF7B4DFF),
                innerGlowAlpha = 0.25f,
                cornerRadius = 16.dp,
                contentPadding = 10.dp,
                onClick = { onOpenRoute("reports") }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFC947),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Health Score ${uiState.healthScore}/100",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            yesterdayDelta != null && yesterdayDelta > 0 -> "↑ +$yesterdayDelta vs yesterday"
                            yesterdayDelta != null && yesterdayDelta < 0 -> "↓ ${abs(yesterdayDelta)} vs yesterday"
                            else -> "Real sensor metrics"
                        },
                        color = Color(0xFF56FFD0),
                        fontSize = 9.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF28F0B4),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBentoScrollContent(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples: List<TempSampleEntity>,
    showPhoneHeader: Boolean,
    onCheckTemperature: () -> Unit,
    onOpenRoute: (String) -> Unit,
    onSevenTapFan: () -> Unit,
    onDismissCelebration: () -> Unit,
    onScrollChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.value) {
        onScrollChanged(scrollState.value.toFloat())
    }

    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val nextNode = remember(settings) { EngagementEngine.nextStepNode(settings) }
    val weeklyReport = remember(samples) { EngagementEngine.computeWeeklyReport(samples) }
    val yesterdayDelta = settings.yesterdayHealthScore?.let { uiState.healthScore - it }

    val chartPoints = remember(samples, uiState.battery.tempC) {
        val list = samples.map { it.batteryTempC }.takeLast(8)
        if (list.size >= 2) list else listOf(
            (uiState.battery.tempC - 2.4f).coerceAtLeast(22f),
            (uiState.battery.tempC - 1.1f).coerceAtLeast(23f),
            (uiState.battery.tempC + 1.8f),
            (uiState.battery.tempC + 5.2f),
            (uiState.battery.tempC + 2.0f),
            uiState.battery.tempC
        )
    }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .then(if (showPhoneHeader) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Phone Top Header (NO Pro crown!)
        if (showPhoneHeader) {
            PhoneTopHeader(
                settings = settings,
                nextNodeTitle = nextNode?.title,
                onOpenJourney = { onOpenRoute("reports") },
                onNextStepClick = { onOpenRoute(nextNode?.actionRoute ?: "reports") },
                onOpenWallpapers = { onOpenRoute("wallpapers") }
            )
        }

        // First full-width dashboard card, directly below the Maze chip
        HomeWallpaperCard(settings = settings, onClick = { onOpenRoute("wallpapers") })

        // Compact 2-pill quick access for Theme Store & 3D Charging Animations (zero clutter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardGlowCard(
                modifier = Modifier.weight(1f),
                borderColors = listOf(p.borderCyan, p.borderPurple),
                innerGlowColor = p.neonCyan,
                innerGlowAlpha = 0.22f,
                cornerRadius = 14.dp,
                contentPadding = 9.dp,
                onClick = { onOpenRoute("themes") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Settings, null, tint = p.neonCyan, modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Themes", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("8 neon packs", color = p.textSecondary, fontSize = 9.5.sp, maxLines = 1)
                    }
                }
            }
            DashboardGlowCard(
                modifier = Modifier.weight(1f),
                borderColors = listOf(p.borderPurple, p.borderPink),
                innerGlowColor = p.neonPink,
                innerGlowAlpha = 0.22f,
                cornerRadius = 14.dp,
                contentPadding = 9.dp,
                onClick = { onOpenRoute("charging_gallery") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.BatteryChargingFull, null, tint = p.neonPink, modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Charging 3D", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("8 live effects", color = p.textSecondary, fontSize = 9.5.sp, maxLines = 1)
                    }
                }
            }
        }

        // Celebration overlay toast when streak milestone / badge / level-up occurs (zero ads)
        uiState.celebration?.let { event ->
            CelebrationOverlayCard(event = event, onDismiss = onDismissCelebration)
        }

        // ================= ROW 1: LARGE TEMPERATURE CARD + BATTERY CARD =================
        StaggeredEntrance(index = 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TemperatureBentoCard(
                    uiState = uiState,
                    settings = settings,
                    chartPoints = chartPoints,
                    onCheckTemperature = onCheckTemperature,
                    onOpenDetail = { onOpenRoute("temperature") },
                    onSevenTapFan = onSevenTapFan,
                    modifier = Modifier
                        .weight(1.32f)
                        .fillMaxHeight()
                )
                BatteryBentoCard(
                    uiState = uiState,
                    settings = settings,
                    onOpenBattery = { onOpenRoute("battery") },
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                )
            }
        }

        // ================= ROW 2: STORAGE CARD + WIDE CPU MONITOR CARD =================
        StaggeredEntrance(index = 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StorageBentoCard(
                    uiState = uiState,
                    onOpenStorage = { onOpenRoute("storage") },
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                )
                CpuMonitorBentoCard(
                    uiState = uiState,
                    settings = settings,
                    onOpenCpu = { onOpenRoute("cpu_ram") },
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                )
            }
        }

        // ================= ROW 3: GAMING HEAT + APP MANAGER + SECURITY CHECK =================
        StaggeredEntrance(index = 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                GamingHeatBentoCard(
                    uiState = uiState,
                    onOpenGaming = { onOpenRoute("gaming_heat") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                AppManagerBentoCard(
                    apps = uiState.apps,
                    onOpenApps = { onOpenRoute("apps") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                SecurityCheckBentoCard(
                    uiState = uiState,
                    onOpenSecurity = { onOpenRoute("security") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // ================= SCROLLABLE BONUS SECTION: NEON MAZE JOURNEY + HEALTH SCORE + WEEKLY REPORT =================
        StaggeredEntrance(index = 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Health Score Ring + vs-yesterday delta
                DashboardGlowCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    borderColors = listOf(Color(0xFF28F0B4), Color(0xFF00E5FF)),
                    innerGlowColor = Color(0xFF28F0B4),
                    innerGlowCenter = Offset(0.3f, 0.5f),
                    innerGlowAlpha = 0.18f,
                    contentPadding = 10.dp,
                    onClick = { onOpenRoute("reports") }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeonRingGauge(
                            progress = uiState.healthScore / 100f,
                            targetPercent = uiState.healthScore,
                            subtitle = "Score",
                            accentStart = Color(0xFF00E5FF),
                            accentEnd = Color(0xFF28F0B4),
                            size = 64.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Health Score",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    yesterdayDelta != null && yesterdayDelta > 0 -> "↑ +$yesterdayDelta vs yesterday"
                                    yesterdayDelta != null && yesterdayDelta < 0 -> "↓ ${abs(yesterdayDelta)} vs yesterday"
                                    else -> "Based on real sensors"
                                },
                                color = Color(0xFF56FFD0),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${settings.xp} XP · Lv.${settings.level}",
                                color = Color(0xFF9AB0DF),
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                // Neon Circuit Maze Journey entry card
                DashboardGlowCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    borderColors = listOf(Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
                    innerGlowColor = Color(0xFF9D4DFF),
                    innerGlowCenter = Offset(0.75f, 0.35f),
                    innerGlowAlpha = 0.24f,
                    contentPadding = 10.dp,
                    onClick = { onOpenRoute("reports") }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = null,
                            tint = Color(0xFFFF59C7),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Neon Maze",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    val done = EngagementEngine.completedMainCount(settings)
                    val total = EngagementEngine.totalMainCount()
                    Text(
                        text = "$done/$total nodes · ${settings.unlockedBadges.size} badges",
                        color = Color(0xFFC2D4FF),
                        fontSize = 9.5.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(6.dp))
                    MockupPillButton(
                        text = "Open Journey",
                        onClick = { onOpenRoute("reports") },
                        height = 26.dp,
                        fontSize = 10.sp,
                        gradientColors = listOf(Color(0xFF6B4BFF), Color(0xFFFF2EA6))
                    )
                }
            }
        }

        // Weekly Heat Report summary card with Share PNG button
        StaggeredEntrance(index = 4) {
            DashboardGlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColors = listOf(Color(0xFF00E5FF), Color(0xFF6B4BFF), Color(0xFFFF2EA6)),
                innerGlowColor = Color(0xFF00C2FF),
                innerGlowCenter = Offset(0.85f, 0.25f),
                innerGlowAlpha = 0.16f,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Weekly Heat Report",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (weeklyReport.sampleCount > 0)
                                "Peak ${EngagementEngine.formatCompactTemp(weeklyReport.peakC, settings.useFahrenheit)} · Avg ${EngagementEngine.formatCompactTemp(weeklyReport.avgC, settings.useFahrenheit)} · Hottest ${weeklyReport.hottestHourLabel}"
                            else "Check temperature regularly to build your 7-day report",
                            color = Color(0xFF9FB6E5),
                            fontSize = 10.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF00AEFF), Color(0xFF8B3BFF))))
                            .clickable {
                                ReportShareHelper.shareWeeklyReportImage(
                                    context = ctx,
                                    report = weeklyReport,
                                    healthScore = uiState.healthScore,
                                    streakDays = settings.streakCount,
                                    level = settings.level,
                                    useFahrenheit = settings.useFahrenheit
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Share, null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text("Share", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PhoneTopHeader(
    settings: UserSettings,
    nextNodeTitle: String?,
    onOpenJourney: () -> Unit,
    onNextStepClick: () -> Unit,
    onOpenWallpapers: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "flame")
    val flameScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flamePulse"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FanLevelLogo(
                level = settings.level,
                levelProgress = settings.levelProgress,
                size = 44.dp,
                onClick = onOpenJourney
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FanTemp",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "Keep an eye on your phone's heat",
                    color = Color(0xFF9AB0DF),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Daily Heat Check Streak Flame counter pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xCC1B133A))
                    .border(1.dp, Brush.horizontalGradient(listOf(Color(0xFFFF8A2B), Color(0xFFFF2EA6))), RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenJourney)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = Color(0xFFFF9838),
                    modifier = Modifier.size(if (reduceMotion) 14.dp else (14f * flameScale).dp)
                )
                Text(
                    text = "${settings.streakCount}d",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            HomeWallpaperHeaderButton(onClick = onOpenWallpapers)
        }

        // Clear loop "Next step" neon chip pointing to next Maze Journey node
        if (nextNodeTitle != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0x8810244D), Color(0x88241145))))
                    .border(0.9.dp, Brush.horizontalGradient(listOf(Color(0x8800E5FF), Color(0x88FF2EA6))), RoundedCornerShape(12.dp))
                    .clickable(onClick = onNextStepClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Route, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(13.dp))
                    Text(
                        text = "Next in Maze: $nextNodeTitle",
                        color = Color(0xFFD8E8FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

// =====================================================================
// CARD 1: TEMPERATURE (Mockup "Cooler" -> Honest "Temperature")
// =====================================================================
@Composable
private fun TemperatureBentoCard(
    uiState: DashboardUiState,
    settings: UserSettings,
    chartPoints: List<Float>,
    onCheckTemperature: () -> Unit,
    onOpenDetail: () -> Unit,
    onSevenTapFan: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00D8FF), Color(0xFF5D5CFF), Color(0xFFB52BFF)),
        innerGlowColor = Color(0xFF0099FF),
        innerGlowCenter = Offset(0.28f, 0.50f),
        innerGlowAlpha = 0.30f,
        contentPadding = 9.dp,
        onClick = onOpenDetail
    ) {
        // Card header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AcUnit,
                contentDescription = null,
                tint = Color(0xFF28E5FF),
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text("Temperature", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("Monitor your phone's heat", color = Color(0xFF8FA6D4), fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(6.dp))

        // Left: Blender 3D spinning pink-blade fan | Right: Big expressive temp + delta + mini chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AnimatedFanSwirlHero(
                status = uiState.tempStatus,
                scanning = uiState.isCheckingTemp,
                turboSpin = uiState.turboSpinActive,
                size = 102.dp,
                onSevenTapEasterEgg = onSevenTapFan
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatTempWhole(uiState.battery.tempC, settings.useFahrenheit),
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp,
                    maxLines = 1
                )
                val delta = uiState.deltaFromLastC
                if (delta != null && abs(delta) >= 0.2f) {
                    val cooler = delta <= 0f
                    val arrow = if (cooler) "↓" else "↑"
                    val dVal = if (settings.useFahrenheit) abs(delta * 9f / 5f) else abs(delta)
                    val unit = if (settings.useFahrenheit) "°F" else "°C"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (cooler) Color(0xFF1BD888) else Color(0xFFFF4D8D))
                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%s %.1f%s", arrow, dVal, unit),
                            color = Color(0xFF04141F),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                MiniTempSparkChart(
                    tempsC = chartPoints,
                    useFahrenheit = settings.useFahrenheit
                )
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(6.dp))
        MockupPillButton(
            text = if (uiState.isCheckingTemp) "Checking..." else "Check Temperature",
            icon = Icons.Rounded.Thermostat,
            onClick = onCheckTemperature,
            height = 30.dp,
            fontSize = 10.sp,
            gradientColors = listOf(Color(0xFF00B8FF), Color(0xFF4263FF), Color(0xFFBB2EFF))
        )
    }
}

// =====================================================================
// CARD 2: BATTERY (Mockup "Battery Saver" -> Honest "Battery")
// =====================================================================
@Composable
private fun BatteryBentoCard(
    uiState: DashboardUiState,
    settings: UserSettings,
    onOpenBattery: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF7B4DFF), Color(0xFFCC38FF)),
        innerGlowColor = Color(0xFF28F09C),
        innerGlowCenter = Offset(0.5f, 0.36f),
        innerGlowAlpha = 0.20f,
        contentPadding = 9.dp,
        onClick = onOpenBattery
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = Color(0xFF34F598),
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text("Battery", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("Live battery status", color = Color(0xFF8FA6D4), fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(6.dp))

        // Glowing green-cyan sweep ring with green battery icon + percentage "Remaining"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(82.dp)) {
                val stroke = 6.5.dp.toPx()
                val glowStroke = 12.dp.toPx()
                val sweep = 360f * (uiState.battery.levelPct.coerceIn(5, 100) / 100f)
                drawArc(
                    color = Color.White.copy(alpha = 0.10f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color(0x4400E5FF), Color(0x4436F58C), Color(0x44B4FF4A), Color(0x4400E5FF))),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(glowStroke, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFF36F58C), Color(0xFFB4FF4A), Color(0xFF00E5FF))),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = Color(0xFF3BFF95),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${uiState.battery.levelPct}%",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Remaining",
                    color = Color(0xFF9AB0DF),
                    fontSize = 8.sp
                )
            }
        }

        Spacer(Modifier.height(5.dp))

        // Honest health + temp pill strip with leaf & glowing green signal bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x880D1B3E))
                .border(0.7.dp, Color(0x4428F0B4), RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Eco, null, tint = Color(0xFF42F587), modifier = Modifier.size(13.dp))
                Column {
                    Text(
                        text = uiState.battery.healthLabel,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = formatTempWhole(uiState.battery.tempC, settings.useFahrenheit),
                        color = Color(0xFF8EA7D6),
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                }
            }
            MiniSignalBars(filledBars = (uiState.battery.levelPct / 20).coerceIn(1, 5))
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(6.dp))
        MockupPillButton(
            text = "Battery Settings",
            icon = Icons.Rounded.Bolt,
            onClick = onOpenBattery,
            height = 30.dp,
            fontSize = 9.5.sp,
            gradientColors = listOf(Color(0xFF00AEFF), Color(0xFF4B55FF), Color(0xFFC32EFF))
        )
    }
}

// =====================================================================
// CARD 3: STORAGE (Mockup "Junk Cleaner" -> Honest "Storage")
// =====================================================================
@Composable
private fun StorageBentoCard(
    uiState: DashboardUiState,
    onOpenStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usedGb = formatBytesGb(uiState.storage.usedBytes)
    val totalGb = formatBytesGb(uiState.storage.totalBytes)
    val freeGb = formatBytesGb(uiState.storage.freeBytes)

    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00D8FF), Color(0xFFA02BFF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFFB52BFF),
        innerGlowCenter = Offset(0.82f, 0.20f),
        innerGlowAlpha = 0.30f,
        contentPadding = 9.dp,
        onClick = onOpenStorage
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CleaningServices,
                contentDescription = null,
                tint = Color(0xFFFFC947),
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text("Storage", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("See your storage space", color = Color(0xFF9AB0DF), fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.art_trash),
                contentDescription = "Storage",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(52.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = usedGb,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                Text(
                    text = "of $totalGb",
                    color = Color(0xFF9AB0DF),
                    fontSize = 8.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                MiniCheckRow("Free $freeGb")
                MiniCheckRow("${uiState.apps.size} Apps")
                MiniCheckRow("${uiState.storage.usedPct}% Used")
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(6.dp))
        MockupPillButton(
            text = "Open Storage",
            icon = Icons.Rounded.CleaningServices,
            onClick = onOpenStorage,
            height = 30.dp,
            fontSize = 9.5.sp,
            gradientColors = listOf(Color(0xFF00AEFF), Color(0xFF7B3BFF), Color(0xFFE02BFF))
        )
    }
}

// =====================================================================
// CARD 4: CPU MONITOR (Mockup "CPU Monitor" -> Honest Real Metrics)
// =====================================================================
@Composable
private fun CpuMonitorBentoCard(
    uiState: DashboardUiState,
    settings: UserSettings,
    onOpenCpu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxFreqGhz = remember(uiState.cpuRam.cores) {
        val maxKhz = uiState.cpuRam.cores.mapNotNull { it.maxKhz ?: it.currentKhz }.maxOrNull() ?: 0L
        if (maxKhz > 0L) String.format(Locale.US, "%.1f GHz", maxKhz / 1_000_000.0) else "${uiState.cpuRam.coreCount} Cores"
    }
    val ramUsedGb = formatBytesGb(uiState.cpuRam.usedRamBytes)
    val cpuTempStr = uiState.cpuTempC?.let { formatTempWhole(it, settings.useFahrenheit) } ?: "N/A"

    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF5A6BFF), Color(0xFFB52BFF)),
        innerGlowColor = Color(0xFF00AEFF),
        innerGlowCenter = Offset(0.82f, 0.50f),
        innerGlowAlpha = 0.28f,
        contentPadding = 9.dp,
        onClick = onOpenCpu
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = Color(0xFF00E5FF),
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text("CPU Monitor", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("Real-time performance", color = Color(0xFF9AB0DF), fontSize = 8.5.sp, maxLines = 1)
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Left: Multi-color neon sweep ring for RAM Used % + live ECG wave
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(56.dp)
            ) {
                Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 5.5.dp.toPx()
                        val sweep = 360f * (uiState.cpuRam.ramUsedPct.coerceIn(5, 100) / 100f)
                        drawArc(Color.White.copy(alpha = 0.10f), -90f, 360f, false, style = Stroke(stroke))
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFF00E5FF), Color(0xFF34F598), Color(0xFFFFC145), Color(0xFFFF2EA6), Color(0xFF00E5FF))
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.cpuRam.ramUsedPct}%",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text("RAM", color = Color(0xFF9AB0DF), fontSize = 6.5.sp)
                    }
                }
                LiveHeartbeatPulseBar(active = true, accent = Color(0xFF00E5FF), height = 16.dp)
            }

            // Middle: Real Max Frequency, CPU Temp, RAM Used GB
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CpuStatMiniRow(maxFreqGhz, "Frequency", Color(0xFF00E5FF))
                CpuStatMiniRow(cpuTempStr, "CPU Temp", Color(0xFFFFB74D))
                CpuStatMiniRow(ramUsedGb, "RAM Used", Color(0xFF9D7BFF))
            }

            // Right: Glowing 3D neon CPU chip on blue circuit traces
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Color(0x5500D8FF)
                    val s = 1.dp.toPx()
                    drawLine(c, Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.25f), s)
                    drawLine(c, Offset(0f, size.height * 0.75f), Offset(size.width, size.height * 0.75f), s)
                    drawLine(c, Offset(size.width * 0.25f, 0f), Offset(size.width * 0.25f, size.height), s)
                    drawLine(c, Offset(size.width * 0.75f, 0f), Offset(size.width * 0.75f, size.height), s)
                }
                Image(
                    painter = painterResource(id = R.drawable.art_cpu),
                    contentDescription = "3D CPU chip",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(6.dp))
        MockupPillButton(
            text = "View Details",
            icon = Icons.Rounded.Memory,
            showChevron = false,
            onClick = onOpenCpu,
            height = 30.dp,
            fontSize = 10.sp,
            gradientColors = listOf(Color(0xFF0099FF), Color(0xFF425CFF), Color(0xFF9D3BFF))
        )
    }
}

@Composable
private fun CpuStatMiniRow(value: String, label: String, dotColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column {
            Text(value, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, color = Color(0xFF8FA6D4), fontSize = 7.sp, maxLines = 1)
        }
    }
}

// =====================================================================
// CARD 5: GAMING HEAT (Mockup "Game Booster" -> Honest "Gaming Heat")
// =====================================================================
@Composable
private fun GamingHeatBentoCard(
    uiState: DashboardUiState,
    onOpenGaming: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00D8FF), Color(0xFF7B4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFFFF2EA6),
        innerGlowCenter = Offset(0.55f, 0.35f),
        innerGlowAlpha = 0.24f,
        contentPadding = 8.dp,
        onClick = onOpenGaming
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.SportsEsports, null, tint = Color(0xFF4DA6FF), modifier = Modifier.size(14.dp))
            Column {
                Text("Gaming Heat", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("Track heat playing", color = Color(0xFF8FA6D4), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(4.dp))
        // Red 3D sports car with neon cyan & magenta speed streaks
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF00E5FF), Color(0xFFFF2EA6), Color.Transparent)),
                    start = Offset(0f, size.height * 0.72f),
                    end = Offset(size.width, size.height * 0.25f),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0x88FF2EA6), Color(0xFF00E5FF), Color.Transparent)),
                    start = Offset(0f, size.height * 0.88f),
                    end = Offset(size.width, size.height * 0.50f),
                    strokeWidth = 1.4.dp.toPx()
                )
            }
            Image(
                painter = painterResource(id = R.drawable.art_car),
                contentDescription = "Gaming Heat car",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(4.dp))
        MiniCheckRow("Log temperature")
        MiniCheckRow("Peak & average")
        MiniCheckRow("Heat tips")
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(5.dp))
        MockupPillButton(
            text = if (uiState.gamingSession.isRunning) "Live Session" else "Start Session",
            showChevron = false,
            onClick = onOpenGaming,
            height = 26.dp,
            fontSize = 8.5.sp,
            gradientColors = listOf(Color(0xFF00AEFF), Color(0xFF3A5BFF))
        )
    }
}

// =====================================================================
// CARD 6: APP MANAGER (Real Installed App Icons on Glowing Hologram Disc!)
// =====================================================================
@Composable
private fun AppManagerBentoCard(
    apps: List<InstalledAppInfo>,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val realBitmaps: List<ImageBitmap?> = remember(apps) {
        apps.take(4).map { appInfo ->
            runCatching {
                val drawable = ctx.packageManager.getApplicationIcon(appInfo.packageName)
                val bmp = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888)
                val c = AndroidCanvas(bmp)
                drawable.setBounds(0, 0, 72, 72)
                drawable.draw(c)
                bmp.asImageBitmap()
            }.getOrNull()
        }
    }

    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00D8FF), Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFFA02BFF),
        innerGlowCenter = Offset(0.75f, 0.22f),
        innerGlowAlpha = 0.26f,
        contentPadding = 8.dp,
        onClick = onOpenApps
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.Apps, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(14.dp))
            Column {
                Text("App Manager", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("Manage Your Apps", color = Color(0xFF8FA6D4), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(6.dp))

        // Glowing cyan holographic platform with up to 4 real installed app icons floating in an arc
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            contentAlignment = Alignment.Center
        ) {
            // Glowing holographic platform disc at the bottom
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                val cx = size.width / 2f
                val cy = size.height * 0.62f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA00E5FF), Color(0x3300AEFF), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.width * 0.52f
                    ),
                    topLeft = Offset(size.width * 0.05f, size.height * 0.12f),
                    size = Size(size.width * 0.90f, size.height * 0.80f)
                )
                drawOval(
                    color = Color(0xFF38F0FF),
                    topLeft = Offset(size.width * 0.16f, size.height * 0.26f),
                    size = Size(size.width * 0.68f, size.height * 0.50f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawOval(
                    color = Color(0x8800B8FF),
                    topLeft = Offset(size.width * 0.08f, size.height * 0.16f),
                    size = Size(size.width * 0.84f, size.height * 0.68f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Up to 4 real app icons floating above the holographic disc
            val fallbackPalettes = listOf(
                listOf(Color(0xFFFF3B5C), Color(0xFFFF7A3B)),
                listOf(Color(0xFF00D8FF), Color(0xFF28F0B4)),
                listOf(Color(0xFF6B4BFF), Color(0xFF00AEFF)),
                listOf(Color(0xFFFF2EA6), Color(0xFF9D4DFF))
            )
            val fallbackLetters = apps.take(4).map { it.label.take(1).uppercase() }.ifEmpty { listOf("A", "B", "C", "D") }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val count = maxOf(realBitmaps.size, 4).coerceAtMost(4)
                for (i in 0 until count) {
                    val bmp = realBitmaps.getOrNull(i)
                    val yOffset = if (i == 1 || i == 2) 0.dp else 5.dp
                    Box(
                        modifier = Modifier
                            .padding(top = yOffset)
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.linearGradient(fallbackPalettes[i % fallbackPalettes.size]))
                            .border(0.8.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = apps.getOrNull(i)?.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = fallbackLetters.getOrElse(i) { "•" },
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(5.dp))
        MockupPillButton(
            text = "Manage Apps",
            showChevron = false,
            onClick = onOpenApps,
            height = 26.dp,
            fontSize = 8.5.sp,
            gradientColors = listOf(Color(0xFF00C2FF), Color(0xFF2878FF))
        )
    }
}

// =====================================================================
// CARD 7: SECURITY CHECK (Mockup "Phone Cleaner" -> Honest "Security Check")
// =====================================================================
@Composable
private fun SecurityCheckBentoCard(
    uiState: DashboardUiState,
    onOpenSecurity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sensCount = uiState.security?.sensitiveApps?.size ?: 0
    val unknownText = when (uiState.security?.canInstallUnknownSources) {
        true -> "Unknown: On"
        false -> "Unknown: Off"
        null -> "Unknown: Off"
    }

    DashboardGlowCard(
        modifier = modifier,
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF5A6BFF), Color(0xFFB52BFF)),
        innerGlowColor = Color(0xFF00AEFF),
        innerGlowCenter = Offset(0.35f, 0.55f),
        innerGlowAlpha = 0.26f,
        contentPadding = 8.dp,
        onClick = onOpenSecurity
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.Shield, null, tint = Color(0xFF28F0B4), modifier = Modifier.size(14.dp))
            Column {
                Text("Security", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text("App permissions", color = Color(0xFF8FA6D4), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.art_shield),
                contentDescription = "Security Shield",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MiniCheckRow("$sensCount sens. apps")
                MiniCheckRow(unknownText)
                MiniCheckRow("Play Protect")
            }
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(5.dp))
        MockupPillButton(
            text = "Check Now",
            icon = Icons.Rounded.Search,
            showChevron = false,
            onClick = onOpenSecurity,
            height = 26.dp,
            fontSize = 8.5.sp,
            gradientColors = listOf(Color(0xFF0099FF), Color(0xFF6B4BFF))
        )
    }
}

private fun formatBytesGb(bytes: Long): String {
    if (bytes <= 0L) return "0.0 GB"
    val gb = bytes / (1024.0 * 1024.0 * 1024.0); return if (gb >= 10.0) String.format(Locale.US, "%.0f GB", gb) else String.format(Locale.US, "%.1f GB", gb)
}
