package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.FocusSessionEntity
import com.focusboard.app.data.GoalEntity
import com.focusboard.app.data.GoalWithMilestones
import com.focusboard.app.data.HabitCheckEntity
import com.focusboard.app.data.HabitEntity
import com.focusboard.app.data.HabitWithChecks
import com.focusboard.app.data.TaskEntity
import com.focusboard.app.util.AppPrefs
import com.focusboard.app.util.Celebration
import com.focusboard.app.util.Celebrations
import com.focusboard.app.util.Dates
import com.focusboard.app.util.SampleData
import com.focusboard.app.util.Streaks
import com.focusboard.app.util.TaskCategory
import com.focusboard.app.util.TaskPriority
import com.focusboard.app.util.TaskSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val greeting: String = "",
    val dateLabel: String = "",
    val top3: List<TaskEntity> = emptyList(),
    val overdue: List<TaskEntity> = emptyList(),
    val dueToday: List<TaskEntity> = emptyList(),
    val upcoming: List<TaskEntity> = emptyList(),
    val doneTodayCount: Int = 0,
    val goals: List<GoalWithMilestones> = emptyList(),
    val habits: List<HabitWithChecks> = emptyList(),
    val focusMinutesToday: Long = 0,
    val focusSessionsToday: Int = 0,
    val bestStreak: Long = 0,
    val isEmpty: Boolean = false
) {
    val pendingTop3: List<TaskEntity> get() = top3.filter { !it.isDone }

    companion object {
        val Empty = HomeUiState()
    }
}

/** Home board: everything you need to decide what to do next, on one screen. */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val db = (app as FocusBoardApp).database
    private val prefs = AppPrefs(app)
    private val taskDao = db.taskDao()
    private val goalDao = db.goalDao()
    private val habitDao = db.habitDao()
    private val focusDao = db.focusDao()

    val ui: StateFlow<HomeUiState> = combine(
        taskDao.observeAll(),
        goalDao.observeActiveGoals(),
        habitDao.observeActiveHabits(),
        focusDao.observeSince(Dates.startOfTodayMillis())
    ) { tasks, goals, habits, sessions ->
        val today = Dates.todayEpochDay()
        val pending = tasks.filter { !it.isDone }
        val starred = tasks.filter { it.isStarred }.sortedByDescending { it.starredAt ?: 0L }
        val overdue = pending
            .filter { it.dueEpochDay != null && it.dueEpochDay < today }
            .sortedBy { it.dueEpochDay }
        val dueToday = TaskSort.sort(pending.filter { it.dueEpochDay == today })
        val upcoming = pending
            .filter { it.dueEpochDay != null && it.dueEpochDay > today }
            .sortedBy { it.dueEpochDay } + pending.filter { it.dueEpochDay == null }
        val doneToday = tasks.count {
            it.isDone && it.doneAt != null && Dates.epochDayFrom(it.doneAt) == today
        }
        val focusMinutes = sessions.filter { it.completed }.sumOf { it.durationMinutes.toLong() }
        val focusCount = sessions.count { it.completed }
        val bestStreak = habits.maxOfOrNull { Streaks.bestStreak(it.checkedDays) } ?: 0L

        HomeUiState(
            greeting = Dates.greeting(),
            dateLabel = Dates.formatEpochDay(today),
            top3 = starred.take(3),
            overdue = overdue,
            dueToday = dueToday,
            upcoming = upcoming,
            doneTodayCount = doneToday,
            goals = goals,
            habits = habits,
            focusMinutesToday = focusMinutes,
            focusSessionsToday = focusCount,
            bestStreak = bestStreak,
            isEmpty = tasks.isEmpty() && goals.isEmpty() && habits.isEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState.Empty)

    private val _celebration = MutableStateFlow<Celebration?>(null)
    val celebration: StateFlow<Celebration?> = _celebration.asStateFlow()

    init {
        // "Top 3 cleared" celebration: fires once per day when every starred task is done.
        viewModelScope.launch {
            taskDao.observeAll().collect { tasks ->
                val starred = tasks.filter { it.isStarred }
                val anyDoneToday = starred.any {
                    it.isDone && it.doneAt != null && Dates.epochDayFrom(it.doneAt) == Dates.todayEpochDay()
                }
                if (starred.isNotEmpty() && starred.all { it.isDone } && anyDoneToday &&
                    prefs.top3CelebratedDay != Dates.todayEpochDay()
                ) {
                    prefs.top3CelebratedDay = Dates.todayEpochDay()
                    _celebration.value = Celebrations.top3Cleared()
                }
            }
        }
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun addTask(
        title: String,
        notes: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueEpochDay: Long?
    ) = viewModelScope.launch {
        taskDao.insert(
            TaskEntity(
                title = title,
                notes = notes,
                category = category.name,
                priority = priority.name,
                dueEpochDay = dueEpochDay
            )
        )
    }

    fun updateTask(
        id: Long,
        title: String,
        notes: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueEpochDay: Long?
    ) = viewModelScope.launch {
        taskDao.getById(id)?.let { existing ->
            taskDao.update(
                existing.copy(
                    title = title,
                    notes = notes,
                    category = category.name,
                    priority = priority.name,
                    dueEpochDay = dueEpochDay
                )
            )
        }
    }

    fun deleteTask(id: Long) = viewModelScope.launch {
        taskDao.deleteById(id)
    }

    fun addGoal(title: String, description: String, targetEpochDay: Long?, colorKey: String) =
        viewModelScope.launch {
            goalDao.insertGoal(
                GoalEntity(
                    title = title,
                    description = description,
                    color = colorKey,
                    targetEpochDay = targetEpochDay
                )
            )
        }

    fun addHabit(name: String, emoji: String) = viewModelScope.launch {
        habitDao.insertHabit(HabitEntity(name = name, emoji = emoji))
    }

    fun toggleTaskDone(task: TaskEntity) = viewModelScope.launch {
        taskDao.setDone(
            task.id,
            !task.isDone,
            if (!task.isDone) System.currentTimeMillis() else null
        )
    }

    fun toggleTaskStar(task: TaskEntity) = viewModelScope.launch {
        taskDao.setStarred(
            task.id,
            !task.isStarred,
            if (!task.isStarred) System.currentTimeMillis() else null
        )
    }

    fun toggleHabitCheck(habit: HabitWithChecks, epochDay: Long) = viewModelScope.launch {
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

    fun addSampleData() = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val today = Dates.todayEpochDay()
        SampleData.tasks(now, today).forEach { taskDao.insert(it) }
        SampleData.goals(now, today).forEach { (goal, milestones) ->
            val goalId = goalDao.insertGoal(goal)
            milestones.forEach { m -> goalDao.insertMilestone(m.copy(goalId = goalId)) }
        }
        SampleData.habits(now, today).forEach { (habit, checks) ->
            val habitId = habitDao.insertHabit(habit)
            checks.forEach { c -> habitDao.upsertCheck(c.copy(habitId = habitId)) }
        }
    }
}
