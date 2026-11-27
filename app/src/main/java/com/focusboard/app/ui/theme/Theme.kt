package com.focusboard.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.focusboard.app.util.TaskCategory
import com.focusboard.app.util.TaskPriority

private val FocusColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color(0xFF04120B),
    secondary = SkyBlue,
    onSecondary = Color(0xFF04121F),
    tertiary = Amber,
    onTertiary = Color(0xFF1F1203),
    background = Ink,
    onBackground = Cloud,
    surface = SurfaceDark,
    onSurface = Cloud,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Mist,
    outline = OutlineDark,
    error = Danger,
    onError = Color(0xFF2B0609)
)

@Composable
fun FocusBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FocusColorScheme,
        typography = FocusTypography,
        content = content
    )
}

fun categoryColor(category: TaskCategory): Color = when (category) {
    TaskCategory.WORK -> SkyBlue
    TaskCategory.PERSONAL -> Lavender
    TaskCategory.STUDY -> Mint
    TaskCategory.HEALTH -> Rose
    TaskCategory.OTHER -> Mist
}

fun priorityColor(priority: TaskPriority): Color = when (priority) {
    TaskPriority.HIGH -> Danger
    TaskPriority.MEDIUM -> Amber
    TaskPriority.LOW -> Mist
}

val goalAccentPalette = listOf(
    "green" to NeonGreen,
    "blue" to SkyBlue,
    "purple" to Lavender,
    "amber" to Amber,
    "rose" to Rose
)

fun goalColor(key: String): Color =
    goalAccentPalette.firstOrNull { it.first == key }?.second ?: NeonGreen
