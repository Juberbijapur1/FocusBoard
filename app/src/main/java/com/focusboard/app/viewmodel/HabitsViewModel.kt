package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.HabitCheckEntity
import com.focusboard.app.data.HabitEntity
import com.focusboard.app.data.HabitWithChecks
import com.focusboard.app.util.AppPrefs
import com.focusboard.app.util.Celebration
import com.focusboard.app.util.Celebrations
import com.focusboard.app.util.Dates
import com.focusboard.app.util.Streaks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitsUiState(
    val habits: List<HabitWithChecks> = emptyList(),
    val last7Days: List<Long> = emptyList(),
    val bestStreak: Long = 0
)

class HabitsViewModel(app: Application) : AndroidViewModel(app) {

    private val habitDao = (app as FocusBoardApp).database.habitDao()
    private val prefs = AppPrefs(app)

    val ui: StateFlow<HabitsUiState> = habitDao.observeActiveHabits().map { habits ->
        HabitsUiState(
            habits = habits,
            last7Days = Dates.lastDays(7),
            bestStreak = habits.maxOfOrNull { Streaks.bestStreak(it.checkedDays) } ?: 0L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitsUiState())

    private val _celebration = MutableStateFlow<Celebration?>(null)
    val celebration: StateFlow<Celebration?> = _celebration.asStateFlow()

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun toggleCheck(habit: HabitWithChecks, epochDay: Long) = viewModelScope.launch {
        if (habit.isChecked(epochDay)) {
            habitDao.deleteCheck(habit.habit.id, epochDay)
        } else {
            habitDao.upsertCheck(HabitCheckEntity(habitId = habit.habit.id, epochDay = epochDay))
            val streak = Streaks.currentStreak(habit.checkedDays + epochDay, Dates.todayEpochDay())
            val milestone = Streaks.milestoneFor(streak)
            if (milestone != null && milestone > prefs.streakCelebratedFor(habit.habit.id)) {
                prefs.markStreakCelebrated(habit.habit.id, milestone.toLong())
                _celebration.value = Celebrations.streakMilestone(habit.habit.name, milestone)
            }
        }
    }

    fun addHabit(name: String, emoji: String) = viewModelScope.launch {
        habitDao.insertHabit(HabitEntity(name = name, emoji = emoji))
    }

    fun updateHabit(habitId: Long, name: String, emoji: String) = viewModelScope.launch {
        habitDao.renameHabit(habitId, name, emoji)
    }

    fun deleteHabit(habitId: Long) = viewModelScope.launch {
        habitDao.deleteHabit(habitId)
    }
}
