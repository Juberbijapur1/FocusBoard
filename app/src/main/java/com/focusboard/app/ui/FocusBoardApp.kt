package com.focusboard.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.focusboard.app.ui.screens.FocusScreen
import com.focusboard.app.ui.screens.GoalDetailScreen
import com.focusboard.app.ui.screens.GoalsScreen
import com.focusboard.app.ui.screens.HabitsScreen
import com.focusboard.app.ui.screens.HomeScreen
import com.focusboard.app.ui.screens.ReviewScreen
import com.focusboard.app.ui.screens.TasksScreen

object Routes {
    const val HOME = "home"
    const val TASKS = "tasks"
    const val GOALS = "goals"
    const val FOCUS = "focus"
    const val HABITS = "habits"
    const val REVIEW = "review"
    const val GOAL_DETAIL = "goal/{goalId}"

    fun goalDetail(goalId: Long) = "goal/$goalId"

    val bottomNavRoutes = listOf(HOME, TASKS, GOALS, FOCUS, HABITS)
}

private data class BottomItem(
    val route: String,
    val label: String,
    val filled: ImageVector,
    val outlined: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomItem(Routes.TASKS, "Tasks", Icons.Filled.TaskAlt, Icons.Outlined.TaskAlt),
    BottomItem(Routes.GOALS, "Goals", Icons.Filled.Flag, Icons.Outlined.Flag),
    BottomItem(Routes.FOCUS, "Focus", Icons.Filled.Timer, Icons.Outlined.Timer),
    BottomItem(Routes.HABITS, "Habits", Icons.Filled.Repeat, Icons.Outlined.Repeat)
)

/** App root: navigation host + bottom bar. */
@Composable
fun FocusBoardApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomNavRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) item.filled else item.outlined,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel(),
                    onOpenTasks = { navController.navigate(Routes.TASKS) { launchSingleTop = true } },
                    onOpenGoals = { navController.navigate(Routes.GOALS) { launchSingleTop = true } },
                    onOpenFocus = { navController.navigate(Routes.FOCUS) { launchSingleTop = true } },
                    onOpenHabits = { navController.navigate(Routes.HABITS) { launchSingleTop = true } },
                    onOpenReview = { navController.navigate(Routes.REVIEW) },
                    onOpenGoal = { id -> navController.navigate(Routes.goalDetail(id)) }
                )
            }
            composable(Routes.TASKS) {
                TasksScreen(viewModel())
            }
            composable(Routes.GOALS) {
                GoalsScreen(
                    viewModel(),
                    onOpenGoal = { id -> navController.navigate(Routes.goalDetail(id)) }
                )
            }
            composable(Routes.FOCUS) {
                FocusScreen(viewModel())
            }
            composable(Routes.HABITS) {
                HabitsScreen(viewModel())
            }
            composable(Routes.REVIEW) {
                ReviewScreen(
                    viewModel(),
                    onOpenGoal = { id -> navController.navigate(Routes.goalDetail(id)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.GOAL_DETAIL,
                arguments = listOf(navArgument("goalId") { type = NavType.LongType })
            ) { entry ->
                val goalId = entry.arguments?.getLong("goalId") ?: 0L
                GoalDetailScreen(goalId = goalId, onBack = { navController.popBackStack() })
            }
        }
    }
}
