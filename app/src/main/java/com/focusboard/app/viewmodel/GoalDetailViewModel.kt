package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.GoalWithMilestones
import com.focusboard.app.data.MilestoneEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GoalDetailViewModel(app: Application) : AndroidViewModel(app) {

    private val goalDao = (app as FocusBoardApp).database.goalDao()
    private val idFlow = MutableStateFlow(0L)

    val goal: StateFlow<GoalWithMilestones?> = idFlow
        .flatMapLatest { id ->
            if (id <= 0) flowOf(null) else goalDao.observeGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _snackbar = MutableStateFlow<String?>(null)
    val snackbar: StateFlow<String?> = _snackbar.asStateFlow()

    fun consumeSnackbar() {
        _snackbar.value = null
    }

    fun load(goalId: Long) {
        idFlow.value = goalId
    }

    fun addMilestone(title: String) = viewModelScope.launch {
        val goalId = idFlow.value
        if (goalId <= 0 || title.isBlank()) return@launch
        val next = (goalDao.maxSortIndex(goalId) ?: -1) + 1
        goalDao.insertMilestone(
            MilestoneEntity(goalId = goalId, title = title.trim(), sortIndex = next)
        )
    }

    fun toggleMilestone(milestone: MilestoneEntity) = viewModelScope.launch {
        goalDao.updateMilestone(milestone.copy(isDone = !milestone.isDone))
        maybeAutoComplete(milestone.goalId)
    }

    fun deleteMilestone(milestone: MilestoneEntity) = viewModelScope.launch {
        goalDao.deleteMilestone(milestone.id)
    }

    fun toggleGoalDone() = viewModelScope.launch {
        val id = idFlow.value
        if (id <= 0) return@launch
        val current = goalDao.getGoal(id) ?: return@launch
        goalDao.setGoalDone(
            id,
            !current.goal.isDone,
            if (!current.goal.isDone) System.currentTimeMillis() else null
        )
    }

    fun deleteGoal(onDeleted: () -> Unit) = viewModelScope.launch {
        val id = idFlow.value
        if (id > 0) goalDao.deleteGoal(id)
        onDeleted()
    }

    fun updateGoal(
        initial: com.focusboard.app.data.GoalEntity,
        title: String,
        description: String,
        targetEpochDay: Long?,
        colorKey: String
    ) = viewModelScope.launch {
        goalDao.updateGoal(
            initial.copy(
                title = title,
                description = description,
                targetEpochDay = targetEpochDay,
                color = colorKey
            )
        )
    }

    /** When the last milestone is checked, the goal completes itself. */
    private suspend fun maybeAutoComplete(goalId: Long) {
        val current = goalDao.getGoal(goalId) ?: return
        if (current.totalCount > 0 && current.doneCount == current.totalCount && !current.goal.isDone) {
            goalDao.setGoalDone(goalId, true, System.currentTimeMillis())
            _snackbar.value = "Goal complete! 🏆"
        }
    }
}
