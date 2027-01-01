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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import java.util.Locale

/**
 * BatterySaverScreen = honest Battery Monitor & system Battery Saver settings shortcut.
 */
@Composable
fun BatterySaverScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val b = uiState.battery
    val voltageStr = if (b.voltageMv > 0) String.format(Locale.US, "%.2f V", b.voltageMv / 1000f) else "—"
    val chargeEta = b.chargeTimeRemainingMs?.let { ms ->
        val mins = (ms / 60_000L).coerceAtLeast(1L)
        if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m"
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(title = "Battery Monitor", subtitle = "Real-time battery sensor data", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonGlassCard(borderStart = p.statusNormal, borderEnd = p.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = b.levelPct / 100f,
                            centerText = "${b.levelPct}%",
                            subtitle = b.statusLabel,
                            accentStart = p.statusNormal,
                            accentEnd = p.neonCyan,
                            ringArtRes = R.drawable.gauge_ring_cyan,
                            size = 136.dp
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Battery Temp", color = p.textSecondary, fontSize = 12.sp)
                            Text(
                                formatTemp(b.tempC, settings.useFahrenheit),
                                color = p.textPrimary,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(6.dp))
                            TempStatusBadge(status = b.tempStatus)
                            Spacer(Modifier.height(6.dp))
                            Text(b.pluggedLabel, color = p.neonCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("Battery Details", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    InfoRow("Health", b.healthLabel)
                    InfoRow("Charging State", b.statusLabel)
                    InfoRow("Power Source", b.pluggedLabel)
                    InfoRow("Voltage", voltageStr)
                    InfoRow("Technology", b.technology)
                    if (chargeEta != null) {
                        InfoRow("Est. Time to Full", chargeEta)
                    } else if (b.isCharging) {
                        InfoRow("Est. Time to Full", "Calculating by system")
                    }
                }
            }

            item {
                GradientPillButton(
                    text = "Open Battery Saver Settings",
                    icon = Icons.Rounded.BatterySaver,
                    pillBgRes = R.drawable.btn_pill_cyan,
                    onClick = {
                        val intent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                        val fallback = Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
                        runCatching { ctx.startActivity(intent) }
                            .onFailure { runCatching { ctx.startActivity(fallback) } }
                    }
                )
            }

            item { NeonNativeAdCard() }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    val p = LocalFanTempPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = p.textSecondary, fontSize = 13.sp)
        Text(value, color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
