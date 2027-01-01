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
    val lastReminderEpochDay: Long = 0L,
    // v1.1.0 Wallpapers, Overlay, Charging Screen & 9 Opt-In Rewarded Placements
    val unlockedWallpapers: Set<String> = emptySet(),
    val unlockedThemes: Set<String> = setOf("circuit"),
    val unlockedBubbleSkins: Set<String> = setOf("neon_cyan"),
    val selectedBubbleSkin: String = "neon_cyan",
    val unlockedWidgetStyles: Set<String> = setOf("classic_neon"),
    val selectedWidgetStyle: String = "classic_neon",
    val unlockedChargingStyles: Set<String> = setOf("neon_fan"),
    val selectedChargingStyle: String = "neon_fan",
    val doubleXpUntilMs: Long = 0L,
    val unlocked30dUntilMs: Long = 0L,
    val unlockedExportUntilMs: Long = 0L,
    val streakFreezeCount: Int = 0,
    val floatingBubbleEnabled: Boolean = false,
    val chargingScreenEnabled: Boolean = false,
    // v1.2.0 Theme Store, Charging Animations, Alternate Icons, 4D Parallax & Device Tests
    val selectedThemePack: String = "cyber_pink",
    val unlockedThemePacks: Set<String> = setOf("cyber_pink", "ice_blue"),
    val selectedChargingAnim: String = "reactor_core",
    val unlockedChargingAnims: Set<String> = setOf("reactor_core", "fan_spin_up"),
    val selectedAppIcon: String = "default",
    val unlockedAppIcons: Set<String> = setOf("default", "matrix"),
    val selected4DWallpaper: String = "p4d_cyber_city",
    val unlocked4DWallpapers: Set<String> = setOf("p4d_cyber_city"),
    val completedDeviceTests: Set<String> = emptySet()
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
        val UNLOCKED_WALLPAPERS = stringSetPreferencesKey("unlocked_wallpapers")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val UNLOCKED_BUBBLE_SKINS = stringSetPreferencesKey("unlocked_bubble_skins")
        val SELECTED_BUBBLE_SKIN = stringPreferencesKey("selected_bubble_skin")
        val UNLOCKED_WIDGET_STYLES = stringSetPreferencesKey("unlocked_widget_styles")
        val SELECTED_WIDGET_STYLE = stringPreferencesKey("selected_widget_style")
        val UNLOCKED_CHARGING_STYLES = stringSetPreferencesKey("unlocked_charging_styles")
        val SELECTED_CHARGING_STYLE = stringPreferencesKey("selected_charging_style")
        val DOUBLE_XP_UNTIL = longPreferencesKey("double_xp_until")
        val UNLOCKED_30D_UNTIL = longPreferencesKey("unlocked_30d_until")
        val UNLOCKED_EXPORT_UNTIL = longPreferencesKey("unlocked_export_until")
        val STREAK_FREEZE_COUNT = intPreferencesKey("streak_freeze_count")
        val FLOATING_BUBBLE_ENABLED = booleanPreferencesKey("floating_bubble_enabled")
        val CHARGING_SCREEN_ENABLED = booleanPreferencesKey("charging_screen_enabled")
        val SELECTED_THEME_PACK = stringPreferencesKey("selected_theme_pack")
        val UNLOCKED_THEME_PACKS = stringSetPreferencesKey("unlocked_theme_packs")
        val SELECTED_CHARGING_ANIM = stringPreferencesKey("selected_charging_anim")
        val UNLOCKED_CHARGING_ANIMS = stringSetPreferencesKey("unlocked_charging_anims")
        val SELECTED_APP_ICON = stringPreferencesKey("selected_app_icon")
        val UNLOCKED_APP_ICONS = stringSetPreferencesKey("unlocked_app_icons")
        val SELECTED_4D_WALLPAPER = stringPreferencesKey("selected_4d_wallpaper")
        val UNLOCKED_4D_WALLPAPERS = stringSetPreferencesKey("unlocked_4d_wallpapers")
        val COMPLETED_DEVICE_TESTS = stringSetPreferencesKey("completed_device_tests")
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
            lastReminderEpochDay = p[Keys.LAST_REMINDER_DAY] ?: 0L,
            unlockedWallpapers = p[Keys.UNLOCKED_WALLPAPERS] ?: emptySet(),
            unlockedThemes = p[Keys.UNLOCKED_THEMES] ?: setOf("circuit"),
            unlockedBubbleSkins = p[Keys.UNLOCKED_BUBBLE_SKINS] ?: setOf("neon_cyan"),
            selectedBubbleSkin = p[Keys.SELECTED_BUBBLE_SKIN] ?: "neon_cyan",
            unlockedWidgetStyles = p[Keys.UNLOCKED_WIDGET_STYLES] ?: setOf("classic_neon"),
            selectedWidgetStyle = p[Keys.SELECTED_WIDGET_STYLE] ?: "classic_neon",
            unlockedChargingStyles = p[Keys.UNLOCKED_CHARGING_STYLES] ?: setOf("neon_fan"),
            selectedChargingStyle = p[Keys.SELECTED_CHARGING_STYLE] ?: "neon_fan",
            doubleXpUntilMs = p[Keys.DOUBLE_XP_UNTIL] ?: 0L,
            unlocked30dUntilMs = p[Keys.UNLOCKED_30D_UNTIL] ?: 0L,
            unlockedExportUntilMs = p[Keys.UNLOCKED_EXPORT_UNTIL] ?: 0L,
            streakFreezeCount = p[Keys.STREAK_FREEZE_COUNT] ?: 0,
            floatingBubbleEnabled = p[Keys.FLOATING_BUBBLE_ENABLED] ?: false,
            chargingScreenEnabled = p[Keys.CHARGING_SCREEN_ENABLED] ?: false,
            selectedThemePack = p[Keys.SELECTED_THEME_PACK] ?: "cyber_pink",
            unlockedThemePacks = p[Keys.UNLOCKED_THEME_PACKS] ?: setOf("cyber_pink", "ice_blue"),
            selectedChargingAnim = p[Keys.SELECTED_CHARGING_ANIM] ?: "reactor_core",
            unlockedChargingAnims = p[Keys.UNLOCKED_CHARGING_ANIMS] ?: setOf("reactor_core", "fan_spin_up"),
            selectedAppIcon = p[Keys.SELECTED_APP_ICON] ?: "default",
            unlockedAppIcons = p[Keys.UNLOCKED_APP_ICONS] ?: setOf("default", "matrix"),
            selected4DWallpaper = p[Keys.SELECTED_4D_WALLPAPER] ?: "p4d_cyber_city",
            unlocked4DWallpapers = p[Keys.UNLOCKED_4D_WALLPAPERS] ?: setOf("p4d_cyber_city"),
            completedDeviceTests = p[Keys.COMPLETED_DEVICE_TESTS] ?: emptySet()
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
            val mult = if ((p[Keys.DOUBLE_XP_UNTIL] ?: 0L) > System.currentTimeMillis()) 2 else 1
            val nextXp = oldXp + (earned * mult)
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
                prevDay > 0L && (p[Keys.STREAK_FREEZE_COUNT] ?: 0) > 0 -> {
                    p[Keys.STREAK_FREEZE_COUNT] = (p[Keys.STREAK_FREEZE_COUNT] ?: 1) - 1
                    prevStreak + 1
                }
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

    suspend fun unlockWallpaper(id: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_WALLPAPERS] ?: emptySet()).toMutableSet()
            s.add(id)
            p[Keys.UNLOCKED_WALLPAPERS] = s
        }
    }

    suspend fun unlockTheme(themeId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_THEMES] ?: setOf("circuit")).toMutableSet()
            s.add(themeId)
            p[Keys.UNLOCKED_THEMES] = s
            p[Keys.BACKGROUND_STYLE] = themeId
        }
    }

    suspend fun unlockBubbleSkin(skinId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_BUBBLE_SKINS] ?: setOf("neon_cyan")).toMutableSet()
            s.add(skinId)
            p[Keys.UNLOCKED_BUBBLE_SKINS] = s
            p[Keys.SELECTED_BUBBLE_SKIN] = skinId
        }
    }

    suspend fun setSelectedBubbleSkin(skinId: String) {
        context.dataStore.edit { it[Keys.SELECTED_BUBBLE_SKIN] = skinId }
    }

    suspend fun unlockWidgetStyle(styleId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_WIDGET_STYLES] ?: setOf("classic_neon")).toMutableSet()
            s.add(styleId)
            p[Keys.UNLOCKED_WIDGET_STYLES] = s
            p[Keys.SELECTED_WIDGET_STYLE] = styleId
        }
    }

    suspend fun unlockChargingStyle(styleId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_CHARGING_STYLES] ?: setOf("neon_fan")).toMutableSet()
            s.add(styleId)
            p[Keys.UNLOCKED_CHARGING_STYLES] = s
            p[Keys.SELECTED_CHARGING_STYLE] = styleId
        }
    }

    suspend fun activateDoubleXp(durationMs: Long = 30L * 60L * 1000L) {
        context.dataStore.edit { it[Keys.DOUBLE_XP_UNTIL] = System.currentTimeMillis() + durationMs }
    }

    suspend fun unlock30dHistory(durationMs: Long = 7L * 24L * 60L * 60L * 1000L) {
        context.dataStore.edit { it[Keys.UNLOCKED_30D_UNTIL] = System.currentTimeMillis() + durationMs }
    }

    suspend fun unlockReportExport(durationMs: Long = 24L * 60L * 60L * 1000L) {
        context.dataStore.edit { it[Keys.UNLOCKED_EXPORT_UNTIL] = System.currentTimeMillis() + durationMs }
    }

    suspend fun grantStreakFreeze() {
        context.dataStore.edit { it[Keys.STREAK_FREEZE_COUNT] = (it[Keys.STREAK_FREEZE_COUNT] ?: 0) + 1 }
    }

    suspend fun setFloatingBubbleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FLOATING_BUBBLE_ENABLED] = enabled }
    }

    suspend fun setChargingScreenEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHARGING_SCREEN_ENABLED] = enabled }
    }

    suspend fun setSelectedThemePack(packId: String) {
        context.dataStore.edit { it[Keys.SELECTED_THEME_PACK] = packId }
    }

    suspend fun unlockThemePack(packId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_THEME_PACKS] ?: setOf("cyber_pink", "ice_blue")).toMutableSet()
            s.add(packId)
            p[Keys.UNLOCKED_THEME_PACKS] = s
            p[Keys.SELECTED_THEME_PACK] = packId
        }
    }

    suspend fun setSelectedChargingAnim(animId: String) {
        context.dataStore.edit { it[Keys.SELECTED_CHARGING_ANIM] = animId }
    }

    suspend fun unlockChargingAnim(animId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_CHARGING_ANIMS] ?: setOf("reactor_core", "fan_spin_up")).toMutableSet()
            s.add(animId)
            p[Keys.UNLOCKED_CHARGING_ANIMS] = s
            p[Keys.SELECTED_CHARGING_ANIM] = animId
        }
    }

    suspend fun setSelectedAppIcon(iconId: String) {
        context.dataStore.edit { it[Keys.SELECTED_APP_ICON] = iconId }
    }

    suspend fun unlockAppIcon(iconId: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_APP_ICONS] ?: setOf("default", "matrix")).toMutableSet()
            s.add(iconId)
            p[Keys.UNLOCKED_APP_ICONS] = s
            p[Keys.SELECTED_APP_ICON] = iconId
        }
    }

    suspend fun setSelected4DWallpaper(id: String) {
        context.dataStore.edit { it[Keys.SELECTED_4D_WALLPAPER] = id }
    }

    suspend fun unlock4DWallpaper(id: String) {
        context.dataStore.edit { p ->
            val s = (p[Keys.UNLOCKED_4D_WALLPAPERS] ?: setOf("p4d_cyber_city")).toMutableSet()
            s.add(id)
            p[Keys.UNLOCKED_4D_WALLPAPERS] = s
            p[Keys.SELECTED_4D_WALLPAPER] = id
        }
    }

    suspend fun recordDeviceTestCompleted(testId: String) {
        context.dataStore.edit { p ->
            val tests = (p[Keys.COMPLETED_DEVICE_TESTS] ?: emptySet()).toMutableSet()
            val isNew = tests.add(testId)
            p[Keys.COMPLETED_DEVICE_TESTS] = tests
            val actions = (p[Keys.COMPLETED_ACTIONS] ?: emptySet()).toMutableSet()
            val badges = (p[Keys.UNLOCKED_BADGES] ?: emptySet()).toMutableSet()
            var addXp = if (isNew) 15 else 5
            if (actions.add("device_test_1")) {
                badges.add("device_tester")
                addXp += 20
            }
            if (tests.size >= 3 && actions.add("device_test_inspector")) {
                badges.add("hardware_inspector")
                addXp += 35
            }
            p[Keys.COMPLETED_ACTIONS] = actions
            p[Keys.UNLOCKED_BADGES] = badges
            val doubleActive = System.currentTimeMillis() < (p[Keys.DOUBLE_XP_UNTIL] ?: 0L)
            p[Keys.XP] = (p[Keys.XP] ?: 0) + (if (doubleActive) addXp * 2 else addXp)
        }
    }

    suspend fun setLastAlertSentMs(nowMs: Long) = markAlertSent(nowMs)
    suspend fun markAlertSent(nowMs: Long) {
        context.dataStore.edit { it[Keys.LAST_ALERT_SENT_MS] = nowMs }
    }
}
