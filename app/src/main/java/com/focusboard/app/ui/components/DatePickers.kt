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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusboard.app.ui.theme.Cloud
import com.focusboard.app.ui.theme.NeonGreen
import com.focusboard.app.ui.theme.OutlineDark
import com.focusboard.app.util.Dates
import java.time.LocalDate
import java.time.YearMonth

private val DaySelectedTint = Color(0xFF04120B)

/**
 * Minimal dark date picker: month grid with prev/next navigation.
 * Confirms the selected epochDay, or null when the user taps "No date".
 */
@Composable
fun SimpleDatePickerDialog(
    initialEpochDay: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long?) -> Unit
) {
    var month by remember {
        mutableStateOf(YearMonth.from(initialEpochDay?.let { Dates.localDate(it) } ?: LocalDate.now()))
    }
    var selected by remember { mutableStateOf(initialEpochDay) }
    val today = Dates.todayEpochDay()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pick a date") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        Dates.monthTitle(month),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { month = month.plusMonths(1) }) {
                        Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { letter ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(letter, fontSize = 11.sp, color = com.focusboard.app.ui.theme.Dim)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                val first = month.atDay(1)
                val leading = first.dayOfWeek.value - 1 // Monday = 1 -> 0 leading blanks
                val cells: List<Long?> =
                    List(leading) { null } + (1..month.lengthOfMonth()).map { month.atDay(it).toEpochDay() }
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { cell ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell != null) {
                                    val isSelected = cell == selected
                                    val isToday = cell == today
                                    Box(
                                        Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) NeonGreen else Color.Transparent)
                                            .border(
                                                1.dp,
                                                when {
                                                    isSelected -> Color.Transparent
                                                    isToday -> NeonGreen.copy(alpha = 0.6f)
                                                    else -> OutlineDark
                                                },
                                                CircleShape
                                            )
                                            .clickable { selected = cell },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            Dates.localDate(cell).dayOfMonth.toString(),
                                            fontSize = 12.sp,
                                            color = if (isSelected) DaySelectedTint else Cloud,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.size(34.dp))
                                }
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { selected = today }) { Text("Today", fontSize = 13.sp) }
                    TextButton(onClick = { selected = today + 1 }) { Text("Tomorrow", fontSize = 13.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) { Text("Done") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onConfirm(null) }) { Text("No date") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
