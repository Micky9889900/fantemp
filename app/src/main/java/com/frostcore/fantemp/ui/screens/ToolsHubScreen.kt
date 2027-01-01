package com.frostcore.fantemp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.ui.animations.StaggeredEntrance
import com.frostcore.fantemp.ui.components.NeonGlassCard
import com.frostcore.fantemp.ui.components.NeonIconTile
import com.frostcore.fantemp.ui.components.NeonIconType
import com.frostcore.fantemp.ui.components.ScreenHeader
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

private data class ToolTile(
    val route: String,
    val title: String,
    val subtitle: String,
    val iconType: NeonIconType
)

@Composable
fun ToolsHubScreen(
    onOpenRoute: (String) -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {}
) {
    val p = LocalFanTempPalette.current
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset }
            .collect { onScrollOffsetChange(it) }
    }

    val tools = listOf(
        ToolTile("settings", androidx.compose.ui.res.stringResource(com.frostcore.fantemp.R.string.tools_settings), androidx.compose.ui.res.stringResource(com.frostcore.fantemp.R.string.tools_settings_subtitle), NeonIconType.SETTINGS),
        ToolTile("wallpapers", "3D & AI Wallpapers", "81 cyber & 3D wallpapers + 5 Live 3D · 8 free", NeonIconType.GAMING),
        ToolTile("temperature", "Temperature Monitor", "Live sensors, 1h/6h/24h history & alerts", NeonIconType.TEMPERATURE),
        ToolTile("battery", "Battery Monitor", "Health, voltage, temperature & charging state", NeonIconType.BATTERY),
        ToolTile("cpu_ram", "CPU & RAM", "Live memory usage, core count & frequencies", NeonIconType.CPU),
        ToolTile("storage", "Storage Monitor", "Used & free internal storage + Storage Manager", NeonIconType.STORAGE),
        ToolTile("gaming_heat", "Gaming Heat Log", "Track real battery temp & peak during play", NeonIconType.GAMING),
        ToolTile("apps", "App Manager", "Browse launcher apps, APK sizes & App Info", NeonIconType.APPS),
        ToolTile("security", "Security Check", "Sensitive permission & install source audit", NeonIconType.SECURITY)
    )

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Device Tools",
                subtitle = "Real hardware diagnostics & system shortcuts"
            )
        }
        itemsIndexed(tools) { idx, t ->
            StaggeredEntrance(index = idx) {
                NeonGlassCard(
                    cornerRadius = 18.dp,
                    onClick = { onOpenRoute(t.route) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonIconTile(
                            type = t.iconType,
                            contentDescription = t.title,
                            size = 46.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.title, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(t.subtitle, color = p.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
