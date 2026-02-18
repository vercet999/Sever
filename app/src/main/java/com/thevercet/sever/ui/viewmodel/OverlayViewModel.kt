package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.repository.MonitoredAppRepository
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
    private val repository: MonitoredAppRepository
) : ViewModel() {

    private val _remainingTime = MutableStateFlow(0L)
    val remainingTime = _remainingTime.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _remainingTime.value = getRemainingTimeUntilMidnight()
                delay(1000)
            }
        }
    }

    fun grantExtraTime(packageName: String) {
        viewModelScope.launch {
            val app = repository.getApp(packageName)
            if (app != null) {
                // Add 5 minutes to the daily limit
                val newLimit = app.dailyLimit + 300000
                repository.updateApp(app.copy(dailyLimit = newLimit))
            }
        }
    }

    private fun getRemainingTimeUntilMidnight(): Long {
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis - now
    }
}