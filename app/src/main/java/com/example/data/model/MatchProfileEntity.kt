package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_profiles")
data class MatchProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val profession: String,
    val location: String,
    val bio: String,
    val photoUrl: String,
    val matchPercentage: Int,
    val isLiked: Boolean = false
)
