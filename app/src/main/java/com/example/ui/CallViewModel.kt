package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CallSessionEntity
import com.example.data.model.UserEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CallUiState(
    val session: CallSessionEntity? = null,
    val userBalance: Double = 0.0,
    val elapsedSeconds: Long = 0,
    val isMuted: Boolean = false,
    val isCameraOn: Boolean = true,
    val isSpeakerOn: Boolean = true,
    val isZeroBalanceWarning: Boolean = false,
    val warningSecondsRemaining: Int = 10,
    val isCallEndedDueToZeroBalance: Boolean = false
)

class CallViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallUiState())
    val uiState: StateFlow<CallUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var billingJob: Job? = null
    private var zeroBalanceJob: Job? = null

    fun initCall(sessionId: String, userId: String) {
        viewModelScope.launch {
            val user = repository.getUser(userId)
            _uiState.value = _uiState.value.copy(userBalance = user?.walletBalance ?: 0.0)

            repository.getUserCallSessionsFlow(userId).collect { sessions ->
                val current = sessions.find { it.id == sessionId }
                if (current != null) {
                    _uiState.value = _uiState.value.copy(session = current)
                    if (timerJob == null) startTimers(sessionId)
                }
            }
        }
    }

    private fun startTimers(sessionId: String) {
        // 1. Elapsed Seconds Timer
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    elapsedSeconds = _uiState.value.elapsedSeconds + 1
                )
            }
        }

        // 2. Billing Tick (simulates 60s per-minute deduction or accelerated for interactive testing)
        billingJob = viewModelScope.launch {
            while (true) {
                delay(15000) // 15s per-minute simulation step for real-time responsiveness
                val (updatedSession, remainingBalance) = repository.processCallTick(sessionId)
                _uiState.value = _uiState.value.copy(
                    session = updatedSession,
                    userBalance = remainingBalance
                )

                // Check for ₹0 balance cutoff
                if (remainingBalance <= 0.0 && !_uiState.value.isZeroBalanceWarning) {
                    triggerZeroBalanceWarning(sessionId)
                }
            }
        }
    }

    private fun triggerZeroBalanceWarning(sessionId: String) {
        _uiState.value = _uiState.value.copy(
            isZeroBalanceWarning = true,
            warningSecondsRemaining = 10
        )

        zeroBalanceJob = viewModelScope.launch {
            for (i in 10 downTo 1) {
                _uiState.value = _uiState.value.copy(warningSecondsRemaining = i)
                delay(1000)
            }
            // Auto-end call if balance still <= 0
            if (_uiState.value.userBalance <= 0.0) {
                endCall(sessionId)
                _uiState.value = _uiState.value.copy(
                    isZeroBalanceWarning = false,
                    isCallEndedDueToZeroBalance = true
                )
            } else {
                _uiState.value = _uiState.value.copy(isZeroBalanceWarning = false)
            }
        }
    }

    fun addQuickBalance(userId: String, amount: Double) {
        viewModelScope.launch {
            repository.addWalletBalance(userId, amount)
            val updatedUser = repository.getUser(userId)
            val newBalance = updatedUser?.walletBalance ?: 0.0
            _uiState.value = _uiState.value.copy(
                userBalance = newBalance,
                isZeroBalanceWarning = false
            )
            zeroBalanceJob?.cancel()
        }
    }

    fun toggleMute() {
        _uiState.value = _uiState.value.copy(isMuted = !_uiState.value.isMuted)
    }

    fun toggleCamera() {
        _uiState.value = _uiState.value.copy(isCameraOn = !_uiState.value.isCameraOn)
    }

    fun toggleSpeaker() {
        _uiState.value = _uiState.value.copy(isSpeakerOn = !_uiState.value.isSpeakerOn)
    }

    fun endCall(sessionId: String) {
        timerJob?.cancel()
        billingJob?.cancel()
        zeroBalanceJob?.cancel()

        viewModelScope.launch {
            repository.endCallSession(sessionId)
        }
    }

    fun dismissCallEndedDialog() {
        _uiState.value = _uiState.value.copy(isCallEndedDueToZeroBalance = false)
    }
}
