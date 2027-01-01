package com.frostcore.fantemp.ui.screens

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.wallpapers.LiveWallpaperItem
import com.frostcore.fantemp.wallpapers.WallpaperItem
import com.frostcore.fantemp.wallpapers.WallpaperRepository
import kotlinx.coroutines.launch

@Composable
fun WallpapersScreen(
    settings: UserSettings,
    onUnlockWallpaper: (String) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val scope = rememberCoroutineScope()

    val catalog = remember { WallpaperRepository.loadCatalog(ctx) }
    val categories = remember(catalog) {
        listOf("All", "Live 3D") + catalog.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }

    val filtered = remember(catalog, selectedCategory) {
        when (selectedCategory) {
            "All" -> catalog
            "Live 3D" -> emptyList()
            else -> catalog.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0x88101C42))
                    .border(1.dp, Color(0x6600E5FF), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("3D & AI Wallpapers", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("${catalog.size} cyber & 3D wallpapers + 5 Live 3D · 8 free", color = Color(0xFF9AB0DF), fontSize = 11.sp)
            }
            Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.height(10.dp))

        // Category filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val active = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) Brush.horizontalGradient(listOf(Color(0xFF00AEFF), Color(0xFFB52BFF)))
                            else Brush.horizontalGradient(listOf(Color(0xAA0E173A), Color(0xAA0E173A)))
                        )
                        .border(
                            0.9.dp,
                            if (active) Color.White.copy(alpha = 0.5f) else Color(0x4400E5FF),
                            RoundedCornerShape(999.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (active) Color.White else Color(0xFFAEC5F2),
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live 3D Wallpapers section (shown on All & Live 3D tabs)
            if (selectedCategory == "Live 3D") {
                item(span = { GridItemSpan(3) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Live 3D Wallpapers (Low-Battery Engine)",
                            color = Color(0xFF56FFD0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        WallpaperRepository.liveWallpapers.forEach { lw ->
                            val unlocked = lw.isFree || lw.id in settings.unlockedWallpapers
                            LiveWallpaperCard(
                                item = lw,
                                unlocked = unlocked,
                                onClick = {
                                    if (unlocked) {
                                        launchLiveWallpaperChooser(ctx, lw.serviceClassName)
                                    } else if (activity != null) {
                                        AdManager.showRewarded(
                                            activity = activity,
                                            onEarned = {
                                                onUnlockWallpaper(lw.id)
                                                launchLiveWallpaperChooser(ctx, lw.serviceClassName)
                                            },
                                            onUnavailable = {
                                                Toast.makeText(ctx, "Ad loading, please try again in a moment", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            )
                        }
                        if (selectedCategory == "All") {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Static 1080×1920 3D & AI Wallpapers",
                                color = Color(0xFF00E5FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { item ->
                val unlocked = item.isFree || item.id in settings.unlockedWallpapers
                val thumb = remember(item.id) { WallpaperRepository.loadThumbnailBitmap(ctx, item.id) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E1638))
                        .border(
                            1.1.dp,
                            if (unlocked) Color(0xAA00E5FF) else Color(0x88B52BFF),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { previewItem = item }
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Top status chip
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (unlocked) Color(0xCC0A4B58) else Color(0xCC280E4A))
                            .border(0.7.dp, if (unlocked) Color(0xFF28F0B4) else Color(0xFFFF49B8), RoundedCornerShape(999.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (!unlocked) {
                                Icon(Icons.Rounded.Lock, null, tint = Color(0xFFFF79D0), modifier = Modifier.size(9.dp))
                            }
                            Text(
                                text = if (item.isFree) "FREE" else if (unlocked) "OPEN" else "AD",
                                color = if (unlocked) Color(0xFF56FFD0) else Color.White,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    // Bottom title gradient
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE060A1D))))
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // Full-screen Parallax Tilt Preview Dialog
    previewItem?.let { item ->
        val unlocked = item.isFree || item.id in settings.unlockedWallpapers
        WallpaperParallaxPreviewDialog(
            item = item,
            unlocked = unlocked,
            onDismiss = { previewItem = null },
            onWatchAdToUnlock = {
                if (activity != null) {
                    AdManager.showRewarded(
                        activity = activity,
                        onEarned = { onUnlockWallpaper(item.id) },
                        onUnavailable = {
                            Toast.makeText(ctx, "Ad loading, please try again shortly", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            },
            onApply = { bmp, target ->
                scope.launch {
                    val ok = WallpaperRepository.applyWallpaper(ctx, bmp, target)
                    Toast.makeText(ctx, if (ok) "Wallpaper applied!" else "Could not apply wallpaper", Toast.LENGTH_SHORT).show()
                }
            },
            onSaveGallery = { bmp ->
                scope.launch {
                    val ok = WallpaperRepository.saveToGallery(ctx, bmp, item.title)
                    Toast.makeText(ctx, if (ok) "Saved to Pictures/FanTemp" else "Save failed", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
private fun LiveWallpaperCard(
    item: LiveWallpaperItem,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = if (unlocked) listOf(Color(0xFF00E5FF), Color(0xFF28F0B4)) else listOf(Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = if (unlocked) Color(0xFF00E5FF) else Color(0xFFB52BFF),
        innerGlowAlpha = 0.20f,
        contentPadding = 10.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Rounded.PlayCircle else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) Color(0xFF56FFD0) else Color(0xFFFF79D0),
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                Text(item.subtitle, color = Color(0xFF9AB0DF), fontSize = 10.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (unlocked) Brush.horizontalGradient(listOf(Color(0xFF00AEFF), Color(0xFF28D89C)))
                        else Brush.horizontalGradient(listOf(Color(0xFF7B3BFF), Color(0xFFFF2EA6)))
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (unlocked) "Apply" else "Watch ad",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WallpaperParallaxPreviewDialog(
    item: WallpaperItem,
    unlocked: Boolean,
    onDismiss: () -> Unit,
    onWatchAdToUnlock: () -> Unit,
    onApply: (Bitmap, Int) -> Unit,
    onSaveGallery: (Bitmap) -> Unit
) {
    val ctx = LocalContext.current
    var bitmap by remember(item.id, unlocked) {
        mutableStateOf(WallpaperRepository.loadThumbnailBitmap(ctx, item.id))
    }
    var loadingFull by remember(item.id, unlocked) { mutableStateOf(unlocked) }

    LaunchedEffect(item.id, unlocked) {
        if (unlocked) {
            loadingFull = true
            bitmap = WallpaperRepository.getFullBitmap(ctx, item) ?: bitmap
            loadingFull = false
        }
    }

    // Real accelerometer parallax tilt for 3D depth preview!
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(ev: SensorEvent) {
                tiltX = (ev.values[0] * 3.5f).coerceIn(-26f, 26f)
                tiltY = ((ev.values[1] - 6f) * 3.0f).coerceIn(-26f, 26f)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            bitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.08f
                            scaleY = 1.08f
                            translationX = tiltX
                            translationY = tiltY
                        }
                )
            }

            if (loadingFull) {
                CircularProgressIndicator(
                    color = Color(0xFF00E5FF),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Top bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(item.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${item.category} · 1080×1920 · Parallax 3D", color = Color(0xFFD0E4FF), fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA080E27))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = Color.White)
                }
            }

            // Bottom action panel
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE060A1D), Color(0xFF060A1D))))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!unlocked) {
                    MockupPillButton(
                        text = "Watch ad to unlock full 1080×1920",
                        icon = Icons.Rounded.Lock,
                        showChevron = false,
                        onClick = onWatchAdToUnlock,
                        height = 44.dp,
                        fontSize = 12.5.sp,
                        gradientColors = listOf(Color(0xFF7B3BFF), Color(0xFFFF2EA6))
                    )
                } else if (bitmap != null) {
                    val bmp = bitmap!!
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MockupPillButton("Home Screen", { onApply(bmp, 0) }, Modifier.weight(1f), Icons.Rounded.Wallpaper, false, 38.dp, 10.5.sp)
                        MockupPillButton("Lock Screen", { onApply(bmp, 1) }, Modifier.weight(1f), Icons.Rounded.Lock, false, 38.dp, 10.5.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MockupPillButton("Set Both", { onApply(bmp, 2) }, Modifier.weight(1f), Icons.Rounded.AutoAwesome, false, 40.dp, 11.sp)
                        MockupPillButton(
                            "Save to Gallery",
                            { onSaveGallery(bmp) },
                            Modifier.weight(1f),
                            Icons.Rounded.Download,
                            false,
                            40.dp,
                            11.sp,
                            gradientColors = listOf(Color(0xFF14B8A6), Color(0xFF0099FF))
                        )
                    }
                }
            }
        }
    }
}

private fun launchLiveWallpaperChooser(context: Context, serviceClassName: String) {
    runCatching {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(context.packageName, serviceClassName))
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Open system Wallpaper picker to apply Live Wallpaper", Toast.LENGTH_SHORT).show()
    }
}
