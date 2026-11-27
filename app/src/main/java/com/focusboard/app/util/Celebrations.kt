package com.focusboard.app.util

data class Celebration(
    val emoji: String,
    val title: String,
    val subtitle: String
)

object Celebrations {

    fun top3Cleared() = Celebration(
        emoji = "🎉",
        title = "Top 3 cleared!",
        subtitle = "All your priority tasks are done. That's how goals get built — one focused day at a time."
    )

    fun focusSessionDone(minutes: Int) = Celebration(
        emoji = "🍅",
        title = "Focus session complete!",
        subtitle = "$minutes minutes of deep work logged. Time to breathe — take your break."
    )

    fun streakMilestone(name: String, days: Int) = Celebration(
        emoji = "🔥",
        title = "$days-day streak!",
        subtitle = "\"$name\" is becoming a habit. Keep the chain going!"
    )

    fun goalCompleted() = Celebration(
        emoji = "🏆",
        title = "Goal complete!",
        subtitle = "Every milestone checked. Take a moment to enjoy it, then aim for the next one."
    )
}
