package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyReportEntity
import com.example.ui.theme.*

@Composable
fun WeeklyStudyChart(
    reports: List<DailyReportEntity>,
    modifier: Modifier = Modifier
) {
    val sortedReports = reports.sortedBy { it.dateString }.takeLast(7)
    val maxMinutes = (sortedReports.maxOfOrNull { it.completedMinutes } ?: 720).coerceAtLeast(1)
    val totalMins = sortedReports.sumOf { it.completedMinutes }
    val avgMins = if (sortedReports.isNotEmpty()) totalMins / sortedReports.size else 0
    val bestDay = sortedReports.maxByOrNull { it.completedMinutes }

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
                text = "WEEKLY STUDY HOURS & TRENDS",
                style = MaterialTheme.typography.labelMedium,
                color = TapasyaGold,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Summary Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatPill(
                    label = "Avg Daily",
                    value = formatMinutes(avgMins),
                    color = ExtendBlue
                )
                StatPill(
                    label = "Best Day",
                    value = bestDay?.let { formatMinutes(it.completedMinutes) } ?: "0h",
                    color = CompleteGreen
                )
                StatPill(
                    label = "Longest Streak",
                    value = "34 Days",
                    color = StreakFire
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bars Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (sortedReports.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No past reports available yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    sortedReports.forEachIndexed { idx, rep ->
                        val fraction = (rep.completedMinutes.toFloat() / maxMinutes).coerceIn(0.08f, 1f)
                        val animatedFraction by animateFloatAsState(targetValue = fraction, label = "bar_$idx")
                        val isToday = idx == sortedReports.lastIndex

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            val h = (rep.completedMinutes / 60)
                            Text(
                                text = "${h}h",
                                fontSize = 10.sp,
                                color = if (isToday) TapasyaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .fillMaxHeight(animatedFraction)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (isToday) TapasyaGold else ExtendBlue.copy(alpha = 0.7f))
                                    .border(
                                        width = if (isToday) 1.dp else 0.dp,
                                        color = if (isToday) TapasyaOrange else Color.Transparent,
                                        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = getDayLabel(rep.dateString, isToday),
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                color = if (isToday) TapasyaGold else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

fun formatMinutes(mins: Int): String {
    val h = mins / 60
    val m = mins % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun getDayLabel(dateString: String, isToday: Boolean): String {
    if (isToday) return "TODAY"
    val parts = dateString.split("-")
    if (parts.size == 3) {
        return "${parts[1]}/${parts[2]}"
    }
    return dateString
}
