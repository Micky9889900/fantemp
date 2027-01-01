package com.frostcore.fantemp.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.frostcore.fantemp.BuildConfig
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlin.math.roundToInt

private const val PRIVACY_URL = "https://micky9889900.github.io/fantemp-privacy.html"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetAlertEnabled: (Boolean) -> Unit,
    onSetAlertThresholdC: (Float) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetBackgroundStyle: (String) -> Unit,
    onSetReduceMotion: (Boolean) -> Unit = {},
    onSetDailyReminder: (Boolean, Int) -> Unit = { _, _ -> },
    onSetFloatingBubble: (Boolean) -> Unit = {},
    onSetChargingScreen: (Boolean) -> Unit = {},
    onUnlockTheme: (String) -> Unit = {},
    onUnlockBubbleSkin: (String) -> Unit = {},
    onUnlockWidgetStyle: (String) -> Unit = {},
    onUnlockChargingStyle: (String) -> Unit = {},
    onActivateDoubleXp: () -> Unit = {},
    onGrantStreakFreeze: () -> Unit = {},
    onSelectAppIcon: (String) -> Unit = {},
    onUnlockAppIcon: (String) -> Unit = {},
    onOpenRoute: (String) -> Unit = {},
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val privacyRequired by AdManager.privacyOptionsRequired.collectAsState()
    val listState = rememberLazyListState()
    var showOverlayExplainer by remember { mutableStateOf(false) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onSetAlertEnabled(granted) }

    if (showOverlayExplainer) {
        AlertDialog(
            onDismissRequest = { showOverlayExplainer = false },
            title = { Text("Allow Floating Bubble Overlay") },
            text = { Text("FanTemp uses Android's 'Display over other apps' permission strictly to show a small draggable battery temperature bubble while you game or use other apps. You can turn it off anytime.") },
            confirmButton = {
                TextButton(onClick = {
                    showOverlayExplainer = false
                    runCatching {
                        ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")))
                    }
                }) { Text("Open Permission") }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayExplainer = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Settings",
                subtitle = "Units, alerts, motion, themes, and privacy",
                iconType = NeonIconType.SETTINGS
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Temperature Unit", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(if (settings.useFahrenheit) "Fahrenheit (°F)" else "Celsius (°C)", color = p.textSecondary, fontSize = 12.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TogglePill("°C", !settings.useFahrenheit) { onSetUseFahrenheit(false) }
                            TogglePill("°F", settings.useFahrenheit) { onSetUseFahrenheit(true) }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Temperature Alert", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Alert above ${formatTemp(settings.alertThresholdC, settings.useFahrenheit)}",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = settings.alertEnabled,
                            onCheckedChange = { want ->
                                if (want && Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetAlertEnabled(want)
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
        }

        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Floating Temp Bubble", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Draggable color-coded overlay over other apps", color = p.textSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.floatingBubbleEnabled,
                            onCheckedChange = { want ->
                                if (want && !Settings.canDrawOverlays(ctx)) {
                                    showOverlayExplainer = true
                                } else {
                                    onSetFloatingBubble(want)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.neonCyan)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("neon_cyan" to "Cyan", "plasma_pink" to "Plasma Pink", "cyber_gold" to "Cyber Gold", "stealth_amoled" to "AMOLED").forEach { (id, label) ->
                            val owned = id in settings.unlockedBubbleSkins
                            TogglePill(
                                label = if (owned) label else "Ad · $label",
                                selected = settings.selectedBubbleSkin == id
                            ) {
                                if (owned) onUnlockBubbleSkin(id)
                                else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = { onUnlockBubbleSkin(id) }, onUnavailable = {
                                        Toast.makeText(ctx, "Ad loading, try again shortly", Toast.LENGTH_SHORT).show()
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Charging Screen (Opt-in)", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Show 3D fan, battery % & charging temp when plugged in", color = p.textSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.chargingScreenEnabled,
                            onCheckedChange = onSetChargingScreen,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.neonCyan)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("neon_fan" to "Neon Fan", "ice_pulse" to "Ice Pulse", "amoled_minimal" to "AMOLED", "galaxy_ring" to "Galaxy").forEach { (id, label) ->
                            val owned = id in settings.unlockedChargingStyles
                            TogglePill(
                                label = if (owned) label else "Ad · $label",
                                selected = settings.selectedChargingStyle == id
                            ) {
                                if (owned) onUnlockChargingStyle(id)
                                else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = { onUnlockChargingStyle(id) })
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                // Opt-in Rewarded Boosters & Unlocks (never forced, clearly labeled!)
                NeonGlassCard {
                    Text("Optional Rewarded Unlocks", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Watch an optional ad to unlock perks early — no paywall", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    val doubleActive = settings.doubleXpUntilMs > System.currentTimeMillis()
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TogglePill(if (doubleActive) "2x XP Active!" else "Watch ad · 2x XP (30m)", doubleActive) {
                            if (activity != null && !doubleActive) {
                                AdManager.showRewarded(activity, onEarned = onActivateDoubleXp)
                            }
                        }
                        TogglePill("Watch ad · Streak Freeze (${settings.streakFreezeCount})", settings.streakFreezeCount > 0) {
                            if (activity != null) {
                                AdManager.showRewarded(activity, onEarned = onGrantStreakFreeze)
                            }
                        }
                        listOf("galaxy" to "Galaxy Theme", "nebula" to "Nebula Theme", "ice" to "Ice Theme").forEach { (id, label) ->
                            val owned = id in settings.unlockedThemes
                            TogglePill(if (owned) "$label ✓" else "Watch ad · $label", settings.backgroundStyle == id) {
                                if (owned) onSetBackgroundStyle(id)
                                else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = { onUnlockTheme(id) })
                                }
                            }
                        }
                        listOf("cyber_compact" to "Cyber Widget", "amoled_widget" to "AMOLED Widget").forEach { (id, label) ->
                            val owned = id in settings.unlockedWidgetStyles
                            TogglePill(if (owned) "$label ✓" else "Watch ad · $label", settings.selectedWidgetStyle == id) {
                                if (owned) onUnlockWidgetStyle(id)
                                else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = { onUnlockWidgetStyle(id) })
                                }
                            }
                        }
                    }
                }
            }
        }

        // Alternate App Icons Picker + Theme Store / Charging Shortcuts
        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard {
                    Text("Personalization & Launcher Icon", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Choose an alternate neon app icon. Note: your home screen launcher may briefly refresh when changing icons.",
                        color = p.textSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill("Open Theme Store (8 packs)", false) { onOpenRoute("themes") }
                        TogglePill("3D Charging Gallery", false) { onOpenRoute("charging_gallery") }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.frostcore.fantemp.icons.AppIconManager.variants.take(3).forEach { v ->
                            val owned = v.isFree || v.id in settings.unlockedAppIcons
                            val active = settings.selectedAppIcon == v.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color(0x5500AEFF) else Color(0x440D163A))
                                    .border(1.dp, if (active) p.neonCyan else p.borderPurple.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (owned) onSelectAppIcon(v.id)
                                        else if (activity != null) {
                                            AdManager.showRewarded(activity, onEarned = { onUnlockAppIcon(v.id) })
                                        }
                                    }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = v.previewRes),
                                    contentDescription = v.label,
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(v.label.substringBefore(" "), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    if (active) "Active" else if (owned) "Free" else "Watch ad",
                                    color = if (owned) Color(0xFF56FFD0) else Color(0xFFFF79D0),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.frostcore.fantemp.icons.AppIconManager.variants.drop(3).forEach { v ->
                            val owned = v.isFree || v.id in settings.unlockedAppIcons
                            val active = settings.selectedAppIcon == v.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color(0x5500AEFF) else Color(0x440D163A))
                                    .border(1.dp, if (active) p.neonCyan else p.borderPurple.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (owned) onSelectAppIcon(v.id)
                                        else if (activity != null) {
                                            AdManager.showRewarded(activity, onEarned = { onUnlockAppIcon(v.id) })
                                        }
                                    }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = v.previewRes),
                                    contentDescription = v.label,
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(v.label.substringBefore(" "), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    if (active) "Active" else if (owned) "Open" else "Watch ad",
                                    color = if (owned) Color(0xFF56FFD0) else Color(0xFFFF79D0),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 2) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Check Reminder", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            val hr = settings.dailyReminderHour
                            val hrLabel = if (hr < 12) "$hr:00 AM" else if (hr == 12) "12:00 PM" else "${hr - 12}:00 PM"
                            Text(
                                "Opt-in gentle reminder at $hrLabel (max 1/day)",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = settings.dailyReminderEnabled,
                            onCheckedChange = { want -> onSetDailyReminder(want, settings.dailyReminderHour) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.neonCyan)
                        )
                    }
                    if (settings.dailyReminderEnabled) {
                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = settings.dailyReminderHour.toFloat(),
                            onValueChange = { onSetDailyReminder(true, it.roundToInt()) },
                            valueRange = 8f..22f,
                            steps = 13,
                            colors = SliderDefaults.colors(thumbColor = p.neonCyan, activeTrackColor = p.neonPurple)
                        )
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 3) {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reduce Motion", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Minimizes orbital animations & transitions (also follows Android system setting)",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = settings.reduceMotion,
                            onCheckedChange = onSetReduceMotion,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.neonCyan)
                        )
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 3) {
                NeonGlassCard {
                    Text("Ambient Glow Palette", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Rotate automatically per screen or pick a procedural glow style", color = p.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    val styles = listOf(
                        "auto" to "Auto (Per Screen)",
                        "galaxy" to "Galaxy",
                        "circuit" to "Circuit",
                        "portal" to "Portal",
                        "crystals" to "Ice Crystals",
                        "wave" to "Neon Wave",
                        "nebula" to "Nebula"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        styles.forEach { (key, label) ->
                            TogglePill(label, settings.backgroundStyle == key) { onSetBackgroundStyle(key) }
                        }
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 4) {
                NeonGlassCard {
                    Text("Theme Accent", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TogglePill("Neon Dark", settings.themeMode == "neon_dark") { onSetThemeMode("neon_dark") }
                        TogglePill("Midnight Blue", settings.themeMode == "midnight_blue") { onSetThemeMode("midnight_blue") }
                    }
                }
            }
        }

        item {
            NeonGlassCard(
                onClick = {
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }
                }
            ) {
                Text("Privacy Policy", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(PRIVACY_URL, color = p.neonCyan, fontSize = 12.sp)
            }
        }

        if (privacyRequired && activity != null) {
            item {
                NeonGlassCard(onClick = { AdManager.showPrivacyOptions(activity) }) {
                    Text("Ad Privacy Options", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Update your ad consent preferences", color = p.textSecondary, fontSize = 12.sp)
                }
            }
        }

        item {
            NeonGlassCard {
                Text("About FanTemp", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Version ${BuildConfig.VERSION_NAME} · FrostCore Labs", color = p.textSecondary, fontSize = 12.sp)
                Text("Contact: safespot.crashreports@gmail.com", color = p.textSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun TogglePill(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalFanTempPalette.current
    Text(
        text = label,
        color = if (selected) p.neonCyan else p.textSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.neonCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (selected) p.neonCyan else Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}
