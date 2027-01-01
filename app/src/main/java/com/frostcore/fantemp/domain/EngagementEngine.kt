package com.frostcore.fantemp.domain

import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

data class MazeNode(
    val id: String,
    val title: String,
    val subtitle: String,
    val chapter: Int,
    val actionRoute: String,
    val isSideBranch: Boolean = false,
    val badgeId: String? = null,
    val xpReward: Int = 20,
    val isCompleted: (UserSettings) -> Boolean
)

data class MazeChapter(
    val number: Int,
    val title: String,
    val themeId: String,
    val themeLabel: String,
    val accentHex: Long
)

data class BadgeDef(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val isSecret: Boolean = false
)

data class WeeklyHeatReport(
    val sampleCount: Int,
    val peakC: Float?,
    val avgC: Float?,
    val minC: Float?,
    val hottestHourLabel: String,
    val hotReadingsCount: Int
)

object EngagementEngine {

    val chapters: List<MazeChapter> = listOf(
        MazeChapter(1, "Chapter 1 · Circuit Core", "circuit", "Circuit Theme", 0xFF00E5FF),
        MazeChapter(2, "Chapter 2 · Cryo Pulse", "ice", "Ice Theme", 0xFF28F0B4),
        MazeChapter(3, "Chapter 3 · Cosmic Grid", "galaxy", "Galaxy Theme", 0xFF9D4DFF),
        MazeChapter(4, "Chapter 4 · Nebula Mastery", "nebula", "Nebula Theme", 0xFFFF2EA6)
    )

    val mazeNodes: List<MazeNode> = listOf(
        MazeNode(
            id = "first_check",
            title = "First Heat Check",
            subtitle = "Run Check Temperature on Home",
            chapter = 1,
            actionRoute = "temperature",
            badgeId = "first_check",
            xpReward = 25,
            isCompleted = { "first_check" in it.completedActions }
        ),
        MazeNode(
            id = "visited_battery",
            title = "Battery Pulse",
            subtitle = "Inspect real battery voltage & health",
            chapter = 1,
            actionRoute = "battery",
            xpReward = 15,
            isCompleted = { "visited_battery" in it.completedActions }
        ),
        MazeNode(
            id = "night_owl",
            title = "Night Owl",
            subtitle = "Hidden branch: check temp after 10 PM",
            chapter = 1,
            actionRoute = "temperature",
            isSideBranch = true,
            badgeId = "night_owl",
            xpReward = 25,
            isCompleted = { "night_owl" in it.completedActions || "night_owl" in it.unlockedBadges }
        ),
        MazeNode(
            id = "alert_set",
            title = "Thermal Guard",
            subtitle = "Turn on Temperature Alert in Settings",
            chapter = 2,
            actionRoute = "settings",
            xpReward = 15,
            isCompleted = { it.alertEnabled || "alert_set" in it.completedActions }
        ),
        MazeNode(
            id = "viewed_24h",
            title = "Data Nerd",
            subtitle = "Explore your 24h temperature history",
            chapter = 2,
            actionRoute = "temperature",
            badgeId = "data_nerd",
            xpReward = 25,
            isCompleted = { "viewed_24h" in it.completedActions || "data_nerd" in it.unlockedBadges }
        ),
        MazeNode(
            id = "fan_master",
            title = "Turbo Spin",
            subtitle = "Hidden branch: tap the 3D fan 7 times",
            chapter = 2,
            actionRoute = "home",
            isSideBranch = true,
            badgeId = "fan_master",
            xpReward = 25,
            isCompleted = { "fan_master" in it.completedActions || "fan_master" in it.unlockedBadges }
        ),
        MazeNode(
            id = "streak_3",
            title = "3-Day Flame",
            subtitle = "Check your phone heat 3 days in a row",
            chapter = 3,
            actionRoute = "home",
            badgeId = "streak_3",
            xpReward = 30,
            isCompleted = { it.streakCount >= 3 || "streak_3" in it.unlockedBadges }
        ),
        MazeNode(
            id = "gaming_session",
            title = "Gamer Track",
            subtitle = "Log a live Gaming Heat session",
            chapter = 3,
            actionRoute = "gaming_heat",
            badgeId = "gamer",
            xpReward = 25,
            isCompleted = { "gaming_session" in it.completedActions || "gamer" in it.unlockedBadges }
        ),
        MazeNode(
            id = "tool_explorer",
            title = "Tool Explorer",
            subtitle = "Open Battery, CPU, Storage, Apps & Security",
            chapter = 3,
            actionRoute = "tools",
            badgeId = "explorer",
            xpReward = 30,
            isCompleted = { "explorer" in it.unlockedBadges || "tool_explorer" in it.completedActions }
        ),
        MazeNode(
            id = "cool_keeper",
            title = "Cool Keeper",
            subtitle = "Hidden branch: 7 days with no Hot readings",
            chapter = 4,
            actionRoute = "temperature",
            isSideBranch = true,
            badgeId = "cool_keeper",
            xpReward = 40,
            isCompleted = { it.coolStreakDays >= 7 || "cool_keeper" in it.unlockedBadges }
        ),
        MazeNode(
            id = "streak_7",
            title = "7-Day Streak",
            subtitle = "Keep a 7-day daily heat check streak",
            chapter = 4,
            actionRoute = "home",
            badgeId = "streak_7",
            xpReward = 50,
            isCompleted = { it.streakCount >= 7 || "streak_7" in it.unlockedBadges }
        ),
        MazeNode(
            id = "device_test_1",
            title = "Run a Device Test",
            subtitle = "Check screen, touch, audio or sensors in Device Tests",
            chapter = 3,
            actionRoute = "device_tests",
            badgeId = "device_tester",
            xpReward = 20,
            isCompleted = { it.completedDeviceTests.isNotEmpty() || "device_test_1" in it.completedActions }
        ),
        MazeNode(
            id = "device_test_inspector",
            title = "Hardware Inspector",
            subtitle = "Complete 3 or more hardware checks in Device Tests",
            chapter = 4,
            actionRoute = "device_tests",
            badgeId = "hardware_inspector",
            xpReward = 35,
            isCompleted = { it.completedDeviceTests.size >= 3 || "device_test_inspector" in it.completedActions }
        )
    )

