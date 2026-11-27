package com.focusboard.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.focusboard.app.data.HabitWithChecks
import com.focusboard.app.ui.components.CelebrationOverlay
import com.focusboard.app.ui.components.DayDotsRow
import com.focusboard.app.ui.components.EmptyHint
import com.focusboard.app.ui.components.HabitEditDialog
import com.focusboard.app.ui.theme.Amber
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.util.Dates
import com.focusboard.app.util.Streaks
import com.focusboard.app.viewmodel.HabitsViewModel

private val FabTint = Color(0xFF04120B)

/** Habit tracker: streaks, last-7-days dots, tap a dot to fix a missed day. */
@Composable
fun HabitsScreen(viewModel: HabitsViewModel) {
    val ui by viewModel.ui.collectAsState()
    val celebration by viewModel.celebration.collectAsState()

    var showNewHabit by remember { mutableStateOf(false) }
    var editHabit by remember { mutableStateOf<HabitWithChecks?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Habits",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "🔥 best: ${ui.bestStreak} days",
                    fontSize = 13.sp,
                    color = Amber
                )
            }

            if (ui.habits.isEmpty()) {
                EmptyHint(
                    "Small daily reps beat big rare efforts.\nAdd your first habit!",
                    ctaText = "Add a habit",
                    onCta = { showNewHabit = true }
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ui.habits, key = { it.habit.id }) { habit ->
                        val currentStreak =
                            Streaks.currentStreak(habit.checkedDays, Dates.todayEpochDay())
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { editHabit = habit }
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(habit.habit.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        habit.habit.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Cloud
                                    )
                                    Text(
                                        if (currentStreak > 0) "🔥 $currentStreak-day streak"
                                        else "Start your streak today",
                                        fontSize = 12.sp,
                                        color = if (currentStreak > 0) Amber else Mist
                                    )
                                }
                                val checkedToday = habit.isChecked(Dates.todayEpochDay())
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (checkedToday) NeonGreen else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            viewModel.toggleCheck(habit, Dates.todayEpochDay())
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (checkedToday) "✓" else "○",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (checkedToday) FabTint else Mist
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            DayDotsRow(
                                days = ui.last7Days,
                                checkedDays = habit.checkedDays,
                                onToggleDay = { day -> viewModel.toggleCheck(habit, day) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }

        // FAB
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
                    .clickable { showNewHabit = true },
                contentAlignment = Alignment.Center
            ) {
                Text("＋", fontSize = 24.sp, color = FabTint, fontWeight = FontWeight.Bold)
            }
        }

        celebration?.let { party ->
            CelebrationOverlay(celebration = party, onDismiss = viewModel::dismissCelebration)
        }
    }

    if (showNewHabit) {
        HabitEditDialog(
            initial = null,
            onDismiss = { showNewHabit = false },
            onSave = { name, emoji -> viewModel.addHabit(name, emoji) }
        )
    }
    editHabit?.let { habit ->
        HabitEditDialog(
            initial = habit.habit,
            onDismiss = { editHabit = null },
            onSave = { name, emoji ->
                viewModel.updateHabit(habit.habit.id, name, emoji)
            },
            onDelete = {
                editHabit = null
                viewModel.deleteHabit(habit.habit.id)
            }
        )
    }
}
