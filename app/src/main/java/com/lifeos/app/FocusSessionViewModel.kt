
package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FocusSessionViewModel(
    private val repository: FocusSessionRepository
) : ViewModel() {

    val allSessions = repository.allSessions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val completedSessions = repository.completedSessions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val incompleteSessions = repository.incompleteSessions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val totalFocusMinutes = repository.totalFocusMinutes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val completedSessionCount = repository.completedSessionCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val completedBreakCount = repository.completedBreakCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val totalBreakMinutes = repository.totalBreakMinutes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    fun getFocusMinutesBetween(
        startTime: Long,
        endTime: Long
    ): Flow<Int> {
        return repository.getFocusMinutesBetween(
            startTime,
            endTime
        )
    }

    private val _secondsRemaining = MutableStateFlow(0)
    val secondsRemaining = _secondsRemaining.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _sessionTitle = MutableStateFlow("Focus Session")
    val sessionTitle = _sessionTitle.asStateFlow()

    private var selectedDuration = 0
    private var selectedSessionType = "Focus"

    private var sessionStartedAt = 0L
    private var endTimeMillis = 0L

    private var timerJob: Job? = null

    fun startTimer(
        title: String,
        durationMinutes: Int,
        sessionType: String = "Focus"
    ) {
        if (_isRunning.value || durationMinutes <= 0) return

        if (sessionStartedAt == 0L) {
            selectedDuration = durationMinutes
            selectedSessionType = sessionType
            sessionStartedAt = System.currentTimeMillis()
            _sessionTitle.value = title
            _secondsRemaining.value = durationMinutes * 60
        }

        if (_secondsRemaining.value <= 0) return

        endTimeMillis = System.currentTimeMillis() +
            (_secondsRemaining.value * 1000L)

        _isRunning.value = true

        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (_isRunning.value) {
                val remainingMillis =
                    endTimeMillis - System.currentTimeMillis()

                val remainingSeconds =
                    ((remainingMillis + 999) / 1000)
                        .coerceAtLeast(0L)
                        .toInt()

                _secondsRemaining.value = remainingSeconds

                if (remainingMillis <= 0) {
                    _secondsRemaining.value = 0
                    _isRunning.value = false
                    saveCompletedSession()
                    break
                }

                delay(200)
            }
        }
    }

    fun pauseTimer() {
        if (!_isRunning.value) return

        val remainingMillis =
            (endTimeMillis - System.currentTimeMillis())
                .coerceAtLeast(0L)

        _secondsRemaining.value =
            ((remainingMillis + 999) / 1000).toInt()

        timerJob?.cancel()
        timerJob = null

        _isRunning.value = false
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null

        _isRunning.value = false
        _secondsRemaining.value = 0

        _sessionTitle.value = "Focus Session"

        selectedDuration = 0
        selectedSessionType = "Focus"
        sessionStartedAt = 0L
        endTimeMillis = 0L
    }

    private fun saveCompletedSession() {
        val duration = selectedDuration
        val title = _sessionTitle.value
        val type = selectedSessionType
        val startTime = sessionStartedAt

        if (duration <= 0 || startTime == 0L) return

        viewModelScope.launch {
            repository.insert(
                FocusSessionEntity(
                    title = title,
                    durationMinutes = duration,
                    completedMinutes = duration,
                    sessionType = type,
                    isCompleted = true,
                    startedAt = startTime,
                    completedAt = System.currentTimeMillis()
                )
            )

            resetTimer()
        }
    }

    fun deleteSession(session: FocusSessionEntity) {
        viewModelScope.launch {
            repository.delete(session)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}

class FocusSessionViewModelFactory(
    private val repository: FocusSessionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                FocusSessionViewModel::class.java
            )
        ) {
            return FocusSessionViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
