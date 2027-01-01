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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatFreqKhz
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun CPUMonitorScreen(
    uiState: DashboardUiState,
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val snap = uiState.cpuRam
    val usedPct = snap.ramUsedPct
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "CPU & RAM",
                subtitle = "Hardware specs and live memory status",
                iconType = NeonIconType.CPU,
                onBack = onBack
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(borderStart = p.neonPurple, borderEnd = p.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = snap.ramUsedPct / 100f,
                            targetPercent = usedPct,
                            subtitle = "RAM Used",
                            accentStart = p.neonCyan,
                            accentEnd = p.neonPink,
                            size = 136.dp
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NeonIconTile(type = NeonIconType.ROCKET, size = 30.dp, cornerRadius = 9.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Memory", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("Total: ${formatBytes(snap.totalRamBytes)}", color = p.textSecondary, fontSize = 13.sp)
                            Text("Used: ${formatBytes(snap.usedRamBytes)}", color = p.neonPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Available: ${formatBytes(snap.availableRamBytes)}", color = p.statusNormal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                NeonGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeonIconTile(type = NeonIconType.CPU, size = 40.dp, cornerRadius = 12.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("CPU Cores & Frequencies", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${snap.coreCount} logical cores · ABI: ${snap.abis.firstOrNull() ?: "arm64-v8a"}",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (snap.cores.isEmpty()) {
                        Text(
                            "Per-core frequency files are restricted on this device.",
                            color = p.textSecondary,
                            fontSize = 13.sp
                        )
                    } else {
                        snap.cores.forEach { core ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Core ${core.coreIndex}", color = p.textSecondary, fontSize = 13.sp)
                                val cur = core.currentKhz?.let(::formatFreqKhz) ?: "—"
                                val max = core.maxKhz?.let(::formatFreqKhz) ?: "—"
                                Text("$cur / max $max", color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        item { NeonNativeAdCard() }
    }
}
