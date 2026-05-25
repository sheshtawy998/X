package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val dayNumber: Int, // Day 1 to 60
    val task1: Boolean = false,     // 15 دقيقة هدوء بدون موبايل
    val task2: Boolean = false,     // راقب سرعة كلامك
    val task3: Boolean = false,     // pause قبل الرد
    val task4: Boolean = false,     // متشرحش نفسك
    val task5: Boolean = false,     // اسمع أكثر
    val task6: Boolean = false,     // رياضة أو مشي
    val task7: Boolean = false,     // متحاولش تكسب الكل
    val isConcluded: Boolean = false, // Has the user hit "End Day"
    val completionDate: Long = 0L     // Epoch timestamp when the day concluded
) {
    val totalTasksCount: Int get() = 7

    val completedTasksCount: Int
        get() {
            var count = 0
            if (task1) count++
            if (task2) count++
            if (task3) count++
            if (task4) count++
            if (task5) count++
            if (task6) count++
            if (task7) count++
            return count
        }

    val isAllTasksCompleted: Boolean
        get() = completedTasksCount == totalTasksCount
}
