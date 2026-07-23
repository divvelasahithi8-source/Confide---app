package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.MatchProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchProfileDao {
    @Query("SELECT * FROM match_profiles")
    fun getAllMatchProfilesFlow(): Flow<List<MatchProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<MatchProfileEntity>)

    @Query("UPDATE match_profiles SET isLiked = :isLiked WHERE id = :id")
    suspend fun updateLikedStatus(id: String, isLiked: Boolean)
}
