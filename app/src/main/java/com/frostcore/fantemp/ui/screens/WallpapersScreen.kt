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
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.wallpapers.LiveWallpaperItem
import com.frostcore.fantemp.wallpapers.WallpaperItem
import com.frostcore.fantemp.wallpapers.Parallax4DCatalog
import com.frostcore.fantemp.wallpapers.Parallax4DItem
import com.frostcore.fantemp.wallpapers.Parallax4DWallpaperService
import com.frostcore.fantemp.wallpapers.WallpaperRepository
import kotlinx.coroutines.launch

@Composable
fun WallpapersScreen(
    settings: UserSettings,
    onUnlockWallpaper: (String) -> Unit,
    onSelect4DWallpaper: (String) -> Unit = {},
    onUnlock4DWallpaper: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    val scope = rememberCoroutineScope()

    val catalog = remember { WallpaperRepository.loadCatalog(ctx) }
    // Category keys stay stable ("all", "4d", "live3d" or a catalog category key); labels are localized.
    val categories = remember(catalog) {
        listOf(CAT_ALL, CAT_4D, CAT_LIVE) + catalog.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf(CAT_ALL) }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var preview4D by remember { mutableStateOf<Parallax4DItem?>(null) }

    val filtered = remember(catalog, selectedCategory) {
        when (selectedCategory) {
            CAT_ALL -> catalog
            CAT_LIVE, CAT_4D -> emptyList()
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
                Text(stringResource(R.string.wallpapers_title), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFF2EA6), Color(0xFF7B3BFF))))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text("500+", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        stringResource(
                            R.string.wp_gallery_subtitle,
                            catalog.size,
                            catalog.map { it.category }.distinct().size
                        ),
                        color = Color(0xFF9AB0DF),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                        text = categoryLabel(cat),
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
            // 4D Layered Parallax Wallpapers section
            if (selectedCategory == CAT_4D) {
                items(Parallax4DCatalog.all, key = { it.id }) { p4 ->
                    val unlocked = p4.isFree || p4.id in settings.unlocked4DWallpapers
                    val thumb = remember(p4.id) { Parallax4DCatalog.loadThumb(ctx, p4.id) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0E1638))
                            .border(1.2.dp, if (unlocked) Color(0xCC00E5FF) else Color(0x99FF2EA6), RoundedCornerShape(14.dp))
                            .clickable { preview4D = p4 }
                    ) {
                        if (thumb != null) {
                            Image(bitmap = thumb.asImageBitmap(), contentDescription = p4.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xCC0B1A44))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text("4D", color = Color(0xFF00E5FF), fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (unlocked) Color(0xCC0A4B58) else Color(0xCC280E4A))
                                .border(0.7.dp, if (unlocked) Color(0xFF28F0B4) else Color(0xFFFF49B8), RoundedCornerShape(999.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(if (p4.isFree) "FREE" else if (unlocked) "OPEN" else "AD", color = if (unlocked) Color(0xFF56FFD0) else Color.White, fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE060A1D))))
                                .padding(horizontal = 6.dp, vertical = 5.dp)
                        ) {
                            Text(p4.title, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Live 3D Wallpapers section (shown on All & Live 3D tabs)
            if (selectedCategory == CAT_LIVE) {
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
                        if (selectedCategory == CAT_ALL) {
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
                // Lazy thumbnail: decoded off the main thread only when the cell enters composition, then cached.
                val thumb by produceState<Bitmap?>(initialValue = WallpaperRepository.cachedThumbnail(item.id), item.id) {
                    if (value == null) value = WallpaperRepository.loadThumbnailAsync(ctx, item.id)
                }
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
                    val thumbBmp = thumb
                    if (thumbBmp != null) {
                        Image(
                            bitmap = thumbBmp.asImageBitmap(),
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
                    if (item.isNew) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFF8A00), Color(0xFFFF2EA6))))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(stringResource(R.string.wp_badge_new), color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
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

    preview4D?.let { p4 ->
        val unlocked = p4.isFree || p4.id in settings.unlocked4DWallpapers
        Parallax4DPreviewDialog(
            item = p4,
            unlocked = unlocked,
            onDismiss = { preview4D = null },
            onWatchAd = {
                if (activity != null) {
                    AdManager.showRewarded(activity, onEarned = { onUnlock4DWallpaper(p4.id) })
                }
            },
            onApply = {
                onSelect4DWallpaper(p4.id)
                launchLiveWallpaperChooser(ctx, Parallax4DWallpaperService::class.java.name)
            }
        )
    }
}

@Composable
private fun Parallax4DPreviewDialog(
    item: Parallax4DItem,
    unlocked: Boolean,
    onDismiss: () -> Unit,
    onWatchAd: () -> Unit,
    onApply: () -> Unit
) {
    val ctx = LocalContext.current
    val layers = remember(item.id) { Parallax4DCatalog.loadLayers(ctx, item.id) }
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(ev: SensorEvent) {
                tiltX = (-ev.values[0] * 4.5f).coerceIn(-28f, 28f)
                tiltY = (ev.values[1] * 3.5f).coerceIn(-28f, 28f)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xF5040714))) {
            if (layers != null) {
                Image(
                    bitmap = layers.bg.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = 1.12f; scaleY = 1.12f
                        translationX = tiltX * 0.4f; translationY = tiltY * 0.4f
                    }
                )
                Image(
                    bitmap = layers.mid.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = 1.15f; scaleY = 1.15f
                        translationX = tiltX * 0.95f; translationY = tiltY * 0.95f
                    }
                )
                Image(
                    bitmap = layers.fg.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = 1.18f; scaleY = 1.18f
                        translationX = tiltX * 1.55f; translationY = tiltY * 1.55f
                    }
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA081028))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close", tint = Color.White)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE040714))))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(item.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("${item.subtitle} · Tilt your phone for 4D depth", color = Color(0xFFA8C6FF), fontSize = 12.sp)
                MockupPillButton(
                    text = if (unlocked) "Set 4D Live Wallpaper" else "Watch ad to unlock",
                    onClick = if (unlocked) onApply else onWatchAd,
                    height = 42.dp,
                    fontSize = 13.sp
                )
            }
        }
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

