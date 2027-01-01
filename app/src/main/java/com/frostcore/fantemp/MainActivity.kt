package com.frostcore.fantemp

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.frostcore.fantemp.ads.AdManager
import com.frostcore.fantemp.ads.AnchoredBannerAd
import com.frostcore.fantemp.ui.FanTempViewModel
import com.frostcore.fantemp.ui.components.NeonBackground
import com.frostcore.fantemp.ui.components.NeonBottomBar
import com.frostcore.fantemp.ui.screens.AppManagerScreen
import com.frostcore.fantemp.ui.screens.BatterySaverScreen
import com.frostcore.fantemp.ui.screens.CPUMonitorScreen
import com.frostcore.fantemp.ui.screens.CoolerScreen
import com.frostcore.fantemp.ui.screens.GameBoosterScreen
import com.frostcore.fantemp.ui.screens.HomeScreen
import com.frostcore.fantemp.ui.screens.JourneyScreen
import com.frostcore.fantemp.ui.screens.JunkCleanerScreen
import com.frostcore.fantemp.ui.screens.SecurityScreen
import com.frostcore.fantemp.ui.screens.SettingsScreen
import com.frostcore.fantemp.ui.screens.ToolsHubScreen
import com.frostcore.fantemp.ui.screens.ChargingGalleryScreen
import com.frostcore.fantemp.ui.screens.DeviceTestsScreen
import com.frostcore.fantemp.ui.screens.ThemeStoreScreen
import com.frostcore.fantemp.ui.screens.WallpapersScreen
import com.frostcore.fantemp.ui.theme.FanTempTheme
import com.frostcore.fantemp.ui.theme.LocalReduceMotion

class MainActivity : ComponentActivity() {
    private val viewModel: FanTempViewModel by viewModels()
    private var hasLeftForeground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdManager.requestConsentAndInit(this)

