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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusboard.app.data.MilestoneEntity
import com.focusboard.app.ui.components.GoalEditDialog
import com.focusboard.app.ui.components.RingProgress
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Dim
import com.focusboard.app.ui.theme.Danger
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.OutlineDark
import com.focusboard.app.ui.theme.goalColor
import com.focusboard.app.util.Dates
import com.focusboard.app.viewmodel.GoalDetailViewModel
import kotlin.math.roundToInt

private val CheckTint = Color(0xFF04120B)

/** Goal detail: progress ring, milestones checklist, edit and delete. */
@Composable
fun GoalDetailScreen(goalId: Long, onBack: () -> Unit) {
    val viewModel: GoalDetailViewModel = viewModel()
    val goal by viewModel.goal.collectAsState()
    val snackbar by viewModel.snackbar.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var newMilestone by remember { mutableStateOf("") }

    LaunchedEffect(goalId) { viewModel.load(goalId) }
    LaunchedEffect(snackbar) {
        snackbar?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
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
                    "Goal detail",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showEdit = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit goal", tint = Mist)
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete goal", tint = Danger)
                }
            }

            goal?.let { g ->
                val accent = goalColor(g.goal.color)
                Spacer(Modifier.height(8.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    RingProgress(
                        progress = g.progress,
                        color = accent,
                        modifier = Modifier.size(150.dp),
                        strokeWidth = 12.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${g.doneCount}/${g.totalCount}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${(g.progress * 100).roundToInt()}%",
                                fontSize = 12.sp,
                                color = Mist
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    g.goal.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (g.goal.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(g.goal.description, fontSize = 14.sp, color = Mist)
                }
                g.goal.targetEpochDay?.let { target ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Target: ${Dates.formatEpochDay(target)}",
                        fontSize = 13.sp,
                        color = Dim
                    )
                }

                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { viewModel.toggleGoalDone() }) {
                    Text(
                        if (g.goal.isDone) "Reopen goal" else "Mark goal complete",
                        color = if (g.goal.isDone) Mist else NeonGreen
                    )
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = OutlineDark)
                Spacer(Modifier.height(12.dp))

                Text(
                    "Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))

                g.milestones.sortedBy { it.sortIndex }.forEach { milestone ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (milestone.isDone) accent else Color.Transparent)
                                .clickable { viewModel.toggleMilestone(milestone) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (milestone.isDone) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = CheckTint,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            milestone.title,
                            fontSize = 14.sp,
                            textDecoration = if (milestone.isDone) TextDecoration.LineThrough else null,
                            color = if (milestone.isDone) Mist else Cloud,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.deleteMilestone(milestone) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete milestone",
                                tint = Dim,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                // Add milestone
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newMilestone,
                        onValueChange = { newMilestone = it },
                        placeholder = { Text("Add a milestone", fontSize = 14.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (newMilestone.isNotBlank()) accent else OutlineDark)
                            .clickable(enabled = newMilestone.isNotBlank()) {
                                viewModel.addMilestone(newMilestone)
                                newMilestone = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Add milestone",
                            tint = if (newMilestone.isNotBlank()) CheckTint else Dim,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (g.milestones.isEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Break the goal into concrete, checkable steps.",
                        fontSize = 13.sp,
                        color = Dim
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showEdit) {
        goal?.let { g ->
            GoalEditDialog(
                initial = g.goal,
                onDismiss = { showEdit = false },
                onSave = { title, description, target, color ->
                    viewModel.updateGoal(g.goal, title, description, target, color)
                },
                onDelete = {
                    showEdit = false
                    showDeleteConfirm = true
                }
            )
        }
    }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete goal?") },
            text = { Text("This removes the goal and all of its milestones. It cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteGoal(onDeleted = onBack)
                }) { Text("Delete", color = Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
