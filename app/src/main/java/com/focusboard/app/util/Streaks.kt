package com.focusboard.app.util

object Streaks {

    /**
     * Current streak ending today (or yesterday if today isn't checked yet).
     */
    fun currentStreak(checkedDays: Set<Long>, todayEpochDay: Long): Long {
        var day = todayEpochDay
        if (!checkedDays.contains(day)) day -= 1
        var streak = 0L
        while (checkedDays.contains(day)) {
            streak++
            day--
        }
        return streak
    }

    fun bestStreak(checkedDays: Set<Long>): Long {
        if (checkedDays.isEmpty()) return 0L
        val sorted = checkedDays.sorted()
        var best = 1L
        var run = 1L
        for (i in 1 until sorted.size) {
            run = if (sorted[i] == sorted[i - 1] + 1) run + 1 else 1
            if (run > best) best = run
        }
        return best
    }

    /** Returns the milestone (3, 7, 14, 21, 30, 50, 100, 200, 365) if [streak] hits one exactly. */
    fun milestoneFor(streak: Long): Int? =
        MILESTONES.firstOrNull { it.toLong() == streak }

    val MILESTONES = listOf(3, 7, 14, 21, 30, 50, 100, 200, 365)
}
