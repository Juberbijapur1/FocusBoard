package com.focusboard.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        GoalEntity::class,
        MilestoneEntity::class,
        HabitEntity::class,
        HabitCheckEntity::class,
        FocusSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FocusBoardDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun habitDao(): HabitDao
    abstract fun focusDao(): FocusDao

    companion object {
        fun build(context: Context): FocusBoardDatabase =
            Room.databaseBuilder(context, FocusBoardDatabase::class.java, "focusboard.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
