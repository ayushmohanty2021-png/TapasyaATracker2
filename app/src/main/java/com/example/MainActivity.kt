package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.TaskEntity
import com.example.ui.components.TaskCompletionModal
import com.example.ui.screens.*
import com.example.ui.theme.TapasyaGold
import com.example.ui.theme.TapasyaTheme
import com.example.ui.viewmodel.TapasyaViewModel

sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : NavItem("home", "Timetable", Icons.Default.Home)
    object Reports : NavItem("reports", "Reports", Icons.Default.Assessment)
    object Gamification : NavItem("gamification", "Tapasya", Icons.Default.EmojiEvents)
    object Settings : NavItem("settings", "Extras", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: TapasyaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val isSoundMuted by viewModel.isSoundMuted.collectAsStateWithLifecycle()
            val todayTasks by viewModel.todayTasks.collectAsStateWithLifecycle()
            val allReports by viewModel.allDailyReports.collectAsStateWithLifecycle()
            val userXp by viewModel.userXp.collectAsStateWithLifecycle()
            val currentStreak by viewModel.currentStreak.collectAsStateWithLifecycle()
            val longestStreak by viewModel.longestStreak.collectAsStateWithLifecycle()
            val currentLevel by viewModel.currentLevel.collectAsStateWithLifecycle()

            val activeTask by viewModel.activeTask.collectAsStateWithLifecycle()
            val timerRemainingSeconds by viewModel.timerRemainingSeconds.collectAsStateWithLifecycle()
            val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
            val isAmbientSoundPlaying by viewModel.isAmbientSoundPlaying.collectAsStateWithLifecycle()

            val modalTask by viewModel.modalTaskForCompletion.collectAsStateWithLifecycle()

            var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
            var isAddingTask by remember { mutableStateOf(false) }

            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: NavItem.Home.route

            val bottomNavItems = listOf(
                NavItem.Home,
                NavItem.Reports,
                NavItem.Gamification,
                NavItem.Settings
            )

            val showBottomBar = currentRoute != "timer"

            TapasyaTheme(darkTheme = isDarkMode) {
                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                bottomNavItems.forEach { item ->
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
                                                imageVector = item.icon,
                                                contentDescription = item.title,
                                                tint = if (selected) TapasyaGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.title,
                                                color = if (selected) TapasyaGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = NavItem.Home.route
                        ) {
                            composable(NavItem.Home.route) {
                                HomeScreen(
                                    tasks = todayTasks,
                                    currentLevel = currentLevel,
                                    userXp = userXp,
                                    currentStreak = currentStreak,
                                    isDarkMode = isDarkMode,
                                    isSoundMuted = isSoundMuted,
                                    activeTask = activeTask,
                                    timerRemainingSeconds = timerRemainingSeconds,
                                    isTimerRunning = isTimerRunning,
                                    onStartTimer = { task ->
                                        viewModel.startTimerForTask(task)
                                        navController.navigate("timer")
                                    },
                                    onOpenTimerScreen = {
                                        navController.navigate("timer")
                                    },
                                    onOpenCompletionModal = { task ->
                                        viewModel.openCompletionModal(task)
                                    },
                                    onOpenAddTask = {
                                        isAddingTask = true
                                    },
                                    onEditTask = { task ->
                                        editingTask = task
                                    },
                                    onDeleteTask = { task ->
                                        viewModel.deleteTask(task)
                                    },
                                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                                    onToggleMute = { viewModel.toggleSoundMute() },
                                    getCategoryColor = { viewModel.getCategoryColor(it) },
                                    getCategoryIcon = { viewModel.getCategoryIcon(it) },
                                    calculateScoreDetail = { viewModel.calculateTodayScoreDetail(it) }
                                )
                            }

                            composable(NavItem.Reports.route) {
                                val scoreDetail = remember(todayTasks) { viewModel.calculateTodayScoreDetail(todayTasks) }
                                ReportsScreen(
                                    tasks = todayTasks,
                                    allReports = allReports,
                                    currentStreak = currentStreak,
                                    scoreDetail = scoreDetail
                                )
                            }

                            composable(NavItem.Gamification.route) {
                                GamificationScreen(
                                    currentLevel = currentLevel,
                                    userXp = userXp,
                                    currentStreak = currentStreak,
                                    longestStreak = longestStreak,
                                    badges = viewModel.getBadges()
                                )
                            }

                            composable(NavItem.Settings.route) {
                                SettingsScreen(
                                    isDarkMode = isDarkMode,
                                    isSoundMuted = isSoundMuted,
                                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                                    onToggleMute = { viewModel.toggleSoundMute() },
                                    onReseedSampleData = { viewModel.clearAllAndReseed() },
                                    aiTips = viewModel.getAiCoachTips(todayTasks)
                                )
                            }

                            composable("timer") {
                                activeTask?.let { task ->
                                    TimerFocusScreen(
                                        task = task,
                                        remainingSeconds = timerRemainingSeconds,
                                        isTimerRunning = isTimerRunning,
                                        isAmbientSoundPlaying = isAmbientSoundPlaying,
                                        onPause = { viewModel.pauseTimer() },
                                        onResume = { viewModel.resumeTimer() },
                                        onStop = {
                                            viewModel.stopTimer()
                                            navController.popBackStack()
                                        },
                                        onOpenCompletionModal = {
                                            viewModel.openCompletionModal(task)
                                        },
                                        onToggleAmbientSound = {
                                            viewModel.toggleAmbientSound()
                                        },
                                        onBack = {
                                            navController.popBackStack()
                                        }
                                    )
                                } ?: run {
                                    // Fallback if no task is active
                                    LaunchedEffect(Unit) {
                                        navController.popBackStack()
                                    }
                                }
                            }
                        }

                        // Completion Modal
                        modalTask?.let { task ->
                            TaskCompletionModal(
                                task = task,
                                onDismiss = { viewModel.dismissCompletionModal() },
                                onSave = { completed, focusScore, extMins, reason ->
                                    viewModel.recordCompletion(
                                        taskId = task.id,
                                        completed = completed,
                                        focusScore = focusScore,
                                        extensionMinutes = extMins,
                                        missedReason = reason
                                    )
                                }
                            )
                        }

                        // Add Task Dialog
                        if (isAddingTask) {
                            AddEditTaskDialog(
                                existingTask = null,
                                onDismiss = { isAddingTask = false },
                                onSave = { title, cat, prio, start, dur, notes ->
                                    viewModel.addTask(title, cat, prio, start, dur, notes)
                                    isAddingTask = false
                                }
                            )
                        }

                        // Edit Task Dialog
                        editingTask?.let { task ->
                            AddEditTaskDialog(
                                existingTask = task,
                                onDismiss = { editingTask = null },
                                onSave = { title, cat, prio, start, dur, notes ->
                                    viewModel.updateTask(
                                        task.copy(
                                            title = title,
                                            category = cat,
                                            priority = prio,
                                            startTime = start,
                                            durationMinutes = dur,
                                            notes = notes
                                        )
                                    )
                                    editingTask = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
