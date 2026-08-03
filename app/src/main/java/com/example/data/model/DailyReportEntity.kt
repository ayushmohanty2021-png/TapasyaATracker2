package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_reports")
data class DailyReportEntity(
    @PrimaryKey
    val dateString: String, // "YYYY-MM-DD"
    val plannedMinutes: Int,
    val completedMinutes: Int,
    val tasksCompleted: Int,
    val totalTasks: Int,
    val tapasyaScore: Int, // 0 to 100
    val grade: String, // "A+", "A", "B", "C", "D"
    val focusScoreAvg: Int,
    val topDistraction: String = "None",
    val rankPercentile: Int = 12 // e.g. Top 12% compared to last 30 days
)
