package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CoachEntity
import com.example.data.model.UserEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class WalletDialogState {
    object None : WalletDialogState()
    data class NoBalance(val requiredMinAmount: Double, val mode: String, val coachName: String) : WalletDialogState()
    data class LowBalance(val currentBalance: Double, val mode: String, val coach: CoachEntity) : WalletDialogState()
}

class CafeViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val coaches: StateFlow<List<CoachEntity>> = _selectedCategory.flatMapLatest { category ->
        repository.getCoachesByCategoryFlow(category)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _walletDialogState = MutableStateFlow<WalletDialogState>(WalletDialogState.None)
    val walletDialogState: StateFlow<WalletDialogState> = _walletDialogState.asStateFlow()

    private val _activeCallSessionId = MutableStateFlow<String?>(null)
    val activeCallSessionId: StateFlow<String?> = _activeCallSessionId.asStateFlow()

    private val _activeChatRoom = MutableStateFlow<Pair<String, CoachEntity>?>(null)
    val activeChatRoom: StateFlow<Pair<String, CoachEntity>?> = _activeChatRoom.asStateFlow()

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun dismissWalletDialog() {
        _walletDialogState.value = WalletDialogState.None
    }

    fun attemptStartSession(
        user: UserEntity?,
        coach: CoachEntity,
        mode: String // "audio", "video", "chat"
    ) {
        if (user == null) return
        
        val requiredRate = when (mode) {
            "audio" -> coach.audioRate.toDouble()
            "video" -> coach.videoRate.toDouble()
            "chat" -> coach.chatRate.toDouble()
            else -> coach.audioRate.toDouble()
        }

        val balance = user.walletBalance

        // 1. No Balance check (< 1 minute rate)
        if (balance < requiredRate) {
            _walletDialogState.value = WalletDialogState.NoBalance(
                requiredMinAmount = requiredRate,
                mode = mode,
                coachName = coach.name
            )
            return
        }

        // 2. Low Balance check (< 2 minutes rate)
        if (balance < (requiredRate * 2)) {
            _walletDialogState.value = WalletDialogState.LowBalance(
                currentBalance = balance,
                mode = mode,
                coach = coach
            )
            return
        }

        // 3. Sufficient balance -> start session directly
        startSessionConfirmed(user.id, coach, mode)
    }

    fun startSessionConfirmed(userId: String, coach: CoachEntity, mode: String) {
        _walletDialogState.value = WalletDialogState.None
        viewModelScope.launch {
            val session = repository.startCallSession(userId, coach, mode)
            if (mode == "chat") {
                _activeChatRoom.value = Pair(session.roomId, coach)
            } else {
                _activeCallSessionId.value = session.id
            }
        }
    }

    fun clearActiveCall() {
        _activeCallSessionId.value = null
    }

    fun clearActiveChat() {
        _activeChatRoom.value = null
    }

    fun addDemoWalletCredit(userId: String, amount: Double) {
        viewModelScope.launch {
            repository.addWalletBalance(userId, amount)
        }
    }
}
