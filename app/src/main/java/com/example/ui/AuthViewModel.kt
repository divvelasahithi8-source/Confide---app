package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UserEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    private val _currentUserId = MutableStateFlow("user_demo")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId.flatMapLatest { userId ->
        if (userId.isNotEmpty()) repository.getUserFlow(userId)
        else flowOf(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun login(email: String, role: String) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _currentUserId.value = existing.id
            } else {
                val newId = if (role == "coach") "coach_demo_user" else "user_demo"
                val name = if (role == "coach") "Dr. Priya Sharma" else email.substringBefore("@").replaceFirstChar { it.uppercase() }
                val newUser = UserEntity(
                    id = newId,
                    email = email,
                    name = name,
                    walletBalance = if (role == "coach") 4850.0 else 100.0,
                    role = role,
                    coachId = if (role == "coach") "c1" else null,
                    claimedFreeBalance = true
                )
                repository.insertUser(newUser)
                _currentUserId.value = newId
            }
        }
    }

    fun switchRole(targetRole: String) {
        viewModelScope.launch {
            if (targetRole == "coach") {
                _currentUserId.value = "coach_demo_user"
            } else {
                _currentUserId.value = "user_demo"
            }
        }
    }

    fun claimFreeWallet() {
        viewModelScope.launch {
            val user = currentUser.value
            if (user != null && !user.claimedFreeBalance) {
                repository.addWalletBalance(user.id, 100.0)
                repository.insertUser(user.copy(claimedFreeBalance = true))
            }
        }
    }
}
