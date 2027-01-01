package com.frostcore.fantemp.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.domain.formatTempDelta
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedCrystalSparkle
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.components.AssetIconBadge
import com.frostcore.fantemp.ui.components.GradientPillButton
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.TempLineChart
import com.frostcore.fantemp.ui.components.TempStatusBadge
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlin.math.roundToInt

/**
 * CoolerScreen = honest Temperature Monitor screen (no fake cooling claims).
 */
@Composable
fun CoolerScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples24h: List<TempSampleEntity>,
    onCheckTemperature: () -> Unit,
    onSetAlertEnabled: (Boolean) -> Unit,
    onSetAlertThresholdC: (Float) -> Unit,
    onUnlock24h: () -> Unit,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val context = LocalContext.current
    val activity = context as? Activity
    var selectedTab by remember { mutableIntStateOf(0) }
    var unlockMessage by remember { mutableStateOf<String?>(null) }

    val is24hUnlocked = System.currentTimeMillis() < settings.unlocked24hUntilMs
    val now = System.currentTimeMillis()
    val windowMs = when (selectedTab) {
        0 -> 60L * 60L * 1000L
        1 -> 6L * 60L * 60L * 1000L
        else -> 24L * 60L * 60L * 1000L
    }
    val filteredSamples = remember(samples24h, selectedTab) {
        val list = samples24h.filter { it.timestampMs >= now - windowMs }.map { it.batteryTempC }
        if (list.isEmpty()) listOf(uiState.battery.tempC) else list
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onSetAlertEnabled(granted) }

    val deltaText = uiState.deltaFromLastC?.let { formatTempDelta(it, settings.useFahrenheit) }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(
            title = "Temperature Monitor",
            subtitle = "Monitor your phone's temperature",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonGlassCard(borderStart = p.neonCyan, borderEnd = p.neonPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedFanSwirlHero(scanning = uiState.isCheckingTemp, size = 148.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Battery Sensor", color = p.textSecondary, fontSize = 12.sp)
                            Text(
                                text = formatTemp(uiState.battery.tempC, settings.useFahrenheit),
                                color = p.textPrimary,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (deltaText != null) {
                                Text(
                                    text = "$deltaText vs last check",
                                    color = p.neonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            TempStatusBadge(status = uiState.battery.tempStatus)
                        }
                    }

                    if (uiState.cpuTempC != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(painter = painterResource(R.drawable.ic_thermometer_pink), contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CPU Thermal Sensor", color = p.textSecondary, fontSize = 13.sp)
                            }
                            Text(
                                text = formatTemp(uiState.cpuTempC, settings.useFahrenheit),
                                color = p.neonCyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedCrystalSparkle(height = 36.dp)
                    Spacer(Modifier.height(8.dp))
                    GradientPillButton(
                        text = if (uiState.isCheckingTemp) "Reading Sensors..." else "Check Temperature",
                        iconRes = R.drawable.ic_snowflake,
                        loading = uiState.isCheckingTemp,
                        onClick = onCheckTemperature
                    )
                }
            }

            // History Chart Card
            item {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Temp History", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("1h", "6h", "24h").forEachIndexed { idx, label ->
                                val selected = selectedTab == idx
                                val locked = idx == 2 && !is24hUnlocked
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (selected) p.neonCyan.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                                        .border(
                                            1.dp,
                                            if (selected) p.neonCyan else Color.White.copy(alpha = 0.14f),
                                            RoundedCornerShape(999.dp)
                                        )
                                        .clickable {
                                            if (locked && activity != null) {
                                                AdManager.showRewarded(
                                                    activity = activity,
                                                    onEarned = {
                                                        onUnlock24h()
                                                        selectedTab = 2
                                                        unlockMessage = "24h history unlocked for 24 hours!"
                                                    },
                                                    onUnavailable = {
                                                        unlockMessage = "Watch a short ad when online to unlock 24h history."
                                                    }
                                                )
                                            } else {
                                                selectedTab = idx
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (locked) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = p.neonPink, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Text(
                                        label,
                                        color = if (selected) p.neonCyan else p.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    if (unlockMessage != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(unlockMessage!!, color = p.neonCyan, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    TempLineChart(tempsC = filteredSamples, useFahrenheit = settings.useFahrenheit)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${filteredSamples.size} recorded reading(s) · Background sampling every 15 min",
                        color = p.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Temperature Alert Card
            item {
                NeonGlassCard(borderStart = p.statusWarm, borderEnd = p.neonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssetIconBadge(R.drawable.ic_bell, "Temperature Alert", size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Temperature Alert", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Notify above ${formatTemp(settings.alertThresholdC, settings.useFahrenheit)}",
                                    color = p.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Switch(
                            checked = settings.alertEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetAlertEnabled(enable)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.neonCyan)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = settings.alertThresholdC,
                        onValueChange = { onSetAlertThresholdC(it.roundToInt().toFloat()) },
                        valueRange = 35f..50f,
                        steps = 14,
                        colors = SliderDefaults.colors(thumbColor = p.neonCyan, activeTrackColor = p.neonPurple)
                    )
                }
            }

            // Practical Tips
            item {
                NeonGlassCard {
                    Text("Practical Tips", color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Simple steps you can take when your phone feels warm", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TipBadge(Icons.Rounded.BrightnessMedium, "Reduce Screen\nBrightness", p.statusWarm, Modifier.weight(1f))
                        TipBadge(Icons.Rounded.Apps, "Close Unused\nApps Yourself", p.neonCyan, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TipBadge(Icons.Rounded.PowerOff, "Avoid Charging\nWhile Gaming", p.neonPink, Modifier.weight(1f))
                        TipBadge(Icons.Rounded.WbSunny, "Keep Out of\nDirect Sun", p.statusNormal, Modifier.weight(1f))
                    }
                }
            }

            item { NeonNativeAdCard() }
        }
    }
}

@Composable
private fun TipBadge(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val p = LocalFanTempPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f))
                .border(1.2.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = p.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
    }
}
