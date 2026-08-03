package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: String, // e.g. "Physics", "Chemistry", "Biology", "Mathematics", "YouTube", "Break", "Reading", "Other"
    val priority: String = "MEDIUM", // "HIGH", "MEDIUM", "LOW"
    val startTime: String, // e.g. "14:00"
    val durationMinutes: Int, // e.g. 120
    val dateString: String, // e.g. "2026-08-03"
    val status: String = "PLANNED", // "PLANNED", "IN_PROGRESS", "COMPLETED", "EXTENDED", "MISSED"
    val focusScore: Int = 100, // 100, 75, 50, 25, or 0 if missed
    val missedReason: String? = null, // "Too difficult", "Lost focus", "Phone distraction", "Unexpected work", "Felt tired", "Other"
    val extensionCount: Int = 0, // how many times extended
    val actualCompletedMinutes: Int = 0,
    val notes: String = ""
) {
    val isStudyCategory: Boolean
        get() = category !in listOf("YouTube", "Break", "Other")

    val endTimeFormatted: String
        get() {
            val parts = startTime.split(":")
            if (parts.size != 2) return startTime
            val startHour = parts[0].toIntOrNull() ?: 14
            val startMin = parts[1].toIntOrNull() ?: 0
            val totalMins = startHour * 60 + startMin + durationMinutes
            val endHour = (totalMins / 60) % 24
            val endMin = totalMins % 60
            return String.format("%02d:%02d", endHour, endMin)
        }
}
