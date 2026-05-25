package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DailyProgress
import com.example.data.DailyProgressRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repository: DailyProgressRepository) : ViewModel() {

    // Reactive flow of all 60 days progress
    val allProgressFlow: StateFlow<List<DailyProgress>> = repository.allProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active day: lowest day number where isConcluded makes it false (1 to 60)
    val activeDayFlow: StateFlow<Int> = allProgressFlow.map { list ->
        list.firstOrNull { !it.isConcluded }?.dayNumber ?: 61
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    // Current active day's live progress
    val currentDayProgressFlow: StateFlow<DailyProgress?> = activeDayFlow.flatMapLatest { activeDay ->
        if (activeDay <= 60) {
            repository.getDayProgressFlow(activeDay)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.initializeChallengeIfNeeded()
        }
    }

    // Toggle a task on the current active day
    fun toggleTask(taskIndex: Int) {
        val currentProgress = currentDayProgressFlow.value ?: return
        val updatedProgress = when (taskIndex) {
            1 -> currentProgress.copy(task1 = !currentProgress.task1)
            2 -> currentProgress.copy(task2 = !currentProgress.task2)
            3 -> currentProgress.copy(task3 = !currentProgress.task3)
            4 -> currentProgress.copy(task4 = !currentProgress.task4)
            5 -> currentProgress.copy(task5 = !currentProgress.task5)
            6 -> currentProgress.copy(task6 = !currentProgress.task6)
            7 -> currentProgress.copy(task7 = !currentProgress.task7)
            else -> currentProgress
        }
        viewModelScope.launch {
            repository.saveProgress(updatedProgress)
        }
    }

    // Conclude current day
    fun concludeDay(onDayConcluded: () -> Unit) {
        val current = currentDayProgressFlow.value ?: return
        viewModelScope.launch {
            val completed = current.copy(
                isConcluded = true,
                completionDate = System.currentTimeMillis()
            )
            repository.saveProgress(completed)
            onDayConcluded()
        }
    }

    // Reset the 60 days path back to initial state
    fun resetAllChallenge() {
        viewModelScope.launch {
            repository.resetChallenge()
        }
    }
}

class MainViewModelFactory(private val repository: DailyProgressRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
