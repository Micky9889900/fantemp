package com.frostcore.fantemp.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun StorageScreen(
    uiState: DashboardUiState,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val st = uiState.storage

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(title = "Storage Monitor", subtitle = "Internal storage usage", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonGlassCard(borderStart = p.neonBlue, borderEnd = p.neonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonRingGauge(
                            progress = st.usedPct / 100f,
                            centerText = "${st.usedPct}%",
                            subtitle = "Used",
                            accentStart = p.neonCyan,
                            accentEnd = p.neonPurple,
                            size = 132.dp
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Free Space", color = p.textSecondary, fontSize = 12.sp)
                            Text(formatBytes(st.freeBytes), color = p.statusNormal, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text("Used: ${formatBytes(st.usedBytes)}", color = p.textPrimary, fontSize = 13.sp)
                            Text("Total: ${formatBytes(st.totalBytes)}", color = p.textSecondary, fontSize = 13.sp)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((st.usedPct / 100f).coerceIn(0.03f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(p.neonCyan, p.neonPurple, p.neonPink)))
                        )
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("Manage Storage", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Android lets you review large files, photos, and app caches directly in System Storage settings.",
                        color = p.textSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    GradientPillButton(
                        text = "Open Android Storage Settings",
                        icon = Icons.Rounded.Storage,
                        onClick = {
                            runCatching { ctx.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) }
                                .onFailure { runCatching { ctx.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
                        }
                    )
                }
            }

            item { NeonNativeAdCard() }
        }
    }
}
