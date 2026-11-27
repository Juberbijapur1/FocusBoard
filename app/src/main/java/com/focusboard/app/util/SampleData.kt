package com.focusboard.app.util

import com.focusboard.app.data.GoalEntity
import com.focusboard.app.data.HabitCheckEntity
import com.focusboard.app.data.HabitEntity
import com.focusboard.app.data.MilestoneEntity
import com.focusboard.app.data.TaskEntity

/** Seeds a realistic starting dataset so the board is alive on first launch. */
object SampleData {

    fun tasks(now: Long, today: Long): List<TaskEntity> = listOf(
        TaskEntity(
            title = "Finish weekly project report",
            notes = "Send to the team before stand-up.",
            category = "WORK", priority = "HIGH",
            dueEpochDay = today, createdAt = now, isStarred = true, starredAt = now
        ),
        TaskEntity(
            title = "Reply to client emails",
            category = "WORK", priority = "MEDIUM",
            dueEpochDay = today - 2, createdAt = now - 1000
        ),
        TaskEntity(
            title = "Book dentist appointment",
            category = "HEALTH", priority = "LOW",
            dueEpochDay = today, createdAt = now - 2000
        ),
        TaskEntity(
            title = "Study: Kotlin coroutines chapter 3",
            category = "STUDY", priority = "MEDIUM",
            dueEpochDay = today + 3, createdAt = now - 3000
        ),
        TaskEntity(
            title = "Plan the weekend trip",
            category = "PERSONAL", priority = "LOW",
            createdAt = now - 4000
        )
    )

    fun goals(now: Long, today: Long): List<Pair<GoalEntity, List<MilestoneEntity>>> = listOf(
        GoalEntity(
            title = "Read 12 books this year",
            description = "One book a month. Track each 3-book block as a milestone.",
            color = "blue", targetEpochDay = today + 180, createdAt = now
        ) to listOf(
            MilestoneEntity(title = "Books 1–3", isDone = true, sortIndex = 0),
            MilestoneEntity(title = "Books 4–6", isDone = true, sortIndex = 1),
            MilestoneEntity(title = "Books 7–9", sortIndex = 2),
            MilestoneEntity(title = "Books 10–12", sortIndex = 3)
        ),
        GoalEntity(
            title = "Launch my portfolio website",
            description = "Design, build, deploy. Goal: live URL before the end of the quarter.",
            color = "purple", targetEpochDay = today + 60, createdAt = now - 1000
        ) to listOf(
            MilestoneEntity(title = "Design homepage", isDone = true, sortIndex = 0),
            MilestoneEntity(title = "Build projects section", sortIndex = 1),
            MilestoneEntity(title = "Buy domain", sortIndex = 2),
            MilestoneEntity(title = "Deploy and announce", sortIndex = 3)
        ),
        GoalEntity(
            title = "Run a 10K",
            description = "Build up from 3K to 10K over 8 weeks.",
            color = "green", targetEpochDay = today + 90, createdAt = now - 2000
        ) to listOf(
            MilestoneEntity(title = "Run 3K without stopping", isDone = true, sortIndex = 0),
            MilestoneEntity(title = "Run 5K", sortIndex = 1),
            MilestoneEntity(title = "Run 8K", sortIndex = 2),
            MilestoneEntity(title = "Race day: 10K", sortIndex = 3)
        )
    )

    fun habits(now: Long, today: Long): List<Pair<HabitEntity, List<HabitCheckEntity>>> = listOf(
        HabitEntity(name = "Deep work 25m", emoji = "🧠", createdAt = now) to listOf(
            HabitCheckEntity(habitId = 1, epochDay = today - 3, checkedAt = now),
            HabitCheckEntity(habitId = 1, epochDay = today - 2, checkedAt = now),
            HabitCheckEntity(habitId = 1, epochDay = today - 1, checkedAt = now)
        ),
        HabitEntity(name = "Drink water", emoji = "💧", createdAt = now - 1000) to listOf(
            HabitCheckEntity(habitId = 2, epochDay = today, checkedAt = now),
            HabitCheckEntity(habitId = 2, epochDay = today - 2, checkedAt = now)
        )
    )
}
