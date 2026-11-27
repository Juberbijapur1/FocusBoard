package com.focusboard.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.ui.components.DayDotsRow
import com.focusboard.app.ui.components.EmptyHint
import com.focusboard.app.ui.components.GoalRow
import com.focusboard.app.ui.components.MiniBarChart
import com.focusboard.app.ui.components.SectionCard
import com.focusboard.app.ui.components.StatTile
import com.focusboard.app.ui.theme.Amber
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.SkyBlue
import com.focusboard.app.util.Dates
import com.focusboard.app.util.FormatUtils
import com.focusboard.app.viewmodel.ReviewViewModel
import kotlin.math.roundToInt

/** Weekly review: charts for tasks, focus time and habit consistency. */
@Composable
fun ReviewScreen(
    viewModel: ReviewViewModel,
    onOpenGoal: (Long) -> Unit,
    onBack: () -> Unit
) {
    val ui by viewModel.ui.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Cloud
                )
            }
            Text(
                "Weekly review",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                value = "${ui.weekTasksDone}",
                label = "Tasks done (7d)",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                value = FormatUtils.duration(ui.weekFocusMinutes),
                label = "Focus time (7d)",
                modifier = Modifier.weight(1f),
                accent = SkyBlue
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                value = "${(ui.avgHabitRate * 100).roundToInt()}%",
                label = "Habit consistency",
                modifier = Modifier.weight(1f),
                accent = Amber
            )
            StatTile(
                value = "🔥 ${ui.bestStreak}",
                label = "Best streak (days)",
                modifier = Modifier.weight(1f),
                accent = Amber
            )
        }

        SectionCard(title = "✅ Tasks done per day") {
            if (ui.tasksPerDay.sum() == 0) {
                EmptyHint("No tasks completed this week yet. Check something off!")
            } else {
                MiniBarChart(
                    values = ui.tasksPerDay,
                    labels = ui.dayLabels,
                    accent = NeonGreen
                )
            }
        }

        SectionCard(title = "⏱ Focus minutes per day") {
            if (ui.focusMinutesPerDay.sum() == 0) {
                EmptyHint("No focus sessions this week. Try a 25-minute pomodoro!")
            } else {
                MiniBarChart(
                    values = ui.focusMinutesPerDay,
                    labels = ui.dayLabels,
                    accent = SkyBlue
                )
            }
        }

        SectionCard(title = "🔥 Habit consistency (last 7 days)") {
            if (ui.habitRows.isEmpty()) {
                EmptyHint("No habits yet. Add one and build a streak.")
            } else {
                val last7 = Dates.lastDays(7)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ui.habitRows.forEach { row ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(row.emoji, fontSize = 14.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        row.name,
                                        fontSize = 14.sp,
                                        color = Cloud,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    Text(
                                        "${row.checksCount}/7",
                                        fontSize = 12.sp,
                                        color = Mist
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                DayDotsRow(
                                    days = last7,
                                    checkedDays = row.days
                                        .mapIndexed { i, checked -> if (checked) last7[i] else -1L }
                                        .filter { it >= 0 }
                                        .toSet(),
                                    onToggleDay = { }
                                )
                            }
                        }
                    }
                }
            }
        }

        SectionCard(title = "🎯 Active goals") {
            if (ui.goals.isEmpty()) {
                EmptyHint("No active goals. Set one and break it into milestones.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ui.goals.forEach { goal ->
                        GoalRow(
                            goal = goal,
                            onClick = { onOpenGoal(goal.goal.id) },
                            compact = true,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    Text(
                        "Average progress: ${(ui.avgGoalProgress * 100).roundToInt()}%",
                        fontSize = 12.sp,
                        color = Mist
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
