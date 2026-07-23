package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val walletBalance: Double = 100.0,
    val role: String = "user", // "user" or "coach"
    val coachId: String? = null,
    val claimedFreeBalance: Boolean = true
)
