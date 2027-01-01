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
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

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
    val lastAlertSentMs: Long = 0L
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
            lastAlertSentMs = p[Keys.LAST_ALERT_SENT_MS] ?: 0L
        )
    }

    suspend fun getCurrent(): UserSettings = settingsFlow.first()
    suspend fun current(): UserSettings = settingsFlow.first()

    suspend fun setUseFahrenheit(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_FAHRENHEIT] = enabled }
    }

    suspend fun setAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALERT_ENABLED] = enabled }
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

    suspend fun unlock24hHistory(durationMs: Long = 24L * 60L * 60L * 1000L) {
        val until = System.currentTimeMillis() + durationMs
        context.dataStore.edit { it[Keys.UNLOCKED_24H_UNTIL] = until }
    }

    suspend fun recordCheckAndTemp(tempC: Float) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { p ->
            val prevDay = p[Keys.LAST_CHECK_DAY] ?: 0L
            val prevStreak = p[Keys.STREAK_COUNT] ?: 0
            val nextStreak = when {
                prevDay == today -> prevStreak.coerceAtLeast(1)
                prevDay == today - 1L -> prevStreak + 1
                else -> 1
            }
            p[Keys.LAST_CHECK_DAY] = today
            p[Keys.STREAK_COUNT] = nextStreak
            p[Keys.LAST_TEMP_C] = tempC
        }
    }

    suspend fun setLastAlertSentMs(nowMs: Long) = markAlertSent(nowMs)
    suspend fun markAlertSent(nowMs: Long) {
        context.dataStore.edit { it[Keys.LAST_ALERT_SENT_MS] = nowMs }
    }
}
