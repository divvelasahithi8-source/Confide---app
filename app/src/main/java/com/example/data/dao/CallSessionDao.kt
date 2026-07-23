package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CallSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CallSessionDao {
    @Query("SELECT * FROM call_sessions WHERE userId = :userId ORDER BY startedAt DESC")
    fun getUserCallSessionsFlow(userId: String): Flow<List<CallSessionEntity>>

    @Query("SELECT * FROM call_sessions WHERE coachId = :coachId ORDER BY startedAt DESC")
    fun getCoachCallSessionsFlow(coachId: String): Flow<List<CallSessionEntity>>

    @Query("SELECT * FROM call_sessions WHERE id = :id LIMIT 1")
    fun getCallSessionByIdFlow(id: String): Flow<CallSessionEntity?>

    @Query("SELECT * FROM call_sessions WHERE id = :id LIMIT 1")
    suspend fun getCallSessionById(id: String): CallSessionEntity?

    @Query("SELECT * FROM call_sessions WHERE coachId = :coachId AND isEnded = 0 LIMIT 1")
    fun getActiveCoachSessionFlow(coachId: String): Flow<CallSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallSession(session: CallSessionEntity)

    @Update
    suspend fun updateCallSession(session: CallSessionEntity)
}
