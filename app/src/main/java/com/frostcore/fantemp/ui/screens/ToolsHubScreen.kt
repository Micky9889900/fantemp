package com.frostcore.fantemp.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ui.components.AssetIconBadge
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun ToolsHubScreen(onOpenRoute: (String) -> Unit) {
    val p = LocalFanTempPalette.current
    val items = listOf(
        Triple("Temperature Monitor", "Battery temp, history chart, alerts & tips", "temperature" to (R.drawable.ic_fan to p.neonCyan)),
        Triple("Battery Monitor", "Level, health, voltage, charging source & saver", "battery" to (R.drawable.ic_battery to p.statusNormal)),
        Triple("CPU & RAM", "Cores, frequencies, ABI, memory & device info", "cpu_ram" to (R.drawable.ic_chip to p.neonPurple)),
        Triple("Storage Monitor", "Total, used, free space & system storage", "storage" to (R.drawable.ic_broom to p.neonBlue)),
        Triple("Gaming Heat Log", "Start/stop session logger with peak & avg temp", "gaming_heat" to (R.drawable.ic_gamepad to p.neonPink)),
        Triple("App Manager", "Launcher apps, APK sizes, App Info & uninstall", "apps" to (R.drawable.ic_folder to p.neonCyan)),
        Triple("Security Check", "Sensitive permissions & install sources (Not an antivirus)", "security" to (R.drawable.ic_shield to p.statusWarm))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Device Tools", color = p.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Real hardware readings and Android system shortcuts", color = p.textSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
        }
        items.forEach { (title, desc, meta) ->
            val (route, iconAccent) = meta
            val (iconRes, accent) = iconAccent
            item(key = route) {
                ToolRowCard(title, desc, iconRes, accent) { onOpenRoute(route) }
            }
        }
    }
}

@Composable
private fun ToolRowCard(
    title: String,
    desc: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    onClick: () -> Unit
) {
    val p = LocalFanTempPalette.current
    NeonGlassCard(borderStart = accent, borderEnd = p.borderPurple, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AssetIconBadge(iconRes = iconRes, contentDescription = title, size = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = p.textSecondary, fontSize = 12.sp)
            }
        }
    }
}
