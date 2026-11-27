package com.focusboard.app.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.data.TaskEntity
import com.focusboard.app.ui.components.CelebrationOverlay
import com.focusboard.app.ui.components.EmptyHint
import com.focusboard.app.ui.components.GoalRow
import com.focusboard.app.ui.components.HabitChip
import com.focusboard.app.ui.components.SectionCard
import com.focusboard.app.ui.components.StatTile
import com.focusboard.app.ui.components.TaskEditDialog
import com.focusboard.app.ui.components.TaskRow
import com.focusboard.app.ui.theme.Amber
import com.focusboard.app.ui.theme.Danger
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.SkyBlue
import com.focusboard.app.util.Dates
import com.focusboard.app.util.FormatUtils
import com.focusboard.app.util.Streaks
import com.focusboard.app.viewmodel.HomeViewModel

private val FabTint = Color(0xFF04120B)

/** The home board: pending work, goals, habits and focus time on one screen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenTasks: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenHabits: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenGoal: (Long) -> Unit
) {
    val ui by viewModel.ui.collectAsState()
    val celebration by viewModel.celebration.collectAsState()

    var editTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showNewTask by remember { mutableStateOf(false) }
    var showNewGoal by remember { mutableStateOf(false) }
    var showNewHabit by remember { mutableStateOf(false) }
    val today = Dates.todayEpochDay()
    val innerCard = MaterialTheme.colorScheme.surfaceVariant

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${ui.greeting} 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(ui.dateLabel, fontSize = 13.sp, color = Mist)
                }
                IconButton(onClick = onOpenReview) {
                    Icon(
                        Icons.Filled.Insights,
                        contentDescription = "Weekly review",
                        tint = SkyBlue
                    )
                }
            }

            if (ui.isEmpty) {
                SectionCard(title = "Welcome to FocusBoard") {
                    Text(
                        "One board for your pending work, goals, habits and focus time. " +
                            "Everything stays on your phone — no account needed.",
                        fontSize = 14.sp,
                        color = Mist
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showNewTask = true }) { Text("Add a task") }
                        OutlinedButton(onClick = { viewModel.addSampleData() }) {
                            Text("Try sample data")
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        value = "${ui.doneTodayCount}",
                        label = "Done today",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = FormatUtils.duration(ui.focusMinutesToday),
                        label = "Focus time",
                        modifier = Modifier.weight(1f),
                        accent = SkyBlue
                    )
                    StatTile(
                        value = "🔥 ${ui.bestStreak}",
                        label = "Best streak",
                        modifier = Modifier.weight(1f),
                        accent = Amber
                    )
                }
            }

            // Top 3 priorities
            SectionCard(
                title = "⭐ Top 3 Priorities",
                action = { TextButton(onClick = onOpenTasks) { Text("All tasks", fontSize = 13.sp) } }
            ) {
                if (ui.top3.isEmpty()) {
                    EmptyHint(
                        "Star up to 3 tasks to pin them as today's priorities.",
                        ctaText = "Add a task",
                        onCta = { showNewTask = true }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ui.top3.forEach { task ->
                            TaskRow(
                                task = task,
                                onToggleDone = { viewModel.toggleTaskDone(task) },
                                onToggleStar = { viewModel.toggleTaskStar(task) },
                                onClick = { editTask = task },
                                containerColor = innerCard
                            )
                        }
                    }
                }
            }

            // Pending work grouped by Overdue / Today / Upcoming
            SectionCard(
                title = "📋 Pending work",
                action = { TextButton(onClick = onOpenTasks) { Text("All", fontSize = 13.sp) } }
            ) {
                if (ui.overdue.isEmpty() && ui.dueToday.isEmpty() && ui.upcoming.isEmpty()) {
                    EmptyHint("Nothing pending. Clear board, clear mind. 🎉")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (ui.overdue.isNotEmpty()) {
                            Text(
                                "Overdue (${ui.overdue.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Danger
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ui.overdue.take(3).forEach { task ->
                                    TaskRow(
                                        task = task,
                                        onToggleDone = { viewModel.toggleTaskDone(task) },
                                        onToggleStar = { viewModel.toggleTaskStar(task) },
                                        onClick = { editTask = task },
                                        compact = true,
                                        containerColor = innerCard
                                    )
                                }
                            }
                        }
                        if (ui.dueToday.isNotEmpty()) {
                            Text(
                                "Today (${ui.dueToday.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NeonGreen
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ui.dueToday.take(4).forEach { task ->
                                    TaskRow(
                                        task = task,
                                        onToggleDone = { viewModel.toggleTaskDone(task) },
                                        onToggleStar = { viewModel.toggleTaskStar(task) },
                                        onClick = { editTask = task },
                                        compact = true,
                                        containerColor = innerCard
                                    )
                                }
                            }
                        }
                        if (ui.upcoming.isNotEmpty()) {
                            Text(
                                "Upcoming (${ui.upcoming.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Mist
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ui.upcoming.take(4).forEach { task ->
                                    TaskRow(
                                        task = task,
                                        onToggleDone = { viewModel.toggleTaskDone(task) },
                                        onToggleStar = { viewModel.toggleTaskStar(task) },
                                        onClick = { editTask = task },
                                        compact = true,
                                        containerColor = innerCard
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Goals
            SectionCard(
                title = "🎯 Goals",
                action = { TextButton(onClick = onOpenGoals) { Text("All goals", fontSize = 13.sp) } }
            ) {
                if (ui.goals.isEmpty()) {
                    EmptyHint(
                        "Set a goal and break it into milestones.",
                        ctaText = "Add a goal",
                        onCta = { showNewGoal = true }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ui.goals.take(3).forEach { goal ->
                            GoalRow(
                                goal = goal,
                                onClick = { onOpenGoal(goal.goal.id) },
                                compact = true,
                                containerColor = innerCard
                            )
                        }
                    }
                }
            }

            // Habits quick check
            SectionCard(
                title = "🔥 Habits",
                action = { TextButton(onClick = onOpenHabits) { Text("Manage", fontSize = 13.sp) } }
            ) {
                if (ui.habits.isEmpty()) {
                    EmptyHint(
                        "Add daily habits and keep the streak alive.",
                        ctaText = "Add a habit",
                        onCta = { showNewHabit = true }
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ui.habits.forEach { habit ->
                            HabitChip(
                                habit = habit,
                                checkedToday = habit.isChecked(today),
                                streak = Streaks.currentStreak(habit.checkedDays, today),
                                onToggle = { viewModel.toggleHabitCheck(habit, today) }
                            )
                        }
                    }
                }
            }

            // Focus today
            SectionCard(title = "⏱ Focus today") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            FormatUtils.duration(ui.focusMinutesToday),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen
                        )
                        Text(
                            "${ui.focusSessionsToday} session${if (ui.focusSessionsToday == 1) "" else "s"} today",
                            fontSize = 12.sp,
                            color = Mist
                        )
                    }
                    Button(onClick = onOpenFocus, shape = RoundedCornerShape(50)) {
                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start focus")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        // Floating add-task button
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(NeonGreen)
                    .clickable { showNewTask = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Add task",
                    tint = FabTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        celebration?.let { party ->
            CelebrationOverlay(celebration = party, onDismiss = viewModel::dismissCelebration)
        }
    }

    // Dialogs
    if (showNewTask) {
        TaskEditDialog(
            initial = null,
            onDismiss = { showNewTask = false },
            onSave = { title, notes, category, priority, due ->
                viewModel.addTask(title, notes, category, priority, due)
            }
        )
    }
    editTask?.let { task ->
        TaskEditDialog(
            initial = task,
            onDismiss = { editTask = null },
            onSave = { title, notes, category, priority, due ->
                viewModel.updateTask(task.id, title, notes, category, priority, due)
            },
            onDelete = {
                editTask = null
                viewModel.deleteTask(task.id)
            }
        )
    }
    if (showNewGoal) {
        com.focusboard.app.ui.components.GoalEditDialog(
            initial = null,
            onDismiss = { showNewGoal = false },
            onSave = { title, description, target, color ->
                viewModel.addGoal(title, description, target, color)
            }
        )
    }
    if (showNewHabit) {
        com.focusboard.app.ui.components.HabitEditDialog(
            initial = null,
            onDismiss = { showNewHabit = false },
            onSave = { name, emoji -> viewModel.addHabit(name, emoji) }
        )
    }
}
