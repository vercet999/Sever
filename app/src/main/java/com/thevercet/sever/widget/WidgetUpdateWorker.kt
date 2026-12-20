package com.thevercet.sever.widget

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.judge.data.JudgeWidgetStatus
import com.thevercet.sever.judge.engine.JudgeEventHandler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

val judgeStatusKey = stringPreferencesKey("judgeStatus")

@HiltWorker
class WidgetUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val monitoredAppRepository: MonitoredAppRepository,
    private val settingsRepository: SettingsRepository,
    private val judgeEventHandler: JudgeEventHandler
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val manager = GlanceAppWidgetManager(context)

        return try {
            val apps = monitoredAppRepository.getAllApps().first()
            val totalUsage = apps.sumOf { it.usageToday }
            val totalLimit = apps.sumOf { it.dailyLimit }
            val showFailure = settingsRepository.showFailureOnWidgets.value
            val judgeState = judgeEventHandler.widgetState.value
            val now = System.currentTimeMillis()
            val activeJudgeStatus = if (showFailure && judgeState != null && judgeState.expiresAt > now) {
                judgeState.status
            } else {
                JudgeWidgetStatus.ACTIVE_MONITOR
            }
            val judgeFailure = showFailure && (
                activeJudgeStatus == JudgeWidgetStatus.STREAK_SEVERED ||
                    activeJudgeStatus == JudgeWidgetStatus.CRITICAL_FAILURE
                )
            val failure = (showFailure && apps.any { it.dailyLimit > 0L && it.usageToday >= it.dailyLimit }) || judgeFailure

            manager.getGlanceIds(SeverStatusWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                    prefs[judgeStatusKey] = activeJudgeStatus.label
                }
                SeverStatusWidget().update(context, glanceId)
            }

            manager.getGlanceIds(SeverLinearWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                    prefs[judgeStatusKey] = activeJudgeStatus.label
                }
                SeverLinearWidget().update(context, glanceId)
            }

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
