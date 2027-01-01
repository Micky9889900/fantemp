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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedPortalGlow
import com.frostcore.fantemp.ui.components.AssetIconBadge
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import java.util.Locale

/**
 * GameBoosterScreen = honest "Gaming Heat" session logger.
 * Logs real battery temperature during a user-started session with peak, average, and thermal tips.
 * No fake boosting claims.
 */
@Composable
fun GameBoosterScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    onToggleSession: () -> Unit,
    onResetSession: () -> Unit,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val gs = uiState.gamingSession
    val mins = gs.elapsedSeconds / 60
    val secs = gs.elapsedSeconds % 60
    val elapsedStr = String.format(Locale.US, "%02d:%02d", mins, secs)
    val chartTemps = if (gs.samplesC.isNotEmpty()) gs.samplesC else listOf(uiState.battery.tempC)

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(
            title = "Gaming Heat Log",
            subtitle = "Track real battery temperature while playing",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonGlassCard(borderStart = p.neonPink, borderEnd = p.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                            AnimatedPortalGlow(fxRes = R.drawable.fx_vortex_blue, active = gs.isRunning, size = 116.dp)
                            AssetIconBadge(R.drawable.ic_gamepad, "Gaming Heat", size = 56.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (gs.isRunning) "Session Logging · $elapsedStr" else if (gs.samplesC.isNotEmpty()) "Last Session · $elapsedStr" else "Ready to Log",
                                color = if (gs.isRunning) p.neonCyan else p.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                formatTemp(gs.currentC ?: uiState.battery.tempC, settings.useFahrenheit),
                                color = p.textPrimary,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            TempStatusBadge(status = uiState.battery.tempStatus)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip(
                            label = "Peak Temp",
                            value = gs.peakC?.let { formatTemp(it, settings.useFahrenheit) } ?: "—",
                            accent = p.neonPink,
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            label = "Average",
                            value = gs.avgC?.let { formatTemp(it, settings.useFahrenheit) } ?: "—",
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

                    Spacer(Modifier.height(14.dp))
                    GradientPillButton(
                        text = if (gs.isRunning) "Stop Logging Session" else "Start Gaming Heat Log",
                        icon = if (gs.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        pillBgRes = if (gs.isRunning) R.drawable.btn_pill_purple else R.drawable.btn_pill_gradient,
                        onClick = onToggleSession
                    )
                    if (!gs.isRunning && gs.samplesC.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Clear Session Log",
                            color = p.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onResetSession).padding(4.dp)
                        )
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("Session Temperature Curve", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    TempLineChart(tempsC = chartTemps, useFahrenheit = settings.useFahrenheit)
                    Spacer(Modifier.height(4.dp))
                    Text("Samples battery temperature every 3 seconds while active.", color = p.textSecondary, fontSize = 11.sp)
                }
            }

            item {
                NeonGlassCard(borderStart = p.neonCyan, borderEnd = p.neonPurple) {
                    Text("Gaming Thermal Tips", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("• Lower in-game graphics or frame rate cap if battery temp passes 40°C.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• Unplug fast chargers while gaming to avoid combined charging + GPU heat.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("• Remove thick insulated phone cases during long sessions.", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Image(
                        painter = painterResource(id = R.drawable.fx_portal_pad),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(34.dp)
                    )
                }
            }

            item { NeonNativeAdCard() }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val p = LocalFanTempPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = p.textSecondary, fontSize = 10.sp)
        Text(value, color = accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}
