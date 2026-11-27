package com.focusboard.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isDone = 1 AND doneAt >= :startMillis")
    fun observeDoneSince(startMillis: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE tasks SET isDone = :done, doneAt = :doneAt WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean, doneAt: Long?)

    @Query("UPDATE tasks SET isStarred = :starred, starredAt = :starredAt WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean, starredAt: Long?)

    @Query("DELETE FROM tasks WHERE isDone = 1")
    suspend fun clearCompleted()
}

@Dao
interface GoalDao {

    @Transaction
    @Query("SELECT * FROM goals WHERE isDone = 0 ORDER BY createdAt DESC")
    fun observeActiveGoals(): Flow<List<GoalWithMilestones>>

    @Transaction
    @Query("SELECT * FROM goals WHERE isDone = 1 ORDER BY doneAt DESC")
    fun observeCompletedGoals(): Flow<List<GoalWithMilestones>>

    @Transaction
    @Query("SELECT * FROM goals WHERE id = :goalId")
    fun observeGoal(goalId: Long): Flow<GoalWithMilestones?>

    @Transaction
    @Query("SELECT * FROM goals WHERE id = :goalId")
    suspend fun getGoal(goalId: Long): GoalWithMilestones?

    @Insert
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoal(goalId: Long)

    @Query("UPDATE goals SET isDone = :done, doneAt = :doneAt WHERE id = :goalId")
    suspend fun setGoalDone(goalId: Long, done: Boolean, doneAt: Long?)

    @Insert
    suspend fun insertMilestone(milestone: MilestoneEntity): Long

    @Update
    suspend fun updateMilestone(milestone: MilestoneEntity)

    @Query("DELETE FROM milestones WHERE id = :id")
    suspend fun deleteMilestone(id: Long)

    @Query("SELECT MAX(sortIndex) FROM milestones WHERE goalId = :goalId")
    suspend fun maxSortIndex(goalId: Long): Int?
}

@Dao
interface HabitDao {

    @Transaction
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt ASC")
    fun observeActiveHabits(): Flow<List<HabitWithChecks>>

    @Query("SELECT * FROM habit_checks WHERE epochDay >= :fromDay")
    fun observeChecksSince(fromDay: Long): Flow<List<HabitCheckEntity>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("UPDATE habits SET name = :name, emoji = :emoji WHERE id = :id")
    suspend fun renameHabit(id: Long, name: String, emoji: String)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheck(check: HabitCheckEntity)

    @Query("DELETE FROM habit_checks WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteCheck(habitId: Long, epochDay: Long)
}

@Dao
interface FocusDao {

    @Insert
    suspend fun insert(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE startedAt >= :startMillis ORDER BY startedAt DESC")
    fun observeSince(startMillis: Long): Flow<List<FocusSessionEntity>>
}
