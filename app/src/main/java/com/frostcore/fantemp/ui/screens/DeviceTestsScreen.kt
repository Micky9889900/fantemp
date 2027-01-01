package com.frostcore.fantemp.ui.screens

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.frostcore.fantemp.R
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private data class HardwareTestDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val DEVICE_TESTS = listOf(
    HardwareTestDef("screen", "Screen & Dead Pixels", "Cycle full-screen Red, Green, Blue, White & Black", Icons.Rounded.Smartphone),
    HardwareTestDef("touch", "Touch & Multitouch", "Draw paths and count simultaneous fingers", Icons.Rounded.TouchApp),
    HardwareTestDef("speaker", "Speaker & Earpiece", "Play Left, Right, Stereo & Earpiece test tones", Icons.Rounded.GraphicEq),
    HardwareTestDef("vibration", "Vibration Patterns", "Test short pulse, double tap & ramp vibration", Icons.Rounded.Vibration),
    HardwareTestDef("sensors", "Live Sensors Check", "Accelerometer, Gyro, Magnetometer, Light & Proximity", Icons.Rounded.Sensors),
    HardwareTestDef("flashlight", "Flashlight Torch", "Toggle rear camera LED flash on & off", Icons.Rounded.FlashlightOn),
    HardwareTestDef("buttons", "Volume Buttons", "Press Volume Up and Volume Down hardware keys", Icons.Rounded.VolumeUp)
)

