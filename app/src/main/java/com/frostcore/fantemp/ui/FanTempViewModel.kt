package com.frostcore.fantemp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.frostcore.fantemp.data.FanTempDatabase
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.BatterySnapshot
import com.frostcore.fantemp.domain.CpuRamSnapshot
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.InstalledAppInfo
import com.frostcore.fantemp.domain.SecuritySnapshot
import com.frostcore.fantemp.domain.StorageSnapshot
import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.computeHealthScore
import com.frostcore.fantemp.widget.FanTempWidgetProvider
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
    val healthScore: Int = 92,
    val deltaFromLastC: Float? = null,
    val isCheckingTemp: Boolean = false,
    val checkGeneration: Int = 0,
    val apps: List<InstalledAppInfo> = emptyList(),
    val appsLoaded: Boolean = false,
    val security: SecuritySnapshot? = null,
    val securityLoaded: Boolean = false,
    val gamingSession: GamingHeatSessionState = GamingHeatSessionState()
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

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var gamingJob: Job? = null

    init {
        refreshAll(recordCheck = false)
    }

    fun refreshAll(recordCheck: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val battery = DeviceMonitor.readBatterySnapshot(app)
            val cpuTemp = DeviceMonitor.readCpuTempIfSane()
            val cpuRam = DeviceMonitor.readCpuRamSnapshot(app)
            val storage = DeviceMonitor.readStorageSnapshot()
            val prevTemp = prefs.getCurrent().lastTempC
            val delta = if (prevTemp != null) battery.tempC - prevTemp else null
            val health = computeHealthScore(battery.tempC, battery.healthGood, cpuRam.ramUsedPct, storage.usedPct)

            if (recordCheck) {
                dao.insert(
                    TempSampleEntity(
                        timestampMs = System.currentTimeMillis(),
                        batteryTempC = battery.tempC,
                        cpuTempC = cpuTemp,
                        batteryLevel = battery.levelPct
                    )
                )
                prefs.recordCheckAndTemp(battery.tempC)
                FanTempWidgetProvider.updateAllWidgets(app)
            }

            _uiState.update {
                it.copy(
                    battery = battery,
                    cpuTempC = cpuTemp,
                    cpuRam = cpuRam,
                    storage = storage,
                    healthScore = health,
                    deltaFromLastC = delta,
                    isCheckingTemp = false
                )
            }
        }
    }

    fun runCheckTemperature() {
        if (_uiState.value.isCheckingTemp) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isCheckingTemp = true) }
            delay(650)
            val midBattery = DeviceMonitor.readBatterySnapshot(app)
            _uiState.update { it.copy(battery = midBattery) }
            delay(650)
            val midCpu = DeviceMonitor.readCpuTempIfSane()
            _uiState.update { it.copy(cpuTempC = midCpu) }
            delay(600)

            val battery = DeviceMonitor.readBatterySnapshot(app)
            val cpuTemp = DeviceMonitor.readCpuTempIfSane()
            val cpuRam = DeviceMonitor.readCpuRamSnapshot(app)
            val storage = DeviceMonitor.readStorageSnapshot()
            val prevTemp = prefs.getCurrent().lastTempC
            val delta = if (prevTemp != null) battery.tempC - prevTemp else null
            val health = computeHealthScore(battery.tempC, battery.healthGood, cpuRam.ramUsedPct, storage.usedPct)

            dao.insert(
                TempSampleEntity(
                    timestampMs = System.currentTimeMillis(),
                    batteryTempC = battery.tempC,
                    cpuTempC = cpuTemp,
                    batteryLevel = battery.levelPct
                )
            )
            prefs.recordCheckAndTemp(battery.tempC)
            FanTempWidgetProvider.updateAllWidgets(app)

            _uiState.update {
                it.copy(
                    battery = battery,
                    cpuTempC = cpuTemp,
                    cpuRam = cpuRam,
                    storage = storage,
                    healthScore = health,
                    deltaFromLastC = delta,
                    isCheckingTemp = false,
                    checkGeneration = it.checkGeneration + 1
                )
            }
        }
    }

    fun toggleGamingSession() {
        val running = _uiState.value.gamingSession.isRunning
        if (running) {
            gamingJob?.cancel()
            gamingJob = null
            _uiState.update { it.copy(gamingSession = it.gamingSession.copy(isRunning = false)) }
        } else {
            val initialTemp = DeviceMonitor.readBatterySnapshot(app).tempC
            _uiState.update {
                it.copy(
                    gamingSession = GamingHeatSessionState(
                        isRunning = true,
                        elapsedSeconds = 0L,
                        samplesC = listOf(initialTemp),
                        peakFlashTick = 0
                    )
                )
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

    fun setUseFahrenheit(v: Boolean) = viewModelScope.launch {
        prefs.setUseFahrenheit(v)
        FanTempWidgetProvider.updateAllWidgets(app)
    }

    fun setAlertEnabled(v: Boolean) = viewModelScope.launch { prefs.setAlertEnabled(v) }
    fun setAlertThresholdC(v: Float) = viewModelScope.launch { prefs.setAlertThresholdC(v) }
    fun setThemeMode(mode: String) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setBackgroundStyle(style: String) = viewModelScope.launch { prefs.setBackgroundStyle(style) }
    fun setReduceMotion(v: Boolean) = viewModelScope.launch { prefs.setReduceMotion(v) }
    fun setGamingVibrateOnThreshold(v: Boolean) = viewModelScope.launch { prefs.setGamingVibrateOnThreshold(v) }
    fun unlock24hHistory() = viewModelScope.launch { prefs.unlock24hHistory() }
}
