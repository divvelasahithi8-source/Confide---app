package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.MatchProfileEntity
import com.example.data.repository.ConfideRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MatchProfilesViewModel(
    private val repository: ConfideRepository
) : ViewModel() {

    val profiles: StateFlow<List<MatchProfileEntity>> = repository.getAllMatchProfilesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleLike(profile: MatchProfileEntity) {
        viewModelScope.launch {
            repository.toggleLikeMatchProfile(profile.id, !profile.isLiked)
        }
    }
}