@Composable
fun DeviceTestsScreen(
    settings: UserSettings,
    onRecordTestCompleted: (String) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val p = LocalFanTempPalette.current
    val results = remember {
        mutableStateMapOf<String, String>().apply {
            settings.completedDeviceTests.forEach { put(it, "PASS") }
        }
    }
    var activeTestId by remember { mutableStateOf<String?>(null) }

    val passedCount = results.values.count { it == "PASS" }
    val failedCount = results.values.count { it == "FAIL" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0x6610204A))
                    .border(1.dp, p.neonCyan.copy(alpha = 0.55f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.device_tests_title), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.device_tests_subtitle), color = p.textSecondary, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0x6610204A))
                    .border(1.dp, p.neonPink.copy(alpha = 0.65f), CircleShape)
                    .clickable { shareDeviceTestReport(ctx, results) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Share, "Share Report", tint = p.neonCyan, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Summary Report Card
            item {
                DashboardGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColors = listOf(p.borderCyan, p.borderPurple, p.borderPink),
                    innerGlowColor = p.neonCyan,
                    innerGlowAlpha = 0.22f,
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Diagnostic Summary", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "Passed: $passedCount · Failed: $failedCount · Total: ${DEVICE_TESTS.size}",
                                color = p.neonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Honest hardware checks only · earns Maze XP",
                                color = p.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        MockupPillButton(
                            text = "Share",
                            onClick = { shareDeviceTestReport(ctx, results) },
                            height = 32.dp,
                            fontSize = 11.sp,
                            modifier = Modifier.fillMaxWidth(0.32f)
                        )
                    }
                }
            }

            // 7 Hardware Tests
            items(DEVICE_TESTS, key = { it.id }) { test ->
                val status = results[test.id]
                DashboardGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColors = when (status) {
                        "PASS" -> listOf(Color(0xFF2EE6A6), p.borderCyan)
                        "FAIL" -> listOf(Color(0xFFFF3878), Color(0xFFFF8A2B))
                        else -> listOf(p.borderCyan.copy(alpha = 0.55f), p.borderPurple.copy(alpha = 0.55f))
                    },
                    innerGlowColor = if (status == "PASS") Color(0xFF2EE6A6) else p.neonBlue,
                    innerGlowAlpha = 0.16f,
                    contentPadding = 12.dp,
                    onClick = { activeTestId = test.id }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x55122650))
                                .border(1.dp, p.neonCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(test.icon, null, tint = p.neonCyan, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(test.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(test.subtitle, color = p.textSecondary, fontSize = 11.sp)
                        }
                        when (status) {
                            "PASS" -> Icon(Icons.Rounded.CheckCircle, "Pass", tint = Color(0xFF2EE6A6), modifier = Modifier.size(22.dp))
                            "FAIL" -> Icon(Icons.Rounded.Cancel, "Fail", tint = Color(0xFFFF4D6D), modifier = Modifier.size(22.dp))
                            else -> Text("RUN", color = p.neonCyan, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    activeTestId?.let { id ->
        val finishTest: (Boolean) -> Unit = { passed ->
            results[id] = if (passed) "PASS" else "FAIL"
            onRecordTestCompleted(id)
            activeTestId = null
        }
        when (id) {
            "screen" -> ScreenColorTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "touch" -> TouchMultitouchTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "speaker" -> SpeakerAudioTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "vibration" -> VibrationTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "sensors" -> SensorsReadoutDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "flashlight" -> FlashlightTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
            "buttons" -> VolumeButtonsTestDialog(onResult = finishTest, onDismiss = { activeTestId = null })
        }
    }
}

@Composable
private fun TestDialogFrame(
    title: String,
    subtitle: String,
    onResult: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val p = LocalFanTempPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.bgTop)
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x55122650))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, color = p.textSecondary, fontSize = 11.sp)
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MockupPillButton(
                    text = "Fail",
                    onClick = { onResult(false) },
                    gradientColors = listOf(Color(0xFFB91C1C), Color(0xFFFF3878)),
                    modifier = Modifier.weight(1f)
                )
                MockupPillButton(
                    text = "Pass",
                    onClick = { onResult(true) },
                    gradientColors = listOf(Color(0xFF00B894), Color(0xFF00E5FF)),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ScreenColorTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val colors = listOf(
        "Red" to Color.Red,
        "Green" to Color.Green,
        "Blue" to Color.Blue,
        "White" to Color.White,
        "Black" to Color.Black
    )
    var idx by remember { mutableIntStateOf(0) }
    val done = idx >= colors.size

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        if (!done) {
            val (name, col) = colors[idx]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(col)
                    .clickable { idx++ }
            ) {
                Text(
                    text = "$name (${idx + 1}/${colors.size}) · Tap anywhere for next color",
                    color = if (col == Color.White || col == Color.Green) Color.Black else Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 44.dp)
                )
            }
        } else {
            TestDialogFrame(
                title = "Screen & Dead Pixels",
                subtitle = "Did all 5 solid colors look clean with no stuck pixels?",
                onResult = onResult,
                onDismiss = onDismiss
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tap Pass if colors & pixels looked clean, or Fail if you spotted a defect.", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun TouchMultitouchTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val p = LocalFanTempPalette.current
    var liveFingers by remember { mutableIntStateOf(0) }
    var maxFingers by remember { mutableIntStateOf(0) }
    var strokes by remember { mutableStateOf(listOf<List<Offset>>()) }
    var activePoints by remember { mutableStateOf(listOf<Offset>()) }

    TestDialogFrame(
        title = "Touch & Multitouch",
        subtitle = "Draw with one or multiple fingers on the canvas below",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Active fingers: $liveFingers · Max detected: $maxFingers",
                color = p.neonCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF070C20))
                    .border(1.dp, p.neonCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val ev = awaitPointerEvent()
                                val pressed = ev.changes.filter { it.pressed }
                                liveFingers = pressed.size
                                if (pressed.size > maxFingers) maxFingers = pressed.size
                                activePoints = pressed.map { it.position }
                                if (pressed.isNotEmpty()) {
                                    strokes = (strokes + listOf(pressed.map { it.position })).takeLast(120)
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (pts in strokes) {
                        pts.forEach { pt ->
                            drawCircle(color = p.neonPink.copy(alpha = 0.65f), radius = 8f, center = pt)
                        }
                    }
                    activePoints.forEach { pt ->
                        drawCircle(color = p.neonCyan, radius = 26f, center = pt, style = Stroke(width = 4f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeakerAudioTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalFanTempPalette.current
    var status by remember { mutableStateOf("Tap a button to play an honest audio test tone") }

    fun playTone(freqHz: Double, leftGain: Float, rightGain: Float, earpiece: Boolean, label: String) {
        status = "Playing $label..."
        scope.launch(Dispatchers.IO) {
            runCatching {
                val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                val prevMode = am?.mode ?: AudioManager.MODE_NORMAL
                if (earpiece) am?.mode = AudioManager.MODE_IN_COMMUNICATION
                val sampleRate = 44100
                val numSamples = (sampleRate * 0.85).toInt()
                val pcm = ShortArray(numSamples * 2)
                for (i in 0 until numSamples) {
                    val env = if (i < 1000) i / 1000f else if (i > numSamples - 1000) (numSamples - i) / 1000f else 1f
                    val s = (sin(2.0 * PI * freqHz * i / sampleRate) * Short.MAX_VALUE * 0.45 * env).toInt()
                    pcm[i * 2] = (s * leftGain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    pcm[i * 2 + 1] = (s * rightGain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val usage = if (earpiece) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(usage)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(900L)
                track.stop()
                track.release()
                if (earpiece) am?.mode = prevMode
            }
        }
    }

    TestDialogFrame(
        title = "Speaker & Earpiece Test",
        subtitle = "Plays pure sine test tones to check audio output (not a speaker cleaner)",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(status, color = p.neonCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            MockupPillButton("Play Left Channel (440 Hz)", { playTone(440.0, 1f, 0f, false, "Left Channel") })
            MockupPillButton("Play Right Channel (587 Hz)", { playTone(587.3, 0f, 1f, false, "Right Channel") })
            MockupPillButton("Play Stereo Tone (523 Hz)", { playTone(523.2, 1f, 1f, false, "Stereo") })
            MockupPillButton("Play Earpiece Tone (660 Hz)", { playTone(660.0, 1f, 1f, true, "Earpiece") })
        }
    }
}

@Composable
private fun VibrationTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalFanTempPalette.current
    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    val hasVib = vibrator?.hasVibrator() == true

    fun runPattern(timings: LongArray) {
        if (!hasVib) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(timings, -1)
            }
        }
    }

    TestDialogFrame(
        title = "Vibration Patterns",
        subtitle = if (hasVib) "Tap each pattern to verify haptic motor response" else "Vibrator hardware not available on this device",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!hasVib) {
                Text("Not available on this device.", color = Color(0xFFFFB74D), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            } else {
                MockupPillButton("Short Pulse (150 ms)", { runPattern(longArrayOf(0, 150)) })
                MockupPillButton("Double Tap Pattern", { runPattern(longArrayOf(0, 120, 120, 120)) })
                MockupPillButton("Triple Escalation", { runPattern(longArrayOf(0, 80, 90, 160, 90, 260)) })
            }
        }
    }
}

@Composable
private fun SensorsReadoutDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalFanTempPalette.current
    val sensorTypes = listOf(
        Sensor.TYPE_ACCELEROMETER to "Accelerometer (m/s²)",
        Sensor.TYPE_GYROSCOPE to "Gyroscope (rad/s)",
        Sensor.TYPE_MAGNETIC_FIELD to "Magnetometer (µT)",
        Sensor.TYPE_LIGHT to "Ambient Light (lx)",
        Sensor.TYPE_PROXIMITY to "Proximity (cm)"
    )
    val valuesMap = remember { mutableStateMapOf<Int, String>() }

    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val listener = object : SensorEventListener {
            override fun onSensorChanged(ev: SensorEvent) {
                valuesMap[ev.sensor.type] = ev.values.take(3).joinToString(", ") {
                    String.format(Locale.US, "%.2f", it)
                }
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        sensorTypes.forEach { (type, _) ->
            val sensor = sm?.getDefaultSensor(type)
            if (sensor == null) {
                valuesMap[type] = "Not available"
            } else {
                valuesMap[type] = "Waiting for reading..."
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }
        onDispose { sm?.unregisterListener(listener) }
    }

    TestDialogFrame(
        title = "Live Hardware Sensors",
        subtitle = "Move or tilt your phone to verify live readings",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sensorTypes.forEach { (type, label) ->
                val v = valuesMap[type] ?: "Not available"
                DashboardGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColors = listOf(p.borderCyan, p.borderPurple),
                    contentPadding = 10.dp
                ) {
                    Text(label, color = p.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = v,
                        color = if (v == "Not available") Color(0xFFFFB74D) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashlightTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var torchOn by remember { mutableStateOf(false) }
    var available by remember { mutableStateOf(true) }
    val camId = remember {
        runCatching {
            val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.cameraIdList?.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    DisposableEffect(Unit) {
        if (camId == null) available = false
        onDispose {
            if (torchOn && camId != null) {
                runCatching {
                    (ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager)?.setTorchMode(camId, false)
                }
            }
        }
    }

    TestDialogFrame(
        title = "Flashlight Torch",
        subtitle = if (available) "Toggle the rear LED flash to confirm it lights up" else "No camera flash available on this device",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!available) {
                Text("Flashlight not available on this device.", color = Color(0xFFFFB74D), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            } else {
                MockupPillButton(
                    text = if (torchOn) "Turn Flashlight OFF" else "Turn Flashlight ON",
                    onClick = {
                        val next = !torchOn
                        val ok = runCatching {
                            (ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager)?.setTorchMode(camId!!, next)
                            true
                        }.getOrDefault(false)
                        if (ok) torchOn = next else available = false
                    }
                )
            }
        }
    }
}

@Composable
private fun VolumeButtonsTestDialog(onResult: (Boolean) -> Unit, onDismiss: () -> Unit) {
    val p = LocalFanTempPalette.current
    var upPressed by remember { mutableStateOf(false) }
    var downPressed by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    TestDialogFrame(
        title = "Hardware Volume Buttons",
        subtitle = "Press Volume Up and Volume Down on the side of your phone",
        onResult = onResult,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onKeyEvent { ev ->
                    when (ev.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_VOLUME_UP -> { upPressed = true; true }
                        KeyEvent.KEYCODE_VOLUME_DOWN -> { downPressed = true; true }
                        else -> false
                    }
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardGlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColors = if (upPressed) listOf(Color(0xFF2EE6A6), p.borderCyan) else listOf(p.borderCyan, p.borderPurple),
                contentPadding = 14.dp
            ) {
                Text(
                    if (upPressed) "Volume Up: DETECTED" else "Volume Up: Waiting for press...",
                    color = if (upPressed) Color(0xFF2EE6A6) else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            DashboardGlowCard(
                modifier = Modifier.fillMaxWidth(),
                borderColors = if (downPressed) listOf(Color(0xFF2EE6A6), p.borderCyan) else listOf(p.borderCyan, p.borderPurple),
                contentPadding = 14.dp
            ) {
                Text(
                    if (downPressed) "Volume Down: DETECTED" else "Volume Down: Waiting for press...",
                    color = if (downPressed) Color(0xFF2EE6A6) else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun shareDeviceTestReport(context: Context, results: Map<String, String>) {
    val body = buildString {
        appendLine("FanTemp Device Hardware Diagnostic Report")
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})")
        appendLine("---")
        DEVICE_TESTS.forEach { t ->
            appendLine("${t.title}: ${results[t.id] ?: "Not tested"}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "FanTemp Device Test Report")
        putExtra(Intent.EXTRA_TEXT, body)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share Device Test Report")) }
}
