package com.devgarden.habittracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object HabitDateUtils {
    fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): Long = startOfDay(nowMillis)

    fun startOfDay(timeMillis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun shiftDayKey(dayKey: Long, days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dayKey
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return startOfDay(calendar.timeInMillis)
    }

    fun formatDayLabel(dayKey: Long): String {
        val formatter = SimpleDateFormat("EEE dd/MM", Locale.getDefault())
        return formatter.format(Date(dayKey))
    }
}

