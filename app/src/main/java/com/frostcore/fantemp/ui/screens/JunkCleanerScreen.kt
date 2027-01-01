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
import androidx.compose.foundation.layout.width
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
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedNeonProgressBar
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun JunkCleanerScreen(
    uiState: DashboardUiState,
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val st = uiState.storage
    val usedPct = st.usedPct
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
                title = "Storage Monitor",
                subtitle = "Internal storage usage overview",
                iconType = NeonIconType.STORAGE,
                onBack = onBack
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(borderStart = p.neonBlue, borderEnd = p.neonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = st.usedPct / 100f,
                            targetPercent = usedPct,
                            subtitle = "Used",
                            accentStart = p.neonCyan,
                            accentEnd = p.neonPurple,
                            size = 136.dp
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Free Space", color = p.textSecondary, fontSize = 12.sp)
                            Text(
                                text = formatBytes(st.freeBytes),
                                color = p.statusNormal,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text("Used: ${formatBytes(st.usedBytes)}", color = p.textPrimary, fontSize = 13.sp)
                            Text("Total: ${formatBytes(st.totalBytes)}", color = p.textSecondary, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    AnimatedNeonProgressBar(progress = st.usedPct / 100f)
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                NeonGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeonIconTile(type = NeonIconType.CLEAN, size = 44.dp, cornerRadius = 13.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Manage Storage Safely", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Review large files, media, and app storage directly in Android's built-in Storage Manager.",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    GradientPillButton(
                        text = "Open Storage Settings",
                        iconType = NeonIconType.TRASH,
                        accentStart = p.neonPurple,
                        accentEnd = p.neonPink,
                        onClick = {
                            runCatching {
                                ctx.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
                            }.onFailure {
                                runCatching { ctx.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                            }
                        }
                    )
                }
            }
        }

        item { NeonNativeAdCard() }
    }
}
