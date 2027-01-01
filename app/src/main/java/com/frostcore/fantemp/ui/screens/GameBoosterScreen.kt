package com.frostcore.fantemp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedPortalGamepadHero
import com.frostcore.fantemp.ui.animations.LiveHeartbeatPulseBar
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.AnimatedTempText
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion

@Composable
fun GameBoosterScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    onToggleSession: () -> Unit,
    onResetSession: () -> Unit,
    onSetVibrateOnThreshold: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val gs = uiState.gamingSession
    val liveTemp = gs.currentC ?: uiState.battery.tempC
    val peakTemp = gs.peakC ?: liveTemp
    val avgTemp = gs.avgC ?: liveTemp
    val status = classifyTemperature(liveTemp)
    val mins = gs.elapsedSeconds / 60L
    val secs = gs.elapsedSeconds % 60L
    val timerText = String.format("%02d:%02d", mins, secs)
    val listState = rememberLazyListState()

    val peakFlash = remember { Animatable(0f) }
    LaunchedEffect(gs.peakFlashTick) {
        if (gs.peakFlashTick > 0 && !reduceMotion) {
            peakFlash.snapTo(1f)
            peakFlash.animateTo(0f, tween(650))
        }
    }

    LaunchedEffect(gs.samplesC.size, settings.gamingVibrateOnThreshold, settings.alertThresholdC) {
        if (gs.isRunning && settings.gamingVibrateOnThreshold && liveTemp >= settings.alertThresholdC) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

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
                title = "Gaming Heat Log",
                subtitle = "Track real battery temperature while playing",
                iconType = NeonIconType.GAMING,
                onBack = onBack
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(
                    cornerRadius = 22.dp,
                    borderStart = p.neonPink,
                    borderEnd = p.neonCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedPortalGamepadHero(
                            active = gs.isRunning,
                            accentColor = if (gs.isRunning) p.neonCyan else p.neonPurple,
                            size = 120.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (gs.isRunning) "Session Live · $timerText" else "Ready to Log",
                                color = if (gs.isRunning) p.neonCyan else p.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            AnimatedTempText(
                                tempC = liveTemp,
                                useFahrenheit = settings.useFahrenheit,
                                fontSize = 34.sp
                            )
                            TempStatusBadge(status)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LiveHeartbeatPulseBar(
                        active = gs.isRunning,
                        accentColor = if (liveTemp >= settings.alertThresholdC) p.statusHot else p.neonCyan
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatChip(
                            label = "Peak Temp",
                            value = formatTemp(peakTemp, settings.useFahrenheit),
                            accent = p.neonPink,
                            flashAlpha = peakFlash.value,
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            label = "Average",
                            value = formatTemp(avgTemp, settings.useFahrenheit),
                            accent = p.neonCyan,
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            label = "Readings",
                            value = "${gs.samplesC.size}",
                            accent = p.statusNormal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    GradientPillButton(
                        text = if (gs.isRunning) "Stop Logging Session" else "Start Gaming Heat Log",
                        icon = if (gs.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        accentStart = if (gs.isRunning) p.neonPink else p.neonCyan,
                        accentEnd = if (gs.isRunning) p.neonPurple else p.neonPink,
                        onClick = onToggleSession
                    )

                    if (!gs.isRunning && gs.samplesC.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onResetSession) {
                                Text("Clear Session", color = p.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                NeonGlassCard(borderStart = p.neonCyan, borderEnd = p.neonPurple) {
                    Text("Session Temperature Curve", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    val pts = if (gs.samplesC.size >= 2) gs.samplesC else listOf(liveTemp - 0.3f, liveTemp)
                    TempLineChart(tempsC = pts, useFahrenheit = settings.useFahrenheit)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Samples battery temperature every 3 seconds while active · Tap or drag to inspect.",
                        color = p.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard(borderStart = p.neonPurple, borderEnd = p.neonPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Threshold Vibration", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Vibrate if session temp reaches ${formatTemp(settings.alertThresholdC, settings.useFahrenheit)}",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = settings.gamingVibrateOnThreshold,
                            onCheckedChange = onSetVibrateOnThreshold,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = p.neonCyan
                            )
                        )
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 3) {
                NeonGlassCard(borderStart = p.neonBlue, borderEnd = p.neonCyan) {
                    Text("Gaming Thermal Tips", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("• Lower in-game graphics or frame rate cap if battery temp passes 40°C.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• Unplug fast chargers while gaming to avoid combined charging + GPU heat.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• Remove thick insulated phone cases during long sessions.", color = p.textSecondary, fontSize = 12.sp)
                }
            }
        }

        item { NeonNativeAdCard() }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    accent: Color,
    flashAlpha: Float = 0f,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    val bgAlpha = 0.06f + flashAlpha * 0.28f
    val borderAlpha = 0.45f + flashAlpha * 0.55f
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = bgAlpha))
            .border(1.dp, accent.copy(alpha = borderAlpha), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = p.textSecondary, fontSize = 10.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}
