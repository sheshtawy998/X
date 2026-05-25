package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DailyProgressRepository(private val dao: DailyProgressDao) {
    
    // Flow of all 60 days
    val allProgressFlow: Flow<List<DailyProgress>> = dao.getAllProgress()

    // Ensure database contains exactly 60 days (initialize if empty)
    suspend fun initializeChallengeIfNeeded() {
        val existingProgress = dao.getAllProgress().first()
        if (existingProgress.isEmpty() || existingProgress.size < 60) {
            val full挑战List = (1..60).map { day ->
                DailyProgress(dayNumber = day)
            }
            dao.insertAllProgress(full挑战List)
        }
    }

    // Reactive flow for a single day
    fun getDayProgressFlow(dayNumber: Int): Flow<DailyProgress?> {
        return dao.getDayProgressFlow(dayNumber)
    }

    // Synchronous fetch of a specific day
    suspend fun getDayProgressSync(dayNumber: Int): DailyProgress? {
        return dao.getDayProgressSync(dayNumber)
    }

    // Save/update progress for a day
    suspend fun saveProgress(progress: DailyProgress) {
        dao.insertProgress(progress)
    }

    // Reset everything back to day 1
    suspend fun resetChallenge() {
        dao.clearAll()
        val fullChallengeList = (1..60).map { day ->
            DailyProgress(dayNumber = day)
        }
        dao.insertAllProgress(fullChallengeList)
    }
}
