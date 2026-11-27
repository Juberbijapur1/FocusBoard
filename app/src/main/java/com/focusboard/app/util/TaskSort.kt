package com.focusboard.app.util

import com.focusboard.app.data.TaskEntity

/** Shared sort order for task lists: starred first, then priority, then due date. */
object TaskSort {

    private val priorityOrder = mapOf("HIGH" to 0, "MEDIUM" to 1, "LOW" to 2)

    fun sort(tasks: List<TaskEntity>): List<TaskEntity> =
        tasks.sortedWith(
            compareByDescending<TaskEntity> { it.isStarred }
                .thenBy { priorityOrder[it.priority] ?: 3 }
                .thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )

    /** Pending on top (sorted), done at the bottom (most recent first). */
    fun sortWithDone(tasks: List<TaskEntity>): List<TaskEntity> =
        sort(tasks.filter { !it.isDone }) +
            tasks.filter { it.isDone }.sortedByDescending { it.doneAt ?: 0L }
}
