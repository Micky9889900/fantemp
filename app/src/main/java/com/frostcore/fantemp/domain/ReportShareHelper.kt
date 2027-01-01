package com.frostcore.fantemp.domain

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ReportShareHelper {

    fun shareWeeklyReportImage(
        context: Context,
        report: WeeklyHeatReport,
        healthScore: Int,
        streakDays: Int,
        level: Int,
        useFahrenheit: Boolean
    ) {
        val w = 1080
        val h = 1080
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF060A1D.toInt(), 0xFF101842.toInt(), 0xFF1E0D3D.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val cardRect = RectF(64f, 64f, w - 64f, h - 64f)
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0D1536.toInt() }
        c.drawRoundRect(cardRect, 48f, 48f, cardFill)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                64f, 64f, w - 64f, h - 64f,
                intArrayOf(0xFF00E5FF.toInt(), 0xFF9D4DFF.toInt(), 0xFFFF2EA6.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(cardRect, 48f, 48f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9CB4E0.toInt()
            textSize = 34f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00E5FF.toInt()
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pinkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF49B8.toInt()
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF28F0B4.toInt()
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        c.drawText("FanTemp Weekly Heat Report", 116f, 185f, titlePaint)
        c.drawText("Real sensor readings · Level $level · $streakDays-day streak", 116f, 248f, subPaint)

        fun drawStat(x: Float, y: Float, label: String, value: String, valuePaint: Paint) {
            val r = RectF(x, y, x + 404f, y + 230f)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88141F4A.toInt() }
            c.drawRoundRect(r, 32f, 32f, fill)
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = 0x5500E5FF
            }
            c.drawRoundRect(r, 32f, 32f, stroke)
            c.drawText(label, x + 36f, y + 78f, subPaint)
            c.drawText(value, x + 36f, y + 168f, valuePaint)
        }

        drawStat(116f, 320f, "Weekly Peak", EngagementEngine.formatCompactTemp(report.peakC, useFahrenheit), pinkPaint)
        drawStat(560f, 320f, "Weekly Average", EngagementEngine.formatCompactTemp(report.avgC, useFahrenheit), accentPaint)
        drawStat(116f, 590f, "Hottest Time", report.hottestHourLabel, accentPaint)
        drawStat(560f, 590f, "Health Score", "$healthScore / 100", greenPaint)

        c.drawText("FrostCore Labs · FanTemp Phone Temperature", 116f, 945f, subPaint)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "fantemp_weekly_report.png")
        FileOutputStream(file).use { fos ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "My FanTemp Weekly Heat Report (Health Score $healthScore/100)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Weekly Heat Report"))
    }
}
