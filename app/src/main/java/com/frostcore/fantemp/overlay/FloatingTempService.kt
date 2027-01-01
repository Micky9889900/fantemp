package com.frostcore.fantemp.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.frostcore.fantemp.MainActivity
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatTemp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs

class FloatingTempService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())
    private var wm: WindowManager? = null
    private var bubbleView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var useFahrenheit = false
    private var skinId = "neon_cyan"
    private var themeAccentArgb: Int = Color.parseColor("#00E5FF")

    private val ticker = object : Runnable {
        override fun run() {
            updateBubbleTemp()
            handler.postDelayed(this, 3000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        startForeground(NOTIF_ID, buildNotification())
        scope.launch {
            val prefs = PreferencesRepository(this@FloatingTempService).getCurrent()
            useFahrenheit = prefs.useFahrenheit
            skinId = prefs.selectedBubbleSkin
            themeAccentArgb = com.frostcore.fantemp.ui.theme.ThemePacks.byId(prefs.selectedThemePack).bubbleAccentArgb
            attachBubble()
            handler.post(ticker)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            scope.launch { PreferencesRepository(this@FloatingTempService).setFloatingBubbleEnabled(false) }
            stopSelf()
            return START_NOT_STICKY
        }
        intent?.getStringExtra(EXTRA_SKIN)?.let {
            skinId = it
            updateBubbleTemp()
        }
        return START_STICKY
    }

    private fun attachBubble() {
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 220
        }
        layoutParams = params

        val tv = TextView(this).apply {
            text = "32°C"
            textSize = 13f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(28, 16, 28, 16)
            elevation = 12f
        }
        bubbleView = tv
        styleBubble(tv, TempStatus.NORMAL)

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        tv.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = ev.rawX
                    touchY = ev.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (ev.rawX - touchX).toInt()
                    val dy = (ev.rawY - touchY).toInt()
                    if (abs(dx) > 6 || abs(dy) > 6) moved = true
                    params.x = startX + dx
                    params.y = startY + dy
                    runCatching { wm?.updateViewLayout(tv, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val open = Intent(this@FloatingTempService, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                        startActivity(open)
                    }
                    true
                }
                else -> false
            }
        }
        runCatching { wm?.addView(tv, params) }
    }

    private fun updateBubbleTemp() {
        val tv = bubbleView ?: return
        val snap = DeviceMonitor.readBatterySnapshot(this)
        tv.text = formatTemp(snap.tempC, useFahrenheit)
        styleBubble(tv, classifyTemperature(snap.tempC))
    }

    private fun styleBubble(tv: TextView, status: TempStatus) {
        val strokeColor = when {
            status == TempStatus.HOT -> Color.parseColor("#FF3878")
            status == TempStatus.WARM -> Color.parseColor("#FFB74D")
            skinId == "plasma_pink" -> Color.parseColor("#FF2EA6")
            skinId == "cyber_gold" -> Color.parseColor("#FFD166")
            skinId == "stealth_amoled" -> Color.parseColor("#56FFD0")
            else -> themeAccentArgb
        }
        val fillColor = when (skinId) {
            "stealth_amoled" -> Color.parseColor("#EE000000")
            "plasma_pink" -> Color.parseColor("#E6240B38")
            "cyber_gold" -> Color.parseColor("#E61C180B")
            else -> Color.parseColor("#E60B1332")
        }
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999f
            setColor(fillColor)
            setStroke(4, strokeColor)
        }
        tv.background = bg
    }

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Floating Temperature Bubble", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val stopIntent = Intent(this, FloatingTempService::class.java).apply { action = ACTION_STOP }
        val stopPi = PendingIntent.getService(this, 11, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val openPi = PendingIntent.getActivity(
            this, 12,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("FanTemp Floating Monitor")
            .setContentText("Showing live battery temperature bubble")
            .setContentIntent(openPi)
            .addAction(0, "Stop", stopPi)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        bubbleView?.let { runCatching { wm?.removeView(it) } }
        bubbleView = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "fantemp_floating_bubble"
        private const val NOTIF_ID = 5051
        const val ACTION_STOP = "com.frostcore.fantemp.STOP_FLOATING"
        const val EXTRA_SKIN = "bubble_skin"

        fun start(context: Context, skinId: String? = null) {
            if (!Settings.canDrawOverlays(context)) return
            val i = Intent(context, FloatingTempService::class.java).apply {
                if (skinId != null) putExtra(EXTRA_SKIN, skinId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i)
            } else {
                context.startService(i)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingTempService::class.java))
        }
    }
}