        setContent {
            val settings by viewModel.settings.collectAsState()
            FanTempTheme(
                themeMode = settings.themeMode,
                themePackId = settings.selectedThemePack,
                reduceMotionPref = settings.reduceMotion
            ) {
                FanTempRoot(viewModel = viewModel)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        hasLeftForeground = true
    }

    override fun onStart() {
        super.onStart()
        if (hasLeftForeground) {
            hasLeftForeground = false
            AdManager.maybeShowAppOpen(this)
        }
    }
}

private val TOOL_ROUTES = setOf("temperature", "battery", "cpu_ram", "storage", "gaming_heat", "apps", "security", "wallpapers", "themes", "charging_gallery", "device_tests")
private val MAIN_BANNER_ROUTES = setOf("home", "tools", "temperature", "battery", "reports", "settings")

@Composable
fun FanTempRoot(viewModel: FanTempViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val samples24h by viewModel.samples24h.collectAsState()
    val samples7d by viewModel.samples7d.collectAsState()
    val samples30d by viewModel.samples30d.collectAsState()
    val backEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backEntry?.destination?.route ?: "home"
    val activity = LocalContext.current as? Activity
    val reduceMotion = LocalReduceMotion.current

    var scrollOffsetPx by remember(currentRoute) { mutableFloatStateOf(0f) }

    val leaveToolBack: () -> Unit = {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
                launchSingleTop = true
            }
        }
        if (activity != null) {
            AdManager.maybeShowInterstitialOnLeaveTool(activity)
        }
    }

    if (currentRoute in TOOL_ROUTES) {
        BackHandler(onBack = leaveToolBack)
    }

    NeonBackground(
        route = currentRoute,
        backgroundStyle = settings.backgroundStyle,
        scrollOffsetPx = { scrollOffsetPx }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column {
                    if (currentRoute in MAIN_BANNER_ROUTES) {
                        AnchoredBannerAd()
                    }
                    NeonBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { target ->
                            if (target != currentRoute) {
                                val leavingTool = currentRoute in TOOL_ROUTES
                                navController.navigate(target) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                if (leavingTool && target !in TOOL_ROUTES && activity != null) {
                                    AdManager.maybeShowInterstitialOnLeaveTool(activity)
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                enterTransition = {
                    if (reduceMotion) EnterTransition.None
                    else fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 10 }
                },
                exitTransition = {
                    if (reduceMotion) ExitTransition.None
                    else fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 12 }
                },
                popEnterTransition = {
                    if (reduceMotion) EnterTransition.None
                    else fadeIn(tween(240)) + slideInHorizontally(tween(260)) { -it / 10 }
                },
                popExitTransition = {
                    if (reduceMotion) ExitTransition.None
                    else fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 12 }
                }
            ) {
                composable("home") {
                    HomeScreen(
                        uiState = uiState,
                        settings = settings,
                        samples = samples24h,
                        onCheckTemperature = { viewModel.runCheckTemperature() },
                        onOpenRoute = { route ->
                            viewModel.recordToolVisited(route)
                            navController.navigate(route) { launchSingleTop = true }
                        },
                        onSevenTapFan = { viewModel.triggerFanEasterEgg() },
                        onDismissCelebration = { viewModel.dismissCelebration() },
                        onScrollChanged = { scrollOffsetPx = it }
                    )
                }
                composable("reports") {
                    JourneyScreen(
                        uiState = uiState,
                        settings = settings,
                        samples7d = samples7d,
                        onOpenRoute = { route ->
                            viewModel.recordToolVisited(route)
                            navController.navigate(route) { launchSingleTop = true }
                        },
                        onApplyTheme = { themeId -> viewModel.setBackgroundStyle(themeId) },
                        onUnlockMysteryNode = { nid, bid -> viewModel.unlockMysteryNode(nid, bid) },
                        onScrollChanged = { scrollOffsetPx = it }
                    )
                }
                composable("tools") {
                    ToolsHubScreen(
                        onOpenRoute = { route ->
                            navController.navigate(route) { launchSingleTop = true }
                        },
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("wallpapers") {
                    WallpapersScreen(
                        settings = settings,
                        onUnlockWallpaper = { viewModel.unlockWallpaper(it) },
                        onSelect4DWallpaper = { viewModel.setSelected4DWallpaper(it) },
                        onUnlock4DWallpaper = { viewModel.unlock4DWallpaper(it) },
                        onBack = leaveToolBack
                    )
                }
                composable("themes") {
                    ThemeStoreScreen(
                        settings = settings,
                        onSelectThemePack = { viewModel.setSelectedThemePack(it) },
                        onUnlockThemePack = { viewModel.unlockThemePack(it) },
                        onOpenWallpapers = { navController.navigate("wallpapers") { launchSingleTop = true } },
                        onBack = leaveToolBack
                    )
                }
                composable("charging_gallery") {
                    ChargingGalleryScreen(
                        uiState = uiState,
                        settings = settings,
                        onSelectAnim = { viewModel.setSelectedChargingAnim(it) },
                        onUnlockAnim = { viewModel.unlockChargingAnim(it) },
                        onSetChargingScreenEnabled = { viewModel.setChargingScreenEnabled(it) },
                        onBack = leaveToolBack
                    )
                }
                composable("device_tests") {
                    DeviceTestsScreen(
                        settings = settings,
                        onRecordTestCompleted = { viewModel.recordDeviceTestCompleted(it) },
                        onBack = leaveToolBack
                    )
                }
                composable("temperature") {
                    CoolerScreen(
                        uiState = uiState,
                        settings = settings,
                        samples24h = samples24h,
                        samples30d = samples30d,
                        onUnlock30d = { viewModel.unlock30dHistory() },
                        onUnlockExport = { viewModel.unlockReportExport() },
                        onCheckTemperature = { viewModel.runCheckTemperature() },
                        onSetAlertEnabled = { viewModel.setAlertEnabled(it) },
                        onSetAlertThresholdC = { viewModel.setAlertThresholdC(it) },
                        onUnlock24h = { viewModel.unlock24hHistory() },
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("battery") {
                    BatterySaverScreen(
                        uiState = uiState,
                        settings = settings,
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("cpu_ram") {
                    CPUMonitorScreen(
                        uiState = uiState,
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("storage") {
                    JunkCleanerScreen(
                        uiState = uiState,
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("gaming_heat") {
                    GameBoosterScreen(
                        uiState = uiState,
                        settings = settings,
                        onToggleSession = { viewModel.toggleGamingSession() },
                        onResetSession = { viewModel.resetGamingSession() },
                        onSetVibrateOnThreshold = { viewModel.setGamingVibrateOnThreshold(it) },
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("apps") {
                    AppManagerScreen(
                        uiState = uiState,
                        onLoadApps = { viewModel.loadAppsIfNeeded() },
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("security") {
                    SecurityScreen(
                        uiState = uiState,
                        onLoadSecurity = { viewModel.loadSecurityIfNeeded() },
                        onBack = leaveToolBack,
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        onSetUseFahrenheit = { viewModel.setUseFahrenheit(it) },
                        onSetAlertEnabled = { viewModel.setAlertEnabled(it) },
                        onSetAlertThresholdC = { viewModel.setAlertThresholdC(it) },
                        onSetThemeMode = { viewModel.setThemeMode(it) },
                        onSetBackgroundStyle = { viewModel.setBackgroundStyle(it) },
                        onSetReduceMotion = { viewModel.setReduceMotion(it) },
                        onSetDailyReminder = { enabled, hour -> viewModel.setDailyReminder(enabled, hour) },
                        onSetFloatingBubble = { viewModel.setFloatingBubbleEnabled(it) },
                        onSetChargingScreen = { viewModel.setChargingScreenEnabled(it) },
                        onUnlockTheme = { viewModel.unlockTheme(it) },
                        onUnlockBubbleSkin = { viewModel.unlockBubbleSkin(it) },
                        onUnlockWidgetStyle = { viewModel.unlockWidgetStyle(it) },
                        onUnlockChargingStyle = { viewModel.unlockChargingStyle(it) },
                        onActivateDoubleXp = { viewModel.activateDoubleXp() },
                        onGrantStreakFreeze = { viewModel.grantStreakFreeze() },
                        onSelectAppIcon = { viewModel.setSelectedAppIcon(it) },
                        onUnlockAppIcon = { viewModel.unlockAppIcon(it) },
                        onOpenRoute = { route -> navController.navigate(route) { launchSingleTop = true } },
                        onScrollOffsetChange = { scrollOffsetPx = it }
                    )
                }
            }
        }
    }
}
