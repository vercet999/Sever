package com.thevercet.sever.ui

import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.service.UsageTrackingService
import com.thevercet.sever.ui.screens.*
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

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("onboarding") {
                            SeverOnboardingScreen()
                        }
                        composable("monitor") {
                            MonitorScreen(
                                onNavigateToSettings = { navController.navigate("settings") },
                                onNavigateToWidgets = { navController.navigate("widgets") }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToMonitoredApps = { navController.navigate("monitored_apps") }
                            )
                        }
                        composable("monitored_apps") {
                            MonitoredAppsScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("widgets") {
                            WidgetScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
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