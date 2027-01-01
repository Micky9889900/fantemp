package com.frostcore.fantemp.ui.screens

import android.app.Activity
import android.widget.Toast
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalThemePack
import com.frostcore.fantemp.ui.theme.ThemePack
import com.frostcore.fantemp.ui.theme.ThemePacks
import com.frostcore.fantemp.wallpapers.WallpaperRepository
import kotlinx.coroutines.launch

@Composable
fun ThemeStoreScreen(
    settings: UserSettings,
    onSelectThemePack: (String) -> Unit,
    onUnlockThemePack: (String) -> Unit,
    onOpenWallpapers: () -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val scope = rememberCoroutineScope()
    val p = LocalFanTempPalette.current
    var previewPack by remember(settings.selectedThemePack) {
        mutableStateOf(ThemePacks.byId(settings.selectedThemePack))
    }

    val previewUnlocked = previewPack.isFree || previewPack.id in settings.unlockedThemePacks
    val previewActive = settings.selectedThemePack == previewPack.id
    val pairedThumb = remember(previewPack.pairedWallpaperId) {
        WallpaperRepository.loadThumbnailBitmap(ctx, previewPack.pairedWallpaperId)
    }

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
                Text(stringResource(R.string.theme_store_title), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.theme_store_subtitle), color = p.textSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Rounded.Palette, null, tint = p.neonCyan, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Live Mini-Dashboard Preview for selected pack
            item(span = { GridItemSpan(2) }) {
                ThemeLiveMiniDashboard(
                    pack = previewPack,
                    pairedThumb = pairedThumb,
                    unlocked = previewUnlocked,
                    isActive = previewActive,
                    onApply = {
                        if (previewUnlocked) {
                            onSelectThemePack(previewPack.id)
                            Toast.makeText(ctx, "${previewPack.name} applied!", Toast.LENGTH_SHORT).show()
                        } else if (activity != null) {
                            AdManager.showRewarded(activity, onEarned = {
                                onUnlockThemePack(previewPack.id)
                                Toast.makeText(ctx, "${previewPack.name} unlocked & applied!", Toast.LENGTH_SHORT).show()
                            })
                        }
                    },
                    onApplyPairedWallpaper = {
                        scope.launch {
                            val catalog = WallpaperRepository.loadCatalog(ctx)
                            val wp = catalog.firstOrNull { it.id == previewPack.pairedWallpaperId }
                            if (wp != null && (wp.isFree || wp.id in settings.unlockedWallpapers)) {
                                val bmp = WallpaperRepository.getFullBitmap(ctx, wp)
                                val ok = bmp != null && WallpaperRepository.applyWallpaper(ctx, bmp, 2)
                                Toast.makeText(ctx, if (ok) "Paired wallpaper applied!" else "Open Wallpapers to download", Toast.LENGTH_SHORT).show()
                            } else {
                                onOpenWallpapers()
                            }
                        }
                    }
                )
            }

            // 8 Full Theme Packs Grid
            items(ThemePacks.all, key = { it.id }) { pack ->
                val unlocked = pack.isFree || pack.id in settings.unlockedThemePacks
                val active = settings.selectedThemePack == pack.id
                val selected = previewPack.id == pack.id
                val pal = pack.palette
                DashboardGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColors = if (selected) listOf(pal.borderCyan, pal.borderPurple, pal.borderPink)
                    else listOf(pal.borderCyan.copy(alpha = 0.55f), pal.borderPink.copy(alpha = 0.45f)),
                    innerGlowColor = pal.neonCyan,
                    innerGlowAlpha = if (selected) 0.30f else 0.16f,
                    cornerRadius = 16.dp,
                    contentPadding = 10.dp,
                    onClick = { previewPack = pack }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Color swatch triplet
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(pal.neonCyan, pal.neonPurple, pal.neonPink).forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(0.8.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                )
                            }
                        }
                        // Status pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    when {
                                        active -> Color(0xCC0A4B58)
                                        unlocked -> Color(0xAA10284A)
                                        else -> Color(0xCC2C0F4E)
                                    }
                                )
                                .border(
                                    0.7.dp,
                                    if (active || unlocked) pal.neonCyan else Color(0xFFFF49B8),
                                    RoundedCornerShape(999.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, null, tint = Color(0xFFFF79D0), modifier = Modifier.size(9.dp))
                                } else if (active) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF56FFD0), modifier = Modifier.size(9.dp))
                                }
                                Text(
                                    text = when {
                                        active -> "ACTIVE"
                                        pack.isFree -> "FREE"
                                        unlocked -> "OPEN"
                                        else -> "AD"
                                    },
                                    color = if (unlocked) Color(0xFF56FFD0) else Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(pack.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(pack.tagline, color = Color(0xFFA8C0EE), fontSize = 9.5.sp, lineHeight = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ThemeLiveMiniDashboard(
    pack: ThemePack,
    pairedThumb: android.graphics.Bitmap?,
    unlocked: Boolean,
    isActive: Boolean,
    onApply: () -> Unit,
    onApplyPairedWallpaper: () -> Unit
) {
    val pal = pack.palette
    CompositionLocalProvider(LocalFanTempPalette provides pal, LocalThemePack provides pack) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgMid, pal.bgBottom)))
                .border(
                    1.5.dp,
                    Brush.horizontalGradient(listOf(pal.borderCyan, pal.borderPurple, pal.borderPink)),
                    RoundedCornerShape(20.dp)
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LIVE PREVIEW · ${pack.name.uppercase()}",
                            color = pal.neonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(pack.tagline, color = pal.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    // Paired wallpaper mini-thumb
                    if (pairedThumb != null) {
                        Box(
                            modifier = Modifier
                                .size(width = 34.dp, height = 54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, pal.neonPink, RoundedCornerShape(8.dp))
                                .clickable(onClick = onApplyPairedWallpaper)
                        ) {
                            Image(
                                bitmap = pairedThumb.asImageBitmap(),
                                contentDescription = "Paired Wallpaper",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Mini-dashboard cards (Temperature + Battery + Bubble preview)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.25f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.cardBg)
                            .border(1.dp, Brush.horizontalGradient(listOf(pal.borderCyan, pal.borderPurple)), RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.fan3d_00),
                                contentDescription = null,
                                colorFilter = pack.fanColorFilter(),
                                modifier = Modifier.size(46.dp)
                            )
                            Column {
                                Text("32°C", color = pal.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Fan · Widget · Bubble", color = pal.neonCyan, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.cardBgAlt)
                            .border(1.dp, Brush.horizontalGradient(listOf(pal.borderPurple, pal.borderPink)), RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("78%", color = pal.statusNormal, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Charging · Maze", color = pal.neonPink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MockupPillButton(
                        text = when {
                            isActive -> "Active Theme"
                            unlocked -> "Apply Theme"
                            else -> "Watch ad to unlock"
                        },
                        onClick = onApply,
                        height = 36.dp,
                        fontSize = 12.sp,
                        gradientColors = listOf(pal.neonCyan, pal.neonPurple, pal.neonPink),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x55122048))
                            .border(1.dp, pal.neonCyan.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                            .clickable(onClick = onApplyPairedWallpaper)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Wallpaper, null, tint = pal.neonCyan, modifier = Modifier.size(14.dp))
                            Text("Pair", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
