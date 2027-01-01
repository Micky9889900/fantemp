package com.frostcore.fantemp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatFreqKhz
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.components.AssetIconBadge
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

/**
 * CPUMonitorScreen = honest CPU & RAM hardware monitor (no fake CPU usage %).
 */
@Composable
fun CPUMonitorScreen(
    uiState: DashboardUiState,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val cr = uiState.cpuRam

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(title = "CPU & RAM", subtitle = "Hardware specs and memory status", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonGlassCard(borderStart = p.neonPurple, borderEnd = p.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = cr.ramUsedPct / 100f,
                            centerText = "${cr.ramUsedPct}%",
                            subtitle = "RAM Used",
                            accentStart = p.neonCyan,
                            accentEnd = p.neonPink,
                            ringArtRes = R.drawable.gauge_ring_warm,
                            size = 136.dp
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssetIconBadge(R.drawable.ic_rocket, "RAM", size = 28.dp)
                                Spacer(Modifier.width(6.dp))
                                Text("Memory", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Total: ${formatBytes(cr.totalRamBytes)}", color = p.textSecondary, fontSize = 13.sp)
                            Text("Used: ${formatBytes(cr.usedRamBytes)}", color = p.neonPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Available: ${formatBytes(cr.availableRamBytes)}", color = p.statusNormal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                NeonGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetIconBadge(R.drawable.ic_chip, "CPU", size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("CPU Cores & Frequencies", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${cr.coreCount} logical cores · ABI: ${cr.abis.firstOrNull() ?: "Unknown"}",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    cr.cores.forEach { core ->
                        val curText = formatFreqKhz(core.currentKhz)
                        val maxText = core.maxKhz?.let { " / max ${formatFreqKhz(it)}" }.orEmpty()
                        InfoRow("Core ${core.coreIndex}", "$curText$maxText")
                    }
                    if (cr.cores.all { it.currentKhz == null }) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Android restricts reading per-core frequencies on this device.",
                            color = p.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("Device Info", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Device", "${cr.manufacturer} ${cr.model}")
                    InfoRow("Android", "${cr.androidVersion} (API ${cr.sdkInt})")
                    InfoRow("Hardware", cr.hardware)
                    InfoRow("Board", cr.board)
                    InfoRow("Supported ABIs", cr.abis.joinToString(", "))
                }
            }

            item { NeonNativeAdCard() }
        }
    }
}
