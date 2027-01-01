package com.frostcore.fantemp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import com.frostcore.fantemp.MainActivity
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.theme.ThemePack
import com.frostcore.fantemp.ui.theme.ThemePacks
import kotlinx.coroutines.runBlocking

object WidgetRefreshHelper {
    fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val providers = listOf(
            FanTempWidgetProvider::class.java,
            NeonClockWidgetProvider::class.java,
            BatteryRingWidgetProvider::class.java,
            StorageBarWidgetProvider::class.java,
            ComboDashboardWidgetProvider::class.java
        )
        for (cls in providers) {
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val i = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(i)
            }
        }
    }

    internal fun launchPendingIntent(context: Context, reqCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun activePack(context: Context): Pair<ThemePack, Pair<Boolean, String>> {
        val s = runBlocking { PreferencesRepository(context).getCurrent() }
        return ThemePacks.byId(s.selectedThemePack) to (s.useFahrenheit to s.selectedWidgetStyle)
    }

    internal fun renderBatteryRingBitmap(pct: Int, pack: ThemePack, style: String): Bitmap {
        val size = 240
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (style == "amoled_minimal") Color.BLACK else pack.widgetBgArgb
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = if (style == "cyber_frame") 6f else 4f
            color = pack.widgetBorderArgb
        }
        c.drawRoundRect(RectF(4f, 4f, size - 4f, size - 4f), 32f, 32f, bgPaint)
        c.drawRoundRect(RectF(4f, 4f, size - 4f, size - 4f), 32f, 32f, strokePaint)

        val ringRect = RectF(36f, 36f, size - 36f, size - 36f)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 18f
            color = Color.argb(60, 140, 175, 230)
        }
        c.drawArc(ringRect, 0f, 360f, false, track)

        val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 18f
            strokeCap = Paint.Cap.ROUND
            color = pack.widgetBorderArgb
        }
        c.drawArc(ringRect, -90f, 360f * (pct.coerceIn(0, 100) / 100f), false, arc)
        return bmp
    }

    internal fun renderProgressBarBitmap(pct: Float, pack: ThemePack): Bitmap {
        val w = 480
        val h = 32
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 30, 50, 95) }
        c.drawRoundRect(RectF(0f, 4f, w.toFloat(), h - 4f), 14f, 14f, track)
        val fillW = (w * pct.coerceIn(0.04f, 1f))
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pack.widgetAccentArgb }
        c.drawRoundRect(RectF(0f, 4f, fillW, h - 4f), 14f, 14f, fill)
        return bmp
    }
}

/** 4x1 Neon Digital Clock & Date + Live Temp Widget */
class NeonClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val (pack, meta) = WidgetRefreshHelper.activePack(context)
        val (useF, style) = meta
        val battery = DeviceMonitor.readBatterySnapshot(context)
        val tempStr = formatTemp(battery.tempC, useF)
        val status = when (classifyTemperature(battery.tempC)) {
            TempStatus.NORMAL -> "Normal"
            TempStatus.WARM -> "Warm"
            TempStatus.HOT -> "Hot"
        }
        val pi = WidgetRefreshHelper.launchPendingIntent(context, 102)
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setInt(R.id.widget_clock_root, "setBackgroundColor", if (style == "amoled_minimal") Color.BLACK else pack.widgetBgArgb)
            views.setTextColor(R.id.widget_clock_time, Color.WHITE)
            views.setTextColor(R.id.widget_clock_temp, pack.widgetBorderArgb)
            views.setTextViewText(R.id.widget_clock_temp, "$tempStr · $status")
            views.setOnClickPendingIntent(R.id.widget_clock_root, pi)
            mgr.updateAppWidget(id, views)
        }
    }
}

/** 2x2 Neon Battery Ring Widget */
class BatteryRingWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val (pack, meta) = WidgetRefreshHelper.activePack(context)
        val (useF, style) = meta
        val battery = DeviceMonitor.readBatterySnapshot(context)
        val ringBmp = WidgetRefreshHelper.renderBatteryRingBitmap(battery.levelPct, pack, style)
        val pi = WidgetRefreshHelper.launchPendingIntent(context, 103)
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_battery_ring)
            views.setImageViewBitmap(R.id.widget_battery_ring_bg, ringBmp)
            views.setTextViewText(R.id.widget_battery_pct, "${battery.levelPct}%")
            views.setTextViewText(R.id.widget_battery_sub, "${formatTemp(battery.tempC, useF)} · ${battery.healthLabel}")
            views.setTextColor(R.id.widget_battery_sub, pack.widgetBorderArgb)
            views.setOnClickPendingIntent(R.id.widget_battery_root, pi)
            mgr.updateAppWidget(id, views)
        }
    }
}

/** 4x1 Neon Storage Bar Widget */
class StorageBarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val (pack, meta) = WidgetRefreshHelper.activePack(context)
        val (_, style) = meta
        val st = DeviceMonitor.readStorageSnapshot()
        val frac = if (st.totalBytes > 0L) st.usedBytes.toFloat() / st.totalBytes.toFloat() else 0.5f
        val barBmp = WidgetRefreshHelper.renderProgressBarBitmap(frac, pack)
        val pi = WidgetRefreshHelper.launchPendingIntent(context, 104)
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_storage_bar)
            views.setInt(R.id.widget_storage_root, "setBackgroundColor", if (style == "amoled_minimal") Color.BLACK else pack.widgetBgArgb)
            views.setTextViewText(R.id.widget_storage_title, "STORAGE · ${formatBytes(st.usedBytes)} / ${formatBytes(st.totalBytes)}")
            views.setTextColor(R.id.widget_storage_title, pack.widgetBorderArgb)
            views.setImageViewBitmap(R.id.widget_storage_bar_img, barBmp)
            views.setTextViewText(R.id.widget_storage_sub, "${formatBytes(st.freeBytes)} free · ${(frac * 100).toInt()}% used")
            views.setOnClickPendingIntent(R.id.widget_storage_root, pi)
            mgr.updateAppWidget(id, views)
        }
    }
}

/** 4x2 Neon Combo Dashboard Widget (Temperature + Battery + Storage) */
class ComboDashboardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val (pack, meta) = WidgetRefreshHelper.activePack(context)
        val (useF, style) = meta
        val battery = DeviceMonitor.readBatterySnapshot(context)
        val st = DeviceMonitor.readStorageSnapshot()
        val frac = if (st.totalBytes > 0L) st.usedBytes.toFloat() / st.totalBytes.toFloat() else 0.5f
        val barBmp = WidgetRefreshHelper.renderProgressBarBitmap(frac, pack)
        val pi = WidgetRefreshHelper.launchPendingIntent(context, 105)
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_combo)
            views.setInt(R.id.widget_combo_root, "setBackgroundColor", if (style == "amoled_minimal") Color.BLACK else pack.widgetBgArgb)
            views.setTextColor(R.id.widget_combo_brand, pack.widgetBorderArgb)
            views.setTextViewText(R.id.widget_combo_temp, formatTemp(battery.tempC, useF))
            views.setTextViewText(R.id.widget_combo_battery, "Battery ${battery.levelPct}% · ${battery.healthLabel}")
            views.setImageViewBitmap(R.id.widget_combo_bar, barBmp)
            views.setTextViewText(R.id.widget_combo_storage, "Storage: ${formatBytes(st.usedBytes)} / ${formatBytes(st.totalBytes)} (${formatBytes(st.freeBytes)} free)")
            views.setOnClickPendingIntent(R.id.widget_combo_root, pi)
            mgr.updateAppWidget(id, views)
        }
    }
}
