package com.focusboard.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val category: String = "OTHER",
    val priority: String = "MEDIUM",
    /** java.time.LocalDate.toEpochDay() of the due date, or null when no date is set. */
    val dueEpochDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isDone: Boolean = false,
    val doneAt: Long? = null,
    val isStarred: Boolean = false,
    val starredAt: Long? = null
)
