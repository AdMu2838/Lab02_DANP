package com.devgarden.habittracker.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.devgarden.habittracker.data.local.HabitDatabase
import com.devgarden.habittracker.data.model.HabitCompletionEntity
import com.devgarden.habittracker.data.model.HabitEntity
import com.devgarden.habittracker.data.repository.HabitRepository
import com.devgarden.habittracker.util.HabitDateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HabitFilter {
    ALL,
    COMPLETED,
    PENDING
}

data class HabitUiModel(
    val id: Long,
    val title: String,
    val isCompletedToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int
)

data class DaySummaryUi(
    val dayKey: Long,
    val label: String,
    val completedCount: Int,
    val totalHabits: Int
)

data class HabitsScreenState(
    val inputText: String = "",
    val selectedFilter: HabitFilter = HabitFilter.ALL,
    val habits: List<HabitUiModel> = emptyList(),
    val history: List<DaySummaryUi> = emptyList(),
    val completedCount: Int = 0,
    val totalHabits: Int = 0,
    val progress: Float = 0f
)

private data class ControlState(
    val inputText: String = "",
    val selectedFilter: HabitFilter = HabitFilter.ALL
)

class HabitsViewModel(
    private val repository: HabitRepository
) : ViewModel() {
    private val controls = MutableStateFlow(ControlState())

    val uiState: StateFlow<HabitsScreenState> = combine(
        repository.habits,
        repository.completions,
        controls
    ) { habits, completions, controls ->
        buildState(habits, completions, controls)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitsScreenState()
    )

    fun onInputChanged(value: String) {
        controls.update { it.copy(inputText = value) }
    }

    fun onFilterChanged(filter: HabitFilter) {
        controls.update { it.copy(selectedFilter = filter) }
    }

    fun addHabit() {
        val title = controls.value.inputText
        if (title.isBlank()) return

        viewModelScope.launch {
            repository.addHabit(title)
            controls.update { it.copy(inputText = "") }
        }
    }

    fun toggleHabitCompletion(habitId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId = habitId, isCompleted = isCompleted)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }

    private fun buildState(
        habits: List<HabitEntity>,
        completions: List<HabitCompletionEntity>,
        controls: ControlState
    ): HabitsScreenState {
        val todayKey = HabitDateUtils.currentDayKey()
        val completionsByHabit = completions.groupBy { it.habitId }
        val todayCompletedHabitIds = completions
            .filter { it.dayKey == todayKey }
            .mapTo(mutableSetOf()) { it.habitId }

        val habitModels = habits.map { habit ->
            val completedDays = completionsByHabit[habit.id].orEmpty().map { it.dayKey }.toSet()
            HabitUiModel(
                id = habit.id,
                title = habit.title,
                isCompletedToday = todayCompletedHabitIds.contains(habit.id),
                currentStreak = calculateCurrentStreak(completedDays, todayKey),
                bestStreak = calculateBestStreak(completedDays)
            )
        }

        val filteredHabits = when (controls.selectedFilter) {
            HabitFilter.ALL -> habitModels
            HabitFilter.COMPLETED -> habitModels.filter { it.isCompletedToday }
            HabitFilter.PENDING -> habitModels.filterNot { it.isCompletedToday }
        }

        val completedCount = habitModels.count { it.isCompletedToday }
        val totalHabits = habitModels.size
        val progress = if (totalHabits == 0) 0f else completedCount.toFloat() / totalHabits.toFloat()

        return HabitsScreenState(
            inputText = controls.inputText,
            selectedFilter = controls.selectedFilter,
            habits = filteredHabits,
            history = buildHistory(totalHabits, completions, todayKey),
            completedCount = completedCount,
            totalHabits = totalHabits,
            progress = progress
        )
    }

    private fun buildHistory(
        totalHabits: Int,
        completions: List<HabitCompletionEntity>,
        todayKey: Long
    ): List<DaySummaryUi> {
        val completionCountByDay = completions.groupingBy { it.dayKey }.eachCount()
        return (HISTORY_DAYS - 1 downTo 0).map { offset ->
            val dayKey = HabitDateUtils.shiftDayKey(todayKey, -offset)
            DaySummaryUi(
                dayKey = dayKey,
                label = HabitDateUtils.formatDayLabel(dayKey),
                completedCount = completionCountByDay[dayKey] ?: 0,
                totalHabits = totalHabits
            )
        }
    }

    private fun calculateCurrentStreak(completedDays: Set<Long>, todayKey: Long): Int {
        var streak = 0
        var cursor = todayKey
        while (completedDays.contains(cursor)) {
            streak++
            cursor = HabitDateUtils.shiftDayKey(cursor, -1)
        }
        return streak
    }

    private fun calculateBestStreak(completedDays: Set<Long>): Int {
        val sortedDays = completedDays.distinct().sorted()
        if (sortedDays.isEmpty()) return 0

        var bestStreak = 1
        var currentStreak = 1
        for (index in 1 until sortedDays.size) {
            val previous = sortedDays[index - 1]
            val current = sortedDays[index]
            if (HabitDateUtils.shiftDayKey(previous, 1) == current) {
                currentStreak++
            } else {
                currentStreak = 1
            }
            bestStreak = maxOf(bestStreak, currentStreak)
        }
        return bestStreak
    }

    companion object {
        private const val HISTORY_DAYS = 7

        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (!modelClass.isAssignableFrom(HabitsViewModel::class.java)) {
                        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                    }
                    val database = HabitDatabase.getInstance(appContext)
                    val repository = HabitRepository(database.habitDao())
                    return HabitsViewModel(repository) as T
                }
            }
        }
    }
}

