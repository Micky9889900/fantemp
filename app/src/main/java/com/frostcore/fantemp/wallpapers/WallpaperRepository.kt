package com.frostcore.fantemp.wallpapers

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class WallpaperItem(
    val id: String,
    val title: String,
    val category: String,
    val isFree: Boolean,
    val remoteUrl: String,
    val isNew: Boolean = false
)

data class LiveWallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isFree: Boolean,
    val serviceClassName: String
)

object WallpaperRepository {

    val liveWallpapers: List<LiveWallpaperItem> = listOf(
        LiveWallpaperItem(
            id = "live_fan_3d",
            title = "3D Spinning Fan + Live Temp",
            subtitle = "Dark-chrome 3D fan spinning with real battery temp",
            isFree = true,
            serviceClassName = Fan3DLiveWallpaperService::class.java.name
        ),
        LiveWallpaperItem(
            id = "live_nebula",
            title = "Drifting Particle Nebula",
            subtitle = "Low-battery cosmic plasma & drifting starfield",
            isFree = false,
            serviceClassName = NebulaLiveWallpaperService::class.java.name
        ),
        LiveWallpaperItem(
            id = "live_circuit",
            title = "Thermal Circuit Maze",
            subtitle = "Neon circuit-board energy pulses reacting to heat",
            isFree = false,
            serviceClassName = CircuitMazeLiveWallpaperService::class.java.name
        ),
        LiveWallpaperItem(
            id = "live_cryo",
            title = "Cryo Ice Crystals",
            subtitle = "Floating translucent frost shards & cyan aurora",
            isFree = false,
            serviceClassName = CryoCrystalLiveWallpaperService::class.java.name
        ),
        LiveWallpaperItem(
            id = "live_amoled",
            title = "AMOLED Thermal Pulse",
            subtitle = "Pitch-black OLED waveform + live battery temp",
            isFree = false,
            serviceClassName = AmoledPulseLiveWallpaperService::class.java.name
        )
    )

    fun loadCatalog(context: Context): List<WallpaperItem> {
        return runCatching {
            val raw = context.assets.open("wallpapers_catalog.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        WallpaperItem(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            category = o.getString("category"),
                            isFree = o.getBoolean("isFree"),
                            remoteUrl = o.getString("remoteUrl"),
                            isNew = o.optBoolean("isNew", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    /** In-memory LRU cache so lazily loaded gallery thumbnails are decoded only once. */
    private val thumbCache = object : android.util.LruCache<String, Bitmap>(6 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun cachedThumbnail(id: String): Bitmap? = thumbCache.get(id)

    fun loadThumbnailBitmap(context: Context, id: String): Bitmap? {
        thumbCache.get(id)?.let { return it }
        val bmp = runCatching {
            context.assets.open("wallpapers_thumbs/$id.webp").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
        if (bmp != null) thumbCache.put(id, bmp)
        return bmp
    }

    /** Decodes a thumbnail off the main thread (used by the lazy gallery grid). */
    suspend fun loadThumbnailAsync(context: Context, id: String): Bitmap? {
        thumbCache.get(id)?.let { return it }
        return withContext(Dispatchers.IO) { loadThumbnailBitmap(context.applicationContext, id) }
    }

    suspend fun getFullBitmap(context: Context, item: WallpaperItem): Bitmap? = withContext(Dispatchers.IO) {
        if (item.isFree) {
            return@withContext runCatching {
                context.assets.open("wallpapers_free/${item.id}.webp").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
        val cacheDir = File(context.filesDir, "wallpapers_cache").apply { mkdirs() }
        val cached = File(cacheDir, "${item.id}.webp")
        if (cached.exists() && cached.length() > 1024L) {
            BitmapFactory.decodeFile(cached.absolutePath)?.let { return@withContext it }
        }
        // Download on demand from Micky9889900/fantemp-wallpapers (INTERNET permission only)
        runCatching {
            val conn = (URL(item.remoteUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 20000
                requestMethod = "GET"
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { input ->
                    FileOutputStream(cached).use { out -> input.copyTo(out) }
                }
                BitmapFactory.decodeFile(cached.absolutePath)
            } else null
        }.getOrNull() ?: loadThumbnailBitmap(context, item.id)
    }

    suspend fun applyWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: Int // 0 = Home, 1 = Lock, 2 = Both
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flag = when (target) {
                    0 -> WallpaperManager.FLAG_SYSTEM
                    1 -> WallpaperManager.FLAG_LOCK
                    else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                wm.setBitmap(bitmap, null, true, flag)
            } else {
                wm.setBitmap(bitmap)
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Save wallpaper to device gallery via MediaStore (requires ZERO storage permission on Android 10+).
     */
    suspend fun saveToGallery(context: Context, bitmap: Bitmap, title: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = title.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/FanTemp")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }
}
