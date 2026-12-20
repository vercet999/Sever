package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.data.repository.DirectiveRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.domain.DailyReportResult
import com.thevercet.sever.domain.DirectiveEngine
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.util.DirectiveScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DirectiveViewModel @Inject constructor(
    private val repository: DirectiveRepository,
    private val settingsRepository: SettingsRepository,
    private val directiveEngine: DirectiveEngine,
    private val directiveScheduler: DirectiveScheduler
) : ViewModel() {

    val allDirectives: StateFlow<List<Directive>> = repository.getAllDirectives()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val disciplineScore: StateFlow<Int> = settingsRepository.disciplineScore
    val judgementMode: StateFlow<JudgementMode> = settingsRepository.judgementMode

    fun issueDirective(
        title: String,
        description: String,
        category: String,
        threatLevelStr: String,
        startTime: Long,
        deadlineDateTime: Long
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val status = if (startTime <= now) DirectiveStatus.ACTIVE else DirectiveStatus.PENDING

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
                createdAt = now,
                startTime = startTime,
                deadline = deadlineDateTime,
                status = status,
                currentDayStreak = 0,
                currentWeekStreak = 0,
                totalSuccesses = 0,
                totalFailures = 0,
                performanceLog = emptyList()
            )
            val id = repository.addDirective(newDirective)
            directiveScheduler.scheduleForDirective(newDirective.copy(id = id))
        }
    }

    fun submitDailyReport(
        directiveId: Int,
        completed: Boolean,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = directiveEngine.submitDailyReport(directiveId, completed)
            if (result == DailyReportResult.SUCCESS) {
                directiveScheduler.reconcileAll()
            }
            onResult(result == DailyReportResult.SUCCESS)
        }
    }

    fun deleteDirective(directiveId: Int) {
        viewModelScope.launch {
            directiveScheduler.cancelForDirective(directiveId)
            repository.deleteDirectiveById(directiveId)
        }
    }
}
