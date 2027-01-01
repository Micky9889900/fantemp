package com.frostcore.fantemp.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Color
import android.widget.RemoteViews
import com.frostcore.fantemp.R
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatTemp

/** 2x1 Neon Temperature Widget — dynamically follows the active ThemePack & Widget Style. */
class FanTempWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val (pack, meta) = WidgetRefreshHelper.activePack(context)
        val (useF, style) = meta
        val battery = DeviceMonitor.readBatterySnapshot(context)
        val status = classifyTemperature(battery.tempC)
        val (statusText, statusColor) = when (status) {
            TempStatus.NORMAL -> "Normal" to Color.parseColor("#34D399")
            TempStatus.WARM -> "Warm" to Color.parseColor("#FBBF24")
            TempStatus.HOT -> "Hot" to Color.parseColor("#FB5C8A")
        }
        val pi = WidgetRefreshHelper.launchPendingIntent(context, 101)

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_fantemp)
            if (style == "amoled_minimal") {
                views.setInt(R.id.widget_root, "setBackgroundColor", Color.BLACK)
            } else {
                views.setInt(R.id.widget_root, "setBackgroundColor", pack.widgetBgArgb)
            }
            views.setTextViewText(R.id.widget_temp, formatTemp(battery.tempC, useF))
            views.setTextColor(R.id.widget_temp, Color.WHITE)
            views.setTextViewText(R.id.widget_status, statusText)
            views.setTextColor(R.id.widget_status, statusColor)
            views.setTextViewText(R.id.widget_updated, "${battery.levelPct}% · ${pack.name}")
            views.setTextColor(R.id.widget_updated, pack.widgetBorderArgb)
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
    companion object {
        fun updateAllWidgets(context: Context) = WidgetRefreshHelper.refreshAll(context)
    }
}
