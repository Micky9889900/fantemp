package com.frostcore.fantemp.domain

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class TempStatus(val label: String) {
    NORMAL("Normal"),
    WARM("Warm"),
    HOT("Hot")
}

data class BatterySnapshot(
    val levelPct: Int,
    val tempC: Float,
    val voltageMv: Int,
    val healthLabel: String,
    val healthGood: Boolean,
    val statusLabel: String,
    val pluggedLabel: String,
    val isCharging: Boolean,
    val chargeTimeRemainingMs: Long?,
    val technology: String
) {
    val tempStatus: TempStatus get() = classifyTemperature(tempC)
}

data class CpuCoreFreq(
    val coreIndex: Int,
    val currentKhz: Long?,
    val maxKhz: Long?
)

data class CpuRamSnapshot(
    val coreCount: Int,
    val cores: List<CpuCoreFreq>,
    val abis: List<String>,
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val usedRamBytes: Long,
    val lowMemory: Boolean,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val hardware: String,
    val board: String
) {
    val ramUsedPct: Int
        get() = if (totalRamBytes > 0) ((usedRamBytes.toDouble() / totalRamBytes) * 100.0).roundToInt().coerceIn(0, 100) else 0
}

data class ThermalHeadroomSnapshot(
    val riskLabel: String,
    val statusCode: Int,
    val headroom: Float?
)

data class StorageSnapshot(
    val totalBytes: Long,
    val freeBytes: Long,
    val usedBytes: Long
) {
    val usedPct: Int
        get() = if (totalBytes > 0) ((usedBytes.toDouble() / totalBytes) * 100.0).roundToInt().coerceIn(0, 100) else 0
}

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val versionName: String,
    val apkSizeBytes: Long?,
    val isSystemApp: Boolean
)

data class SecurityAppItem(
    val label: String,
    val packageName: String,
    val sensitivePermissions: List<String>
)

data class SecuritySnapshot(
    val canInstallUnknownSources: Boolean?,
    val sensitiveApps: List<SecurityAppItem>,
    val scannedCount: Int
)

fun classifyTemperature(tempC: Float): TempStatus = when {
    tempC >= 42.0f -> TempStatus.HOT
    tempC >= 36.0f -> TempStatus.WARM
    else -> TempStatus.NORMAL
}

fun cToF(c: Float): Float = c * 9f / 5f + 32f

fun formatTemp(tempC: Float, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) cToF(tempC) else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return String.format(Locale.US, "%.1f%s", value, unit)
}

fun formatTempWhole(tempC: Float, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) cToF(tempC) else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return String.format(Locale.US, "%d%s", value.roundToInt(), unit)
}

fun formatTempDelta(deltaC: Float, useFahrenheit: Boolean): String? {
    val shown = if (useFahrenheit) deltaC * 9f / 5f else deltaC
    if (abs(shown) < 0.1f) return null
    val arrow = if (shown > 0f) "↑" else "↓"
    val unit = if (useFahrenheit) "°F" else "°C"
    return String.format(Locale.US, "%s %.1f%s", arrow, abs(shown), unit)
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.1f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.0f MB", mb)
        kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}

fun formatFreqKhz(khz: Long?): String {
    if (khz == null || khz <= 0L) return "Restricted"
    val ghz = khz / 1_000_000.0
    return if (ghz >= 1.0) String.format(Locale.US, "%.2f GHz", ghz)
    else String.format(Locale.US, "%d MHz", khz / 1000L)
}

fun computeHealthScore(
    tempC: Float,
    batteryHealthGood: Boolean,
    ramUsedPct: Int,
    storageUsedPct: Int
): Int {
    var score = 100
    score -= when {
        tempC >= 45f -> 35
        tempC >= 42f -> 24
        tempC >= 39f -> 12
        tempC >= 36f -> 5
        else -> 0
    }
    if (!batteryHealthGood) score -= 15
    if (ramUsedPct >= 90) score -= 15 else if (ramUsedPct >= 80) score -= 8
    if (storageUsedPct >= 92) score -= 15 else if (storageUsedPct >= 85) score -= 7
    return score.coerceIn(15, 100)
}

