package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskEntity
import com.example.ui.theme.*

data class SubjectHours(
    val category: String,
    val minutes: Int,
    val color: Color,
    val icon: String
) {
    val formatted: String
        get() {
            val h = minutes / 60
            val m = minutes % 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }
}

@Composable
fun SubjectBreakdownChart(
    tasks: List<TaskEntity>,
    modifier: Modifier = Modifier
) {
    // Group tasks by category
    val map = mutableMapOf<String, Int>()
    var totalMinutes = 0

    for (t in tasks) {
        val mins = if (t.actualCompletedMinutes > 0) t.actualCompletedMinutes else if (t.status == "COMPLETED") t.durationMinutes else 0
        if (mins > 0) {
            map[t.category] = (map[t.category] ?: 0) + mins
            totalMinutes += mins
        }
    }

    val subjectList = map.entries.map { (cat, mins) ->
        val color = when (cat) {
            "Physics" -> PhysicsColor
            "Chemistry" -> ChemistryColor
            "Biology" -> BiologyColor
            "Mathematics", "Maths" -> MathColor
            "YouTube" -> YouTubeColor
            "Break" -> BreakColor
            else -> DefaultCatColor
        }
        val icon = when (cat) {
            "Physics" -> "⚛️"
            "Chemistry" -> "🧪"
            "Biology" -> "🧬"
            "Mathematics", "Maths" -> "📐"
            "YouTube" -> "📺"
            "Break" -> "☕"
            else -> "📝"
        }
        SubjectHours(cat, mins, color, icon)
    }.sortedByDescending { it.minutes }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                text = "SUBJECT-WISE BREAKDOWN",
                style = MaterialTheme.typography.labelMedium,
                color = TapasyaGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (subjectList.isEmpty()) {
                Text(
                    text = "No study hours completed yet today. Start a task!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                subjectList.forEach { item ->
                    val fraction = if (totalMinutes > 0) item.minutes.toFloat() / totalMinutes else 0f
                    val animatedFraction by animateFloatAsState(targetValue = fraction, label = "subject_${item.category}")

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.icon)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = item.formatted,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = item.color
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { animatedFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = item.color,
                            trackColor = MaterialTheme.colorScheme.background,
                        )
                    }
                }
            }
        }
    }
}
