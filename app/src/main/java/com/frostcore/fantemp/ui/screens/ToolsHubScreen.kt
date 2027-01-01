package com.frostcore.fantemp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun ToolsHubScreen(onOpenRoute: (String) -> Unit) {
    val p = LocalFanTempPalette.current
    val items = listOf(
        Triple("Temperature Monitor", "Battery temp, history chart, alerts & tips", "temperature" to (Icons.Rounded.Thermostat to p.neonCyan)),
        Triple("Battery Monitor", "Level, health, voltage, charging source & saver", "battery" to (Icons.Rounded.BatteryChargingFull to p.statusNormal)),
        Triple("CPU & RAM", "Cores, frequencies, ABI, memory & device info", "cpu_ram" to (Icons.Rounded.Memory to p.neonPurple)),
        Triple("Storage Monitor", "Total, used, free space & system storage", "storage" to (Icons.Rounded.Storage to p.neonBlue)),
        Triple("App Manager", "Launcher apps, APK sizes, App Info & uninstall", "apps" to (Icons.Rounded.Apps to p.neonPink)),
        Triple("Security Check", "Sensitive permissions & install sources (Not an antivirus)", "security" to (Icons.Rounded.Security to p.statusWarm))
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
            val (icon, accent) = iconAccent
            item(key = route) {
                ToolRowCard(title, desc, icon, accent) { onOpenRoute(route) }
            }
        }
    }
}

@Composable
private fun ToolRowCard(
    title: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    val p = LocalFanTempPalette.current
    NeonGlassCard(borderStart = accent, borderEnd = p.borderPurple, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = p.textSecondary, fontSize = 12.sp)
            }
        }
    }
}
