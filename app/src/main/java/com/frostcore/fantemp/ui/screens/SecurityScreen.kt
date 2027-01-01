package com.frostcore.fantemp.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ads.NeonNativeAdCard
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityScreen(
    uiState: DashboardUiState,
    onLoadSecurity: () -> Unit,
    onBack: () -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val ctx = LocalContext.current
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) { onLoadSecurity() }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

    val sec = uiState.security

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
                title = "Security Check",
                subtitle = "Permission & install source audit",
                iconType = NeonIconType.SECURITY,
                onBack = onBack
            )
        }

        item {
            StaggeredEntrance(index = 0) {
                NeonGlassCard(borderStart = p.statusWarm, borderEnd = p.neonPurple) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeonIconTile(
                            type = NeonIconType.INFO,
                            size = 42.dp,
                            cornerRadius = 12.dp,
                            accentStart = p.statusWarm,
                            accentEnd = p.neonCyan
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Not an antivirus", color = p.statusWarm, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "This tool reviews Android permissions granted to launcher apps and unknown-source install access. It does not scan for viruses or malware.",
                                color = p.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        if (sec == null) {
            item {
                NeonGlassCard {
                    Text("Checking installed launcher app permissions...", color = p.textSecondary, fontSize = 14.sp)
                }
            }
        } else {
            item {
                StaggeredEntrance(index = 1) {
                    NeonGlassCard(borderStart = p.statusNormal, borderEnd = p.neonCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NeonIconTile(
                                type = NeonIconType.SECURITY,
                                size = 42.dp,
                                cornerRadius = 12.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Install Unknown Apps (FanTemp)", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (sec.canInstallUnknownSources == true) "Allowed" else "Not allowed (recommended)",
                                    color = if (sec.canInstallUnknownSources == true) p.statusWarm else p.statusNormal,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Apps with Sensitive Permissions (${sec.sensitiveApps.size} of ${sec.scannedCount} checked)",
                    color = p.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (sec.sensitiveApps.isEmpty()) {
                item {
                    NeonGlassCard {
                        Text(
                            "No launcher apps with granted camera, microphone, location, contacts, or SMS permissions found.",
                            color = p.statusNormal,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(sec.sensitiveApps, key = { it.packageName }) { item ->
                    NeonGlassCard(
                        cornerRadius = 18.dp,
                        onClick = {
                            runCatching {
                                ctx.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:${item.packageName}")
                                    }
                                )
                            }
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
                                Text(
                                    text = perm,
                                    color = p.textPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(p.neonPurple.copy(alpha = 0.22f))
                                        .border(1.dp, p.neonPurple.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { NeonNativeAdCard() }
    }
}
