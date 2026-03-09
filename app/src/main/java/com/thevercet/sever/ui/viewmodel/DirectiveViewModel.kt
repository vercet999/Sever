package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.local.DirectiveEntity
import com.thevercet.sever.data.repository.DirectiveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DirectiveViewModel @Inject constructor(
    private val repository: DirectiveRepository
) : ViewModel() {

    val allDirectives: StateFlow<List<DirectiveEntity>> = repository.allDirectives
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun issueDirective(
        title: String,
        note: String,
        category: String,
        threatLevel: String,
        startImmediately: Boolean,
        startDateTime: Long?,
        deadlineDateTime: Long
    ) {
        viewModelScope.launch {
            val status = if (startImmediately) "ACTIVE" else "PENDING"
            val newDirective = DirectiveEntity(
                title = title,
                note = note,
                category = category,
                threatLevel = threatLevel,
                startImmediately = startImmediately,
                startDateTime = startDateTime,
                deadlineDateTime = deadlineDateTime,
                status = status
            )
            repository.insert(newDirective)
        }
    }

    fun deleteDirective(directive: DirectiveEntity) {
        viewModelScope.launch {
            repository.delete(directive)
        }
    }
}
