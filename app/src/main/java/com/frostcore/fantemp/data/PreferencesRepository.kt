package com.frostcore.fantemp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fantemp_prefs")

data class UserSettings(
    val useFahrenheit: Boolean = false,
    val alertEnabled: Boolean = false,
    val alertThresholdC: Float = 42f,
    val themeMode: String = "neon_dark",
    val backgroundStyle: String = "auto",
    val reduceMotion: Boolean = false,
    val gamingVibrateOnThreshold: Boolean = true,
    val streakCount: Int = 1,
    val lastCheckEpochDay: Long = 0L,
    val unlocked24hUntilMs: Long = 0L,
    val lastTempC: Float? = null,
    val lastAlertSentMs: Long = 0L,
    val xp: Int = 0,
    val completedActions: Set<String> = emptySet(),
    val unlockedBadges: Set<String> = emptySet(),
    val yesterdayHealthScore: Int? = null,
    val todayHealthScore: Int? = null,
    val lastHealthScoreDay: Long = 0L,
    val lastHotReadingDay: Long = 0L,
    val coolStreakDays: Int = 0,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderHour: Int = 20,
    val lastReminderEpochDay: Long = 0L
) {
    val level: Int get() = 1 + (xp / 100)
    val levelProgress: Float get() = (xp % 100) / 100f
    val xpToNextLevel: Int get() = 100 - (xp % 100)
}

