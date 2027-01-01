package com.frostcore.fantemp.ui.screens

import android.app.Activity
import android.widget.Toast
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.charging.ChargingAnimCatalog
import com.frostcore.fantemp.charging.ChargingAnimationCanvas
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette

@Composable
fun ChargingGalleryScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    onSelectAnim: (String) -> Unit,
    onUnlockAnim: (String) -> Unit,
    onSetChargingScreenEnabled: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val p = LocalFanTempPalette.current
    var previewAnim by remember(settings.selectedChargingAnim) {
        mutableStateOf(ChargingAnimCatalog.byId(settings.selectedChargingAnim))
    }

    val previewUnlocked = previewAnim.isFree || previewAnim.id in settings.unlockedChargingAnims
    val previewActive = settings.selectedChargingAnim == previewAnim.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0x6610204A))
                    .border(1.dp, p.neonCyan.copy(alpha = 0.55f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.charging_gallery_title), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.charging_gallery_subtitle), color = p.textSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Rounded.Bolt, null, tint = p.neonCyan, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Opt-in plug-in switch + Live Preview Hero
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardGlowCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColors = listOf(p.borderCyan, p.borderPurple, p.borderPink),
                        innerGlowColor = p.neonCyan,
                        innerGlowAlpha = 0.22f,
                        contentPadding = 10.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, p.neonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            ChargingAnimationCanvas(
                                animId = previewAnim.id,
                                batteryPct = uiState.battery.levelPct,
                                tempC = uiState.battery.tempC,
                                useFahrenheit = settings.useFahrenheit,
                                statusLabel = if (uiState.battery.isCharging) "Charging" else "Preview",
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = previewAnim.title,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xAA08102A))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        MockupPillButton(
                            text = when {
                                previewActive -> "Active Animation"
                                previewUnlocked -> "Set Animation"
                                else -> "Watch ad to unlock"
                            },
                            onClick = {
                                if (previewUnlocked) {
                                    onSelectAnim(previewAnim.id)
                                    Toast.makeText(ctx, "${previewAnim.title} set!", Toast.LENGTH_SHORT).show()
                                } else if (activity != null) {
                                    AdManager.showRewarded(activity, onEarned = {
                                        onUnlockAnim(previewAnim.id)
                                        Toast.makeText(ctx, "${previewAnim.title} unlocked & set!", Toast.LENGTH_SHORT).show()
                                    })
                                }
                            },
                            height = 36.dp,
                            fontSize = 12.sp
                        )
                    }

                    // Opt-in plug-in toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.cardBg)
                            .border(1.dp, p.borderCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show on Charger Plug-In", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Opt-in only · battery-friendly frame rate", color = p.textSecondary, fontSize = 10.5.sp)
                        }
                        Switch(checked = settings.chargingScreenEnabled, onCheckedChange = onSetChargingScreenEnabled)
                    }
                }
            }

            // 8 Charging Animation Cards
            items(ChargingAnimCatalog.all, key = { it.id }) { anim ->
                val unlocked = anim.isFree || anim.id in settings.unlockedChargingAnims
                val active = settings.selectedChargingAnim == anim.id
                val selected = previewAnim.id == anim.id
                DashboardGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColors = if (selected) listOf(p.borderCyan, p.borderPink)
                    else listOf(p.borderCyan.copy(alpha = 0.4f), p.borderPurple.copy(alpha = 0.4f)),
                    innerGlowColor = p.neonPurple,
                    innerGlowAlpha = if (selected) 0.25f else 0.12f,
                    cornerRadius = 15.dp,
                    contentPadding = 8.dp,
                    onClick = { previewAnim = anim }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        ChargingAnimationCanvas(
                            animId = anim.id,
                            batteryPct = uiState.battery.levelPct,
                            tempC = uiState.battery.tempC,
                            useFahrenheit = settings.useFahrenheit,
                            statusLabel = "Live",
                            compact = true,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (unlocked) Color(0xCC0A4B58) else Color(0xCC2C0F4E))
                                .border(0.7.dp, if (unlocked) Color(0xFF28F0B4) else Color(0xFFFF49B8), RoundedCornerShape(999.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, null, tint = Color(0xFFFF79D0), modifier = Modifier.size(8.dp))
                                } else if (active) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF56FFD0), modifier = Modifier.size(8.dp))
                                }
                                Text(
                                    text = if (active) "SET" else if (anim.isFree) "FREE" else if (unlocked) "OPEN" else "AD",
                                    color = if (unlocked) Color(0xFF56FFD0) else Color.White,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(anim.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(anim.subtitle, color = p.textSecondary, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
