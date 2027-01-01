package com.frostcore.fantemp.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.ToolTopBar
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityScreen(
    uiState: DashboardUiState,
    onLoadSecurity: () -> Unit,
    onBack: () -> Unit
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val sec = uiState.security

    LaunchedEffect(Unit) { onLoadSecurity() }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        ToolTopBar(
            title = "Security Check",
            subtitle = "Permission & install source audit",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest Disclaimer Banner
            item {
                NeonGlassCard(borderStart = p.statusWarm, borderEnd = p.neonPurple) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = p.statusWarm, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Not an antivirus", color = p.statusWarm, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "This tool reviews Android permissions granted to launcher apps and unknown-source install access. It does not scan for viruses or malware.",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Unknown Sources Status
            item {
                NeonGlassCard(borderStart = p.neonCyan, borderEnd = p.neonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = p.neonCyan, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Install Unknown Apps (FanTemp)", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    when (sec.canInstallUnknownSources) {
                                        true -> "Allowed — review in Android settings"
                                        false -> "Not allowed (recommended)"
                                        null -> "Check in Android Security settings"
                                    },
                                    color = if (sec.canInstallUnknownSources == true) p.statusWarm else p.statusNormal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Apps with Sensitive Permissions (${sec.sensitiveApps.size} of ${sec.scannedCount} checked)",
                    color = p.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (sec.sensitiveApps.isEmpty()) {
                item {
                    NeonGlassCard {
                        Text(
                            "No launcher apps currently hold granted sensitive permissions (Camera, Microphone, Location, Contacts, SMS, Overlay).",
                            color = p.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(sec.sensitiveApps, key = { it.packageName }) { item ->
                    NeonGlassCard(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${item.packageName}")
                            }
                            runCatching { ctx.startActivity(intent) }
                        }
                    ) {
                        Text(item.label, color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(item.packageName, color = p.textSecondary, fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.sensitivePermissions.forEach { perm ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(p.neonPurple.copy(alpha = 0.22f))
                                        .border(1.dp, p.neonPurple.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(perm, color = p.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            item { NeonNativeAdCard() }
        }
    }
}
