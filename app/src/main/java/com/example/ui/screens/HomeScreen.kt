package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TapasyaLevel
import com.example.data.model.TaskEntity
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    tasks: List<TaskEntity>,
    currentLevel: TapasyaLevel,
    userXp: Int,
    currentStreak: Int,
    isDarkMode: Boolean,
    isSoundMuted: Boolean,
    activeTask: TaskEntity?,
    timerRemainingSeconds: Long,
    isTimerRunning: Boolean,
    onStartTimer: (TaskEntity) -> Unit,
    onOpenTimerScreen: () -> Unit,
    onOpenCompletionModal: (TaskEntity) -> Unit,
    onOpenAddTask: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleMute: () -> Unit,
    getCategoryColor: (String) -> Color,
    getCategoryIcon: (String) -> String,
    calculateScoreDetail: (List<TaskEntity>) -> com.example.data.model.TapasyaScoreDetail,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Physics", "Chemistry", "Biology", "Mathematics", "YouTube", "Break")

    val filteredTasks = if (selectedCategory == "All") {
        tasks
    } else {
        tasks.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val totalPlannedMinutes = tasks.sumOf { it.durationMinutes }
    val totalCompletedMinutes = tasks.sumOf {
        if (it.actualCompletedMinutes > 0) it.actualCompletedMinutes
        else if (it.status == "COMPLETED") it.durationMinutes
        else 0
    }
    val completionPercentage = if (totalPlannedMinutes > 0) {
        ((totalCompletedMinutes.toFloat() / totalPlannedMinutes) * 100).toInt().coerceIn(0, 100)
    } else 0

    val scoreDetail = remember(tasks) { calculateScoreDetail(tasks) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddTask,
                containerColor = TapasyaGold,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            state = rememberLazyListState(),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // 1. Level, XP & Streak Header
            item {
                LevelXpHeader(
                    currentLevel = currentLevel,
                    userXp = userXp,
                    currentStreak = currentStreak,
                    isDarkMode = isDarkMode,
                    isSoundMuted = isSoundMuted,
                    onToggleDarkMode = onToggleDarkMode,
                    onToggleMute = onToggleMute
                )
            }

            // 2. Active Timer Floating Banner (if running or paused)
            item {
                AnimatedVisibility(
                    visible = activeTask != null,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    activeTask?.let { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable(onClick = onOpenTimerScreen),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = TapasyaOrange.copy(alpha = 0.2f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TapasyaOrange),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Timer, contentDescription = "Active Timer", tint = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "FOCUS MODE ACTIVE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TapasyaOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val mm = timerRemainingSeconds / 60
                                    val ss = timerRemainingSeconds % 60
                                    Text(
                                        text = String.format("%02d:%02d", mm, ss),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TapasyaGold
                                    )
                                    Text(
                                        text = "Tap for Session",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Today's Summary Banner & Tapasya Score
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "TODAY'S PROGRESS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TapasyaGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatHrMin(totalCompletedMinutes)} / ${formatHrMin(totalPlannedMinutes)} Planned",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TapasyaGold.copy(alpha = 0.2f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "$completionPercentage%",
                                    color = TapasyaGold,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { completionPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = TapasyaGold,
                            trackColor = MaterialTheme.colorScheme.background,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tapasya Score: ${scoreDetail.score}/100",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Grade: ${scoreDetail.grade}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TapasyaAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. Category Filter Chips
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // 5. Tasks List
            if (filteredTasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🧘", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No tasks planned for $selectedCategory",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + to plan your Tapasya timetable for today!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->
                    TaskCard(
                        task = task,
                        categoryColor = getCategoryColor(task.category),
                        categoryIcon = getCategoryIcon(task.category),
                        onStartTimer = { onStartTimer(task) },
                        onOpenCompletionModal = { onOpenCompletionModal(task) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }
        }
    }
}

fun formatHrMin(mins: Int): String {
    val h = mins / 60
    val m = mins % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
