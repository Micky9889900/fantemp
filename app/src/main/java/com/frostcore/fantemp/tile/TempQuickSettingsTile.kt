package com.frostcore.fantemp.tile

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.frostcore.fantemp.MainActivity
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatTemp

class TempQuickSettingsTile : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        refreshTile()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = android.app.PendingIntent.getActivity(
                this, 22, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val snap = DeviceMonitor.readBatterySnapshot(this)
        val status = classifyTemperature(snap.tempC)
        tile.label = formatTemp(snap.tempC, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = "FanTemp · ${status.label}"
        }
        tile.state = Tile.STATE_ACTIVE
        tile.updateTile()
    }
}
