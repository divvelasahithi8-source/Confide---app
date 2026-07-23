package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CallSessionEntity
import com.example.data.model.CoachEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CoachStats(
    val weekEarnings: Double = 4850.0,
    val minutesServed: Int = 320,
    val sessionCount: Int = 24,
    val allTimeEarnings: Double = 38200.0
)

class CoachDashboardViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    private val _coachId = MutableStateFlow("c1")
    val coachId: StateFlow<String> = _coachId.asStateFlow()

    val coachProfile: StateFlow<CoachEntity?> = _coachId.flatMapLatest { id ->
        repository.getCoachByIdFlow(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val activeSession: StateFlow<CallSessionEntity?> = _coachId.flatMapLatest { id ->
        repository.getActiveCoachSessionFlow(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val recentSessions: StateFlow<List<CallSessionEntity>> = _coachId.flatMapLatest { id ->
        repository.getCoachCallSessionsFlow(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _stats = MutableStateFlow(CoachStats())
    val stats: StateFlow<CoachStats> = _stats.asStateFlow()

    fun toggleAvailability(coach: CoachEntity) {
        val newStatus = if (coach.callStatus == "available") "away" else "available"
        viewModelScope.launch {
            repository.updateCoachAvailability(coach.id, newStatus)
        }
    }

    fun endActiveSession(sessionId: String) {
        viewModelScope.launch {
            repository.endCallSession(sessionId)
        }
    }
}
