package com.frostcore.fantemp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.frostcore.fantemp.MainActivity
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.formatTemp
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FanTempWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, FanTempWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val battery = DeviceMonitor.readBatterySnapshot(context)
            val useF = runCatching { runBlocking { PreferencesRepository(context).current().useFahrenheit } }.getOrDefault(false)
            val views = RemoteViews(context.packageName, R.layout.widget_fantemp)

            views.setTextViewText(R.id.widget_temp, formatTemp(battery.tempC, useF))
            views.setTextViewText(R.id.widget_status, battery.tempStatus.label)

            val (pillBg, textColor) = when (battery.tempStatus) {
                TempStatus.NORMAL -> R.drawable.widget_pill_normal to Color.parseColor("#34D399")
                TempStatus.WARM -> R.drawable.widget_pill_warm to Color.parseColor("#FBBF24")
                TempStatus.HOT -> R.drawable.widget_pill_hot to Color.parseColor("#FB7185")
            }
            views.setInt(R.id.widget_status, "setBackgroundResource", pillBg)
            views.setTextColor(R.id.widget_status, textColor)

            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            views.setTextViewText(R.id.widget_updated, "${battery.levelPct}% · $timeStr")

            val intent = Intent(context, MainActivity::class.java)
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            mgr.updateAppWidget(appWidgetId, views)
        }
    }
}
