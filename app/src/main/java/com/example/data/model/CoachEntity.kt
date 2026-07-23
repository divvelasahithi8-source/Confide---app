package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coaches")
data class CoachEntity(
    @PrimaryKey val id: String,
    val name: String,
    val photoUrl: String,
    val category: String, // "Coach", "Astrologer", "Listener"
    val rating: Double,
    val reviewCount: Int,
    val responseTime: String,
    val quote: String,
    val isVerified: Boolean = true,
    val callStatus: String = "available", // "available", "busy", "away"
    val busySince: Long? = null,
    val audioRate: Int = 10,
    val videoRate: Int = 18,
    val chatRate: Int = 6,
    val estimatedFreeInMinutes: Int = 15
)
