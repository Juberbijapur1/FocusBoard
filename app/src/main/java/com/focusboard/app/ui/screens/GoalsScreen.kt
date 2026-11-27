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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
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
import com.focusboard.app.ui.components.EmptyHint
import com.focusboard.app.ui.components.GoalEditDialog
import com.focusboard.app.ui.components.GoalRow
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Dim
import com.focusboard.app.viewmodel.GoalsViewModel

private val FabTint = Color(0xFF04120B)

/** Goals list: active goals on top, completed goals collapsed below. */
@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel,
    onOpenGoal: (Long) -> Unit
) {
    val ui by viewModel.ui.collectAsState()

    var showNewGoal by remember { mutableStateOf(false) }
    var showCompleted by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Goals",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${ui.active.size} active",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (ui.active.isEmpty() && ui.completed.isEmpty()) {
                EmptyHint(
                    "Big things start as small milestones.\nAdd your first goal!",
                    ctaText = "Add a goal",
                    onCta = { showNewGoal = true }
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.active, key = { it.goal.id }) { goal ->
                        GoalRow(
                            goal = goal,
                            onClick = { onOpenGoal(goal.goal.id) }
                        )
                    }

                    if (ui.completed.isNotEmpty()) {
                        item {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { showCompleted = !showCompleted }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Completed (${ui.completed.size})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Cloud,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    if (showCompleted) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = Dim,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (showCompleted) {
                            items(ui.completed, key = { "done_${it.goal.id}" }) { goal ->
                                GoalRow(
                                    goal = goal,
                                    onClick = { onOpenGoal(goal.goal.id) }
                                )
                            }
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
                    .background(Cloud.copy(alpha = 0.12f))
                    .clickable { showNewGoal = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Add goal",
                    tint = Cloud,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }

    if (showNewGoal) {
        GoalEditDialog(
            initial = null,
            onDismiss = { showNewGoal = false },
            onSave = { title, description, target, color ->
                viewModel.addGoal(title, description, target, color)
            }
        )
    }
}
