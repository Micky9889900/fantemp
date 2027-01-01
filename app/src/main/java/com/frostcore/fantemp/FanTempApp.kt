package com.frostcore.fantemp

import android.app.Application
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.data.FanTempDatabase
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.service.TempMonitorWorker

class FanTempApp : Application() {
    lateinit var database: FanTempDatabase
        private set
    lateinit var preferences: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = FanTempDatabase.getInstance(this)
        preferences = PreferencesRepository(this)
        AdManager.attach(this)
        TempMonitorWorker.ensureChannel(this)
        runCatching { TempMonitorWorker.schedule(this) }
    }
}