private const val CAT_ALL = "all"
private const val CAT_4D = "4d"
private const val CAT_LIVE = "live3d"

/** Localized display name for a gallery category key (falls back to the key). */
@Composable
private fun categoryLabel(key: String): String {
    val res = when (key) {
        CAT_ALL -> R.string.wp_chip_all
        CAT_4D -> R.string.wp_chip_4d
        CAT_LIVE -> R.string.wp_chip_live3d
        "cyber" -> R.string.wp_cat_cyber
        "gaming" -> R.string.wp_cat_gaming
        "fan" -> R.string.wp_cat_fan
        "circuit" -> R.string.wp_cat_circuit
        "fireice" -> R.string.wp_cat_fireice
        "galaxy" -> R.string.wp_cat_galaxy
        "mecha" -> R.string.wp_cat_mecha
        "abstract" -> R.string.wp_cat_abstract
        "anime_warrior" -> R.string.wp_cat_anime_warrior
        "sportscar" -> R.string.wp_cat_sportscar
        "skull" -> R.string.wp_cat_skull
        "dragon" -> R.string.wp_cat_dragon
        "wolf" -> R.string.wp_cat_wolf
        "samurai" -> R.string.wp_cat_samurai
        "hacker" -> R.string.wp_cat_hacker
        "synthwave" -> R.string.wp_cat_synthwave
        "lava" -> R.string.wp_cat_lava
        "ice" -> R.string.wp_cat_ice
        "amoled" -> R.string.wp_cat_amoled
        "gamer_girl" -> R.string.wp_cat_gamer_girl
        else -> 0
    }
    return if (res != 0) stringResource(res) else key
}
