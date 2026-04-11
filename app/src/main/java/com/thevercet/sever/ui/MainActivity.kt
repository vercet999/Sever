package com.thevercet.sever.ui

import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.service.UsageTrackingService
import com.thevercet.sever.ui.screens.*
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            SeverTheme {
                val systemUiController = rememberSystemUiController()
                SideEffect {
                    systemUiController.setSystemBarsColor(
                        color = Color.Transparent,
                        darkIcons = false
                    )
                }

                var isLocked by remember { mutableStateOf(false) }
                val biometricLockEnabled by settingsRepository.biometricLock.collectAsState()
                val savedPasscode by settingsRepository.passcode.collectAsState()
                val resetStartTime by settingsRepository.passcodeResetStart.collectAsState()

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            val isResetActive = resetStartTime > 0
                            if (biometricLockEnabled || isResetActive) {
                                val lastActive = settingsRepository.getLastActiveTime()
                                val currentTime = System.currentTimeMillis()
                                if (isResetActive || currentTime - lastActive > 15 * 60 * 1000) {
                                    isLocked = true
                                }
                            }
                        } else if (event == Lifecycle.Event.ON_PAUSE) {
                            settingsRepository.setLastActiveTime(System.currentTimeMillis())
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                if (isLocked) {
                    LockScreen(
                        onUnlockSuccess = { isLocked = false },
                        passcode = savedPasscode,
                        resetStartTime = resetStartTime,
                        onStartReset = { settingsRepository.startPasscodeResetCountdown() },
                        onCompleteReset = {
                            settingsRepository.clearPasscodeResetCountdown()
                            settingsRepository.setPasscode(null)
                            settingsRepository.setBiometricLock(false)
                            isLocked = false
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    var isAccessibilityEnabled by remember { mutableStateOf(isAccessibilityServiceEnabled()) }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                isAccessibilityEnabled = isAccessibilityServiceEnabled()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val startDestination = if (isAccessibilityEnabled) "monitor" else "onboarding"
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    val routeOrder = listOf("widgets", "directives", "monitor", "blocklist", "settings")
                    
                    fun getRouteIndex(route: String?): Int {
                        val baseRoute = route?.substringBefore("/") ?: return 2
                        if (baseRoute == "monitored_apps") return 4
                        if (baseRoute == "briefing_room") return 1 // Directives tab index
                        val index = routeOrder.indexOf(baseRoute)
                        return if (index != -1) index else 2
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            enterTransition = {
                                val initialIndex = getRouteIndex(initialState.destination.route)
                                val targetIndex = getRouteIndex(targetState.destination.route)
                                if (initialIndex == targetIndex) {
                                    fadeIn(animationSpec = tween(300))
                                } else if (targetIndex > initialIndex) {
                                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500))
                                } else {
                                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500))
                                }
                            },
                            exitTransition = {
                                val initialIndex = getRouteIndex(initialState.destination.route)
                                val targetIndex = getRouteIndex(targetState.destination.route)
                                if (initialIndex == targetIndex) {
                                    fadeOut(animationSpec = tween(300))
                                } else if (targetIndex > initialIndex) {
                                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500))
                                } else {
                                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500))
                                }
                            }
                        ) {
                            composable("onboarding") {
                                SeverOnboardingScreen()
                            }
                            composable("monitor") {
                                MonitorScreen(
                                    onNavigateToSettings = { navigateTab(navController, "settings") },
                                    onNavigateToWidgets = { navigateTab(navController, "widgets") },
                                    onNavigateToBlocklist = { navigateTab(navController, "blocklist") },
                                    onNavigateToDirectives = { navigateTab(navController, "directives") }
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    onNavigateToMonitoredApps = { navController.navigate("monitored_apps") }
                                )
                            }
                            composable("monitored_apps") {
                                MonitoredAppsScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable("widgets") {
                                WidgetScreen()
                            }
                            composable("blocklist") {
                                BlocklistScreen()
                            }
                            composable("directives") {
                                DirectivesScreen(
                                    onNavigateToNewOrder = { navController.navigate("new_order") },
                                    onNavigateToBriefing = { id -> navController.navigate("briefing_room/$id") }
                                )
                            }
                            composable("new_order") {
                                NewOrderScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable(
                                "briefing_room/{directiveId}",
                                arguments = listOf(navArgument("directiveId") { type = NavType.IntType })
                            ) { backStackEntry ->
                                val directiveId = backStackEntry.arguments?.getInt("directiveId") ?: 0
                                BriefingRoomScreen(
                                    directiveId = directiveId,
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToDailyReport = { id -> navController.navigate("daily_report/$id") }
                                )
                            }
                            composable(
                                "daily_report/{directiveId}",
                                arguments = listOf(navArgument("directiveId") { type = NavType.IntType })
                            ) { backStackEntry ->
                                val directiveId = backStackEntry.arguments?.getInt("directiveId") ?: 0
                                DailyReportScreen(
                                    directiveId = directiveId,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }

                        // Floating Navigation Island - persistent and stays on top
                        if (currentDestination?.route != "onboarding" && 
                            currentDestination?.route != "new_order" &&
                            currentDestination?.route?.startsWith("briefing_room") != true &&
                            currentDestination?.route?.startsWith("daily_report") != true) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 15.dp)
                            ) {
                                SeverBottomNavBar(
                                    onNavigateToSettings = { navigateTab(navController, "settings") },
                                    onNavigateToWidgets = { navigateTab(navController, "widgets") },
                                    onNavigateToBlocklist = { navigateTab(navController, "blocklist") },
                                    onNavigateToDirectives = { navigateTab(navController, "directives") },
                                    onNavigateToMonitor = { navigateTab(navController, "monitor") },
                                    currentRoute = currentDestination?.route
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navigateTab(navController: androidx.navigation.NavHostController, route: String) {
        val currentRoute = navController.currentDestination?.route?.substringBefore("/")
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val serviceName = UsageTrackingService::class.java.canonicalName ?: return false
        val service = "$packageName/$serviceName"
        val enabledServices =
            Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabledServices?.contains(service) == true
    }
}