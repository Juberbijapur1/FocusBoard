package com.focusboard.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.data.GoalWithMilestones
import com.focusboard.app.data.HabitWithChecks
import com.focusboard.app.data.TaskEntity
import com.focusboard.app.ui.theme.Amber
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Danger
import com.focusboard.app.ui.theme.Dim
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.OutlineDark
import com.focusboard.app.ui.theme.goalColor
import com.focusboard.app.util.Dates
import com.focusboard.app.util.TaskCategory
import com.focusboard.app.util.TaskPriority

private val CheckTint = Color(0xFF04120B)

/** A single task row: check circle, title, meta line, star toggle. */
@Composable
fun TaskRow(
    task: TaskEntity,
    onToggleDone: () -> Unit,
    onToggleStar: () -> Unit,
    onClick: () -> Unit,
    compact: Boolean = false,
    showStar: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    val category = TaskCategory.fromName(task.category)
    val priority = TaskPriority.fromName(task.priority)
    val dueLabel = Dates.dueLabel(task.dueEpochDay)
    val today = Dates.todayEpochDay()
    val overdue = task.dueEpochDay != null && task.dueEpochDay < today
    val dueToday = task.dueEpochDay == today

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (task.isDone) NeonGreen else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (task.isDone) Color.Transparent else OutlineDark,
                    shape = CircleShape
                )
                .clickable(onClick = onToggleDone),
            contentAlignment = Alignment.Center
        ) {
            if (task.isDone) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Done",
                    tint = CheckTint,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                color = if (task.isDone) Mist else Cloud
            )
            if (!compact || dueLabel != null) {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${category.label} · ${priority.label}",
                        fontSize = 11.sp,
                        color = Mist
                    )
                    if (dueLabel != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            dueLabel,
                            fontSize = 11.sp,
                            color = when {
                                overdue -> Danger
                                dueToday -> Amber
                                else -> Dim
                            }
                        )
                    }
                }
            }
        }
        if (showStar) {
            IconButton(onClick = onToggleStar, modifier = Modifier.size(32.dp)) {
                if (task.isStarred) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Unstar",
                        tint = Amber,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        Icons.Filled.StarBorder,
                        contentDescription = "Star",
                        tint = Dim,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/** Goal card row with progress bar. */
@Composable
fun GoalRow(
    goal: GoalWithMilestones,
    onClick: () -> Unit,
    compact: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    val accent = goalColor(goal.goal.color)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Flag,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    goal.goal.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text("${goal.doneCount}/${goal.totalCount}", fontSize = 11.sp, color = Mist)
            }
            Spacer(Modifier.height(6.dp))
            MiniProgressBar(progress = goal.progress, color = accent)
            if (!compact) {
                val target = goal.goal.targetEpochDay
                if (target != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Target: ${Dates.formatEpochDay(target)}",
                        fontSize = 11.sp,
                        color = Dim
                    )
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Dim,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Pill showing a habit with today's check state and streak. */
@Composable
fun HabitChip(
    habit: HabitWithChecks,
    checkedToday: Boolean,
    streak: Long,
    onToggle: () -> Unit
) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (checkedToday) NeonGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                if (checkedToday) NeonGreen.copy(alpha = 0.4f) else OutlineDark,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(habit.habit.emoji, fontSize = 15.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            habit.habit.name,
            style = MaterialTheme.typography.labelLarge,
            color = if (checkedToday) NeonGreen else Cloud
        )
        if (streak > 0) {
            Spacer(Modifier.width(6.dp))
            Text("🔥$streak", fontSize = 12.sp, color = Amber)
        }
    }
}

/** Last-N-days check dots for a habit; tapping a dot toggles that day. */
@Composable
fun DayDotsRow(
    days: List<Long>,
    checkedDays: Set<Long>,
    onToggleDay: (Long) -> Unit
) {
    val today = Dates.todayEpochDay()
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        days.forEach { day ->
            val checked = checkedDays.contains(day)
            val isToday = day == today
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Dates.weekdayNarrow(day),
                    fontSize = 9.sp,
                    color = if (isToday) Mist else Dim
                )
                Spacer(Modifier.height(3.dp))
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (checked) NeonGreen else Color.Transparent)
                        .border(
                            1.dp,
                            when {
                                checked -> Color.Transparent
                                isToday -> NeonGreen.copy(alpha = 0.6f)
                                else -> OutlineDark
                            },
                            CircleShape
                        )
                        .clickable { onToggleDay(day) },
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = CheckTint,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
