package com.thevercet.sever.widget

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.repository.DirectiveRepository
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.judge.data.JudgePolicyConfig
import com.thevercet.sever.judge.data.JudgeWidgetStatus
import com.thevercet.sever.judge.engine.JudgeEventHandler
import com.thevercet.sever.reality.data.RealityCheckEventType
import com.thevercet.sever.reality.data.RealityCheckPriority
import com.thevercet.sever.reality.data.RealityCheckStyle
import com.thevercet.sever.reality.engine.RealityCheckEventHandler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

val judgeStatusKey = stringPreferencesKey("judgeStatus")
val realityStatusKey = stringPreferencesKey("realityStatus")

@HiltWorker
class WidgetUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val monitoredAppRepository: MonitoredAppRepository,
    private val directiveRepository: DirectiveRepository,
    private val settingsRepository: SettingsRepository,
    private val judgeEventHandler: JudgeEventHandler,
    private val realityCheckEventHandler: RealityCheckEventHandler
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val manager = GlanceAppWidgetManager(context)

        return try {
            val apps = monitoredAppRepository.getAllApps().first()
            val totalUsage = apps.sumOf { it.usageToday }
            val totalLimit = apps.sumOf { it.dailyLimit }
            val showFailure = settingsRepository.showFailureOnWidgets.value
            val fontScale = settingsRepository.fontScalePreset.value.scale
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

            val realityArchive = runCatching {
                realityCheckEventHandler.observeArchive().first()
            }.getOrDefault(emptyList())
            val latestUnackedReality = realityArchive.firstOrNull { !it.isAcknowledged }
            val displayReality = latestUnackedReality ?: realityArchive.firstOrNull()
            val pendingRealityCount = realityArchive.count { !it.isAcknowledged }

            val hasRecentCriticalReality = latestUnackedReality != null &&
                latestUnackedReality.priority == RealityCheckPriority.HIGH &&
                now - latestUnackedReality.generatedAt <= 24L * 60L * 60L * 1000L
            val realityLabel = when {
                activeJudgeStatus != JudgeWidgetStatus.ACTIVE_MONITOR -> ""
                hasRecentCriticalReality -> "Check pending"
                else -> ""
            }
            val failure = (showFailure && apps.any { it.dailyLimit > 0L && it.usageToday >= it.dailyLimit }) || judgeFailure

            // Usage & Year widgets
            manager.getGlanceIds(SeverStatusWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                    prefs[judgeStatusKey] = activeJudgeStatus.label
                    prefs[realityStatusKey] = realityLabel
                    prefs[widgetFontScaleKey] = fontScale
                }
                SeverStatusWidget().update(context, glanceId)
            }

            manager.getGlanceIds(SeverLinearWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[totalUsageKey] = totalUsage
                    prefs[totalLimitKey] = totalLimit
                    prefs[failureKey] = failure
                    prefs[judgeStatusKey] = activeJudgeStatus.label
                    prefs[realityStatusKey] = realityLabel
                    prefs[widgetFontScaleKey] = fontScale
                }
                SeverLinearWidget().update(context, glanceId)
            }

            // Directive & The Judge widget
            val directiveIds = manager.getGlanceIds(DirectiveStatusWidget::class.java)
            if (directiveIds.isNotEmpty()) {
                val directives = runCatching { directiveRepository.getAllDirectivesSnapshot() }
                    .getOrDefault(emptyList())
                val activeDirectives = directives.filter { it.status == DirectiveStatus.ACTIVE }
                val score = settingsRepository.disciplineScore.value
                val standing = JudgePolicyConfig.DEFAULT.standingFor(score).label
                val mode = settingsRepository.judgementMode.value.name
                val latestVerdictText = runCatching {
                    judgeEventHandler.observeLatestHistory().first()?.messageText
                }.getOrNull() ?: judgeEventHandler.latestVerdict.value?.text
                val topStreak = activeDirectives.maxOfOrNull { it.currentDayStreak } ?: 0
                val focus = activeDirectives.minByOrNull { it.deadline }
                val focusMeta = if (focus != null) {
                    val remainingMs = (focus.deadline - now).coerceAtLeast(0L)
                    when {
                        remainingMs <= 0L -> "Deadline reached"
                        remainingMs < 24L * 60L * 60L * 1000L -> {
                            val hours = ceil(remainingMs / 3_600_000.0).toInt().coerceAtLeast(1)
                            "Due in ${hours}h · ${focus.directiveClass.displayLabel}"
                        }
                        else -> {
                            val days = ceil(remainingMs / 86_400_000.0).toInt().coerceAtLeast(1)
                            "${days}d left · ${focus.directiveClass.displayLabel}"
                        }
                    }
                } else {
                    "Tap to issue an order"
                }

                directiveIds.forEach { glanceId ->
                    updateAppWidgetState(context, glanceId) { prefs ->
                        prefs[dirScoreKey] = score
                        prefs[dirStandingKey] = standing
                        prefs[dirJudgeModeKey] = mode
                        prefs[dirVerdictKey] = latestVerdictText.orEmpty()
                        prefs[dirActiveCountKey] = activeDirectives.size
                        prefs[dirTopStreakKey] = topStreak
                        prefs[dirFocusTitleKey] = focus?.title ?: "No active directive"
                        prefs[dirFocusMetaKey] = focusMeta
                        prefs[dirIsAlertKey] = judgeFailure || score < 50
                        prefs[widgetFontScaleKey] = fontScale
                    }
                    DirectiveStatusWidget().update(context, glanceId)
                }
            }

            // Reality Check ambient widget
            val rcIds = manager.getGlanceIds(RealityCheckWidget::class.java)
            if (rcIds.isNotEmpty()) {
                val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                rcIds.forEach { glanceId ->
                    updateAppWidgetState(context, glanceId) { prefs ->
                        prefs[rcMessageKey] = displayReality?.messageText.orEmpty()
                        prefs[rcStyleKey] = displayReality?.communicationStyle?.name ?: "OBSERVER"
                        prefs[rcTimeKey] = displayReality?.let { timeFmt.format(Date(it.generatedAt)) }.orEmpty()
                        prefs[rcEventLabelKey] = displayReality?.eventType?.toShortLabel() ?: "AMBIENT MONITOR"
                        prefs[rcIsPendingKey] = latestUnackedReality != null
                        prefs[rcPendingCountKey] = pendingRealityCount
                        prefs[rcIsInterrogatorKey] =
                            displayReality?.communicationStyle == RealityCheckStyle.INTERROGATOR
                        prefs[widgetFontScaleKey] = fontScale
                    }
                    RealityCheckWidget().update(context, glanceId)
                }
            }

            // Year Countdown widgets
            manager.getGlanceIds(YearStatusWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[widgetFontScaleKey] = fontScale
                }
                YearStatusWidget().update(context, glanceId)
            }
            manager.getGlanceIds(YearLinearWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[widgetFontScaleKey] = fontScale
                }
                YearLinearWidget().update(context, glanceId)
            }
            manager.getGlanceIds(YearRemainingWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[widgetFontScaleKey] = fontScale
                }
                YearRemainingWidget().update(context, glanceId)
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun RealityCheckEventType.toShortLabel(): String = when (this) {
        RealityCheckEventType.TIME_INTERVAL_CHECK -> "TIME CHECK"
        RealityCheckEventType.DAY_STARTED -> "MORNING CHECK"
        RealityCheckEventType.DAY_ENDING -> "EVENING CHECK"
        RealityCheckEventType.USAGE_THRESHOLD_50 -> "USAGE · 50%"
        RealityCheckEventType.USAGE_THRESHOLD_75 -> "USAGE · 75%"
        RealityCheckEventType.USAGE_THRESHOLD_90 -> "USAGE · 90%"
        RealityCheckEventType.EXCESSIVE_USAGE -> "EXCESSIVE USAGE"
        RealityCheckEventType.MULTIPLE_APPS_EXHAUSTED -> "LIMITS EXHAUSTED"
        RealityCheckEventType.DIRECTIVE_DEADLINE_7D -> "DEADLINE · 7D"
        RealityCheckEventType.DIRECTIVE_DEADLINE_3D -> "DEADLINE · 3D"
        RealityCheckEventType.DIRECTIVE_DEADLINE_24H -> "DEADLINE · 24H"
        RealityCheckEventType.MULTIPLE_ACTIVE_DIRECTIVES -> "ACTIVE DIRECTIVES"
        RealityCheckEventType.DIRECTIVE_REPEATED_FAILURE -> "REPEATED FAILURE"
        RealityCheckEventType.APP_LIMIT_EXHAUSTED -> "APP EXHAUSTED"
        RealityCheckEventType.APP_SEVERED -> "APP SEVERED"
        RealityCheckEventType.EMERGENCY_OVERRIDE_USED -> "OVERRIDE USED"
        RealityCheckEventType.EMERGENCY_OVERRIDE_EXHAUSTED -> "OVERRIDE EXHAUSTED"
        RealityCheckEventType.REPEATED_ACCESS_ATTEMPTS -> "ACCESS ATTEMPTS"
        RealityCheckEventType.ENFORCEMENT_DISABLED -> "ENFORCEMENT OFF"
        RealityCheckEventType.ACCESSIBILITY_PERMISSION_REVOKED -> "PERMISSION REVOKED"
    }
}
