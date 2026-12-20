package com.thevercet.sever.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class WidgetUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val monitoredAppRepository: MonitoredAppRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val manager = GlanceAppWidgetManager(context)

        return try {
            val apps = monitoredAppRepository.getAllApps().first()
            val totalUsage = apps.sumOf { it.usageToday }
            val totalLimit = apps.sumOf { it.dailyLimit }
            val showFailure = settingsRepository.showFailureOnWidgets.value
            val failure = showFailure && apps.any { it.dailyLimit > 0L && it.usageToday >= it.dailyLimit }

            // Update SeverStatusWidget (Circular)
            manager.getGlanceIds(SeverStatusWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                }
                SeverStatusWidget().update(context, glanceId)
            }

            // Update SeverLinearWidget (Linear)
            manager.getGlanceIds(SeverLinearWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                }
                SeverLinearWidget().update(context, glanceId)
            }

            // Update Year widgets (they render from the current calendar)
            manager.getGlanceIds(YearStatusWidget::class.java).forEach { glanceId ->
                YearStatusWidget().update(context, glanceId)
            }
            manager.getGlanceIds(YearLinearWidget::class.java).forEach { glanceId ->
                YearLinearWidget().update(context, glanceId)
            }
            manager.getGlanceIds(YearRemainingWidget::class.java).forEach { glanceId ->
                YearRemainingWidget().update(context, glanceId)
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
