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
        val glanceIds = manager.getGlanceIds(YearProgressWidget::class.java)

        return try {
            val apps = monitoredAppRepository.getAllApps().first()
            val totalUsage = apps.sumOf { it.usageToday }
            val totalLimit = apps.sumOf { it.dailyLimit }

            glanceIds.forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                }
                YearProgressWidget().update(context, glanceId)
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}