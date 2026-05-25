package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyProgressDao {
    @Query("SELECT * FROM daily_progress ORDER BY dayNumber ASC")
    fun getAllProgress(): Flow<List<DailyProgress>>

    @Query("SELECT * FROM daily_progress WHERE dayNumber = :dayNumber LIMIT 1")
    fun getDayProgressFlow(dayNumber: Int): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress WHERE dayNumber = :dayNumber LIMIT 1")
    suspend fun getDayProgressSync(dayNumber: Int): DailyProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: DailyProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProgress(list: List<DailyProgress>)

    @Query("DELETE FROM daily_progress")
    suspend fun clearAll()
}
