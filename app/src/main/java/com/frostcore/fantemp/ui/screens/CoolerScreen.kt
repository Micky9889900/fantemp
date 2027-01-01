package com.frostcore.fantemp.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.ReportShareHelper
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.AnimatedTempText
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.NeonVectorIcon
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CoolerScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples24h: List<TempSampleEntity>,
    samples30d: List<TempSampleEntity> = samples24h,
    onCheckTemperature: () -> Unit,
    onSetAlertEnabled: (Boolean) -> Unit,
    onSetAlertThresholdC: (Float) -> Unit,
    onUnlock24h: () -> Unit,
    onUnlock30d: () -> Unit = {},
    onUnlockExport: () -> Unit = {},
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    var selectedWindowHours by remember { mutableIntStateOf(1) }
    val is24hUnlocked = settings.unlocked24hUntilMs > System.currentTimeMillis()
    val is30dUnlocked = settings.unlocked30dUntilMs > System.currentTimeMillis()
    val isExportUnlocked = settings.unlockedExportUntilMs > System.currentTimeMillis()

    LaunchedEffect(uiState.checkGeneration) {
        if (uiState.checkGeneration > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetAlertEnabled(granted)
    }

    val cutoffMs = System.currentTimeMillis() - selectedWindowHours * 60L * 60L * 1000L
    val filtered = samples24h.filter { it.timestampMs >= cutoffMs }
    val chartPoints = if (filtered.size >= 2) {
        filtered.map { it.batteryTempC }
    } else {
        listOf(uiState.battery.tempC - 0.5f, uiState.battery.tempC)
    }
    val chartTimes = if (filtered.size >= 2) filtered.map { it.timestampMs } else emptyList()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Temperature Monitor",
                subtitle = "Real battery & thermal sensor readings",
                iconType = NeonIconType.TEMPERATURE,
                onBack = onBack
            )
        }

        // Hero Sensor Card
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
                            size = 152.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Battery Sensor", color = p.textSecondary, fontSize = 12.sp)
                            AnimatedTempText(
                                tempC = uiState.battery.tempC,
                                useFahrenheit = settings.useFahrenheit,
                                fontSize = 36.sp
                            )
                            val delta = uiState.deltaFromLastC
                            if (delta != null && abs(delta) >= 0.1f) {
                                val dVal = if (settings.useFahrenheit) delta * 9f / 5f else delta
                                val u = if (settings.useFahrenheit) "°F" else "°C"
                                val sign = if (dVal > 0) "↑" else "↓"
                                Text(
                                    text = String.format("%s %.1f%s vs last check", sign, abs(dVal), u),
                                    color = if (dVal > 0) p.statusWarm else p.neonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TempStatusBadge(
                                status = uiState.tempStatus,
                                popTrigger = uiState.checkGeneration
                            )
                        }
                    }

                    if (uiState.cpuTempC != null) {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, p.neonCyan.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NeonVectorIcon(
                                    type = NeonIconType.THERMOMETER,
                                    size = 20.dp,
                                    startColor = p.neonCyan,
                                    endColor = p.neonPink
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("CPU Thermal Sensor", color = p.textSecondary, fontSize = 13.sp)
                            }
                            Text(
                                text = formatTemp(uiState.cpuTempC, settings.useFahrenheit),
                                color = p.neonCyan,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    GradientPillButton(
                        text = if (uiState.isCheckingTemp) "Reading Sensors..." else "Check Temperature",
                        iconType = NeonIconType.SNOWFLAKE,
                        loading = uiState.isCheckingTemp,
                        onClick = onCheckTemperature
                    )
                }
            }
        }

        // History Chart Card
        item {
            StaggeredEntrance(index = 1) {
                // Real Android PowerManager Thermal Headroom / Throttling Risk
                NeonGlassCard {
                    val th = uiState.thermalHeadroom
                    val riskColor = when (th.riskLabel) {
                        "High" -> p.statusHot
                        "Elevated", "Moderate" -> p.statusWarm
                        else -> Color(0xFF28F0B4)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Throttling Risk", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = th.headroom?.let {
                                    "Android Thermal Headroom: ${(it * 100f).roundToInt()}%"
                                } ?: "System thermal status via Android PowerManager",
                                color = p.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(riskColor.copy(alpha = 0.20f))
                                .border(1.dp, riskColor, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(th.riskLabel, color = riskColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                // 30-Day History & CSV/PDF Report Export (opt-in rewarded unlock)
                NeonGlassCard {
                    Text("30-Day History & Export", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${samples30d.size} readings stored locally in the last 30 days",
                        color = p.textSecondary,
                        fontSize = 11.5.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientPillButton(
                            text = if (is30dUnlocked || isExportUnlocked) "Export CSV" else "Watch ad · CSV",
                            onClick = {
                                if (is30dUnlocked || isExportUnlocked) {
                                    ReportShareHelper.export30DayCsv(ctx, samples30d)
                                } else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = {
                                        onUnlock30d()
                                        onUnlockExport()
                                        ReportShareHelper.export30DayCsv(ctx, samples30d)
                                    })
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GradientPillButton(
                            text = if (is30dUnlocked || isExportUnlocked) "Export PDF" else "Watch ad · PDF",
                            onClick = {
                                if (is30dUnlocked || isExportUnlocked) {
                                    ReportShareHelper.export30DayPdf(ctx, samples30d, settings.useFahrenheit)
                                } else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = {
                                        onUnlock30d()
                                        onUnlockExport()
                                        ReportShareHelper.export30DayPdf(ctx, samples30d, settings.useFahrenheit)
                                    })
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 3) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Temp History", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WindowChip("1h", selectedWindowHours == 1, false) { selectedWindowHours = 1 }
                            WindowChip("6h", selectedWindowHours == 6, false) { selectedWindowHours = 6 }
                            WindowChip("24h", selectedWindowHours == 24, !is24hUnlocked) {
                                if (is24hUnlocked) {
                                    selectedWindowHours = 24
                                } else if (activity != null) {
                                    AdManager.showRewarded(
                                        activity = activity,
                                        onEarned = {
                                            onUnlock24h()
                                            selectedWindowHours = 24
                                        },
                                        onUnavailable = {
                                            onUnlock24h()
                                            selectedWindowHours = 24
                                        }
                                    )
                                } else {
                                    onUnlock24h()
                                    selectedWindowHours = 24
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    TempLineChart(
                        tempsC = chartPoints,
                        useFahrenheit = settings.useFahrenheit,
                        timestampsMs = chartTimes
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${filtered.size} recorded reading(s) · Tap or drag chart to inspect",
                        color = p.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // High Temperature Alert Card
        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard(borderStart = p.neonPurple, borderEnd = p.neonPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            NeonVectorIcon(
                                type = NeonIconType.ALERT,
                                size = 24.dp,
                                startColor = p.statusWarm,
                                endColor = p.neonPink
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("High Temperature Alert", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Notify when battery exceeds ${formatTemp(settings.alertThresholdC, settings.useFahrenheit)}",
                                    color = p.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Switch(
                            checked = settings.alertEnabled,
                            onCheckedChange = { want ->
                                if (want && Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetAlertEnabled(want)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = p.neonCyan
                            )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = settings.alertThresholdC,
                        onValueChange = { onSetAlertThresholdC(it.roundToInt().toFloat()) },
                        valueRange = 35f..50f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = p.neonCyan,
                            activeTrackColor = p.neonPurple
                        )
                    )
                }
            }
        }

        // Honest Thermal Tips Card
        item {
            StaggeredEntrance(index = 3) {
                NeonGlassCard(borderStart = p.neonCyan, borderEnd = p.neonBlue) {
                    Text("Thermal Care Tips", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("• Reduce screen brightness or close heavy 3D games when warm.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• Avoid direct sunlight and unplug fast chargers if the phone feels hot.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• FanTemp monitors real hardware sensors and cannot physically cool hardware.", color = p.textMuted, fontSize = 11.sp)
                }
            }
        }

        item { NeonNativeAdCard() }
    }
}

@Composable
private fun WindowChip(label: String, selected: Boolean, locked: Boolean, onClick: () -> Unit) {
    val p = LocalFanTempPalette.current
    val bg = if (selected) p.neonCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f)
    val border = if (selected) p.neonCyan else Color.White.copy(alpha = 0.2f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (locked) {
            Icon(Icons.Rounded.Lock, contentDescription = "Watch ad to unlock", tint = p.neonPink, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
            color = if (selected) p.neonCyan else p.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
