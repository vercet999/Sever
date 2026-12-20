package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.local.DailyReport
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.data.repository.DirectiveRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.domain.DailyReportResult
import com.thevercet.sever.domain.DirectiveEngine
import com.thevercet.sever.domain.JudgeMessages
import com.thevercet.sever.domain.JudgeSignal
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.judge.data.JudgeHistoryEntity
import com.thevercet.sever.judge.data.JudgeVerdict
import com.thevercet.sever.judge.engine.JudgeEventHandler
import com.thevercet.sever.util.DateUtils
import com.thevercet.sever.util.DirectiveScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DirectiveViewModel @Inject constructor(
    private val repository: DirectiveRepository,
    private val settingsRepository: SettingsRepository,
    private val directiveEngine: DirectiveEngine,
    private val directiveScheduler: DirectiveScheduler,
    private val judgeEventHandler: JudgeEventHandler
) : ViewModel() {

    val allDirectives: StateFlow<List<Directive>> = repository.getAllDirectives()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allReports: StateFlow<List<DailyReport>> = repository.getAllReports()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val disciplineScore: StateFlow<Int> = settingsRepository.disciplineScore
    val judgementMode: StateFlow<JudgementMode> = settingsRepository.judgementMode
    val resetHour: StateFlow<Int> = settingsRepository.resetHour
    val resetMinute: StateFlow<Int> = settingsRepository.resetMinute

    val currentCycleDay: StateFlow<Long> = combine(resetHour, resetMinute) { hour, minute ->
        DateUtils.localDayIndex(resetHour = hour, resetMinute = minute)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = directiveEngine.currentCycleDay()
    )

    private val latestPersistedJudgeEntry: StateFlow<JudgeHistoryEntity?> =
        judgeEventHandler.observeLatestHistory()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val judgeFooterMessage: StateFlow<String> = combine(
        latestPersistedJudgeEntry,
        judgementMode,
        disciplineScore,
        settingsRepository.lastJudgeEvent,
        settingsRepository.lastJudgeCycle,
        allReports,
        currentCycleDay
    ) { values ->
        val history = values[0] as JudgeHistoryEntity?
        if (history != null && history.messageText.isNotBlank()) {
            return@combine history.messageText
        }
        val mode = values[1] as JudgementMode
        val score = values[2] as Int
        val lastEventRaw = values[3] as String?
        val lastEventCycle = values[4] as Long
        @Suppress("UNCHECKED_CAST")
        val reports = values[5] as List<DailyReport>
        val cycle = values[6] as Long
        val signal = lastEventRaw?.let { runCatching { JudgeSignal.valueOf(it) }.getOrNull() }
        JudgeMessages.selectFooterMessage(
            mode = mode,
            disciplineScore = score,
            lastEvent = signal,
            lastEventCycle = lastEventCycle,
            currentCycle = cycle,
            recentReports = reports
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Awaiting directive execution."
    )

    /**
     * Strictly scoped Judge message stream for a single directive's Briefing Room.
     */
    fun observeJudgeMessageForDirective(directiveId: Int): Flow<String?> =
        judgeEventHandler.observeLatestHistoryForDirective(directiveId)
            .map { it?.messageText }

    private val _lastReportVerdict = MutableStateFlow<JudgeVerdict?>(null)
    val lastReportVerdict: StateFlow<JudgeVerdict?> = _lastReportVerdict.asStateFlow()

    fun clearLastReportVerdict() {
        _lastReportVerdict.value = null
    }

    private val _pendingDeletionDirective = MutableStateFlow<Directive?>(null)
    val pendingDeletionDirective: StateFlow<Directive?> = _pendingDeletionDirective.asStateFlow()

    private var pendingDeletionJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching { directiveEngine.reconcileAllActiveDirectives() }
        }
    }

    fun issueDirective(
        title: String,
        description: String,
        directiveClass: DirectiveClass,
        threatLevel: ThreatLevel,
        startTime: Long,
        deadlineDateTime: Long
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val status = if (startTime <= now) DirectiveStatus.ACTIVE else DirectiveStatus.PENDING

            val newDirective = Directive(
                id = 0,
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
            val saved = newDirective.copy(id = id)
            directiveScheduler.scheduleForDirective(saved)
            runCatching { judgeEventHandler.onDirectiveCreated(saved) }
        }
    }

    fun submitDailyReport(
        directiveId: Int,
        completed: Boolean,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val detail = directiveEngine.submitDailyReportWithVerdict(directiveId, completed)
            if (detail.result == DailyReportResult.SUCCESS) {
                directiveScheduler.reconcileAll()
                _lastReportVerdict.value = detail.verdict
            }
            onResult(detail.result == DailyReportResult.SUCCESS)
        }
    }

    fun requestDeleteDirective(directive: Directive) {
        val previousPending = _pendingDeletionDirective.value
        pendingDeletionJob?.cancel()
        pendingDeletionJob = null

        if (previousPending != null && previousPending.id != directive.id) {
            viewModelScope.launch { deleteDirectiveNow(previousPending.id) }
        }

        _pendingDeletionDirective.value = directive
        pendingDeletionJob = viewModelScope.launch {
            delay(UNDO_DELETE_DELAY_MS)
            if (_pendingDeletionDirective.value?.id == directive.id) {
                _pendingDeletionDirective.value = null
                deleteDirectiveNow(directive.id)
            }
        }
    }

    fun undoDeleteDirective() {
        pendingDeletionJob?.cancel()
        pendingDeletionJob = null
        _pendingDeletionDirective.value = null
    }

    private suspend fun deleteDirectiveNow(directiveId: Int) {
        directiveScheduler.cancelForDirective(directiveId)
        repository.deleteDirectiveById(directiveId)
    }

    companion object {
        const val UNDO_DELETE_DELAY_MS = 5_000L
    }
}
