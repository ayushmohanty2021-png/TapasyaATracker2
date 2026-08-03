package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TaskEntity
import com.example.ui.theme.*

enum class CompletionMode {
    COMPLETED, EXTENDED, MISSED
}

@Composable
fun TaskCompletionModal(
    task: TaskEntity,
    onDismiss: () -> Unit,
    onSave: (completed: Boolean, focusScore: Int, extensionMinutes: Int, missedReason: String?) -> Unit
) {
    var mode by remember { mutableStateOf(CompletionMode.COMPLETED) }
    var focusScore by remember { mutableStateOf(100) }
    var extendMinutes by remember { mutableStateOf(15) }
    var missedReason by remember { mutableStateOf("Lost focus") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(TapasyaGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("❓", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Did you complete this task?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TapasyaGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Primary Choice Tabs: YES / EXTEND / NO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModeTabButton(
                        text = "✅ Yes",
                        selected = mode == CompletionMode.COMPLETED,
                        selectedColor = CompleteGreen,
                        onClick = { mode = CompletionMode.COMPLETED },
                        modifier = Modifier.weight(1f)
                    )
                    ModeTabButton(
                        text = "⏳ Extend",
                        selected = mode == CompletionMode.EXTENDED,
                        selectedColor = ExtendBlue,
                        onClick = { mode = CompletionMode.EXTENDED },
                        modifier = Modifier.weight(1f)
                    )
                    ModeTabButton(
                        text = "❌ No",
                        selected = mode == CompletionMode.MISSED,
                        selectedColor = MissedRed,
                        onClick = { mode = CompletionMode.MISSED },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Conditionally Show Questions based on choice
                when (mode) {
                    CompletionMode.COMPLETED, CompletionMode.EXTENDED -> {
                        if (mode == CompletionMode.EXTENDED) {
                            Text(
                                text = "Extend time by:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15, 30, 60).forEach { mins ->
                                    val isSel = extendMinutes == mins
                                    Button(
                                        onClick = { extendMinutes = mins },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSel) ExtendBlue else MaterialTheme.colorScheme.surface,
                                            contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+${mins}m", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // THE UNIQUE FEATURE: How focused were you?
                        Text(
                            text = "How focused were you?",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val focusOptions = listOf(
                            100 to "🔥 100%",
                            75 to "😊 75%",
                            50 to "😐 50%",
                            25 to "😴 25%"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            focusOptions.forEach { (scoreVal, label) ->
                                val selected = focusScore == scoreVal
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) TapasyaGold else MaterialTheme.colorScheme.surface
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) TapasyaOrange else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { focusScore = scoreVal }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    CompletionMode.MISSED -> {
                        Text(
                            text = "Why was it missed?",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val reasons = listOf(
                            "Too difficult",
                            "Lost focus",
                            "Phone distraction",
                            "Unexpected work",
                            "Felt tired",
                            "Other"
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            reasons.chunked(2).forEach { rowReasons ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowReasons.forEach { reason ->
                                        val isSel = missedReason == reason
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isSel) MissedRed.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSel) MissedRed else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { missedReason = reason }
                                                .padding(vertical = 10.dp, horizontal = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = reason,
                                                color = if (isSel) MissedRed else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tapasya Score & XP Impact Preview Banner
                val (scoreText, xpText) = when (mode) {
                    CompletionMode.COMPLETED -> "+10 Tapasya Score" to "+${50 + (focusScore / 4)} XP"
                    CompletionMode.EXTENDED -> "+6 Tapasya Score" to "+${30 + (focusScore / 5)} XP"
                    CompletionMode.MISSED -> "0 Tapasya Score" to "+5 XP (Participation)"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔥 ", fontSize = 16.sp)
                        Text(scoreText, style = MaterialTheme.typography.labelLarge, color = TapasyaGold)
                    }
                    Text(xpText, style = MaterialTheme.typography.labelLarge, color = XpPurple)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons: Save vs Cancel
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
                            val completed = mode == CompletionMode.COMPLETED
                            val extMins = if (mode == CompletionMode.EXTENDED) extendMinutes else 0
                            val reason = if (mode == CompletionMode.MISSED) missedReason else null
                            onSave(completed, focusScore, extMins, reason)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TapasyaGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save Score", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ModeTabButton(
    text: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) selectedColor.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) selectedColor else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
