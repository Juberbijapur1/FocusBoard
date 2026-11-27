package com.focusboard.app.util

/**
 * Task and category value types stored as plain strings in Room,
 * exposed as enums for the UI.
 */
enum class TaskCategory(val label: String) {
    WORK("Work"),
    PERSONAL("Personal"),
    STUDY("Study"),
    HEALTH("Health"),
    OTHER("Other");

    companion object {
        fun fromName(name: String?): TaskCategory =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}

enum class TaskPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromName(name: String?): TaskPriority =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}
