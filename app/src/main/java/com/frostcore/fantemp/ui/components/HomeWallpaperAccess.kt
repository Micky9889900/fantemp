package com.frostcore.fantemp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import com.frostcore.fantemp.wallpapers.WallpaperRepository
import kotlinx.coroutines.delay

@Composable
fun HomeWallpaperHeaderButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .size(40.dp)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x9900DFFF), Color(0x55FF2EA6), Color.Transparent)
                    ),
                    radius = size.minDimension * 0.72f
                )
            }
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF005A86), Color(0xFF42177F), Color(0xFF791866))))
            .border(1.5.dp, Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFFF2EA6))), shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Wallpaper,
            contentDescription = stringResource(R.string.wallpapers_title),
            tint = Color(0xFF9DF6FF),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun HomeWallpaperCard(settings: UserSettings, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val catalog = remember(ctx) { WallpaperRepository.loadCatalog(ctx) }
    val previews = remember(catalog) {
        val free = catalog.filter { it.isFree }
        val locked = catalog.filter { !it.isFree }
        val mixed = listOfNotNull(free.getOrNull(0), locked.getOrNull(0), free.getOrNull(2), locked.getOrNull(2), locked.getOrNull(4))
        if (mixed.size == 5) mixed else catalog.take(5)
    }
    val bitmaps = remember(previews) {
        previews.associate { it.id to WallpaperRepository.loadThumbnailBitmap(ctx, it.id)?.asImageBitmap() }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        progress.snapTo(0f)
        if (!reduceMotion) {
            while (true) {
                delay(2500L)
                progress.animateTo(1f, tween(20000, easing = LinearEasing))
                progress.snapTo(0f)
            }
        }
    }

    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFF8B3DFF),
        innerGlowCenter = Offset(0.75f, 0.2f),
        innerGlowAlpha = 0.32f,
        contentPadding = 8.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color(0xFF38E8FF), modifier = Modifier.size(25.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.wallpapers_title),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(R.string.home_wallpaper_counts, catalog.size, WallpaperRepository.liveWallpapers.size),
                    color = Color(0xFFB8CEFF),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF008FE8), Color(0xFF8746FF), Color(0xFFE52DAE))))
                    .border(0.8.dp, Color(0xAAFFFFFF), RoundedCornerShape(999.dp))
                    .clickable(role = Role.Button, onClick = onClick)
                    .padding(start = 12.dp, end = 7.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.home_wallpaper_explore), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                val gap = 5.dp
                val visible = previews.size.coerceAtLeast(1)
                val thumbWidth = (maxWidth - gap * (visible - 1)) / visible
                val cycle = thumbWidth + gap
                val density = androidx.compose.ui.platform.LocalDensity.current
                val cyclePx = with(density) { (cycle * visible).toPx() }
                Row(
                    modifier = Modifier
                        .wrapContentWidth(align = Alignment.Start, unbounded = true)
                        .graphicsLayer {
                            translationX = -progress.value * cyclePx
                        },
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    if (previews.isNotEmpty()) {
                        repeat(previews.size * 2 + 1) { index ->
                            val item = previews[index % previews.size]
                            val unlocked = item.isFree || item.id in settings.unlockedWallpapers
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .width(thumbWidth)
                                    .fillMaxHeight()
                                    .clip(shape)
                                    .background(Color(0xFF0E1638))
                                    .border(0.9.dp, if (unlocked) Color(0xAA00E5FF) else Color(0xAAB52BFF), shape)
                            ) {
                                bitmaps[item.id]?.let { bitmap ->
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = if (index < previews.size) item.title else null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (unlocked) Color(0xEE0A4B58) else Color(0xEE280E4A))
                                        .border(0.7.dp, if (unlocked) Color(0xFF28F0B4) else Color(0xFFFF49B8), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (!unlocked) {
                                        Icon(Icons.Rounded.Lock, null, tint = Color(0xFFFF79D0), modifier = Modifier.size(8.dp))
                                    }
                                    Text(
                                        text = if (item.isFree) "FREE" else if (unlocked) "OPEN" else "AD",
                                        color = if (unlocked) Color(0xFF56FFD0) else Color.White,
                                        fontSize = 8.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
