package com.frostcore.fantemp.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.frostcore.fantemp.MainActivity
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.FanTempDatabase
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.widget.FanTempWidgetProvider
import java.util.concurrent.TimeUnit

class TempMonitorWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val battery = DeviceMonitor.readBatterySnapshot(applicationContext)
        val cpuTemp = DeviceMonitor.readCpuTempIfSane()
        val now = System.currentTimeMillis()

        val db = FanTempDatabase.getInstance(applicationContext)
        db.tempSampleDao().insert(
            TempSampleEntity(
                timestampMs = now,
                batteryTempC = battery.tempC,
                cpuTempC = cpuTemp,
                batteryLevel = battery.levelPct
            )
        )
        // Keep last 48 hours of history
        db.tempSampleDao().pruneOlderThan(now - 48L * 60L * 60L * 1000L)

        // Refresh home-screen widget
        FanTempWidgetProvider.updateAllWidgets(applicationContext)

        // Check temperature alert threshold
        val prefs = PreferencesRepository(applicationContext)
        val settings = prefs.current()
        val alertCooldownMs = 30L * 60L * 1000L
        if (settings.alertEnabled &&
            battery.tempC >= settings.alertThresholdC &&
            now - settings.lastAlertSentMs >= alertCooldownMs
        ) {
            postTemperatureAlert(
                context = applicationContext,
                tempFormatted = formatTemp(battery.tempC, settings.useFahrenheit),
                thresholdFormatted = formatTemp(settings.alertThresholdC, settings.useFahrenheit)
            )
            prefs.setLastAlertSentMs(now)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "fantemp_periodic_monitor"
        const val CHANNEL_ID = "fantemp_temp_alerts"
        private const val NOTIFICATION_ID = 4102

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<TempMonitorWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_ID,
                        "Temperature Alerts",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifies when battery temperature rises above your chosen threshold"
                    }
                    nm.createNotificationChannel(ch)
                }
            }
        }

        fun postTemperatureAlert(context: Context, tempFormatted: String, thresholdFormatted: String) {
            ensureChannel(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Phone temperature alert: $tempFormatted")
                .setContentText("Battery temperature passed your $thresholdFormatted limit. Tap for tips.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            runCatching {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            }
        }
    }
}
