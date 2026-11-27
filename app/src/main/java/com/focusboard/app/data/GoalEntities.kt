package com.focusboard.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    /** Key into the accent palette: green / blue / purple / amber / rose. */
    val color: String = "green",
    /** java.time.LocalDate.toEpochDay() of the target date, or null. */
    val targetEpochDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isDone: Boolean = false,
    val doneAt: Long? = null
)

@Entity(
    tableName = "milestones",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId")]
)
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Set properly at insert time; 0 is only a placeholder for builders like SampleData. */
    val goalId: Long = 0,
    val title: String,
    val isDone: Boolean = false,
    val sortIndex: Int = 0
)

data class GoalWithMilestones(
    @Embedded val goal: GoalEntity,
    @Relation(parentColumn = "id", entityColumn = "goalId")
    val milestones: List<MilestoneEntity>
) {
    val doneCount: Int get() = milestones.count { it.isDone }
    val totalCount: Int get() = milestones.size
    val progress: Float
        get() = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount
}
