package com.thevercet.sever.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.thevercet.sever.R
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.ui.MainActivity
import com.thevercet.sever.ui.OverlayActivity
import com.thevercet.sever.workers.ResetUsageWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class UsageTrackingService : AccessibilityService() {

    @Inject
    lateinit var repository: MonitoredAppRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var workManager: WorkManager

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private var currentlyTrackedApp: String? = null
    private var trackingJob: Job? = null
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val CHANNEL_ID = "UsageTrackingServiceChannel"
        private const val NOTIFICATION_ID = 1
        private const val PREFS_NAME = "UsageTrackingServicePrefs"
        private const val KEY_TRACKed_APP = "trackedApp"
        private const val KEY_LAST_SCHEDULED_HOUR = "lastScheduledHour"
        private const val KEY_LAST_SCHEDULED_MINUTE = "lastScheduledMinute"
        private const val RESET_WORK_NAME = "resetUsageWork"

        private val _instance = MutableStateFlow<UsageTrackingService?>(null)
        val instance = _instance.asStateFlow()
    }

    override fun onCreate() {
        super.onCreate()
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        createNotificationChannel()
        observeSettingsAndScheduleReset()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        return START_STICKY
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        _instance.value = this
        restoreTrackedApp()
    }

    private fun restoreTrackedApp() {
        currentlyTrackedApp = sharedPreferences.getString(KEY_TRACKed_APP, null)
        currentlyTrackedApp?.let {
            scope.launch {
                if (isMonitored(it)) {
                    startTrackingApp(it)
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            scope.launch {
                val app = repository.getApp(packageName)

                if (app != null) {
                    val timeLimitExceeded = app.usageToday >= app.dailyLimit
                    if (timeLimitExceeded) {
                        showOverlay(packageName)
                        stopTrackingCurrentApp()
                    } else {
                        if (packageName != currentlyTrackedApp) {
                            stopTrackingCurrentApp()
                            startTrackingApp(packageName)
                        }
                    }
                } else {
                    stopTrackingCurrentApp()
                }
            }
        }
    }

    private suspend fun isMonitored(packageName: String): Boolean {
        val app = repository.getApp(packageName)
        return app != null && app.usageToday < app.dailyLimit
    }

    private fun startTrackingApp(packageName: String) {
        currentlyTrackedApp = packageName
        sharedPreferences.edit().putString(KEY_TRACKed_APP, packageName).apply()
        trackingJob = scope.launch {
            val app = repository.getApp(packageName) ?: return@launch

            var usage = app.usageToday
            while (isActive && usage < app.dailyLimit) {
                delay(1000)
                usage += 1000
                repository.updateApp(app.copy(usageToday = usage))

                val updatedApp = repository.getApp(packageName)
                if (updatedApp != null) {
                    usage = updatedApp.usageToday
                }
            }

            if (usage >= app.dailyLimit) {
                showOverlay(packageName)
            }
        }
    }

    private fun showOverlay(packageName: String) {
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

    private fun observeSettingsAndScheduleReset() {
        scope.launch {
            combine(
                settingsRepository.resetHour,
                settingsRepository.resetMinute
            ) { hour, minute ->
                Pair(hour, minute)
            }.collect { (hour, minute) ->
                scheduleDailyReset(hour, minute)
            }
        }
    }

    private fun scheduleDailyReset(hour: Int, minute: Int) {
        val lastHour = sharedPreferences.getInt(KEY_LAST_SCHEDULED_HOUR, -1)
        val lastMinute = sharedPreferences.getInt(KEY_LAST_SCHEDULED_MINUTE, -1)

        val policy = if (lastHour == hour && lastMinute == minute) {
            ExistingPeriodicWorkPolicy.KEEP
        } else {
            sharedPreferences.edit()
                .putInt(KEY_LAST_SCHEDULED_HOUR, hour)
                .putInt(KEY_LAST_SCHEDULED_MINUTE, minute)
                .apply()
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
        }

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        val initialDelay = target.timeInMillis - now.timeInMillis

        val resetRequest = PeriodicWorkRequestBuilder<ResetUsageWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            RESET_WORK_NAME,
            policy,
            resetRequest
        )
    }

    private fun stopTrackingCurrentApp() {
        trackingJob?.cancel()
        currentlyTrackedApp = null
        sharedPreferences.edit().remove(KEY_TRACKed_APP).apply()
    }

    override fun onInterrupt() {
        stopTrackingCurrentApp()
    }

    override fun onDestroy() {
        super.onDestroy()
        _instance.value = null
        job.cancel()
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