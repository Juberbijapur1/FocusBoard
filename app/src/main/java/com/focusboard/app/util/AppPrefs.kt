package com.focusboard.app.util

import android.content.Context

/** Small SharedPreferences wrapper for one-off flags (celebrations already shown, etc.). */
class AppPrefs(context: Context) {

    private val sp = context.getSharedPreferences("focusboard_prefs", Context.MODE_PRIVATE)

    /** Day (epochDay) on which the "Top 3 cleared" celebration was last shown. */
    var top3CelebratedDay: Long
        get() = sp.getLong(KEY_TOP3_DAY, -1L)
        set(value) {
            sp.edit().putLong(KEY_TOP3_DAY, value).apply()
        }

    fun streakCelebratedFor(habitId: Long): Long =
        sp.getLong("streak_celebrated_$habitId", 0L)

    fun markStreakCelebrated(habitId: Long, days: Long) {
        sp.edit().putLong("streak_celebrated_$habitId", days).apply()
    }

    private companion object {
        const val KEY_TOP3_DAY = "top3_celebrated_day"
    }
}
