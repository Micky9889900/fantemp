package com.frostcore.fantemp.wallpapers

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.frostcore.fantemp.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

data class Parallax4DItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isFree: Boolean
)

data class Parallax4DLayers(
    val bg: Bitmap,
    val mid: Bitmap,
    val fg: Bitmap
)

object Parallax4DCatalog {
    val all: List<Parallax4DItem> = listOf(
        Parallax4DItem("p4d_cyber_city", "Cyber City 4D", "3-layer neon skyline & rain parallax", true),
        Parallax4DItem("p4d_neon_fan", "Neon Fan Core 4D", "Floating 3D chrome fan & cryo rings", false),
        Parallax4DItem("p4d_nebula", "Cosmic Nebula 4D", "Deep space plasma & drifting bokeh", false),
        Parallax4DItem("p4d_cyber_mech", "Cyber Mech 4D", "Original armored mech & HUD depth", false),
        Parallax4DItem("p4d_crystal_cave", "Crystal Cave 4D", "Translucent frost shards in 4D depth", false),
        Parallax4DItem("p4d_synthwave", "Synthwave 4D", "Retro neon sunset & horizon layers", false)
    )

    fun loadThumb(context: Context, id: String): Bitmap? = runCatching {
        context.assets.open("parallax4d/$id/thumb.webp").use { BitmapFactory.decodeStream(it) }
    }.getOrNull()

    fun loadLayers(context: Context, id: String): Parallax4DLayers? = runCatching {
        val bg = context.assets.open("parallax4d/$id/bg.webp").use { BitmapFactory.decodeStream(it) } ?: return null
        val mid = context.assets.open("parallax4d/$id/mid.webp").use { BitmapFactory.decodeStream(it) } ?: return null
        val fg = context.assets.open("parallax4d/$id/fg.webp").use { BitmapFactory.decodeStream(it) } ?: return null
        Parallax4DLayers(bg, mid, fg)
    }.getOrNull()
}

/**
 * Battery-efficient 4D Layered Parallax Live Wallpaper Service.
 * - Samples Gyroscope (or low-rate Accelerometer fallback) ONLY while visible.
 * - Immediately unregisters sensors & stops frame loop when screen is off or hidden.
 */
class Parallax4DWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = Parallax4DEngine()

    inner class Parallax4DEngine : Engine(), SensorEventListener {
        private val handler = Handler(Looper.getMainLooper())
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private var visible = false
        private var layers: Parallax4DLayers? = null
        private var loadedId: String? = null
        private var sensorManager: SensorManager? = null
        private var usingGyro = false

        private var targetX = 0f
        private var targetY = 0f
        private var curX = 0f
        private var curY = 0f

        private val frameRunnable = object : Runnable {
            override fun run() {
                if (!visible) return
                drawFrame()
                handler.postDelayed(this, 42L) // ~24 fps battery-friendly cap
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            reloadSelectedPack()
        }

        private fun reloadSelectedPack() {
            scope.launch {
                val selected = PreferencesRepository(this@Parallax4DWallpaperService).getCurrent().selected4DWallpaper
                if (selected != loadedId || layers == null) {
                    loadedId = selected
                    layers = Parallax4DCatalog.loadLayers(this@Parallax4DWallpaperService, selected)
                }
            }
        }

        override fun onVisibilityChanged(v: Boolean) {
            visible = v
            if (v) {
                reloadSelectedPack()
                registerSensors()
                handler.removeCallbacks(frameRunnable)
                handler.post(frameRunnable)
            } else {
                unregisterSensors()
                handler.removeCallbacks(frameRunnable)
            }
        }

        override fun onDestroy() {
            visible = false
            unregisterSensors()
            handler.removeCallbacks(frameRunnable)
            scope.cancel()
            super.onDestroy()
        }

        private fun registerSensors() {
            val sm = sensorManager ?: return
            val gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
            if (gyro != null) {
                usingGyro = true
                sm.registerListener(this, gyro, SensorManager.SENSOR_DELAY_UI)
            } else {
                usingGyro = false
                val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                if (accel != null) {
                    sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
                }
            }
        }

        private fun unregisterSensors() {
            sensorManager?.unregisterListener(this)
        }

        override fun onSensorChanged(ev: SensorEvent) {
            if (usingGyro && ev.sensor.type == Sensor.TYPE_GYROSCOPE) {
                targetX = (targetX + ev.values[1] * 0.08f).coerceIn(-1f, 1f)
                targetY = (targetY + ev.values[0] * 0.08f).coerceIn(-1f, 1f)
            } else if (!usingGyro && ev.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                targetX = (-ev.values[0] / 6f).coerceIn(-1f, 1f)
                targetY = (ev.values[1] / 8f).coerceIn(-1f, 1f)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            var c: Canvas? = null
            try {
                c = holder.lockCanvas() ?: return
                val w = c.width
                val h = c.height
                c.drawColor(0xFF040818.toInt())
                // Smooth damping + gentle recenter
                curX += (targetX - curX) * 0.14f
                curY += (targetY - curY) * 0.14f
                if (usingGyro) {
                    targetX *= 0.96f
                    targetY *= 0.96f
                }
                val l = layers ?: return
                drawLayer(c, l.bg, w, h, overscan = 0.05f, dx = curX * 0.35f, dy = curY * 0.35f)
                drawLayer(c, l.mid, w, h, overscan = 0.09f, dx = curX * 0.85f, dy = curY * 0.85f)
                drawLayer(c, l.fg, w, h, overscan = 0.13f, dx = curX * 1.45f, dy = curY * 1.45f)
            } finally {
                if (c != null) runCatching { holder.unlockCanvasAndPost(c) }
            }
        }

        private fun drawLayer(c: Canvas, bmp: Bitmap, w: Int, h: Int, overscan: Float, dx: Float, dy: Float) {
            val padX = (w * overscan).toInt()
            val padY = (h * overscan).toInt()
            val ox = (dx * padX).toInt()
            val oy = (dy * padY).toInt()
            val dst = Rect(-padX + ox, -padY + oy, w + padX + ox, h + padY + oy)
            c.drawBitmap(bmp, null, dst, paint)
        }
    }
}
