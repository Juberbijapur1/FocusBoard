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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.focusboard.app.ui.components.EmptyHint
import com.focusboard.app.ui.components.TaskEditDialog
import com.focusboard.app.ui.components.TaskRow
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.viewmodel.TaskFilter
import com.focusboard.app.viewmodel.TasksViewModel

private val FabTint = Color(0xFF04120B)

/** Full task list with filters. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasksScreen(viewModel: TasksViewModel) {
    val ui by viewModel.ui.collectAsState()

    var showNewTask by remember { mutableStateOf(false) }
    var editTask by remember { mutableStateOf<TaskEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Tasks",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${ui.pendingCount} pending",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Filter chips
            FlowRow(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = ui.filter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(filter.label) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (ui.filter == TaskFilter.DONE && ui.doneCount > 0) {
                TextButton(
                    onClick = { viewModel.clearCompleted() },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text("Clear completed (${ui.doneCount})", fontSize = 13.sp)
                }
            }

            if (ui.tasks.isEmpty()) {
                EmptyHint(
                    when (ui.filter) {
                        TaskFilter.DONE -> "No completed tasks yet. Check something off!"
                        TaskFilter.OVERDUE -> "Nothing overdue. Well played. 👏"
                        TaskFilter.TODAY -> "Nothing due today. Add a task or enjoy the calm."
                        TaskFilter.STARRED -> "Star tasks to build your Top 3 priorities."
                        TaskFilter.ALL -> "No tasks yet. Add your first one!"
                    },
                    ctaText = "Add a task",
                    onCta = { showNewTask = true }
                )
            } else {
                LazyColumn(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.tasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            onToggleDone = { viewModel.toggleDone(task) },
                            onToggleStar = { viewModel.toggleStar(task) },
                            onClick = { editTask = task }
                        )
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
    }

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
}
