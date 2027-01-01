package com.frostcore.fantemp.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.domain.formatTempDelta
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.components.AssetIconBadge
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun HomeScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples: List<TempSampleEntity>,
    onCheckTemperature: () -> Unit,
    onOpenRoute: (String) -> Unit
) {
    val p = LocalFanTempPalette.current
    val deltaText = uiState.deltaFromLastC?.let { formatTempDelta(it, settings.useFahrenheit) }
    val chartPoints = samples.takeLast(16).map { it.batteryTempC }.ifEmpty { listOf(uiState.battery.tempC) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.nav_fan_badge),
                        contentDescription = "FanTemp",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.2.dp, p.neonCyan.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("FanTemp", color = p.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Monitor your phone's temperature", color = p.textSecondary, fontSize = 12.sp)
                    }
                }
                IconButton(
                    onClick = { onOpenRoute("settings") },
                    modifier = Modifier.size(44.dp)
                ) {
                    AssetIconBadge(R.drawable.ic_gear, "Settings", size = 40.dp)
                }
            }
        }

        // Hero Temperature Card
        item {
            NeonGlassCard(
                borderStart = p.neonCyan,
                borderEnd = p.neonPurple
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedFanSwirlHero(scanning = uiState.isCheckingTemp, size = 144.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Battery Temp", color = p.textSecondary, fontSize = 12.sp)
                        Text(
                            text = formatTemp(uiState.battery.tempC, settings.useFahrenheit),
                            color = p.textPrimary,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 44.sp
                        )
                        if (deltaText != null) {
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(p.neonCyan.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$deltaText vs last",
                                    color = p.neonCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        TempStatusBadge(status = uiState.battery.tempStatus)
                    }
                }

                Spacer(Modifier.height(10.dp))
                TempLineChart(tempsC = chartPoints, useFahrenheit = settings.useFahrenheit)
                Spacer(Modifier.height(12.dp))

                GradientPillButton(
                    text = if (uiState.isCheckingTemp) "Checking Sensors..." else "Check Temperature",
                    iconRes = R.drawable.ic_thermometer_blue,
                    loading = uiState.isCheckingTemp,
                    onClick = onCheckTemperature
                )
                if (uiState.lastCheckedNote != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = uiState.lastCheckedNote,
                        color = p.statusNormal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Health Score & Daily Streak
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonGlassCard(
                    modifier = Modifier.weight(1f),
                    borderStart = p.statusNormal,
                    borderEnd = p.neonCyan
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = p.statusNormal, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Health Score", color = p.textSecondary, fontSize = 11.sp)
                            Text("${uiState.healthScore}/100", color = p.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                NeonGlassCard(
                    modifier = Modifier.weight(1f),
                    borderStart = p.neonPink,
                    borderEnd = p.neonPurple
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = p.neonPink, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Daily Streak", color = p.textSecondary, fontSize = 11.sp)
                            Text(
                                "${settings.streakCount} ${if (settings.streakCount == 1) "day" else "days"}",
                                color = p.textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // Dashboard Tiles Grid using sliced neon icons
        item {
            Text("Device Monitors", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardTile(
                    title = "Temperature",
                    value = formatTemp(uiState.battery.tempC, settings.useFahrenheit),
                    subtitle = uiState.battery.tempStatus.label,
                    iconRes = R.drawable.ic_fan,
                    accent = p.neonCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("temperature") }
                )
                DashboardTile(
                    title = "Battery",
                    value = "${uiState.battery.levelPct}%",
                    subtitle = uiState.battery.statusLabel,
                    iconRes = R.drawable.ic_battery,
                    accent = p.statusNormal,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("battery") }
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardTile(
                    title = "CPU & RAM",
                    value = "${uiState.cpuRam.coreCount} Cores",
                    subtitle = "${uiState.cpuRam.ramUsedPct}% RAM used",
                    iconRes = R.drawable.ic_chip,
                    accent = p.neonPurple,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("cpu_ram") }
                )
                DashboardTile(
                    title = "Storage",
                    value = formatBytes(uiState.storage.freeBytes),
                    subtitle = "Free of ${formatBytes(uiState.storage.totalBytes)}",
                    iconRes = R.drawable.ic_broom,
                    accent = p.neonBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("storage") }
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardTile(
                    title = "Gaming Heat",
                    value = if (uiState.gamingSession.isRunning) "Logging" else "Session Log",
                    subtitle = "Peak & avg temp",
                    iconRes = R.drawable.ic_gamepad,
                    accent = p.neonPink,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("gaming_heat") }
                )
                DashboardTile(
                    title = "Security Check",
                    value = "Permissions",
                    subtitle = "Not an antivirus",
                    iconRes = R.drawable.ic_shield,
                    accent = p.statusWarm,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRoute("security") }
                )
            }
        }
        item {
            NeonGlassCard(
                borderStart = p.neonCyan,
                borderEnd = p.neonPink,
                onClick = { onOpenRoute("apps") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetIconBadge(R.drawable.ic_folder, "App Manager", size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("App Manager", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (uiState.appsLoaded) "${uiState.apps.size} launcher apps · App Info & Uninstall"
                                else "Inspect installed apps, sizes & uninstall",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTile(
    title: String,
    value: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalFanTempPalette.current
    NeonGlassCard(
        modifier = modifier,
        borderStart = accent.copy(alpha = 0.85f),
        borderEnd = p.borderPurple.copy(alpha = 0.55f),
        onClick = onClick
    ) {
        AssetIconBadge(iconRes = iconRes, contentDescription = title, size = 44.dp)
        Spacer(Modifier.height(10.dp))
        Text(title, color = p.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = p.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
