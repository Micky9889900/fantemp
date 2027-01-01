package com.frostcore.fantemp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.frostcore.fantemp.FanTempApp
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.BatterySnapshot
import com.frostcore.fantemp.domain.CpuRamSnapshot
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.InstalledAppInfo
import com.frostcore.fantemp.domain.SecuritySnapshot
import com.frostcore.fantemp.domain.StorageSnapshot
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GamingHeatSessionState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val samplesC: List<Float> = emptyList()
) {
    val peakC: Float? get() = samplesC.maxOrNull()
    val avgC: Float? get() = if (samplesC.isNotEmpty()) samplesC.average().toFloat() else null
    val currentC: Float? get() = samplesC.lastOrNull()
}

data class DashboardUiState(
    val battery: BatterySnapshot = BatterySnapshot(
        levelPct = 80, tempC = 32.0f, voltageMv = 4100,
        healthLabel = "Good", healthGood = true, statusLabel = "Discharging",
        pluggedLabel = "On Battery", isCharging = false, chargeTimeRemainingMs = null, technology = "Li-ion"
    ),
    val cpuTempC: Float? = null,
    val cpuRam: CpuRamSnapshot = CpuRamSnapshot(
        coreCount = 8, cores = emptyList(), abis = listOf("arm64-v8a"),
        totalRamBytes = 0L, availableRamBytes = 0L, usedRamBytes = 0L,
        lowMemory = false, manufacturer = "", model = "",
        androidVersion = "", sdkInt = 35, hardware = "", board = ""
    ),
    val storage: StorageSnapshot = StorageSnapshot(0L, 0L, 0L),
    val apps: List<InstalledAppInfo> = emptyList(),
    val security: SecuritySnapshot = SecuritySnapshot(null, emptyList(), 0),
    val healthScore: Int = 95,
    val deltaFromLastC: Float? = null,
    val isCheckingTemp: Boolean = false,
    val lastCheckedNote: String? = null,
    val appsLoaded: Boolean = false,
    val securityLoaded: Boolean = false,
    val gamingSession: GamingHeatSessionState = GamingHeatSessionState()
)

class FanTempViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as FanTempApp
    private val dao = app.database.tempSampleDao()
    val prefs = app.preferences
    private var gamingJob: Job? = null

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserSettings()
    )

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    val samples24h: StateFlow<List<TempSampleEntity>> = dao
        .observeSince(System.currentTimeMillis() - 24L * 60L * 60L * 1000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshNow(recordSample = true)
        startLivePolling()
    }

    private fun startLivePolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(10_000L)
                refreshNow(recordSample = true)
            }
        }
    }

    fun refreshNow(recordSample: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val battery = DeviceMonitor.readBatterySnapshot(app)
            val cpuTemp = DeviceMonitor.readCpuTempIfSane()
            val cpuRam = DeviceMonitor.readCpuRamSnapshot(app)
            val storage = DeviceMonitor.readStorageSnapshot()
            val health = computeHealthScore(
                tempC = battery.tempC,
                batteryHealthGood = battery.healthGood,
                ramUsedPct = cpuRam.ramUsedPct,
                storageUsedPct = storage.usedPct
            )
            val prevTemp = prefs.current().lastTempC
            val delta = prevTemp?.let { battery.tempC - it }

            _uiState.update {
                it.copy(
                    battery = battery,
                    cpuTempC = cpuTemp,
                    cpuRam = cpuRam,
                    storage = storage,
                    healthScore = health,
                    deltaFromLastC = delta
                )
            }

            if (recordSample) {
                dao.insert(
                    TempSampleEntity(
                        timestampMs = System.currentTimeMillis(),
                        batteryTempC = battery.tempC,
                        cpuTempC = cpuTemp,
                        batteryLevel = battery.levelPct
                    )
                )
            }
        }
    }

    fun runCheckTemperature() {
        if (_uiState.value.isCheckingTemp) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingTemp = true, lastCheckedNote = null) }
            delay(1200L)
            val battery = DeviceMonitor.readBatterySnapshot(app)
            val cpuTemp = DeviceMonitor.readCpuTempIfSane()
            val prevTemp = prefs.current().lastTempC
            val delta = prevTemp?.let { battery.tempC - it }

            dao.insert(
                TempSampleEntity(
                    timestampMs = System.currentTimeMillis(),
                    batteryTempC = battery.tempC,
                    cpuTempC = cpuTemp,
                    batteryLevel = battery.levelPct
                )
            )
            prefs.recordTemperatureCheck(battery.tempC)
            FanTempWidgetProvider.updateAllWidgets(app)

            val cpuRam = DeviceMonitor.readCpuRamSnapshot(app)
            val storage = DeviceMonitor.readStorageSnapshot()
            val health = computeHealthScore(battery.tempC, battery.healthGood, cpuRam.ramUsedPct, storage.usedPct)

            _uiState.update {
                it.copy(
                    battery = battery,
                    cpuTempC = cpuTemp,
                    cpuRam = cpuRam,
                    storage = storage,
                    healthScore = health,
                    deltaFromLastC = delta,
                    isCheckingTemp = false,
                    lastCheckedNote = "Sensors read · Status: ${battery.tempStatus.label}"
                )
            }
        }
    }

    fun toggleGamingSession() {
        if (_uiState.value.gamingSession.isRunning) {
            gamingJob?.cancel()
            gamingJob = null
            _uiState.update { it.copy(gamingSession = it.gamingSession.copy(isRunning = false)) }
        } else {
            val initialTemp = DeviceMonitor.readBatterySnapshot(app).tempC
            _uiState.update {
                it.copy(
                    gamingSession = GamingHeatSessionState(
                        isRunning = true,
                        elapsedSeconds = 0,
                        samplesC = listOf(initialTemp)
                    )
                )
            }
            gamingJob?.cancel()
            gamingJob = viewModelScope.launch(Dispatchers.IO) {
                var sec = 0
                while (isActive) {
                    delay(1000L)
                    sec += 1
                    val shouldSample = sec % 3 == 0
                    val nextTemp = if (shouldSample) DeviceMonitor.readBatterySnapshot(app).tempC else null
                    _uiState.update { st ->
                        val gs = st.gamingSession
                        val updatedSamples = if (nextTemp != null) (gs.samplesC + nextTemp).takeLast(120) else gs.samplesC
                        st.copy(gamingSession = gs.copy(elapsedSeconds = sec, samplesC = updatedSamples))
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
    fun unlock24hHistory() = viewModelScope.launch { prefs.unlock24hHistory() }
}
