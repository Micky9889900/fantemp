package com.frostcore.fantemp.charging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.frostcore.fantemp.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChargingMonitorReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_POWER_CONNECTED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = PreferencesRepository(context).getCurrent()
                if (settings.chargingScreenEnabled) {
                    val launch = Intent(context, ChargingOverlayActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    context.startActivity(launch)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
