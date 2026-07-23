package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_sessions")
data class CallSessionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String,
    val coachName: String,
    val coachPhoto: String,
    val mode: String, // "audio", "video", "chat"
    val roomId: String,
    val ratePerMinute: Int,
    val startedAt: Long,
    val endedAt: Long? = null,
    val minutesBilled: Int = 0,
    val amountCharged: Double = 0.0,
    val isEnded: Boolean = false
)
