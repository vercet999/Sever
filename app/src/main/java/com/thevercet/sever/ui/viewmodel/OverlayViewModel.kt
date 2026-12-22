package com.thevercet.sever.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.judge.engine.JudgeEventHandler
import com.thevercet.sever.util.DateUtils
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class OverlayViewModel @Inject constructor(
    private val repository: MonitoredAppRepository,
    private val settingsRepository: SettingsRepository,
    private val judgeEventHandler: JudgeEventHandler,
    private val realityCheckEventHandler: com.thevercet.sever.reality.engine.RealityCheckEventHandler,
    private val application: Application
) : ViewModel() {

    private val _remainingTime = MutableStateFlow(0L)
    val remainingTime = _remainingTime.asStateFlow()

    private val _overrideUsed = MutableStateFlow(false)
    val overrideUsed = _overrideUsed.asStateFlow()

    private val _overrideBlocked = MutableStateFlow(false)
    val overrideBlocked = _overrideBlocked.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _remainingTime.value = getRemainingTimeUntilReset()
                _overrideBlocked.value = settingsRepository.isOverrideBlocked() ||
                    settingsRepository.isLockdownActive()
                delay(1000)
            }
        }
    }

    fun loadApp(packageName: String) {
        viewModelScope.launch {
            _overrideUsed.value = repository.getApp(packageName)?.overrideUsed ?: true
            _overrideBlocked.value = settingsRepository.isOverrideBlocked() ||
                settingsRepository.isLockdownActive()
        }
    }

    fun grantExtraTime(packageName: String, onGranted: () -> Unit) {
        viewModelScope.launch {
            val app = repository.getApp(packageName)
            val appName = app?.appName ?: packageName
            val cycleDate = DateUtils.localDayIndex(
                resetHour = settingsRepository.resetHour.value,
                resetMinute = settingsRepository.resetMinute.value
            )
            if (settingsRepository.isOverrideBlocked() || settingsRepository.isLockdownActive()) {
                _overrideBlocked.value = true
                runCatching { judgeEventHandler.onEmergencyOverrideExhausted(packageName, appName, cycleDate) }
                runCatching {
                    realityCheckEventHandler.notifyJudgeVerdictDelivered()
                    realityCheckEventHandler.onEmergencyOverrideExhausted(packageName, appName, cycleDate)
                }
                return@launch
            }
            val granted = repository.grantOverrideTime(packageName)
            if (granted) {
                _overrideUsed.value = true
                WidgetUpdateScheduler.refreshNow(application)
                runCatching { judgeEventHandler.onEmergencyOverrideUsed(packageName, appName, cycleDate) }
                runCatching {
                    realityCheckEventHandler.notifyJudgeVerdictDelivered()
                    realityCheckEventHandler.onEmergencyOverrideUsed(packageName, appName, cycleDate)
                }
                onGranted()
            } else {
                _overrideUsed.value = repository.getApp(packageName)?.overrideUsed ?: true
                runCatching { judgeEventHandler.onEmergencyOverrideExhausted(packageName, appName, cycleDate) }
                runCatching {
                    realityCheckEventHandler.notifyJudgeVerdictDelivered()
                    realityCheckEventHandler.onEmergencyOverrideExhausted(packageName, appName, cycleDate)
                }
            }
        }
    }

    private fun getRemainingTimeUntilReset(): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settingsRepository.resetHour.value)
            set(Calendar.MINUTE, settingsRepository.resetMinute.value)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!target.after(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
    }
}
