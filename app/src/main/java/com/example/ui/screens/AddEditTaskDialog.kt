package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TaskEntity
import com.example.ui.theme.*

@Composable
fun AddEditTaskDialog(
    existingTask: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, priority: String, startTime: String, durationMinutes: Int, notes: String) -> Unit
) {
    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var category by remember { mutableStateOf(existingTask?.category ?: "Physics") }
    var priority by remember { mutableStateOf(existingTask?.priority ?: "MEDIUM") }
    var startTime by remember { mutableStateOf(existingTask?.startTime ?: "08:00") }
    var durationMinutes by remember { mutableStateOf(existingTask?.durationMinutes ?: 120) }
    var notes by remember { mutableStateOf(existingTask?.notes ?: "") }

    val categories = listOf("Physics", "Chemistry", "Biology", "Mathematics", "YouTube", "Break", "Coding", "Reading", "Other")
    val priorities = listOf("HIGH", "MEDIUM", "LOW")
    val durationOptions = listOf(30, 60, 90, 120, 180, 240)
    val startTimeOptions = listOf("06:00", "08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00", "21:30")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = if (existingTask == null) "➕ Plan New Tapasya Task" else "✏️ Edit Task",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Name (e.g. Physics Questions)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category Selection
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(4).forEach { cat ->
                        val isSel = category == cat
                        FilterChip(
                            selected = isSel,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.drop(4).forEach { cat ->
                        val isSel = category == cat
                        FilterChip(
                            selected = isSel,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Priority Selection
                Text(
                    text = "Priority",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priorities.forEach { prio ->
                        val isSel = priority == prio
                        val col = when (prio) {
                            "HIGH" -> TapasyaOrange
                            "MEDIUM" -> TapasyaGold
                            else -> ExtendBlue
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) col.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (isSel) col else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { priority = prio }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = prio,
                                color = if (isSel) col else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Start Time Option Chips
                Text(
                    text = "Start Time",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    startTimeOptions.take(4).forEach { st ->
                        val isSel = startTime == st
                        FilterChip(
                            selected = isSel,
                            onClick = { startTime = st },
                            label = { Text(st, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    startTimeOptions.drop(4).forEach { st ->
                        val isSel = startTime == st
                        FilterChip(
                            selected = isSel,
                            onClick = { startTime = st },
                            label = { Text(st, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Duration in Minutes
                Text(
                    text = "Duration (${durationMinutes} min / ${durationMinutes / 60}h ${durationMinutes % 60}m)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    durationOptions.forEach { dur ->
                        val isSel = durationMinutes == dur
                        FilterChip(
                            selected = isSel,
                            onClick = { durationMinutes = dur },
                            label = { Text("${dur}m", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TapasyaGold.copy(alpha = 0.2f),
                                selectedLabelColor = TapasyaGold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, category, priority, startTime, durationMinutes, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TapasyaGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save Task", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
