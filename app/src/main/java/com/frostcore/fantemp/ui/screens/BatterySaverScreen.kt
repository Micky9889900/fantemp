package com.frostcore.fantemp.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun BatterySaverScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val b = uiState.battery
    val listState = rememberLazyListState()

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Battery Monitor",
                subtitle = "Real-time battery sensor data",
                iconType = NeonIconType.BATTERY,
                onBack = onBack
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(borderStart = p.statusNormal, borderEnd = p.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = b.levelPct / 100f,
                            targetPercent = b.levelPct,
                            subtitle = b.statusLabel,
                            accentStart = p.statusNormal,
                            accentEnd = p.neonCyan,
                            size = 124.dp
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Battery Temp", color = p.textSecondary, fontSize = 12.sp)
                            Text(
                                text = formatTemp(b.tempC, settings.useFahrenheit),
                                color = p.textPrimary,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            TempStatusBadge(uiState.tempStatus)
                            Text(
                                text = b.pluggedLabel,
                                color = p.neonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                NeonGlassCard {
                    Text("Battery Details", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    DetailRow("Health", b.healthLabel)
                    DetailRow("Charging State", b.statusLabel)
                    DetailRow("Power Source", b.pluggedLabel)
                    DetailRow("Voltage", String.format("%.2f V", b.voltageMv / 1000f))
                    DetailRow("Technology", b.technology)
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                GradientPillButton(
                    text = "Open Battery Saver Settings",
                    iconType = NeonIconType.BATTERY,
                    accentStart = p.statusNormal,
                    accentEnd = p.neonBlue,
                    onClick = {
                        runCatching {
                            ctx.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                        }.onFailure {
                            runCatching { ctx.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        }
                    }
                )
            }
        }

        item { NeonNativeAdCard() }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val p = LocalFanTempPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = p.textSecondary, fontSize = 14.sp)
        Text(value, color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(6.dp))
}
