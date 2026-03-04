package com.thevercet.sever.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.repository.MonitoredAppRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class WidgetUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val monitoredAppRepository: MonitoredAppRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val manager = GlanceAppWidgetManager(context)

        return try {
            val apps = monitoredAppRepository.getAllApps().first()
            val totalUsage = apps.sumOf { it.usageToday }
            val totalLimit = apps.sumOf { it.dailyLimit }

            // Update SeverStatusWidget (Circular)
            manager.getGlanceIds(SeverStatusWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                }
                SeverStatusWidget().update(context, glanceId)
            }

            // Update SeverLinearWidget (Linear)
            manager.getGlanceIds(SeverLinearWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                }
                SeverLinearWidget().update(context, glanceId)
            }

            // Update Year widgets (just a refresh call is enough since they use Calendar)
            manager.getGlanceIds(YearStatusWidget::class.java).forEach { glanceId ->
                YearStatusWidget().update(context, glanceId)
            }
//            manager.getGlanceIds(YearLinearWidget::class.java).forEach { glanceId ->
//                YearLinearWidget().update(context, glanceId)
//            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}