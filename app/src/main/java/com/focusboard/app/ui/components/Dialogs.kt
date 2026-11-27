package com.focusboard.app.ui.components

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.data.GoalEntity
import com.focusboard.app.data.HabitEntity
import com.focusboard.app.data.TaskEntity
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Danger
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.OutlineDark
import com.focusboard.app.ui.theme.goalAccentPalette
import com.focusboard.app.ui.theme.priorityColor
import com.focusboard.app.util.Dates
import com.focusboard.app.util.TaskCategory
import com.focusboard.app.util.TaskPriority

/** Create or edit a task. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditDialog(
    initial: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, notes: String, category: TaskCategory, priority: TaskPriority, dueEpochDay: Long?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var category by remember { mutableStateOf(TaskCategory.fromName(initial?.category)) }
    var priority by remember { mutableStateOf(TaskPriority.fromName(initial?.priority)) }
    var dueEpochDay by remember { mutableStateOf(initial?.dueEpochDay) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New task" else "Edit task") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Category", style = MaterialTheme.typography.labelMedium, color = Mist)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskCategory.entries.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Priority", style = MaterialTheme.typography.labelMedium, color = Mist)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = {
                                Text(
                                    p.label,
                                    color = if (priority == p) priorityColor(p) else Mist
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Due date", style = MaterialTheme.typography.labelMedium, color = Mist, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showPicker = true }) {
                        Icon(Icons.Filled.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            dueEpochDay?.let { Dates.formatEpochDay(it) } ?: "Set date",
                            fontSize = 13.sp
                        )
                    }
                }
                if (dueEpochDay != null) {
                    TextButton(onClick = { dueEpochDay = null }) {
                        Text("Clear date", fontSize = 13.sp, color = Danger)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(title.trim(), notes.trim(), category, priority, dueEpochDay)
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = Danger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )

    if (showPicker) {
        SimpleDatePickerDialog(
            initialEpochDay = dueEpochDay,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                dueEpochDay = picked
                showPicker = false
            }
        )
    }
}

/** Create or edit a goal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalEditDialog(
    initial: GoalEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, targetEpochDay: Long?, colorKey: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var targetEpochDay by remember { mutableStateOf(initial?.targetEpochDay) }
    var colorKey by remember { mutableStateOf(initial?.color ?: "green") }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New goal" else "Edit goal") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Why does this matter?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Target date", style = MaterialTheme.typography.labelMedium, color = Mist, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showPicker = true }) {
                        Text(
                            targetEpochDay?.let { Dates.formatEpochDay(it) } ?: "Set deadline",
                            fontSize = 13.sp
                        )
                    }
                }
                if (targetEpochDay != null) {
                    TextButton(onClick = { targetEpochDay = null }) {
                        Text("Clear deadline", fontSize = 13.sp, color = Danger)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Accent", style = MaterialTheme.typography.labelMedium, color = Mist)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    goalAccentPalette.forEach { (key, color) ->
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (colorKey == key) 2.dp else 0.dp,
                                    color = if (colorKey == key) Cloud else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorKey = key }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(title.trim(), description.trim(), targetEpochDay, colorKey)
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = Danger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )

    if (showPicker) {
        SimpleDatePickerDialog(
            initialEpochDay = targetEpochDay,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                targetEpochDay = picked
                showPicker = false
            }
        )
    }
}

/** Create or edit a habit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditDialog(
    initial: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, emoji: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "💪") }
    val emojiChoices = listOf("💪", "📚", "🧘", "🏃", "💧", "✍️", "🧠", "🥗", "☀️", "🎯", "🎸", "💰")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New habit" else "Edit habit") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Habit name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Pick an icon", style = MaterialTheme.typography.labelMedium, color = Mist)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojiChoices.forEach { e ->
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (emoji == e) NeonGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, if (emoji == e) NeonGreen else OutlineDark, CircleShape)
                                .clickable { emoji = e },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(e, fontSize = 18.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(name.trim(), emoji)
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = Danger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
