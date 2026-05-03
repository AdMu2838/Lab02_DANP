package com.devgarden.habittracker.data.repository

import com.devgarden.habittracker.data.local.HabitDao
import com.devgarden.habittracker.data.model.HabitCompletionEntity
import com.devgarden.habittracker.data.model.HabitEntity
import com.devgarden.habittracker.util.HabitDateUtils
import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {
    val habits: Flow<List<HabitEntity>> = habitDao.observeHabits()
    val completions: Flow<List<HabitCompletionEntity>> = habitDao.observeCompletions()

    suspend fun addHabit(title: String) {
        val trimmed = title.trim()
        if (trimmed.isNotEmpty()) {
            habitDao.insertHabit(HabitEntity(title = trimmed))
        }
    }

    suspend fun toggleHabitCompletion(habitId: Long, isCompleted: Boolean, dayKey: Long = HabitDateUtils.currentDayKey()) {
        if (isCompleted) {
            habitDao.upsertCompletion(
                HabitCompletionEntity(
                    habitId = habitId,
                    dayKey = dayKey
                )
            )
        } else {
            habitDao.deleteCompletionForDay(habitId, dayKey)
        }
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabitById(habitId)
    }
}

