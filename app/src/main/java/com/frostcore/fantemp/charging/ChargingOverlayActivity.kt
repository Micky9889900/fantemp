package com.frostcore.fantemp.charging

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.ui.theme.FanTempTheme
import kotlinx.coroutines.delay

/**
 * Opt-in 3D Charging Animation screen shown on charger plug-in ONLY when enabled by the user.
 */
class ChargingOverlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = PreferencesRepository(this)
        setContent {
            val settings by prefs.settingsFlow.collectAsState(initial = UserSettings())
            var battery by remember { mutableStateOf(DeviceMonitor.readBatterySnapshot(this)) }

            LaunchedEffect(Unit) {
                while (true) {
                    battery = DeviceMonitor.readBatterySnapshot(this@ChargingOverlayActivity)
                    delay(4000L)
                }
            }

            FanTempTheme(
                themeMode = settings.themeMode,
                themePackId = settings.selectedThemePack,
                reduceMotionPref = settings.reduceMotion
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { finish() }
                ) {
                    ChargingAnimationCanvas(
                        animId = settings.selectedChargingAnim,
                        batteryPct = battery.levelPct,
                        tempC = battery.tempC,
                        useFahrenheit = settings.useFahrenheit,
                        statusLabel = battery.statusLabel,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${battery.pluggedLabel} · ${battery.healthLabel}",
                            color = Color(0xFFB8D4FF),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tap anywhere to close",
                            color = Color(0xFF7B93C4),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
