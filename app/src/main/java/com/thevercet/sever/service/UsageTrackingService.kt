package com.thevercet.sever.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat
import com.thevercet.sever.R
import com.thevercet.sever.data.database.MonitoredApp
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.ui.MainActivity
import com.thevercet.sever.ui.OverlayActivity
import com.thevercet.sever.util.NotificationHelper
import com.thevercet.sever.util.UsageMath
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class UsageTrackingService : AccessibilityService() {

    @Inject
    lateinit var repository: MonitoredAppRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var judgeEventHandler: com.thevercet.sever.judge.engine.JudgeEventHandler

    @Inject
    lateinit var realityCheckUsageMonitor: com.thevercet.sever.reality.monitor.RealityCheckUsageMonitor

    @Inject
    lateinit var realityCheckEventHandler: com.thevercet.sever.reality.engine.RealityCheckEventHandler

    private val job = SupervisorJob()
    private val scope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + job)

    @Volatile
    private var currentlyTrackedApp: String? = null

    @Volatile
    private var trackingJob: Job? = null
    private var screenReceiverRegistered = false
    private var lastOverlayPackage: String? = null
    private var lastOverlayTimeMs: Long = 0L
    private var lastWidgetRefreshMs: Long = 0L
    private val warnedThresholds = mutableMapOf<String, Int>()
    private lateinit var sharedPreferences: SharedPreferences

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                stopTrackingCurrentApp()
            }
        }
    }

    companion object {
        private const val CHANNEL_ID = "UsageTrackingServiceChannel"
        private const val NOTIFICATION_ID = 1
        private const val PREFS_NAME = "UsageTrackingServicePrefs"
        private const val KEY_TRACKED_APP = "trackedApp"
        private const val OVERLAY_LAUNCH_THROTTLE_MS = 1000L

        private val _instance = MutableStateFlow<UsageTrackingService?>(null)
        val instance = _instance.asStateFlow()
    }

    override fun onCreate() {
        super.onCreate()
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        return START_STICKY
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        _instance.value = this
        registerScreenReceiver()
        restoreTrackedApp()
    }

    private fun registerScreenReceiver() {
        if (screenReceiverRegistered) return
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
        screenReceiverRegistered = true
    }

    private fun unregisterScreenReceiver() {
        if (!screenReceiverRegistered) return
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: IllegalArgumentException) {
            // Already unregistered.
        }
        screenReceiverRegistered = false
    }

    private fun restoreTrackedApp() {
        val packageName = sharedPreferences.getString(KEY_TRACKED_APP, null) ?: return
        scope.launch {
            if (!isScreenInteractive()) {
                clearTrackedAppPref()
                return@launch
            }

            val activePackage = try {
                rootInActiveWindow?.packageName?.toString()
            } catch (_: Exception) {
                null
            }
            if (activePackage != null && activePackage != packageName) {
                clearTrackedAppPref()
                return@launch
            }

            val app = repository.getApp(packageName)
            when {
                app == null -> clearTrackedAppPref()
                isAppBlockedNow(app) -> showOverlay(packageName)
                else -> startTrackingApp(packageName)
            }
        }
    }

    private fun isAppBlockedNow(app: MonitoredApp): Boolean {
        return UsageMath.isLimitReached(app.usageToday, app.dailyLimit) || settingsRepository.isLockdownActive()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return

        scope.launch {
            val app = repository.getApp(packageName)

            if (app != null) {
                if (isAppBlockedNow(app)) {
                    stopTrackingCurrentApp()
                    runCatching {
                        val cycleDay = com.thevercet.sever.util.DateUtils.localDayIndex(
                            resetHour = settingsRepository.resetHour.value,
                            resetMinute = settingsRepository.resetMinute.value
                        )
                        realityCheckUsageMonitor.onBlockedAccessAttempt(app, cycleDay)
                    }
                    showOverlay(packageName)
                } else if (packageName != currentlyTrackedApp) {
                    stopTrackingCurrentApp()
                    startTrackingApp(packageName)
                }
            } else {
                stopTrackingCurrentApp()
            }
        }
    }

    private fun startTrackingApp(packageName: String) {
        trackingJob?.cancel()
        currentlyTrackedApp = packageName
        sharedPreferences.edit().putString(KEY_TRACKED_APP, packageName).apply()

        val job = scope.launch {
            var lastTick = SystemClock.elapsedRealtime()
            while (isActive && currentlyTrackedApp == packageName) {
                delay(1000)
                if (!isScreenInteractive()) break

                val now = SystemClock.elapsedRealtime()
                val delta = now - lastTick
                lastTick = now
                if (delta <= 0L) continue

                val app = repository.getApp(packageName) ?: break
                if (settingsRepository.isLockdownActive() || UsageMath.isLimitReached(app.usageToday, app.dailyLimit)) {
                    showOverlay(packageName)
                    break
                }

                val newUsage = UsageMath.advanceUsage(app.usageToday, delta, app.dailyLimit)
                repository.updateApp(app.copy(usageToday = newUsage))
                maybeWarnAboutUsage(app, newUsage)
                maybeRefreshWidgets()

                if (UsageMath.isLimitReached(newUsage, app.dailyLimit)) {
                    maybeRefreshWidgets(force = true)
                    if (settingsRepository.showFailureNotifications.value) {
                        NotificationHelper.showSeveredNotification(applicationContext, app.appName)
                    }
                    runCatching {
                        val cycleDay = com.thevercet.sever.util.DateUtils.localDayIndex(
                            resetHour = settingsRepository.resetHour.value,
                            resetMinute = settingsRepository.resetMinute.value
                        )
                        judgeEventHandler.onAppSevered(
                            packageName = app.packageName,
                            appName = app.appName,
                            cycleDate = cycleDay
                        )
                        realityCheckEventHandler.notifyJudgeVerdictDelivered()
                        realityCheckEventHandler.onAppSevered(
                            packageName = app.packageName,
                            appName = app.appName,
                            cycleDay = cycleDay
                        )
                        realityCheckUsageMonitor.onAppExhausted(app.copy(usageToday = newUsage), cycleDay)
                    }
                    showOverlay(packageName)
                    break
                }
            }

            if (currentlyTrackedApp == packageName) {
                currentlyTrackedApp = null
                clearTrackedAppPref()
            }
        }
        trackingJob = job
        job.invokeOnCompletion {
            if (trackingJob === job) trackingJob = null
        }
    }

    private fun maybeWarnAboutUsage(app: MonitoredApp, newUsage: Long) {
        if (!settingsRepository.usageWarnings.value) return
        val remaining = app.dailyLimit - newUsage
        val thresholdMinutes = when {
            remaining <= 0L -> return
            remaining <= 60_000L -> 1
            remaining <= 5 * 60_000L -> 5
            else -> return
        }
        val cycleKey = "${app.packageName}:${app.lastResetDate}"
        val lastWarned = warnedThresholds[cycleKey]
        if (lastWarned == thresholdMinutes || lastWarned == 1) return
        warnedThresholds[cycleKey] = thresholdMinutes
        val remainingMinutes = ((remaining + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
        NotificationHelper.showUsageWarning(applicationContext, app.appName, remainingMinutes)
        scope.launch {
            runCatching {
                judgeEventHandler.onAppLimitWarning(
                    packageName = app.packageName,
                    appName = app.appName,
                    remainingMinutes = remainingMinutes,
                    cycleKey = cycleKey
                )
            }
        }
    }

    private fun maybeRefreshWidgets(force: Boolean = false) {
        val now = SystemClock.elapsedRealtime()
        if (!force && now - lastWidgetRefreshMs < 30_000L) return
        lastWidgetRefreshMs = now
        WidgetUpdateScheduler.refreshNow(applicationContext)
    }

    private fun showOverlay(packageName: String) {
        val now = SystemClock.elapsedRealtime()
        if (packageName == lastOverlayPackage && now - lastOverlayTimeMs < OVERLAY_LAUNCH_THROTTLE_MS) {
            return
        }
        lastOverlayPackage = packageName
        lastOverlayTimeMs = now

        scope.launch {
            withContext(Dispatchers.Main) {
                val intent = Intent(this@UsageTrackingService, OverlayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra("PACKAGE_NAME", packageName)
                }
                startActivity(intent)
            }
        }
    }

    private fun stopTrackingCurrentApp() {
        trackingJob?.cancel()
        trackingJob = null
        currentlyTrackedApp = null
        if (::sharedPreferences.isInitialized) {
            clearTrackedAppPref()
        }
        maybeRefreshWidgets()
    }

    private fun clearTrackedAppPref() {
        sharedPreferences.edit().remove(KEY_TRACKED_APP).apply()
    }

    private fun isScreenInteractive(): Boolean {
        val powerManager = getSystemService(PowerManager::class.java)
        return powerManager?.isInteractive ?: true
    }

    override fun onInterrupt() {
        stopTrackingCurrentApp()
    }

    override fun onDestroy() {
        super.onDestroy()
        _instance.value = null
        stopTrackingCurrentApp()
        unregisterScreenReceiver()
        scope.cancel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Usage Tracking Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Sever is running")
            .setContentText("Actively monitoring app usage.")
            .setSmallIcon(R.drawable.sever_icon_foreground)
            .setContentIntent(pendingIntent)
            .build()
    }
}
