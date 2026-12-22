package com.thevercet.sever.ui

import android.content.ComponentName
import android.content.Intent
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
import com.thevercet.sever.reality.ui.RealityArchiveScreen
import com.thevercet.sever.reality.ui.RealityCheckOverlay
import com.thevercet.sever.service.UsageTrackingService
import com.thevercet.sever.util.LockPolicy
import com.thevercet.sever.util.NotificationHelper
import com.thevercet.sever.ui.screens.*
import androidx.compose.foundation.isSystemInDarkTheme
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var judgeEventHandler: com.thevercet.sever.judge.engine.JudgeEventHandler

    @Inject
    lateinit var realityCheckEventHandler: com.thevercet.sever.reality.engine.RealityCheckEventHandler

    private val pendingDeepLinkEntryId = mutableStateOf<Long?>(null)
    private val pendingLaunchRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractRealityCheckIntent(intent)
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val themeMode by settingsRepository.themeMode.collectAsState()
            val accentPreset by settingsRepository.accentPreset.collectAsState()
            val fontScalePreset by settingsRepository.fontScalePreset.collectAsState()
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            SeverTheme(
                themeMode = themeMode,
                accentPreset = accentPreset,
                fontScalePreset = fontScalePreset,
                darkTheme = isDark
            ) {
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
                                        val revokedAt = System.currentTimeMillis()
                                        runCatching {
                                            judgeEventHandler.onAccessibilityPermissionRevoked(revokedAt)
                                        }
                                        runCatching {
                                            realityCheckEventHandler.notifyJudgeVerdictDelivered(revokedAt)
                                            realityCheckEventHandler.onAccessibilityPermissionRevoked(revokedAt)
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

                    // Order MUST match SeverBottomNavBar left-to-right: Orders, Widgets, Monitor, Blocklist, Settings
                    val routeOrder = listOf("directives", "widgets", "monitor", "blocklist", "settings")

                    fun getRouteIndex(route: String?): Int {
                        val baseRoute = route?.substringBefore("/") ?: return 2
                        if (baseRoute == "monitored_apps" ||
                            baseRoute == "severances" ||
                            baseRoute == "reality_archive"
                        ) return 4
                        if (baseRoute == "widget_detail") return 1 // Widgets tab index
                        if (baseRoute == "briefing_room" ||
                            baseRoute == "daily_report" ||
                            baseRoute == "new_order"
                        ) return 0 // Orders / Directives tab index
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
                                    onNavigateToSeverances = { navController.navigate("severances") },
                                    onNavigateToRealityArchive = { navController.navigate("reality_archive") }
                                )
                            }
                            composable("monitored_apps") {
                                MonitoredAppsScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable("severances") {
                                SeverancesScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable("reality_archive") {
                                RealityArchiveScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToDirective = { id -> navController.navigate("briefing_room/$id") }
                                )
                            }
                            composable("widgets") {
                                WidgetScreen(
                                    onNavigateToWidgetDetail = { widgetId ->
                                        navController.navigate("widget_detail/$widgetId")
                                    }
                                )
                            }
                            composable(
                                "widget_detail/{widgetId}",
                                arguments = listOf(navArgument("widgetId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val widgetId = backStackEntry.arguments?.getString("widgetId") ?: ""
                                WidgetDetailScreen(
                                    widgetId = widgetId,
                                    onNavigateBack = { navController.popBackStack() }
                                )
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
                        val currentBaseRoute = currentDestination?.route?.substringBefore("/")
                        if (currentBaseRoute != "onboarding" &&
                            currentBaseRoute != "new_order" &&
                            currentBaseRoute != "reality_archive" &&
                            currentBaseRoute != "widget_detail" &&
                            currentBaseRoute != "briefing_room" &&
                            currentBaseRoute != "daily_report") {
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

                        // In-app Reality Check overlay (never drawn over other apps or onboarding/forms)
                        val pendingOverlay by realityCheckEventHandler.pendingOverlay.collectAsState()
                        val deepLinkEntryId by pendingDeepLinkEntryId
                        LaunchedEffect(deepLinkEntryId) {
                            val targetId = deepLinkEntryId ?: return@LaunchedEffect
                            realityCheckEventHandler.openFromDeepLink(targetId)
                            pendingDeepLinkEntryId.value = null
                        }

                        val launchRoute by pendingLaunchRoute
                        LaunchedEffect(launchRoute) {
                            val target = launchRoute ?: return@LaunchedEffect
                            when (target) {
                                "directives", "widgets", "monitor", "blocklist", "settings" ->
                                    navigateTab(navController, target)
                                else -> navController.navigate(target) {
                                    launchSingleTop = true
                                }
                            }
                            pendingLaunchRoute.value = null
                        }

                        val routeBase = currentDestination?.route?.substringBefore("/")
                        val allowRealityOverlay = routeBase != "onboarding" &&
                            routeBase != "new_order" &&
                            routeBase != "daily_report" &&
                            routeBase != "reality_archive" &&
                            routeBase != "widget_detail"

                        RealityCheckOverlay(
                            entry = if (allowRealityOverlay) pendingOverlay else null,
                            onAcknowledge = { entryId ->
                                NotificationHelper.cancelRealityCheckEntry(this@MainActivity, entryId)
                                coroutineScope.launch {
                                    runCatching { realityCheckEventHandler.acknowledge(entryId) }
                                }
                            },
                            onDismiss = {
                                // Visual dismiss only — does NOT record acknowledgement in archive.
                                realityCheckEventHandler.clearOverlay()
                            },
                            onOpenDirective = { directiveId ->
                                realityCheckEventHandler.clearOverlay()
                                navController.navigate("briefing_room/$directiveId")
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractRealityCheckIntent(intent)
    }

    private fun extractRealityCheckIntent(intent: Intent?) {
        val entryId = intent?.getLongExtra(NotificationHelper.EXTRA_REALITY_CHECK_ENTRY_ID, -1L) ?: -1L
        if (entryId > 0L) {
            pendingDeepLinkEntryId.value = entryId
        }
        val launchRoute = intent?.getStringExtra(com.thevercet.sever.widget.DirectiveStatusWidget.EXTRA_LAUNCH_ROUTE)
        if (!launchRoute.isNullOrBlank()) {
            pendingLaunchRoute.value = launchRoute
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