package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.GoalWithMilestones
import com.focusboard.app.util.Dates
import com.focusboard.app.util.Streaks
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HabitReviewRow(
    val name: String,
    val emoji: String,
    /** true/false per day, aligned with [ReviewUiState.dayLabels]. */
    val days: List<Boolean>,
    val checksCount: Int,
    val streak: Long
)

data class ReviewUiState(
    val dayLabels: List<String> = emptyList(),
    val tasksPerDay: List<Int> = emptyList(),
    val focusMinutesPerDay: List<Int> = emptyList(),
    val weekTasksDone: Int = 0,
    val weekFocusMinutes: Long = 0,
    val avgHabitRate: Float = 0f,
    val bestStreak: Long = 0,
    val habitRows: List<HabitReviewRow> = emptyList(),
    val goals: List<GoalWithMilestones> = emptyList(),
    val avgGoalProgress: Float = 0f
)

/** Weekly review: last 7 days of tasks done, focus minutes and habit consistency. */
class ReviewViewModel(app: Application) : AndroidViewModel(app) {

    private val db = (app as FocusBoardApp).database
    private val days = Dates.lastDays(7)
    private val startMillis = Dates.startOfDayMillis(days.first())

    val ui: StateFlow<ReviewUiState> = combine(
        db.taskDao().observeDoneSince(startMillis),
        db.focusDao().observeSince(startMillis),
        db.habitDao().observeChecksSince(days.first()),
        db.goalDao().observeActiveGoals(),
        db.habitDao().observeActiveHabits()
    ) { tasksDone, sessions, checks, goals, habits ->
        val tasksByDay = tasksDone.groupBy { Dates.epochDayFrom(it.doneAt ?: 0L) }
        val focusByDay = sessions.filter { it.completed }
            .groupBy { Dates.epochDayFrom(it.startedAt) }
        val checksByDay = checks.groupBy { it.epochDay }

        val dayLabels = days.map { Dates.weekdayNarrow(it) }
        val tasksPerDay = days.map { day -> tasksByDay[day]?.size ?: 0 }
        val focusMinutesPerDay = days.map { day ->
            (focusByDay[day] ?: emptyList()).sumOf { it.durationMinutes }
        }
        val habitRatePerDay = days.map { day ->
            val count = checksByDay[day]?.size ?: 0
            if (habits.isEmpty()) 0f else count.toFloat() / habits.size
        }
        val habitRows = habits.map { habit ->
            HabitReviewRow(
                name = habit.habit.name,
                emoji = habit.habit.emoji,
                days = days.map { habit.isChecked(it) },
                checksCount = days.count { habit.isChecked(it) },
                streak = Streaks.currentStreak(habit.checkedDays, Dates.todayEpochDay())
            )
        }

        ReviewUiState(
            dayLabels = dayLabels,
            tasksPerDay = tasksPerDay,
            focusMinutesPerDay = focusMinutesPerDay,
            weekTasksDone = tasksDone.size,
            weekFocusMinutes = sessions.filter { it.completed }.sumOf { it.durationMinutes.toLong() },
            avgHabitRate = habitRatePerDay.sum() / days.size,
            bestStreak = habits.maxOfOrNull { Streaks.bestStreak(it.checkedDays) } ?: 0L,
            habitRows = habitRows,
            goals = goals,
            avgGoalProgress = if (goals.isEmpty()) 0f else goals.map { it.progress }.average().toFloat()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReviewUiState())
}
