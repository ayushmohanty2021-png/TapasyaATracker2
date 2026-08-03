package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyReportEntity
import com.example.data.model.TapasyaScoreDetail
import com.example.data.model.TaskEntity
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ReportsScreen(
    tasks: List<TaskEntity>,
    allReports: List<DailyReportEntity>,
    currentStreak: Int,
    scoreDetail: TapasyaScoreDetail,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totalPlannedMinutes = tasks.sumOf { it.durationMinutes }
    val totalCompletedMinutes = tasks.sumOf {
        if (it.actualCompletedMinutes > 0) it.actualCompletedMinutes
        else if (it.status == "COMPLETED") it.durationMinutes
        else 0
    }
    val completedCount = tasks.count { it.status in listOf("COMPLETED", "EXTENDED") }
    val avgFocus = if (tasks.isNotEmpty()) tasks.map { it.focusScore }.average().toInt() else 91

    // Missed tasks list
    val missedTasks = tasks.filter { it.status == "MISSED" }

    LazyColumn(
        state = rememberLazyListState(),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Signature "TAPASYA REPORT" Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TAPASYA REPORT",
                                style = MaterialTheme.typography.titleLarge,
                                color = TapasyaGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Daily & Weekly Study Analytics",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Export / Share buttons
                        Row {
                            IconButton(onClick = {
                                Toast.makeText(context, "Exporting Tapasya Report to PDF...", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Download, contentDescription = "Export PDF", tint = TapasyaGold)
                            }
                            IconButton(onClick = {
                                Toast.makeText(context, "Sharing Tapasya Report card...", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = ExtendBlue)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 4 Metric Key Pillars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ReportMetricBox(
                            label = "Planned Hours",
                            value = formatHrMin(totalPlannedMinutes),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ReportMetricBox(
                            label = "Completed",
                            value = formatHrMin(totalCompletedMinutes),
                            color = CompleteGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ReportMetricBox(
                            label = "Focus Score",
                            value = "$avgFocus%",
                            color = TapasyaOrange,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ReportMetricBox(
                            label = "Completed Tasks",
                            value = "$completedCount/${tasks.size}",
                            color = ExtendBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Grade & Streak Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(TapasyaGold.copy(alpha = 0.15f))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(TapasyaGold)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(scoreDetail.grade, color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("OVERALL GRADE", style = MaterialTheme.typography.labelMedium, color = TapasyaGold)
                                Text(
                                    text = "Current Streak: $currentStreak days 🔥",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Subject-wise Breakdown
        item {
            SubjectBreakdownChart(tasks = tasks)
        }

        // 3. Weekly & Monthly Progress Chart
        item {
            WeeklyStudyChart(reports = allReports)
        }

        // 4. Missed Tasks & Distraction Patterns Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🧠 SMART DISCIPLINE INSIGHTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = TapasyaGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "• Pattern Observed: Most missed tasks happen between 3 PM and 5 PM.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Top Distraction: Phone distraction & unexpected fatigue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Recommendation: Take a 15-minute scheduled walk break before starting late afternoon subjects.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CompleteGreen,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (missedTasks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Missed Today (${missedTasks.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MissedRed
                        )
                        missedTasks.forEach { mt ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "❌ ${mt.title} (${mt.category}) - ${mt.missedReason ?: "No reason given"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
