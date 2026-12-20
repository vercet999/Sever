package com.thevercet.sever.ui.viewmodel

import android.app.Application
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MonitorViewModel @Inject constructor(
    private val repository: MonitoredAppRepository,
    private val settingsRepository: SettingsRepository,
    private val application: Application
) : ViewModel() {

    private val _state = MutableStateFlow(MonitorScreenState())
    val state: StateFlow<MonitorScreenState> = _state.asStateFlow()

    init {
        updateDaysRemaining()
        viewModelScope.launch {
            repository.getAllApps().collect { apps ->
                val totalUsage = apps.sumOf { it.usageToday }
                val totalLimit = apps.sumOf { it.dailyLimit }
                _state.value = _state.value.copy(
                    monitoredApps = apps.map {
                        MonitoredApp(
                            name = it.appName,
                            packageName = it.packageName,
                            icon = getAppIcon(it.packageName),
                            remainingTime = formatTime(it.dailyLimit - it.usageToday),
                            progress = (it.usageToday.toFloat() / it.dailyLimit.toFloat()).coerceIn(0f, 1f),
                            state = if (it.usageToday >= it.dailyLimit) AppState.SEVERED else AppState.ACTIVE,
                            overrideUsed = it.overrideUsed,
                            dailyLimitMillis = it.dailyLimit,
                            usageToday = it.usageToday
                        )
                    },
                    totalUsage = totalUsage,
                    totalLimit = totalLimit
                )
            }
        }
        viewModelScope.launch {
            settingsRepository.overrideBlockedUntil.collect { until ->
                _state.value = _state.value.copy(overrideBlockedUntil = until)
            }
        }
        viewModelScope.launch {
            settingsRepository.lockdownUntil.collect { until ->
                _state.value = _state.value.copy(lockdownUntil = until)
            }
        }
    }

    private fun updateDaysRemaining() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        _state.value = _state.value.copy(daysRemaining = daysInYear - dayOfYear)
    }

    private fun getAppIcon(packageName: String): Drawable? {
        return try {
            application.packageManager.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    fun addMonitoredApps(apps: Set<AppInfo>) {
        viewModelScope.launch {
            val defaultLimitMillis = settingsRepository.defaultDailyCapMinutes.value * 60_000L
            apps.forEach { appInfo ->
                val monitoredApp = com.thevercet.sever.data.database.MonitoredApp(
                    packageName = appInfo.packageName,
                    appName = appInfo.name,
                    dailyLimit = defaultLimitMillis
                )
                repository.insertApp(monitoredApp)
            }
            WidgetUpdateScheduler.refreshNow(application)
        }
    }

    fun removeMonitoredApp(packageName: String) {
        viewModelScope.launch {
            repository.getApp(packageName)?.let {
                repository.deleteApp(it)
            }
            WidgetUpdateScheduler.refreshNow(application)
        }
    }

    fun updateAppLimit(packageName: String, minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyLimit(packageName, minutes * 60_000L)
            WidgetUpdateScheduler.refreshNow(application)
        }
    }

    fun grantExtraTime(packageName: String) {
        viewModelScope.launch {
            repository.grantOverrideTime(packageName)
            WidgetUpdateScheduler.refreshNow(application)
        }
    }

    private fun formatTime(millis: Long): String {
        val safeMillis = millis.coerceAtLeast(0L)
        val totalSeconds = safeMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(java.util.Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }
}

data class MonitorScreenState(
    val daysRemaining: Int = 365,
    val totalAllocation: String = "15:00",
    val monitoredApps: List<MonitoredApp> = emptyList(),
    val totalUsage: Long = 0,
    val totalLimit: Long = 0,
    val overrideBlockedUntil: Long = 0L,
    val lockdownUntil: Long = 0L
)

data class MonitoredApp(
    val name: String,
    val packageName: String,
    val icon: Drawable?,
    val remainingTime: String,
    val progress: Float,
    val state: AppState,
    val overrideUsed: Boolean = false,
    val dailyLimitMillis: Long = 15 * 60 * 1000L,
    val usageToday: Long = 0L
)

enum class AppState {
    ACTIVE,
    SEVERED
}
