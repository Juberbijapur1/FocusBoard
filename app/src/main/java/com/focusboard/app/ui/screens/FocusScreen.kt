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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.ui.components.CelebrationOverlay
import com.focusboard.app.ui.components.RingProgress
import com.focusboard.app.ui.components.SectionCard
import com.focusboard.app.ui.components.StatTile
import com.focusboard.app.ui.theme.Amber
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.Dim
import com.focusboard.app.ui.theme.Mist
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.util.FormatUtils
import com.focusboard.app.viewmodel.FocusViewModel
import com.focusboard.app.viewmodel.FocusViewModel.Mode

private val FabTint = Color(0xFF04120B)

/** Pomodoro focus timer with session log. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel) {
    val state by viewModel.state.collectAsState()
    val focusMin by viewModel.focusMinutes.collectAsState()
    val breakMin by viewModel.breakMinutes.collectAsState()
    val sessions by viewModel.sessionsToday.collectAsState()
    val celebration by viewModel.celebration.collectAsState()

    // Gentle double-pulse vibration when a session completes, so the phone
    // can stay in a pocket and still tell you the timer is done.
    val context = LocalContext.current
    LaunchedEffect(celebration) {
        if (celebration != null) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 90, 90, 140), -1))
        }
    }

    val isFocus = state.mode == Mode.FOCUS
    val accent = if (isFocus) NeonGreen else Amber
    val completed = sessions.filter { it.completed }
    val totalMinutes = completed.sumOf { it.durationMinutes.toLong() }
    val innerCard = MaterialTheme.colorScheme.surfaceVariant

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Focus",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            SectionCard(title = if (isFocus) "🍅 Deep work" else "☕ Break time") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    RingProgress(
                        progress = state.remainingSeconds.toFloat() / state.totalSeconds.coerceAtLeast(1),
                        color = accent,
                        modifier = Modifier.size(230.dp),
                        strokeWidth = 16.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                FormatUtils.mmss(state.remainingSeconds),
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                when {
                                    state.isRunning && isFocus -> "Focusing…"
                                    state.isRunning -> "Recharging…"
                                    state.remainingSeconds == state.totalSeconds -> "Ready"
                                    else -> "Paused"
                                },
                                fontSize = 13.sp,
                                color = Mist
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = if (isFocus) viewModel.focusOptions else viewModel.breakOptions
                    val selected = if (isFocus) focusMin else breakMin
                    options.forEach { min ->
                        FilterChip(
                            selected = selected == min,
                            enabled = !state.isRunning,
                            onClick = {
                                if (isFocus) viewModel.setFocusMinutes(min) else viewModel.setBreakMinutes(min)
                            },
                            label = { Text("$min min") }
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.reset() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Replay,
                            contentDescription = "Reset",
                            tint = Cloud,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(24.dp))
                    // Play / pause
                    Box(
                        Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .clickable { if (state.isRunning) viewModel.pause() else viewModel.start() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (state.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.isRunning) "Pause" else "Start",
                            tint = FabTint,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.width(24.dp))
                    // Skip
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.skip() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.SkipNext,
                            contentDescription = "Skip",
                            tint = Cloud,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            SectionCard(title = "Today") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        value = FormatUtils.duration(totalMinutes),
                        label = "Focus time",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${completed.size}",
                        label = "Sessions",
                        modifier = Modifier.weight(1f),
                        accent = Amber
                    )
                }
                if (completed.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        completed.take(5).forEach { session ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(innerCard)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    FormatUtils.clock(session.startedAt),
                                    fontSize = 12.sp,
                                    color = Mist
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${session.durationMinutes} min focus",
                                    fontSize = 12.sp,
                                    color = Cloud,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Finish a 25-minute session to see it here.",
                        fontSize = 12.sp,
                        color = Dim
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        celebration?.let { party ->
            CelebrationOverlay(celebration = party, onDismiss = viewModel::dismissCelebration)
        }
    }
}
