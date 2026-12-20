package com.thevercet.sever.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.domain.DirectiveEngine
import com.thevercet.sever.util.DailyResetPolicy
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ResetUsageWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MonitoredAppRepository,
    private val settingsRepository: SettingsRepository,
    private val directiveEngine: DirectiveEngine
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val allApps = repository.getAllApps().first()
            val now = System.currentTimeMillis()
            val pendingPenaltyMinutes = settingsRepository.consumePendingScreenTimePenalty()
            val penaltyMillis = pendingPenaltyMinutes * 60_000L
            for (app in allApps) {
                repository.updateApp(app.copy(
                    usageToday = DailyResetPolicy.usageAfterReset(app.dailyLimit, penaltyMillis),
                    lastResetDate = now,
                    overrideUsed = false
                ))
            }
            // Reconcile directives at the configured daily reset boundary so missed cycles are recorded promptly.
            runCatching { directiveEngine.reconcileAllActiveDirectives(now) }
            WidgetUpdateScheduler.refreshNow(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
