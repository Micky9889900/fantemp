package com.frostcore.fantemp

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.*
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.BatterySnapshot
import com.frostcore.fantemp.domain.CpuCoreFreq
import com.frostcore.fantemp.domain.CpuRamSnapshot
import com.frostcore.fantemp.domain.InstalledAppInfo
import com.frostcore.fantemp.domain.SecurityAppItem
import com.frostcore.fantemp.domain.SecuritySnapshot
import com.frostcore.fantemp.domain.StorageSnapshot
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.GamingHeatSessionState
import com.frostcore.fantemp.ui.components.NeonBackground
import com.frostcore.fantemp.ui.components.NeonBottomBar
import com.frostcore.fantemp.ui.screens.AppManagerScreen
import com.frostcore.fantemp.ui.screens.BatterySaverScreen
import com.frostcore.fantemp.ui.screens.CPUMonitorScreen
import com.frostcore.fantemp.ui.screens.CoolerScreen
import com.frostcore.fantemp.ui.screens.GameBoosterScreen
import com.frostcore.fantemp.ui.screens.HomeScreen
import com.frostcore.fantemp.ui.screens.JourneyScreen
import com.frostcore.fantemp.ui.screens.WallpapersScreen
import com.frostcore.fantemp.ui.screens.JunkCleanerScreen
import com.frostcore.fantemp.ui.screens.SecurityScreen
import com.frostcore.fantemp.ui.screens.SettingsScreen
import com.frostcore.fantemp.ui.theme.FanTempTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xxhdpi", application = android.app.Application::class)
class ScreenShotsTest {

    @get:Rule
    val rule = createComposeRule()

    private val now = System.currentTimeMillis()
    private val sampleState = DashboardUiState(
        battery = BatterySnapshot(
            levelPct = 78,
            tempC = 32.4f,
            voltageMv = 4120,
            healthLabel = "Good",
            healthGood = true,
            statusLabel = "Discharging",
            pluggedLabel = "On Battery",
            isCharging = false,
            chargeTimeRemainingMs = null,
            technology = "Li-ion"
        ),
        cpuTempC = 36.2f,
        cpuRam = CpuRamSnapshot(
            coreCount = 8,
            cores = listOf(
                CpuCoreFreq(0, 1_800_000L, 2_000_000L),
                CpuCoreFreq(1, 1_800_000L, 2_000_000L),
                CpuCoreFreq(2, 2_200_000L, 2_600_000L),
                CpuCoreFreq(3, 2_200_000L, 2_600_000L),
                CpuCoreFreq(4, 2_400_000L, 2_850_000L),
                CpuCoreFreq(5, 2_400_000L, 2_850_000L),
                CpuCoreFreq(6, 2_600_000L, 3_000_000L),
                CpuCoreFreq(7, 2_600_000L, 3_000_000L)
            ),
            abis = listOf("arm64-v8a", "armeabi-v7a"),
            totalRamBytes = 8L * 1024L * 1024L * 1024L,
            availableRamBytes = 3_800_000_000L,
            usedRamBytes = 4_790_000_000L,
            lowMemory = false,
            manufacturer = "Google",
            model = "Pixel 7",
            androidVersion = "15",
            sdkInt = 35,
            hardware = "cheetah",
            board = "gs201"
        ),
        storage = StorageSnapshot(
            totalBytes = 128L * 1024L * 1024L * 1024L,
            freeBytes = 54L * 1024L * 1024L * 1024L,
            usedBytes = 74L * 1024L * 1024L * 1024L
        ),
        apps = listOf(
            InstalledAppInfo("Chrome", "com.android.chrome", "131.0", 92_000_000L, false),
            InstalledAppInfo("YouTube", "com.google.android.youtube", "19.45", 148_000_000L, false),
            InstalledAppInfo("Spotify", "com.spotify.music", "8.9.80", 74_000_000L, false),
            InstalledAppInfo("Maps", "com.google.android.apps.maps", "11.150", 112_000_000L, false),
            InstalledAppInfo("WhatsApp", "com.whatsapp", "2.24.24", 68_000_000L, false)
        ),
        security = SecuritySnapshot(
            canInstallUnknownSources = false,
            sensitiveApps = listOf(
                SecurityAppItem("WhatsApp", "com.whatsapp", listOf("Camera", "Microphone", "Contacts")),
                SecurityAppItem("Maps", "com.google.android.apps.maps", listOf("Precise Location")),
                SecurityAppItem("Chrome", "com.android.chrome", listOf("Camera", "Microphone"))
            ),
            scannedCount = 24
        ),
        healthScore = 96,
        deltaFromLastC = -1.8f,
        appsLoaded = true,
        securityLoaded = true,
        gamingSession = GamingHeatSessionState(
            isRunning = true,
            elapsedSeconds = 845,
            samplesC = listOf(33.2f, 34.5f, 36.1f, 38.0f, 39.4f, 40.1f, 38.8f, 37.9f)
        )
    )

