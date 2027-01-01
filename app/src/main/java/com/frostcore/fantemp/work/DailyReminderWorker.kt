package com.frostcore.fantemp.work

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
import com.frostcore.fantemp.data.PreferencesRepository
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = PreferencesRepository(applicationContext)
        val settings = prefs.getCurrent()
        if (!settings.dailyReminderEnabled) return Result.success()

        val today = LocalDate.now().toEpochDay()
        if (settings.lastReminderEpochDay == today) return Result.success()

        val nowHour = LocalTime.now().hour
        if (nowHour < settings.dailyReminderHour) return Result.success()

        val hasCheckedToday = settings.lastCheckEpochDay == today
        val isSunday = LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY

        val (title, body) = when {
            isSunday -> "Weekly Heat Report Ready" to "Review your 7-day phone temperature summary in FanTemp."
            !hasCheckedToday && settings.streakCount >= 2 ->
                "Keep your ${settings.streakCount}-day streak going" to "Run a quick temperature check to log today's reading."
            !hasCheckedToday ->
                "Daily Heat Check" to "Check your phone's battery and CPU temperature in FanTemp."
            else -> return Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        ensureChannel(applicationContext)
        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            104,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(NOTIF_ID, notification)
            prefs.markReminderSentToday()
        }
        return Result.success()
    }

    companion object {
        private const val CHANNEL_ID = "fantemp_daily_reminders"
        private const val NOTIF_ID = 4042
        private const val WORK_NAME = "fantemp_daily_reminder_work"

        fun syncSchedule(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val req = PeriodicWorkRequestBuilder<DailyReminderWorker>(3, TimeUnit.HOURS).build()
            wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Heat Check Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Optional daily check-in and weekly heat report reminders (max 1 per day)."
                }
                nm.createNotificationChannel(ch)
            }
        }
    }
}
