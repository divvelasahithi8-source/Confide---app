package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CoachEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    private val _currentRoomId = MutableStateFlow<String?>(null)
    val currentRoomId: StateFlow<String?> = _currentRoomId.asStateFlow()

    private val _currentCoach = MutableStateFlow<CoachEntity?>(null)
    val currentCoach: StateFlow<CoachEntity?> = _currentCoach.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = _currentRoomId.flatMapLatest { roomId ->
        if (roomId != null) repository.getChatMessagesFlow(roomId)
        else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private var autoReplyJob: Job? = null

    fun setRoom(roomId: String, coach: CoachEntity) {
        _currentRoomId.value = roomId
        _currentCoach.value = coach
    }

    fun sendMessage(senderId: String, senderName: String, content: String) {
        val roomId = _currentRoomId.value ?: return
        val coach = _currentCoach.value
        viewModelScope.launch {
            repository.sendMessage(roomId, senderId, senderName, content)

            // Simulate intelligent coach reply
            if (coach != null) {
                autoReplyJob?.cancel()
                autoReplyJob = viewModelScope.launch {
                    delay(2500)
                    val reply = when {
                        content.contains("price", ignoreCase = true) || content.contains("rate", ignoreCase = true) ->
                            "Our rates are ₹6/min for chat, ₹10/min for audio, and ₹18/min for video. You can recharge anytime!"
                        content.contains("marriage", ignoreCase = true) || content.contains("kundali", ignoreCase = true) ->
                            "Marriage is a sacred union of values. I'd be happy to analyze your compatibility in detail!"
                        else -> "Thank you for sharing that with me. What specific guidance are you seeking today?"
                    }
                    repository.sendMessage(roomId, coach.id, coach.name, reply)
                }
            }
        }
    }
}