object DeviceMonitor {
    fun readBatterySnapshot(context: Context): BatterySnapshot {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 0
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300
        val tempC = rawTemp / 10f
        val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val healthCode = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }
        val statusCode = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val statusLabel = when (statusCode) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val pluggedLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "On Battery"
        }
        val isCharging = statusCode == BatteryManager.BATTERY_STATUS_CHARGING || plugged != 0
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "Li-ion" } ?: "Li-ion"

        val chargeTimeRemainingMs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isCharging) {
            runCatching {
                val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                val ms = bm?.computeChargeTimeRemaining() ?: -1L
                if (ms > 0L) ms else null
            }.getOrNull()
        } else null

        return BatterySnapshot(
            levelPct = pct,
            tempC = tempC,
            voltageMv = voltageMv,
            healthLabel = healthLabel,
            healthGood = healthCode == BatteryManager.BATTERY_HEALTH_GOOD || healthCode == BatteryManager.BATTERY_HEALTH_UNKNOWN,
            statusLabel = statusLabel,
            pluggedLabel = pluggedLabel,
            isCharging = isCharging,
            chargeTimeRemainingMs = chargeTimeRemainingMs,
            technology = tech
        )
    }

    /**
     * Reads CPU temperature from /sys/class/thermal only when readable and sane (15°C..95°C).
     * Returns null when Android SELinux restricts thermal sysfs access.
     */
    fun readCpuTempIfSane(): Float? {
        val thermalDir = File("/sys/class/thermal")
        if (!thermalDir.exists() || !thermalDir.canRead()) return null
        val zones = thermalDir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: return null
        val candidates = mutableListOf<Pair<Int, Float>>()
        for (zone in zones) {
            val typeStr = runCatching { File(zone, "type").readText().trim().lowercase(Locale.US) }.getOrNull().orEmpty()
            val rawStr = runCatching { File(zone, "temp").readText().trim() }.getOrNull() ?: continue
            val raw = rawStr.toFloatOrNull() ?: continue
            val c = when {
                raw > 1000f -> raw / 1000f
                raw > 200f -> raw / 10f
                else -> raw
            }
            if (c !in 15.0f..95.0f) continue
            val priority = when {
                typeStr.contains("cpu") || typeStr.contains("soc") || typeStr.contains("ap") -> 0
                typeStr.contains("tsens") || typeStr.contains("core") -> 1
                typeStr.contains("batt") -> 3
                else -> 2
            }
            if (priority < 3) candidates.add(priority to c)
        }
        return candidates.minByOrNull { it.first }?.second
    }

    fun readCpuRamSnapshot(context: Context): CpuRamSnapshot {
        val coreCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val cores = (0 until coreCount).map { idx ->
            val cur = readLongFile("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq")
            val max = readLongFile("/sys/devices/system/cpu/cpu$idx/cpufreq/cpuinfo_max_freq")
            CpuCoreFreq(coreIndex = idx, currentKhz = cur, maxKhz = max)
        }
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val total = memInfo.totalMem.coerceAtLeast(0L)
        val avail = memInfo.availMem.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)
        return CpuRamSnapshot(
            coreCount = coreCount,
            cores = cores,
            abis = Build.SUPPORTED_ABIS.toList(),
            totalRamBytes = total,
            availableRamBytes = avail,
            usedRamBytes = used,
            lowMemory = memInfo.lowMemory,
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            hardware = Build.HARDWARE,
            board = Build.BOARD
        )
    }

    fun readThermalHeadroom(context: Context): ThermalHeadroomSnapshot {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return ThermalHeadroomSnapshot("Unavailable", -1, null)
        val statusCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { pm.currentThermalStatus }.getOrDefault(-1)
        } else -1
        val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val v = pm.getThermalHeadroom(10)
                if (v.isNaN() || v < 0f) null else v
            }.getOrNull()
        } else null
        val label = when {
            statusCode >= PowerManager.THERMAL_STATUS_SEVERE || (headroom != null && headroom >= 0.95f) -> "High"
            statusCode == PowerManager.THERMAL_STATUS_MODERATE || (headroom != null && headroom >= 0.78f) -> "Elevated"
            statusCode == PowerManager.THERMAL_STATUS_LIGHT || (headroom != null && headroom >= 0.55f) -> "Moderate"
            statusCode == PowerManager.THERMAL_STATUS_NONE || headroom != null -> "Low"
            else -> "Unavailable"
        }
        return ThermalHeadroomSnapshot(label, statusCode, headroom)
    }

    fun readStorageSnapshot(): StorageSnapshot {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes.coerceAtLeast(0L)
        val free = stat.availableBytes.coerceAtLeast(0L)
        val used = (total - free).coerceAtLeast(0L)
        return StorageSnapshot(totalBytes = total, freeBytes = free, usedBytes = used)
    }

    fun readInstalledUserApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        val seen = HashSet<String>()
        val list = mutableListOf<InstalledAppInfo>()
        for (ri in resolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val appInfo = ri.activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
            val version = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).versionName
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0).versionName
                }
            }.getOrNull().orEmpty().ifBlank { "—" }
            val apkSize = runCatching {
                val src = appInfo.sourceDir
                if (!src.isNullOrBlank()) File(src).length().takeIf { it > 0L } else null
            }.getOrNull()
            list.add(
                InstalledAppInfo(
                    label = label,
                    packageName = pkg,
                    versionName = version,
                    apkSizeBytes = apkSize,
                    isSystemApp = isSystem
                )
            )
        }
        return list.sortedWith(compareBy<InstalledAppInfo> { it.isSystemApp }.thenBy { it.label.lowercase(Locale.US) })
    }

    fun readSecuritySnapshot(context: Context): SecuritySnapshot {
        val pm = context.packageManager
        val canInstallUnknown = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { pm.canRequestPackageInstalls() }.getOrNull()
        } else null

        val sensitiveMap = mapOf(
            Manifest.permission.CAMERA to "Camera",
            Manifest.permission.RECORD_AUDIO to "Microphone",
            Manifest.permission.ACCESS_FINE_LOCATION to "Precise Location",
            Manifest.permission.READ_CONTACTS to "Contacts",
            Manifest.permission.READ_SMS to "SMS",
            Manifest.permission.SYSTEM_ALERT_WINDOW to "Draw Over Apps"
        )

        val apps = readInstalledUserApps(context)
        val flagged = mutableListOf<SecurityAppItem>()
        for (app in apps) {
            val pkgInfo = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(app.packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
                }
            }.getOrNull() ?: continue
            val req = pkgInfo.requestedPermissions ?: continue
            val flags = pkgInfo.requestedPermissionsFlags
            val grantedSensitive = mutableListOf<String>()
            for (i in req.indices) {
                val friendly = sensitiveMap[req[i]] ?: continue
                val granted = flags != null && i < flags.size &&
                    (flags[i] and android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                if (granted) grantedSensitive.add(friendly)
            }
            if (grantedSensitive.isNotEmpty()) {
                flagged.add(SecurityAppItem(app.label, app.packageName, grantedSensitive.distinct()))
            }
        }
        return SecuritySnapshot(
            canInstallUnknownSources = canInstallUnknown,
            sensitiveApps = flagged.sortedByDescending { it.sensitivePermissions.size },
            scannedCount = apps.size
        )
    }

    private fun readLongFile(path: String): Long? =
        runCatching { File(path).readText().trim().toLongOrNull() }.getOrNull()
}
