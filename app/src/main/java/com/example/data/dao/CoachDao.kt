package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CoachEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoachDao {
    @Query("SELECT * FROM coaches")
    fun getAllCoachesFlow(): Flow<List<CoachEntity>>

    @Query("SELECT * FROM coaches WHERE category = :category")
    fun getCoachesByCategoryFlow(category: String): Flow<List<CoachEntity>>

    @Query("SELECT * FROM coaches WHERE id = :id LIMIT 1")
    fun getCoachByIdFlow(id: String): Flow<CoachEntity?>

    @Query("SELECT * FROM coaches WHERE id = :id LIMIT 1")
    suspend fun getCoachById(id: String): CoachEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoaches(coaches: List<CoachEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoach(coach: CoachEntity)

    @Update
    suspend fun updateCoach(coach: CoachEntity)

    @Query("UPDATE coaches SET callStatus = :status, busySince = :busySince WHERE id = :id")
    suspend fun updateCoachStatus(id: String, status: String, busySince: Long?)
}
