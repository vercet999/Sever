package com.thevercet.sever.ui

import android.content.ComponentName
import android.os.Bundle
import android.provider.Settings
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.service.UsageTrackingService
import com.thevercet.sever.util.LockPolicy
import com.thevercet.sever.ui.screens.*
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var judgeEventHandler: com.thevercet.sever.judge.engine.JudgeEventHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SeverTheme {
                var isLocked by remember { mutableStateOf(shouldLockNow()) }
                val savedPasscodeHash by settingsRepository.passcodeHash.collectAsState()
                val resetStartTime by settingsRepository.passcodeResetStart.collectAsState()

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    fun refreshLockState() {
                        if (shouldLockNow()) {
                            isLocked = true
                        }
                    }

                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> refreshLockState()
                            Lifecycle.Event.ON_PAUSE ->
                                settingsRepository.setLastActiveTime(System.currentTimeMillis())
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    // Covers compositions that happen after ON_RESUME has already fired
                    // (e.g. cold start), so the lock cannot be skipped on launch.
                    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                        refreshLockState()
                    }
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                if (isLocked) {
                    LockScreen(
                        onUnlockSuccess = { isLocked = false },
                        passcodeHash = savedPasscodeHash,
                        resetStartTime = resetStartTime,
                        onStartReset = { settingsRepository.startPasscodeResetCountdown() },
                        onSetNewPasscode = { newPasscode ->
                            settingsRepository.clearPasscodeResetCountdown()
                            settingsRepository.setPasscode(newPasscode)
                            isLocked = false
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    var isAccessibilityEnabled by remember { mutableStateOf(isAccessibilityServiceEnabled()) }
                    val coroutineScope = rememberCoroutineScope()

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                val wasEnabled = isAccessibilityEnabled
                                val nowEnabled = isAccessibilityServiceEnabled()
                                isAccessibilityEnabled = nowEnabled
                                if (wasEnabled && !nowEnabled) {
                                    coroutineScope.launch {
                                        runCatching {
                                            judgeEventHandler.onAccessibilityPermissionRevoked(System.currentTimeMillis())
                                        }
                                    }
                                }
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val startDestination = remember { if (isAccessibilityEnabled) "monitor" else "onboarding" }
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    LaunchedEffect(isAccessibilityEnabled) {
                        if (isAccessibilityEnabled && navController.currentDestination?.route == "onboarding") {
                            navController.navigate("monitor") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    }

                    val routeOrder = listOf("widgets", "directives", "monitor", "blocklist", "settings")
                    
                    fun getRouteIndex(route: String?): Int {
                        val baseRoute = route?.substringBefore("/") ?: return 2
                        if (baseRoute == "monitored_apps") return 4
                        if (baseRoute == "severances") return 4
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
                                    onNavigateToMonitoredApps = { navController.navigate("monitored_apps") },
                                    onNavigateToSeverances = { navController.navigate("severances") }
                                )
                            }
                            composable("monitored_apps") {
                                MonitoredAppsScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable("severances") {
                                SeverancesScreen(onNavigateBack = { navController.popBackStack() })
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

    private fun shouldLockNow(): Boolean = LockPolicy.shouldLockOnForeground(
        isResetActive = settingsRepository.passcodeResetStart.value > 0,
        biometricEnabled = settingsRepository.biometricLock.value,
        lastActiveTime = settingsRepository.getLastActiveTime()
    )

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expectedClass = UsageTrackingService::class.java.name
        return enabledServices.split(':').any { entry ->
            val component = ComponentName.unflattenFromString(entry.trim()) ?: return@any false
            component.packageName == packageName && component.className == expectedClass
        }
    }
}