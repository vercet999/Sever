package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.data.repository.DirectiveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DirectiveViewModel @Inject constructor(
    private val repository: DirectiveRepository
) : ViewModel() {

    val allDirectives: StateFlow<List<Directive>> = repository.getAllDirectives()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun issueDirective(
        title: String,
        description: String,
        category: String,
        threatLevelStr: String,
        startImmediately: Boolean,
        deadlineDateTime: Long
    ) {
        viewModelScope.launch {
            val status = if (startImmediately) DirectiveStatus.ACTIVE else DirectiveStatus.PENDING
            
            val directiveClass = when (category) {
                "Physical" -> DirectiveClass.KINETIC
                "Mental" -> DirectiveClass.COGNITIVE
                "Professional" -> DirectiveClass.PROTOCOL
                "Financial" -> DirectiveClass.ACQUISITION
                "Social" -> DirectiveClass.WELLNESS
                "Restriction" -> DirectiveClass.RESTRICTION
                else -> DirectiveClass.PROTOCOL
            }

            val threatLevel = when (threatLevelStr) {
                "ROUTINE" -> ThreatLevel.LOW
                "IMPORTANT" -> ThreatLevel.ELEVATED
                "SERIOUS" -> ThreatLevel.SEVERE
                "CRITICAL" -> ThreatLevel.CRITICAL
                else -> ThreatLevel.LOW
            }

            val newDirective = Directive(
                id = 0, // Auto-increment handled by Room
                title = title,
                description = description,
                directiveClass = directiveClass,
                threatLevel = threatLevel,
                createdAt = System.currentTimeMillis(),
                startTime = System.currentTimeMillis(), // Default to now
                deadline = deadlineDateTime,
                status = status,
                currentDayStreak = 0,
                currentWeekStreak = 0,
                totalSuccesses = 0,
                totalFailures = 0,
                performanceLog = emptyList()
            )
            repository.addDirective(newDirective)
        }
    }

    fun submitDailyReport(directiveId: Int, completed: Boolean) {
        viewModelScope.launch {
            val currentDirective = repository.getDirectiveById(directiveId).first() ?: return@launch
            
            val newPerformanceLog = currentDirective.performanceLog.toMutableList().apply {
                add(completed)
                if (size > 30) removeAt(0)
            }

            val updatedDirective = if (completed) {
                currentDirective.copy(
                    currentDayStreak = currentDirective.currentDayStreak + 1,
                    totalSuccesses = currentDirective.totalSuccesses + 1,
                    performanceLog = newPerformanceLog
                )
            } else {
                currentDirective.copy(
                    currentDayStreak = 0,
                    totalFailures = currentDirective.totalFailures + 1,
                    performanceLog = newPerformanceLog
                )
            }
            
            repository.updateDirective(updatedDirective)
        }
    }

    fun deleteDirective(directiveId: Int) {
        viewModelScope.launch {
            repository.deleteDirectiveById(directiveId)
        }
    }
}
