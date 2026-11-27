package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.TaskEntity
import com.focusboard.app.util.Dates
import com.focusboard.app.util.TaskCategory
import com.focusboard.app.util.TaskPriority
import com.focusboard.app.util.TaskSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter(val label: String) {
    ALL("All"),
    STARRED("Starred"),
    TODAY("Today"),
    OVERDUE("Overdue"),
    DONE("Done")
}

data class TasksUiState(
    val filter: TaskFilter = TaskFilter.ALL,
    val tasks: List<TaskEntity> = emptyList(),
    val pendingCount: Int = 0,
    val doneCount: Int = 0
)

class TasksViewModel(app: Application) : AndroidViewModel(app) {

    private val taskDao = (app as FocusBoardApp).database.taskDao()
    private val filter = MutableStateFlow(TaskFilter.ALL)

    val ui: StateFlow<TasksUiState> = combine(taskDao.observeAll(), filter) { tasks, f ->
        val today = Dates.todayEpochDay()
        val filtered = when (f) {
            TaskFilter.ALL -> TaskSort.sortWithDone(tasks)
            TaskFilter.STARRED -> TaskSort.sortWithDone(tasks.filter { it.isStarred })
            TaskFilter.TODAY ->
                TaskSort.sort(tasks.filter { !it.isDone && it.dueEpochDay == today })
            TaskFilter.OVERDUE ->
                tasks.filter { !it.isDone && it.dueEpochDay != null && it.dueEpochDay < today }
                    .sortedBy { it.dueEpochDay }
            TaskFilter.DONE ->
                tasks.filter { it.isDone }.sortedByDescending { it.doneAt ?: 0L }
        }
        TasksUiState(
            filter = f,
            tasks = filtered,
            pendingCount = tasks.count { !it.isDone },
            doneCount = tasks.count { it.isDone }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasksUiState())

    fun setFilter(value: TaskFilter) {
        filter.value = value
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

    fun toggleDone(task: TaskEntity) = viewModelScope.launch {
        taskDao.setDone(
            task.id,
            !task.isDone,
            if (!task.isDone) System.currentTimeMillis() else null
        )
    }

    fun toggleStar(task: TaskEntity) = viewModelScope.launch {
        taskDao.setStarred(
            task.id,
            !task.isStarred,
            if (!task.isStarred) System.currentTimeMillis() else null
        )
    }

    fun deleteTask(id: Long) = viewModelScope.launch {
        taskDao.deleteById(id)
    }

    fun clearCompleted() = viewModelScope.launch {
        taskDao.clearCompleted()
    }
}
