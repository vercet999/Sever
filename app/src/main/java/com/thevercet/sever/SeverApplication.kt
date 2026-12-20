package com.thevercet.sever

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.worker.DailyUpdateWorker
import com.thevercet.sever.util.DirectiveScheduler
import com.thevercet.sever.util.NotificationHelper
import com.thevercet.sever.util.ResetScheduler
import com.thevercet.sever.util.SeveranceScheduler
import com.thevercet.sever.workers.RealityCheckWorker
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class SeverApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var resetScheduler: ResetScheduler

    @Inject
    lateinit var directiveScheduler: DirectiveScheduler

    @Inject
    lateinit var severanceScheduler: SeveranceScheduler

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var judgeEventHandler: com.thevercet.sever.judge.engine.JudgeEventHandler

    @Inject
    lateinit var workManager: WorkManager

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        resetScheduler.observeAndSchedule(applicationScope)
        observeYearCountdown()
        observeRealityChecks()
        observeWidgetSettings()
        observeJudgeSettings()
        applicationScope.launch {
            runCatching { directiveScheduler.reconcileAll() }
            runCatching { severanceScheduler.reconcile() }
        }
    }

    private fun observeJudgeSettings() {
        applicationScope.launch {
            settingsRepository.judgementMode.collect {
                runCatching { judgeEventHandler.syncSettings() }
            }
        }
        applicationScope.launch {
            settingsRepository.showFailureNotifications.collect {
                runCatching { judgeEventHandler.syncSettings() }
            }
        }
    }

    private fun observeYearCountdown() {
        applicationScope.launch {
            settingsRepository.yearCountdownEnabled.collect { enabled ->
                if (enabled) {
                    NotificationHelper.showYearCountdownNotification(this@SeverApplication)
                    val request = PeriodicWorkRequestBuilder<DailyUpdateWorker>(1, TimeUnit.DAYS)
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        DAILY_YEAR_COUNTDOWN_WORK,
                        ExistingPeriodicWorkPolicy.KEEP,
                        request
                    )
                } else {
                    NotificationHelper.cancelYearCountdownNotification(this@SeverApplication)
                    workManager.cancelUniqueWork(DAILY_YEAR_COUNTDOWN_WORK)
                }
            }
        }
    }

    private fun observeRealityChecks() {
        applicationScope.launch {
            settingsRepository.realityChecks.collect { enabled ->
                if (enabled) {
                    val request = PeriodicWorkRequestBuilder<RealityCheckWorker>(2, TimeUnit.HOURS)
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        REALITY_CHECK_WORK,
                        ExistingPeriodicWorkPolicy.KEEP,
                        request
                    )
                } else {
                    workManager.cancelUniqueWork(REALITY_CHECK_WORK)
                }
            }
        }
    }

    private fun observeWidgetSettings() {
        WidgetUpdateScheduler.ensureScheduledAndCleanupLegacy(this)
        applicationScope.launch {
            settingsRepository.showFailureOnWidgets.collect {
                WidgetUpdateScheduler.refreshNow(this@SeverApplication)
            }
        }
    }

    companion object {
        private const val DAILY_YEAR_COUNTDOWN_WORK = "dailyYearCountdownUpdate"
        private const val REALITY_CHECK_WORK = "realityCheckWork"
    }
}
