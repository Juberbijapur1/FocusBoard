package com.focusboard.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.GoalEntity
import com.focusboard.app.data.GoalWithMilestones
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalsUiState(
    val active: List<GoalWithMilestones> = emptyList(),
    val completed: List<GoalWithMilestones> = emptyList()
)

class GoalsViewModel(app: Application) : AndroidViewModel(app) {

    private val goalDao = (app as FocusBoardApp).database.goalDao()

    val ui: StateFlow<GoalsUiState> = combine(
        goalDao.observeActiveGoals(),
        goalDao.observeCompletedGoals()
    ) { active, completed ->
        GoalsUiState(active = active, completed = completed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoalsUiState())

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

    fun updateGoal(
        initial: GoalEntity,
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

    fun deleteGoal(goalId: Long) = viewModelScope.launch {
        goalDao.deleteGoal(goalId)
    }

    fun toggleGoalDone(goal: GoalWithMilestones) = viewModelScope.launch {
        goalDao.setGoalDone(
            goal.goal.id,
            !goal.goal.isDone,
            if (!goal.goal.isDone) System.currentTimeMillis() else null
        )
    }
}
