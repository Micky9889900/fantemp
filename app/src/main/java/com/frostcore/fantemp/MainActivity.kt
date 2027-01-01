package com.frostcore.fantemp

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.frostcore.fantemp.ui.components.resolveScreenBackground
import com.frostcore.fantemp.ui.screens.AppManagerScreen
import com.frostcore.fantemp.ui.screens.BatterySaverScreen
import com.frostcore.fantemp.ui.screens.CPUMonitorScreen
import com.frostcore.fantemp.ui.screens.CoolerScreen
import com.frostcore.fantemp.ui.screens.GameBoosterScreen
import com.frostcore.fantemp.ui.screens.HomeScreen
import com.frostcore.fantemp.ui.screens.JunkCleanerScreen
import com.frostcore.fantemp.ui.screens.SecurityScreen
import com.frostcore.fantemp.ui.screens.SettingsScreen
import com.frostcore.fantemp.ui.screens.ToolsHubScreen
import com.frostcore.fantemp.ui.theme.FanTempTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FanTempViewModel by viewModels()
    private var hasLeftForeground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdManager.requestConsentAndInit(this)

        setContent {
            val settings by viewModel.settings.collectAsState()
            FanTempTheme(themeMode = settings.themeMode) {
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

private val TOOL_ROUTES = setOf("temperature", "battery", "cpu_ram", "storage", "gaming_heat", "apps", "security")
private val MAIN_BANNER_ROUTES = setOf("home", "tools", "temperature", "battery", "settings")

@Composable
fun FanTempRoot(viewModel: FanTempViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val samples24h by viewModel.samples24h.collectAsState()
    val backEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backEntry?.destination?.route ?: "home"
    val activity = LocalContext.current as? Activity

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

    val bgRes = resolveScreenBackground(currentRoute, settings.backgroundStyle)

    NeonBackground(backgroundRes = bgRes) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("home") {
                    HomeScreen(
                        uiState = uiState,
                        settings = settings,
                        samples = samples24h,
                        onCheckTemperature = { viewModel.runCheckTemperature() },
                        onOpenRoute = { route ->
                            navController.navigate(route) { launchSingleTop = true }
                        }
                    )
                }
                composable("tools") {
                    ToolsHubScreen(onOpenRoute = { route ->
                        navController.navigate(route) { launchSingleTop = true }
                    })
                }
                composable("temperature") {
                    CoolerScreen(
                        uiState = uiState,
                        settings = settings,
                        samples24h = samples24h,
                        onCheckTemperature = { viewModel.runCheckTemperature() },
                        onSetAlertEnabled = { viewModel.setAlertEnabled(it) },
                        onSetAlertThresholdC = { viewModel.setAlertThresholdC(it) },
                        onUnlock24h = { viewModel.unlock24hHistory() },
                        onBack = leaveToolBack
                    )
                }
                composable("battery") {
                    BatterySaverScreen(
                        uiState = uiState,
                        settings = settings,
                        onBack = leaveToolBack
                    )
                }
                composable("cpu_ram") {
                    CPUMonitorScreen(uiState = uiState, onBack = leaveToolBack)
                }
                composable("storage") {
                    JunkCleanerScreen(uiState = uiState, onBack = leaveToolBack)
                }
                composable("gaming_heat") {
                    GameBoosterScreen(
                        uiState = uiState,
                        settings = settings,
                        onToggleSession = { viewModel.toggleGamingSession() },
                        onResetSession = { viewModel.resetGamingSession() },
                        onBack = leaveToolBack
                    )
                }
                composable("apps") {
                    AppManagerScreen(
                        uiState = uiState,
                        onLoadApps = { viewModel.loadAppsIfNeeded() },
                        onBack = leaveToolBack
                    )
                }
                composable("security") {
                    SecurityScreen(
                        uiState = uiState,
                        onLoadSecurity = { viewModel.loadSecurityIfNeeded() },
                        onBack = leaveToolBack
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        onSetUseFahrenheit = { viewModel.setUseFahrenheit(it) },
                        onSetAlertEnabled = { viewModel.setAlertEnabled(it) },
                        onSetAlertThresholdC = { viewModel.setAlertThresholdC(it) },
                        onSetThemeMode = { viewModel.setThemeMode(it) },
                        onSetBackgroundStyle = { viewModel.setBackgroundStyle(it) }
                    )
                }
            }

            Column(modifier = Modifier.align(Alignment.BottomCenter)) {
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
    }
}
