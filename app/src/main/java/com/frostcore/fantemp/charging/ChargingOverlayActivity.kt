package com.frostcore.fantemp.charging

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.data.PreferencesRepository
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.DeviceMonitor
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.ui.animations.AnimatedFanSwirlHero
import com.frostcore.fantemp.ui.theme.FanTempTheme
import kotlinx.coroutines.delay

class ChargingOverlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = PreferencesRepository(this)
        setContent {
            val settings by prefs.settingsFlow.collectAsState(initial = UserSettings())
            FanTempTheme(themeMode = settings.themeMode, reduceMotionPref = settings.reduceMotion) {
                ChargingScreenContent(
                    settings = settings,
                    onDismiss = { finish() }
                )
            }
        }
    }
}

@Composable
private fun ChargingScreenContent(
    settings: UserSettings,
    onDismiss: () -> Unit
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var snap by remember { mutableStateOf(DeviceMonitor.readBatterySnapshot(ctx)) }
    LaunchedEffect(Unit) {
        while (true) {
            snap = DeviceMonitor.readBatterySnapshot(ctx)
            delay(3000L)
        }
    }
    val bgColors = when (settings.selectedChargingStyle) {
        "amoled_minimal" -> listOf(Color.Black, Color(0xFF060916), Color.Black)
        "ice_pulse" -> listOf(Color(0xFF041428), Color(0xFF0A2A48), Color(0xFF040D1E))
        "galaxy_ring" -> listOf(Color(0xFF0C0724), Color(0xFF220E4B), Color(0xFF080A1E))
        else -> listOf(Color(0xFF060B22), Color(0xFF101842), Color(0xFF06091A))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("CHARGING MONITOR", color = Color(0xFF00E5FF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(18.dp))
            AnimatedFanSwirlHero(status = classifyTemperature(snap.tempC), size = 180.dp)
            Spacer(Modifier.height(18.dp))
            Text("${snap.levelPct}%", color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Black)
            Text(
                text = "Charging Temp: ${formatTemp(snap.tempC, settings.useFahrenheit)} · ${snap.statusLabel}",
                color = Color(0xFF56FFD0),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(28.dp))
            Text("Tap anywhere to close", color = Color(0xFF8FA6D4), fontSize = 12.sp)
        }
    }
}
