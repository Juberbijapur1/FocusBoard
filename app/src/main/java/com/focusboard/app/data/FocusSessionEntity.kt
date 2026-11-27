package com.focusboard.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Wall-clock start time in epoch millis. */
    val startedAt: Long,
    val durationMinutes: Int,
    val completed: Boolean,
    val label: String = "Focus"
)