data class CheckAwardResult(
    val newStreak: Int,
    val isMilestoneStreak: Boolean,
    val leveledUp: Boolean,
    val newLevel: Int,
    val newlyUnlockedBadges: List<String>,
    val xpEarned: Int
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
        val ALERT_ENABLED = booleanPreferencesKey("alert_enabled")
        val ALERT_THRESHOLD_C = floatPreferencesKey("alert_threshold_c")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BACKGROUND_STYLE = stringPreferencesKey("background_style")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val GAMING_VIBRATE = booleanPreferencesKey("gaming_vibrate_threshold")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_CHECK_DAY = longPreferencesKey("last_check_day")
        val UNLOCKED_24H_UNTIL = longPreferencesKey("unlocked_24h_until")
        val LAST_TEMP_C = floatPreferencesKey("last_temp_c")
        val LAST_ALERT_SENT_MS = longPreferencesKey("last_alert_sent_ms")
        val XP = intPreferencesKey("engagement_xp")
        val COMPLETED_ACTIONS = stringSetPreferencesKey("completed_actions")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val YESTERDAY_HEALTH = intPreferencesKey("yesterday_health_score")
        val TODAY_HEALTH = intPreferencesKey("today_health_score")
        val LAST_HEALTH_DAY = longPreferencesKey("last_health_day")
        val LAST_HOT_DAY = longPreferencesKey("last_hot_day")
        val COOL_STREAK_DAYS = intPreferencesKey("cool_streak_days")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val LAST_REMINDER_DAY = longPreferencesKey("last_reminder_day")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            useFahrenheit = p[Keys.USE_FAHRENHEIT] ?: false,
            alertEnabled = p[Keys.ALERT_ENABLED] ?: false,
            alertThresholdC = p[Keys.ALERT_THRESHOLD_C] ?: 42f,
            themeMode = p[Keys.THEME_MODE] ?: "neon_dark",
            backgroundStyle = p[Keys.BACKGROUND_STYLE] ?: "auto",
            reduceMotion = p[Keys.REDUCE_MOTION] ?: false,
            gamingVibrateOnThreshold = p[Keys.GAMING_VIBRATE] ?: true,
            streakCount = p[Keys.STREAK_COUNT] ?: 1,
            lastCheckEpochDay = p[Keys.LAST_CHECK_DAY] ?: 0L,
            unlocked24hUntilMs = p[Keys.UNLOCKED_24H_UNTIL] ?: 0L,
            lastTempC = p[Keys.LAST_TEMP_C],
            lastAlertSentMs = p[Keys.LAST_ALERT_SENT_MS] ?: 0L,
            xp = p[Keys.XP] ?: 0,
            completedActions = p[Keys.COMPLETED_ACTIONS] ?: emptySet(),
            unlockedBadges = p[Keys.UNLOCKED_BADGES] ?: emptySet(),
            yesterdayHealthScore = p[Keys.YESTERDAY_HEALTH],
            todayHealthScore = p[Keys.TODAY_HEALTH],
            lastHealthScoreDay = p[Keys.LAST_HEALTH_DAY] ?: 0L,
            lastHotReadingDay = p[Keys.LAST_HOT_DAY] ?: 0L,
            coolStreakDays = p[Keys.COOL_STREAK_DAYS] ?: 0,
            dailyReminderEnabled = p[Keys.DAILY_REMINDER_ENABLED] ?: false,
            dailyReminderHour = p[Keys.DAILY_REMINDER_HOUR] ?: 20,
            lastReminderEpochDay = p[Keys.LAST_REMINDER_DAY] ?: 0L
        )
    }

    suspend fun getCurrent(): UserSettings = settingsFlow.first()
    suspend fun current(): UserSettings = settingsFlow.first()

    suspend fun setUseFahrenheit(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_FAHRENHEIT] = enabled }
    }

    suspend fun setAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.ALERT_ENABLED] = enabled
            if (enabled) {
                val actions = (p[Keys.COMPLETED_ACTIONS] ?: emptySet()).toMutableSet()
                if (actions.add("alert_set")) {
                    p[Keys.COMPLETED_ACTIONS] = actions
                    p[Keys.XP] = (p[Keys.XP] ?: 0) + 15
                }
            }
        }
    }

    suspend fun setAlertThresholdC(thresholdC: Float) {
        context.dataStore.edit { it[Keys.ALERT_THRESHOLD_C] = thresholdC.coerceIn(35f, 50f) }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setBackgroundStyle(style: String) {
        context.dataStore.edit { it[Keys.BACKGROUND_STYLE] = style }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun setGamingVibrateOnThreshold(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GAMING_VIBRATE] = enabled }
    }

    suspend fun setDailyReminder(enabled: Boolean, hour: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_REMINDER_ENABLED] = enabled
            it[Keys.DAILY_REMINDER_HOUR] = hour.coerceIn(7, 22)
        }
    }

    suspend fun markReminderSentToday() {
        context.dataStore.edit { it[Keys.LAST_REMINDER_DAY] = LocalDate.now().toEpochDay() }
    }

    suspend fun recordDailyHealthScore(score: Int) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { p ->
            val lastDay = p[Keys.LAST_HEALTH_DAY] ?: 0L
            val prevToday = p[Keys.TODAY_HEALTH]
            if (lastDay == 0L) {
                p[Keys.TODAY_HEALTH] = score
                p[Keys.LAST_HEALTH_DAY] = today
            } else if (lastDay < today) {
                if (prevToday != null) p[Keys.YESTERDAY_HEALTH] = prevToday
                p[Keys.TODAY_HEALTH] = score
                p[Keys.LAST_HEALTH_DAY] = today
            } else {
                p[Keys.TODAY_HEALTH] = score
            }
        }
    }

    suspend fun unlock24hHistory(durationMs: Long = 24L * 60L * 60L * 1000L) {
        val until = System.currentTimeMillis() + durationMs
        context.dataStore.edit { it[Keys.UNLOCKED_24H_UNTIL] = until }
        recordRealAction("viewed_24h", badgeId = "data_nerd", xpReward = 20)
    }

    suspend fun recordRealAction(
        actionId: String,
        badgeId: String? = null,
        xpReward: Int = 10
    ): CheckAwardResult {
        var leveledUp = false
        var newLevel = 1
        val unlockedNow = mutableListOf<String>()
        var earned = 0
        var streak = 1
        context.dataStore.edit { p ->
            val oldXp = p[Keys.XP] ?: 0
            val oldLevel = 1 + (oldXp / 100)
            streak = p[Keys.STREAK_COUNT] ?: 1
            val actions = (p[Keys.COMPLETED_ACTIONS] ?: emptySet()).toMutableSet()
            val badges = (p[Keys.UNLOCKED_BADGES] ?: emptySet()).toMutableSet()
            if (actions.add(actionId)) {
                earned += xpReward
                p[Keys.COMPLETED_ACTIONS] = actions
            }
            if (badgeId != null && badges.add(badgeId)) {
                unlockedNow.add(badgeId)
                earned += 25
                p[Keys.UNLOCKED_BADGES] = badges
            }
            val allTools = setOf("visited_battery", "visited_cpu", "visited_storage", "visited_apps", "visited_security")
            if (actions.containsAll(allTools) && badges.add("explorer")) {
                actions.add("tool_explorer")
                p[Keys.COMPLETED_ACTIONS] = actions
                unlockedNow.add("explorer")
                earned += 30
                p[Keys.UNLOCKED_BADGES] = badges
            }
            val nextXp = oldXp + earned
            p[Keys.XP] = nextXp
            newLevel = 1 + (nextXp / 100)
            leveledUp = newLevel > oldLevel
        }
        return CheckAwardResult(streak, false, leveledUp, newLevel, unlockedNow, earned)
    }

    suspend fun recordCheckAndTemp(tempC: Float): CheckAwardResult {
        val today = LocalDate.now().toEpochDay()
        val hour = LocalTime.now().hour
        var nextStreak = 1
        var isMilestone = false
        var leveledUp = false
        var newLevel = 1
        val unlockedNow = mutableListOf<String>()
        var earned = 0

        context.dataStore.edit { p ->
            val prevDay = p[Keys.LAST_CHECK_DAY] ?: 0L
            val prevStreak = p[Keys.STREAK_COUNT] ?: 0
            val isNewDay = prevDay != today
            nextStreak = when {
                prevDay == today -> prevStreak.coerceAtLeast(1)
                prevDay == today - 1L -> prevStreak + 1
                else -> 1
            }
            isMilestone = isNewDay && nextStreak in setOf(3, 7, 14, 30)

            val oldXp = p[Keys.XP] ?: 0
            val oldLevel = 1 + (oldXp / 100)
            val actions = (p[Keys.COMPLETED_ACTIONS] ?: emptySet()).toMutableSet()
            val badges = (p[Keys.UNLOCKED_BADGES] ?: emptySet()).toMutableSet()

            earned += 15
            if (isNewDay) earned += 20

            if (actions.add("first_check")) {
                if (badges.add("first_check")) {
                    unlockedNow.add("first_check")
                    earned += 25
                }
            }
            if (hour >= 22 || hour < 5) {
                actions.add("night_owl")
                if (badges.add("night_owl")) {
                    unlockedNow.add("night_owl")
                    earned += 25
                }
            }
            if (nextStreak >= 3) {
                actions.add("streak_3")
                if (badges.add("streak_3")) {
                    unlockedNow.add("streak_3")
                    earned += 30
                }
            }
            if (nextStreak >= 7) {
                actions.add("streak_7")
                if (badges.add("streak_7")) {
                    unlockedNow.add("streak_7")
                    earned += 50
                }
            }

            val prevCool = p[Keys.COOL_STREAK_DAYS] ?: 0
            val nextCool = if (tempC >= 42f) {
                p[Keys.LAST_HOT_DAY] = today
                0
            } else if (isNewDay) {
                prevCool + 1
            } else {
                prevCool.coerceAtLeast(1)
            }
            p[Keys.COOL_STREAK_DAYS] = nextCool
            if (nextCool >= 7) {
                actions.add("cool_keeper")
                if (badges.add("cool_keeper")) {
                    unlockedNow.add("cool_keeper")
                    earned += 40
                }
            }

            p[Keys.LAST_CHECK_DAY] = today
            p[Keys.STREAK_COUNT] = nextStreak
            p[Keys.LAST_TEMP_C] = tempC
            p[Keys.COMPLETED_ACTIONS] = actions
            p[Keys.UNLOCKED_BADGES] = badges
            val nextXp = oldXp + earned
            p[Keys.XP] = nextXp
            newLevel = 1 + (nextXp / 100)
            leveledUp = newLevel > oldLevel
        }
        return CheckAwardResult(nextStreak, isMilestone, leveledUp, newLevel, unlockedNow, earned)
    }

    suspend fun setLastAlertSentMs(nowMs: Long) = markAlertSent(nowMs)
    suspend fun markAlertSent(nowMs: Long) {
        context.dataStore.edit { it[Keys.LAST_ALERT_SENT_MS] = nowMs }
    }
}