    private val sampleSettings = UserSettings(
        useFahrenheit = false,
        alertEnabled = true,
        alertThresholdC = 42f,
        themeMode = "neon_dark",
        backgroundStyle = "auto",
        reduceMotion = false,
        streakCount = 5, xp = 145, completedActions = setOf("first_check", "visited_battery", "alert_set"), unlockedBadges = setOf("first_check", "streak_3"), yesterdayHealthScore = 92
    )

    private val sampleHistory = listOf(31.2f, 33.5f, 35.8f, 39.4f, 41.2f, 37.6f, 34.8f, 32.4f).mapIndexed { i, t ->
        TempSampleEntity(
            id = i.toLong() + 1L,
            timestampMs = now - (8 - i) * 6L * 60L * 1000L,
            batteryTempC = t,
            cpuTempC = t + 3.5f,
            batteryLevel = 85 - i
        )
    }

    private fun capture(name: String, route: String, content: @Composable () -> Unit) {
        val outDirPath = System.getProperty("fantemp.shots").orEmpty()
        rule.mainClock.autoAdvance = false
        rule.setContent {
            FanTempTheme {
                NeonBackground(route = route, backgroundStyle = "auto") {
                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = { NeonBottomBar(currentRoute = route, onNavigate = {}) }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        ) {
                            content()
                        }
                    }
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500L)
        rule.waitForIdle()
        if (outDirPath.isNotBlank()) {
            val outDir = File(outDirPath).apply { mkdirs() }
            val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(outDir, name)).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
        }
    }

    @Test fun shot01_home() = capture("01_home.png", "home") {
        HomeScreen(sampleState, sampleSettings, sampleHistory, {}, {})
    }

    @Test
    @Config(qualifiers = "w820dp-h760dp-xhdpi")
    fun shot01b_home_tablet() = capture("01_home_tablet.png", "home") {
        HomeScreen(sampleState, sampleSettings, sampleHistory, {}, {})
    }

    @Test fun shot02_cooler() = capture("02_temperature.png", "temperature") {
        CoolerScreen(sampleState, sampleSettings, sampleHistory, sampleHistory, {}, {}, {}, {}, {}, {}, {})
    }

    @Test fun shot03_battery() = capture("03_battery.png", "battery") {
        BatterySaverScreen(sampleState, sampleSettings, {})
    }

    @Test fun shot04_cpu_ram() = capture("04_cpu_ram.png", "cpu_ram") {
        CPUMonitorScreen(sampleState, {})
    }

    @Test fun shot05_storage() = capture("05_storage.png", "storage") {
        JunkCleanerScreen(sampleState, {})
    }

    @Test fun shot06_apps() = capture("06_apps.png", "apps") {
        AppManagerScreen(sampleState, {}, {})
    }

    @Test fun shot07_security() = capture("07_security.png", "security") {
        SecurityScreen(sampleState, {}, {})
    }

    @Test fun shot08_settings() = capture("08_settings.png", "settings") {
        SettingsScreen(sampleSettings, {}, {}, {}, {}, {})
    }

    @Test fun shot09_gaming_heat() = capture("09_gaming_heat.png", "gaming_heat") {
        GameBoosterScreen(sampleState, sampleSettings, {}, {}, {}, {})
    }

    @Test fun shot10_journey_maze() = capture("10_journey_maze.png", "reports") {
        JourneyScreen(sampleState, sampleSettings, sampleHistory, {}, {})
    }

    @Test fun shot11_wallpapers() = capture("11_wallpapers.png", "wallpapers") {
        WallpapersScreen(settings = sampleSettings, onUnlockWallpaper = {}, onBack = {})
    }

    @Test
    @Config(qualifiers = "ar-ldrtl-w380dp-h680dp-xhdpi")
    fun shot12_home_ar_rtl() = capture("12_home_ar_rtl.png", "home") {
        HomeScreen(sampleState, sampleSettings, sampleHistory, {}, {})
    }

    @Test
    fun wallpaperEntryPointsOpenGalleryAndThumbnailsScroll() {
        val routes = mutableListOf<String>()
        rule.mainClock.autoAdvance = false
        rule.setContent {
            FanTempTheme {
                Scaffold(
                    bottomBar = { NeonBottomBar(currentRoute = "home", onNavigate = { routes.add(it) }) }
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                        HomeScreen(sampleState, sampleSettings, sampleHistory, {}, { routes.add(it) })
                    }
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500L)
        rule.waitForIdle()

        rule.onNodeWithContentDescription("3D & AI Wallpapers").performTouchInput { click() }
        rule.onNodeWithText("Explore", useUnmergedTree = true).performTouchInput { click() }
        val thumb = rule.onNodeWithContentDescription("RGB Battlestation", useUnmergedTree = true)
        thumb.performTouchInput { click() }
        rule.onNodeWithText("524 wallpapers · 5 Live 3D", useUnmergedTree = true).performTouchInput { click() }

        val before = thumb.fetchSemanticsNode().positionInRoot.x
        rule.mainClock.advanceTimeBy(3000L)
        rule.waitForIdle()
        val after = thumb.fetchSemanticsNode().positionInRoot.x
        org.junit.Assert.assertTrue("Wallpaper strip should auto-scroll", after < before)

        rule.onNodeWithContentDescription("Wallpapers").performTouchInput { click() }
        rule.onAllNodesWithText("More").assertCountEquals(0)
        org.junit.Assert.assertEquals(List(5) { "wallpapers" }, routes)
    }

    @Test
    fun toolsProvidesAccessToSettings() {
        val routes = mutableListOf<String>()
        rule.mainClock.autoAdvance = false
        rule.setContent {
            FanTempTheme {
                com.frostcore.fantemp.ui.screens.ToolsHubScreen(onOpenRoute = { routes.add(it) })
            }
        }
        rule.mainClock.advanceTimeBy(1500L)
        rule.onNodeWithText("Settings", useUnmergedTree = true).performTouchInput { click() }
        org.junit.Assert.assertEquals(listOf("settings"), routes)
    }

    @Test fun shot13_theme_store() = capture("13_theme_store.png", "themes") {
        com.frostcore.fantemp.ui.screens.ThemeStoreScreen(sampleSettings, {}, {}, {}, {})
    }

    @Test fun shot14_charging_gallery() = capture("14_charging_gallery.png", "charging_gallery") {
        com.frostcore.fantemp.ui.screens.ChargingGalleryScreen(sampleState, sampleSettings, {}, {}, {}, {})
    }

    @Test fun shot15_device_tests() = capture("15_device_tests.png", "device_tests") {
        com.frostcore.fantemp.ui.screens.DeviceTestsScreen(sampleSettings, {}, {})
    }

    @Test fun v120CatalogCountsValid() {
        org.junit.Assert.assertTrue(com.frostcore.fantemp.ui.theme.ThemePacks.all.size >= 8)
        org.junit.Assert.assertEquals(2, com.frostcore.fantemp.ui.theme.ThemePacks.all.count { it.isFree })
        org.junit.Assert.assertTrue(com.frostcore.fantemp.charging.ChargingAnimCatalog.all.size >= 8)
        org.junit.Assert.assertEquals(2, com.frostcore.fantemp.charging.ChargingAnimCatalog.all.count { it.isFree })
        org.junit.Assert.assertTrue(com.frostcore.fantemp.wallpapers.Parallax4DCatalog.all.size >= 6)
        org.junit.Assert.assertEquals(1, com.frostcore.fantemp.wallpapers.Parallax4DCatalog.all.count { it.isFree })
        org.junit.Assert.assertEquals(6, com.frostcore.fantemp.icons.AppIconManager.variants.size)
    }
}
