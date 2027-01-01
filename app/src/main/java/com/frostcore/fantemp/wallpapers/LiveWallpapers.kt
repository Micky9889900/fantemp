package com.frostcore.fantemp.wallpapers

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.formatTemp
import kotlin.math.cos
import kotlin.math.sin

abstract class BaseNeonLiveWallpaperService(private val fpsDelayMs: Long = 45L) : WallpaperService() {
    override fun onCreateEngine(): Engine = NeonEngine()

    abstract fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float)

    inner class NeonEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var frame = 0L
        private var cachedTempC = 32f
        private var lastTempReadMs = 0L

        private val drawRunner = object : Runnable {
            override fun run() {
                if (!visible) return
                val now = System.currentTimeMillis()
                if (now - lastTempReadMs > 5000L) {
                    cachedTempC = DeviceMonitor.readBatterySnapshot(applicationContext).tempC
                    lastTempReadMs = now
                }
                val holder: SurfaceHolder = surfaceHolder
                var canvas: Canvas? = null
                try {
                    canvas = holder.lockCanvas()
                    if (canvas != null) {
                        drawFrame(canvas, canvas.width, canvas.height, frame, cachedTempC)
                    }
                } finally {
                    if (canvas != null) runCatching { holder.unlockCanvasAndPost(canvas) }
                }
                frame++
                handler.postDelayed(this, fpsDelayMs)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawRunner)
            if (visible) handler.post(drawRunner)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunner)
            super.onDestroy()
        }
    }
}

/** 1. FREE: 3D Spinning Blender Fan + Live Battery Temperature */
class Fan3DLiveWallpaperService : BaseNeonLiveWallpaperService(fpsDelayMs = 45L) {
    private val frameIds = intArrayOf(
        R.drawable.fan3d_00, R.drawable.fan3d_02, R.drawable.fan3d_04, R.drawable.fan3d_06,
        R.drawable.fan3d_08, R.drawable.fan3d_10, R.drawable.fan3d_12, R.drawable.fan3d_14,
        R.drawable.fan3d_16, R.drawable.fan3d_18, R.drawable.fan3d_20, R.drawable.fan3d_22
    )
    private var bitmaps: List<Bitmap>? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 72f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#56FFD0")
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }

    override fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float) {
        if (bitmaps == null) {
            bitmaps = frameIds.toList().mapNotNull { runCatching { BitmapFactory.decodeResource(resources, it) }.getOrNull() }
        }
        paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), 0xFF05091A.toInt(), 0xFF140B2E.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        val cx = width / 2f
        val cy = height * 0.45f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, width * 0.42f, 0x6600E5FF, 0x00000000, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, width * 0.42f, glow)

        val list = bitmaps.orEmpty()
        if (list.isNotEmpty()) {
            val bmp = list[(frame % list.size).toInt()]
            val sz = width * 0.58f
            val dst = RectF(cx - sz / 2f, cy - sz / 2f, cx + sz / 2f, cy + sz / 2f)
            canvas.drawBitmap(bmp, null, dst, paint)
        }
        canvas.drawText(formatTemp(tempC, false), cx, cy + width * 0.40f, textPaint)
        canvas.drawText("LIVE BATTERY TEMPERATURE", cx, cy + width * 0.46f, subPaint)
    }
}

/** 2. Rewarded: Drifting Particle Nebula (low battery) */
class NebulaLiveWallpaperService : BaseNeonLiveWallpaperService(fpsDelayMs = 50L) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float) {
        canvas.drawColor(0xFF050714.toInt())
        val t = frame * 0.02f
        val c1x = width * (0.35f + 0.15f * sin(t))
        val c1y = height * (0.35f + 0.10f * cos(t * 0.7f))
        paint.shader = RadialGradient(c1x, c1y, width * 0.55f, 0x7700E5FF, 0x00000000, Shader.TileMode.CLAMP)
        canvas.drawCircle(c1x, c1y, width * 0.55f, paint)
        val c2x = width * (0.68f + 0.14f * cos(t * 0.8f))
        val c2y = height * (0.62f + 0.12f * sin(t * 0.6f))
        paint.shader = RadialGradient(c2x, c2y, width * 0.60f, 0x77FF2EA6, 0x00000000, Shader.TileMode.CLAMP)
        canvas.drawCircle(c2x, c2y, width * 0.60f, paint)
        paint.shader = null
        paint.color = Color.WHITE
        for (i in 0 until 45) {
            val sx = ((i * 197 + frame * (1 + i % 3)) % width).toFloat()
            val sy = ((i * 313 + frame / 2) % height).toFloat()
            paint.alpha = 110 + (i * 17) % 140
            canvas.drawCircle(sx, sy, (2f + i % 3), paint)
        }
    }
}

/** 3. Rewarded: Neon Thermal Circuit Maze */
class CircuitMazeLiveWallpaperService : BaseNeonLiveWallpaperService(fpsDelayMs = 50L) {
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float) {
        canvas.drawColor(0xFF060A1D.toInt())
        val accent = if (tempC >= 40f) 0xFFFF2EA6.toInt() else 0xFF00E5FF.toInt()
        linePaint.color = accent
        linePaint.alpha = 90
        val cols = 6
        val stepX = width / cols.toFloat()
        for (c in 1 until cols) {
            val x = c * stepX
            canvas.drawLine(x, 0f, x, height.toFloat(), linePaint)
            val py = ((frame * (8 + c * 2) + c * 240) % height).toFloat()
            dotPaint.color = accent
            dotPaint.alpha = 230
            canvas.drawCircle(x, py, 9f, dotPaint)
            dotPaint.color = Color.WHITE
            canvas.drawCircle(x, py, 4f, dotPaint)
        }
    }
}

/** 4. Rewarded: Cryo Ice Crystals */
class CryoCrystalLiveWallpaperService : BaseNeonLiveWallpaperService(fpsDelayMs = 55L) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), 0xFF031024.toInt(), 0xFF082848.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
        for (i in 0 until 24) {
            val x = ((i * 151) % width).toFloat()
            val y = ((height - ((frame * (2 + i % 3) + i * 95) % height))).toFloat()
            val r = 10f + (i % 5) * 6f
            paint.color = 0x5528F0FF
            canvas.drawCircle(x, y, r, paint)
            paint.color = 0xCCFFFFFF.toInt()
            canvas.drawCircle(x, y, r * 0.35f, paint)
        }
    }
}

/** 5. Rewarded: Pitch-Black AMOLED Thermal Pulse */
class AmoledPulseLiveWallpaperService : BaseNeonLiveWallpaperService(fpsDelayMs = 50L) {
    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 6f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 68f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    override fun drawFrame(canvas: Canvas, width: Int, height: Int, frame: Long, tempC: Float) {
        canvas.drawColor(Color.BLACK)
        wavePaint.color = if (tempC >= 40f) 0xFFFF2EA6.toInt() else 0xFF00E5FF.toInt()
        val midY = height * 0.52f
        val path = android.graphics.Path()
        for (x in 0..width step 18) {
            val t = x / width.toFloat()
            val y = midY + sin((t * 10f + frame * 0.12f).toDouble()).toFloat() * 48f * sin((t * Math.PI)).toFloat()
            if (x == 0) path.moveTo(x.toFloat(), y) else path.lineTo(x.toFloat(), y)
        }
        canvas.drawPath(path, wavePaint)
        canvas.drawText(formatTemp(tempC, false), width / 2f, midY - 90f, textPaint)
    }
}