    val badges: List<BadgeDef> = listOf(
        BadgeDef("first_check", "First Check", "Ran your first real temperature check", "thermometer"),
        BadgeDef("streak_3", "3-Day Flame", "Checked phone heat 3 days in a row", "flame"),
        BadgeDef("streak_7", "7-Day Streak", "Checked phone heat 7 days in a row", "trophy"),
        BadgeDef("cool_keeper", "Cool Keeper", "7 days with zero Hot (>= 42°C) readings", "ice", isSecret = true),
        BadgeDef("night_owl", "Night Owl", "Checked temperature late at night", "moon", isSecret = true),
        BadgeDef("gamer", "Gamer", "Logged a live Gaming Heat session", "gamepad"),
        BadgeDef("data_nerd", "Data Nerd", "Inspected 24h temperature history", "chart"),
        BadgeDef("device_tester", "Device Tester", "Completed your first real hardware diagnostic test", "shield"),
        BadgeDef("hardware_inspector", "Hardware Inspector", "Completed 3+ real device hardware checks", "trophy"),
        BadgeDef("explorer", "Tool Explorer", "Tried every device monitor screen", "cpu"),
        BadgeDef("fan_master", "Turbo Spin", "Found the 7-tap 3D fan Easter egg", "fan", isSecret = true)
    )

    fun nextStepNode(settings: UserSettings): MazeNode? {
        return mazeNodes.firstOrNull { !it.isSideBranch && !it.isCompleted(settings) }
            ?: mazeNodes.firstOrNull { !it.isCompleted(settings) }
    }

    fun completedMainCount(settings: UserSettings): Int =
        mazeNodes.count { !it.isSideBranch && it.isCompleted(settings) }

    fun totalMainCount(): Int = mazeNodes.count { !it.isSideBranch }

    fun isChapterUnlocked(chapterNumber: Int, settings: UserSettings): Boolean {
        if (chapterNumber <= 1) return true
        val prevMainNodes = mazeNodes.filter { !it.isSideBranch && it.chapter == chapterNumber - 1 }
        return prevMainNodes.all { it.isCompleted(settings) }
    }

    fun computeWeeklyReport(samples: List<TempSampleEntity>): WeeklyHeatReport {
        val cutoff = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
        val recent = samples.filter { it.timestampMs >= cutoff }
        if (recent.isEmpty()) {
            return WeeklyHeatReport(0, null, null, null, "Not enough data yet", 0)
        }
        val peak = recent.maxOf { it.batteryTempC }
        val min = recent.minOf { it.batteryTempC }
        val avg = recent.map { it.batteryTempC }.average().toFloat()
        val hotCount = recent.count { it.batteryTempC >= 42f }

        val byHour = recent.groupBy {
            Instant.ofEpochMilli(it.timestampMs).atZone(ZoneId.systemDefault()).hour
        }
        val hottestHour = byHour.maxByOrNull { (_, list) -> list.map { it.batteryTempC }.average() }?.key ?: 14
        val hourLabel = when {
            hottestHour == 0 -> "12:00 AM"
            hottestHour < 12 -> "$hottestHour:00 AM"
            hottestHour == 12 -> "12:00 PM"
            else -> "${hottestHour - 12}:00 PM"
        }
        return WeeklyHeatReport(
            sampleCount = recent.size,
            peakC = peak,
            avgC = avg,
            minC = min,
            hottestHourLabel = hourLabel,
            hotReadingsCount = hotCount
        )
    }

    fun formatCompactTemp(tempC: Float?, useFahrenheit: Boolean): String {
        if (tempC == null) return "--"
        return if (useFahrenheit) {
            String.format(Locale.US, "%.1f°F", tempC * 9f / 5f + 32f)
        } else {
            String.format(Locale.US, "%.1f°C", tempC)
        }
    }
}
