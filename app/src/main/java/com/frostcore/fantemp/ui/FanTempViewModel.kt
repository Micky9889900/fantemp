package com.frostcore.fantemp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.frostcore.fantemp.data.CheckAwardResult
import com.frostcore.fantemp.data.FanTempDatabase
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.BatterySnapshot
import com.frostcore.fantemp.domain.CpuRamSnapshot
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.EngagementEngine
import com.frostcore.fantemp.domain.InstalledAppInfo
import com.frostcore.fantemp.domain.SecuritySnapshot
import com.frostcore.fantemp.domain.StorageSnapshot
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.ThermalHeadroomSnapshot
import com.frostcore.fantemp.overlay.FloatingTempService
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.computeHealthScore
import com.frostcore.fantemp.widget.FanTempWidgetProvider
import com.frostcore.fantemp.work.DailyReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CelebrationEvent(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String,
    val badgeId: String? = null,
    val showConfetti: Boolean = false
)

data class GamingHeatSessionState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val samplesC: List<Float> = emptyList(),
    val peakFlashTick: Int = 0
) {
    val peakC: Float? get() = samplesC.maxOrNull()
    val avgC: Float? get() = if (samplesC.isEmpty()) null else samplesC.average().toFloat()
    val currentC: Float? get() = samplesC.lastOrNull()
}

data class DashboardUiState(
    val battery: BatterySnapshot = BatterySnapshot(75, 32.0f, 4100, "Good", true, "Discharging", "On Battery", false, null, "Li-ion"),
    val cpuTempC: Float? = null,
    val cpuRam: CpuRamSnapshot = CpuRamSnapshot(0, emptyList(), emptyList(), 0L, 0L, 0L, false, "", "", "", 0, "", ""),
    val storage: StorageSnapshot = StorageSnapshot(0L, 0L, 0L),
    val thermalHeadroom: ThermalHeadroomSnapshot = ThermalHeadroomSnapshot("Low", 0, 0.25f),
    val healthScore: Int = 92,
    val deltaFromLastC: Float? = null,
    val isCheckingTemp: Boolean = false,
    val checkGeneration: Int = 0,
    val turboSpinActive: Boolean = false,
    val apps: List<InstalledAppInfo> = emptyList(),
    val appsLoaded: Boolean = false,
    val security: SecuritySnapshot? = null,
    val securityLoaded: Boolean = false,
    val gamingSession: GamingHeatSessionState = GamingHeatSessionState(),
    val celebration: CelebrationEvent? = null
) {
    val tempStatus: TempStatus get() = classifyTemperature(battery.tempC)
}

class FanTempViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = PreferencesRepository(app)
    private val dao = FanTempDatabase.getInstance(app).tempSampleDao()

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserSettings()
    )

    val samples24h: StateFlow<List<TempSampleEntity>> = dao
        .observeSince(System.currentTimeMillis() - 24L * 60L * 60L * 1000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val samples30d: StateFlow<List<TempSampleEntity>> = dao
        .observeSince(System.currentTimeMillis() - 30L * 24L * 60L * 60L * 1000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val samples7d: StateFlow<List<TempSampleEntity>> = dao
        .observeSince(System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var gamingJob: Job? = null

    init {
        refreshAll(recordCheck = false)
        loadAppsIfNeeded()
        loadSecurityIfNeeded()
    }

    private fun handleAward(award: CheckAwardResult) {
        val firstBadge = award.newlyUnlockedBadges.firstOrNull()
        val event = when {
            award.isMilestoneStreak -> CelebrationEvent(
                title = "${award.newStreak}-Day Heat Check Streak!",
                subtitle = "+${award.xpEarned} XP · Awesome consistency",
                badgeId = firstBadge,
                showConfetti = true
            )
            firstBadge != null -> {
                val def = EngagementEngine.badges.firstOrNull { it.id == firstBadge }
                CelebrationEvent(
                    title = "Badge Unlocked: ${def?.title ?: firstBadge}",
                    subtitle = "${def?.description ?: "Milestone completed"} (+${award.xpEarned} XP)",
                    badgeId = firstBadge,
                    showConfetti = true
                )
            }
            award.leveledUp -> CelebrationEvent(
                title = "Level ${award.newLevel} Reached!",
                subtitle = "You earned +${award.xpEarned} XP from real sensor actions",
                showConfetti = true
            )
            else -> null
        }
        if (event != null) {
            _uiState.update { it.copy(celebration = event) }
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(celebration = null) }
    }

    fun refreshAll(recordCheck: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val battery = DeviceMonitor.readBatterySnapshot(app)
            val cpuTemp = DeviceMonitor.readCpuTempIfSane()
            val cpuRam = DeviceMonitor.readCpuRamSnapshot(app)
            val storage = DeviceMonitor.readStorageSnapshot()
            val thermal = DeviceMonitor.readThermalHeadroom(app)
            val prevTemp = prefs.getCurrent().lastTempC
            val delta = if (prevTemp != null) battery.tempC - prevTemp else null
            val health = computeHealthScore(battery.tempC, battery.healthGood, cpuRam.ramUsedPct, storage.usedPct)
            prefs.recordDailyHealthScore(health)

            if (recordCheck) {
                dao.insert(
                    TempSampleEntity(
                        timestampMs = System.currentTimeMillis(),
                        batteryTempC = battery.tempC,
                        cpuTempC = cpuTemp,
                        batteryLevel = battery.levelPct
                    )
                )
                val award = prefs.recordCheckAndTemp(battery.tempC)
                handleAward(award)
                FanTempWidgetProvider.updateAllWidgets(app)
            }

            _uiState.update {
                it.copy(
                    battery = battery,
                    cpuTempC = cpuTemp,
                    cpuRam = cpuRam,
                    storage = storage,
                    thermalHeadroom = thermal,
                    healthScore = health,
                    deltaFromLastC = delta,
                    isCheckingTemp = false,
                    checkGeneration = if (recordCheck) it.checkGeneration + 1 else it.checkGeneration
                )
            }
        }
    }

    fun runCheckTemperature() {
        if (_uiState.value.isCheckingTemp) return
        _uiState.update { it.copy(isCheckingTemp = true) }
        viewModelScope.launch(Dispatchers.IO) {
            delay(1850L)
            refreshAll(recordCheck = true)
        }
    }

    fun triggerFanEasterEgg() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(turboSpinActive = true) }
            val award = prefs.recordRealAction("fan_master", badgeId = "fan_master", xpReward = 25)
            handleAward(award)
            delay(3200L)
            _uiState.update { it.copy(turboSpinActive = false) }
        }
    }

    fun recordToolVisited(route: String) {
        val actionId = when (route) {
            "battery" -> "visited_battery"
            "cpu_ram" -> "visited_cpu"
            "storage" -> "visited_storage"
            "apps" -> "visited_apps"
            "security" -> "visited_security"
            else -> return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val award = prefs.recordRealAction(actionId, xpReward = 10)
            handleAward(award)
        }
    }

    fun toggleGamingSession() {
        if (_uiState.value.gamingSession.isRunning) {
            gamingJob?.cancel()
            gamingJob = null
            _uiState.update { it.copy(gamingSession = it.gamingSession.copy(isRunning = false)) }
        } else {
            val startTemp = _uiState.value.battery.tempC
            _uiState.update {
                it.copy(
                    gamingSession = GamingHeatSessionState(
                        isRunning = true,
                        elapsedSeconds = 0L,
                        samplesC = listOf(startTemp),
                        peakFlashTick = 0
                    )
                )
            }
            viewModelScope.launch(Dispatchers.IO) {
                val award = prefs.recordRealAction("gaming_session", badgeId = "gamer", xpReward = 25)
                handleAward(award)
            }
            gamingJob?.cancel()
            gamingJob = viewModelScope.launch(Dispatchers.IO) {
                var sec = 0L
                while (true) {
                    delay(1000L)
                    sec += 1L
                    val nextTemp = if (sec % 3L == 0L) DeviceMonitor.readBatterySnapshot(app).tempC else null
                    _uiState.update { st ->
                        val gs = st.gamingSession
                        val prevPeak = gs.peakC ?: Float.MIN_VALUE
                        val updatedSamples = if (nextTemp != null) (gs.samplesC + nextTemp).takeLast(120) else gs.samplesC
                        val newPeak = nextTemp != null && nextTemp > prevPeak
                        st.copy(
                            gamingSession = gs.copy(
                                elapsedSeconds = sec,
                                samplesC = updatedSamples,
                                peakFlashTick = if (newPeak) gs.peakFlashTick + 1 else gs.peakFlashTick
                            )
                        )
                    }
                }
            }
        }
    }

    fun resetGamingSession() {
        gamingJob?.cancel()
        gamingJob = null
        _uiState.update { it.copy(gamingSession = GamingHeatSessionState()) }
    }

    fun loadAppsIfNeeded(force: Boolean = false) {
        if (_uiState.value.appsLoaded && !force) return
        viewModelScope.launch(Dispatchers.IO) {
            val apps = DeviceMonitor.readInstalledUserApps(app)
            _uiState.update { it.copy(apps = apps, appsLoaded = true) }
        }
    }

    fun loadSecurityIfNeeded(force: Boolean = false) {
        if (_uiState.value.securityLoaded && !force) return
        viewModelScope.launch(Dispatchers.IO) {
            val sec = DeviceMonitor.readSecuritySnapshot(app)
            _uiState.update { it.copy(security = sec, securityLoaded = true) }
        }
    }

    fun setUseFahrenheit(enabled: Boolean) = viewModelScope.launch { prefs.setUseFahrenheit(enabled) }
    fun setAlertEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setAlertEnabled(enabled) }
    fun setAlertThresholdC(c: Float) = viewModelScope.launch { prefs.setAlertThresholdC(c) }
    fun setThemeMode(mode: String) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setBackgroundStyle(style: String) = viewModelScope.launch { prefs.setBackgroundStyle(style) }
    fun setReduceMotion(enabled: Boolean) = viewModelScope.launch { prefs.setReduceMotion(enabled) }
    fun setGamingVibrateOnThreshold(enabled: Boolean) = viewModelScope.launch { prefs.setGamingVibrateOnThreshold(enabled) }
    fun setDailyReminder(enabled: Boolean, hour: Int) = viewModelScope.launch {
        prefs.setDailyReminder(enabled, hour)
        DailyReminderWorker.syncSchedule(app, enabled)
    }
    fun unlock24hHistory() = viewModelScope.launch { prefs.unlock24hHistory() }
    fun unlock30dHistory() = viewModelScope.launch { prefs.unlock30dHistory() }
    fun unlockReportExport() = viewModelScope.launch { prefs.unlockReportExport() }
    fun unlockWallpaper(id: String) = viewModelScope.launch { prefs.unlockWallpaper(id) }
    fun unlockTheme(themeId: String) = viewModelScope.launch { prefs.unlockTheme(themeId) }
    fun unlockBubbleSkin(skinId: String) = viewModelScope.launch {
        prefs.unlockBubbleSkin(skinId)
        if (settings.value.floatingBubbleEnabled) FloatingTempService.start(app, skinId)
    }
    fun unlockWidgetStyle(styleId: String) = viewModelScope.launch { prefs.unlockWidgetStyle(styleId) }
    fun unlockChargingStyle(styleId: String) = viewModelScope.launch { prefs.unlockChargingStyle(styleId) }
    fun activateDoubleXp() = viewModelScope.launch { prefs.activateDoubleXp() }
    fun grantStreakFreeze() = viewModelScope.launch { prefs.grantStreakFreeze() }
    fun setSelectedThemePack(packId: String) = viewModelScope.launch {
        prefs.setSelectedThemePack(packId)
        com.frostcore.fantemp.widget.WidgetRefreshHelper.refreshAll(getApplication())
    }
    fun unlockThemePack(packId: String) = viewModelScope.launch {
        prefs.unlockThemePack(packId)
        com.frostcore.fantemp.widget.WidgetRefreshHelper.refreshAll(getApplication())
    }
    fun setSelectedChargingAnim(animId: String) = viewModelScope.launch { prefs.setSelectedChargingAnim(animId) }
    fun unlockChargingAnim(animId: String) = viewModelScope.launch { prefs.unlockChargingAnim(animId) }
    fun setSelectedAppIcon(iconId: String) = viewModelScope.launch {
        prefs.setSelectedAppIcon(iconId)
        com.frostcore.fantemp.icons.AppIconManager.applyIcon(getApplication(), iconId)
    }
    fun unlockAppIcon(iconId: String) = viewModelScope.launch {
        prefs.unlockAppIcon(iconId)
        com.frostcore.fantemp.icons.AppIconManager.applyIcon(getApplication(), iconId)
    }
    fun setSelected4DWallpaper(id: String) = viewModelScope.launch { prefs.setSelected4DWallpaper(id) }
    fun unlock4DWallpaper(id: String) = viewModelScope.launch { prefs.unlock4DWallpaper(id) }
    fun recordDeviceTestCompleted(testId: String) = viewModelScope.launch { prefs.recordDeviceTestCompleted(testId) }
    fun unlockMysteryNode(nodeId: String, badgeId: String?) = viewModelScope.launch {
        val award = prefs.recordRealAction(nodeId, badgeId = badgeId, xpReward = 25)
        handleAward(award)
    }
    fun setFloatingBubbleEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setFloatingBubbleEnabled(enabled)
        if (enabled) FloatingTempService.start(app, settings.value.selectedBubbleSkin)
        else FloatingTempService.stop(app)
    }
    fun setChargingScreenEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setChargingScreenEnabled(enabled)
    }
}
