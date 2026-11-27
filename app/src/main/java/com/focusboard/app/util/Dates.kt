package com.focusboard.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object Dates {

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun todayDate(): LocalDate = LocalDate.now()

    fun startOfDayMillis(epochDay: Long): Long =
        LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun startOfTodayMillis(): Long = startOfDayMillis(todayEpochDay())

    fun epochDayFrom(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

    fun localDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    fun formatEpochDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()))

    fun monthTitle(month: YearMonth): String =
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    /** Single-letter weekday header for calendar grids: M T W T F S S */
    fun weekdayNarrow(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())

    fun weekdayNarrow(date: LocalDate): String =
        date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())

    fun isOverdue(dueEpochDay: Long?): Boolean = dueEpochDay != null && dueEpochDay < todayEpochDay()

    fun isToday(epochDay: Long): Boolean = epochDay == todayEpochDay()

    /**
     * Human label for a due date: "Today", "Tomorrow", "Overdue (2d)" or "Mon 4 Nov".
     */
    fun dueLabel(dueEpochDay: Long?): String? {
        if (dueEpochDay == null) return null
        val today = todayEpochDay()
        return when (dueEpochDay) {
            today -> "Today"
            today + 1 -> "Tomorrow"
            today - 1 -> "Yesterday"
            else ->
                if (dueEpochDay < today) "Overdue (${today - dueEpochDay}d)"
                else formatEpochDay(dueEpochDay)
        }
    }

    /** Last [count] days ending today, oldest first. */
    fun lastDays(count: Int): List<Long> {
        val today = todayEpochDay()
        return ((today - (count - 1))..today).toList()
    }

    fun greeting(): String {
        val hour = java.time.LocalTime.now().hour
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late night focus"
        }
    }
}

object FormatUtils {

    /** 85 -> "1h 25m", 45 -> "45m" */
    fun duration(minutes: Long): String {
        if (minutes < 60) return "${minutes}m"
        val h = minutes / 60
        val m = minutes % 60
        return if (m == 0L) "${h}h" else "${h}h ${m}m"
    }

    fun mmss(totalSeconds: Int): String {
        val m = totalSeconds / 60
        val s = totalSeconds % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }

    fun clock(millis: Long): String =
        java.time.Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))
}
