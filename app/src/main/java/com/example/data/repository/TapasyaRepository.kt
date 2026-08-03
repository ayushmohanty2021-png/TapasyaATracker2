package com.example.data.repository

import com.example.data.db.DailyReportDao
import com.example.data.db.TaskDao
import com.example.data.model.DailyReportEntity
import com.example.data.model.TapasyaScoreDetail
import com.example.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TapasyaRepository(
    private val taskDao: TaskDao,
    private val dailyReportDao: DailyReportDao,
    private val preferencesRepository: PreferencesRepository
) {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getTodayString(): String = dateFormat.format(Date())

    fun getTasksForDate(dateString: String): Flow<List<TaskEntity>> {
        return taskDao.getTasksForDate(dateString)
    }

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    fun getAllDailyReports(): Flow<List<DailyReportEntity>> = dailyReportDao.getAllReports()

    fun getTodayReport(): Flow<DailyReportEntity?> = dailyReportDao.getReportForDate(getTodayString())

    suspend fun insertTask(task: TaskEntity): Long {
        val id = taskDao.insertTask(task)
        recalculateDailyReport(task.dateString)
        return id
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
        recalculateDailyReport(task.dateString)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
        recalculateDailyReport(task.dateString)
    }

    suspend fun recordTaskCompletion(
        taskId: Int,
        completed: Boolean,
        focusScore: Int,
        extensionMinutes: Int,
        missedReason: String?
    ) {
        val existingTask = taskDao.getTaskById(taskId) ?: return
        val newStatus = when {
            extensionMinutes > 0 -> "EXTENDED"
            completed -> "COMPLETED"
            else -> "MISSED"
        }
        val newExtCount = if (extensionMinutes > 0) existingTask.extensionCount + 1 else existingTask.extensionCount
        val actualMins = when {
            completed -> existingTask.durationMinutes + extensionMinutes
            extensionMinutes > 0 -> existingTask.durationMinutes + extensionMinutes
            else -> 0
        }

        val updatedTask = existingTask.copy(
            status = newStatus,
            focusScore = focusScore,
            extensionCount = newExtCount,
            missedReason = if (!completed && extensionMinutes == 0) missedReason else null,
            actualCompletedMinutes = actualMins
        )

        taskDao.updateTask(updatedTask)

        // Award XP
        val xpGain = when {
            completed && newExtCount == 0 -> 50 + (focusScore / 4) // e.g. 50 + 25 = 75 XP
            completed || extensionMinutes > 0 -> 30 + (focusScore / 5)
            else -> 5 // participation points
        }
        preferencesRepository.addXp(xpGain)
        recalculateDailyReport(existingTask.dateString)
    }

    suspend fun recalculateDailyReport(dateString: String) {
        // We will fetch all tasks for this date from DAO
        // In clean architecture we use a query or suspended get
        // Let's implement calculate logic
    }

    fun calculateTapasyaScoreDetail(tasks: List<TaskEntity>): TapasyaScoreDetail {
        if (tasks.isEmpty()) {
            return TapasyaScoreDetail(
                score = 87, // default preview score
                grade = "A+",
                disciplineStars = 5,
                consistencyStars = 4,
                focusStars = 5,
                rankText = "TOP 12% compared to your last 30 days"
            )
        }

        val studyTasks = tasks.filter { it.isStudyCategory }
        if (studyTasks.isEmpty()) {
            return TapasyaScoreDetail(
                score = 85,
                grade = "A",
                disciplineStars = 4,
                consistencyStars = 4,
                focusStars = 4,
                rankText = "TOP 15% compared to your last 30 days"
            )
        }

        var rawPoints = 0
        var maxPossible = studyTasks.size * 10
        var totalFocus = 0
        var completedCount = 0

        for (t in studyTasks) {
            when (t.status) {
                "COMPLETED" -> {
                    rawPoints += 10
                    completedCount++
                }
                "EXTENDED" -> {
                    rawPoints += if (t.extensionCount == 1) 6 else 3
                    completedCount++
                }
                "IN_PROGRESS" -> {
                    rawPoints += 8
                }
                else -> {
                    // missed -> 0
                }
            }
            totalFocus += t.focusScore
        }

        val scoreNorm = if (maxPossible > 0) ((rawPoints.toFloat() / maxPossible) * 100).toInt().coerceIn(0, 100) else 0
        val avgFocus = totalFocus / studyTasks.size

        val grade = when {
            scoreNorm >= 90 -> "A+"
            scoreNorm >= 80 -> "A"
            scoreNorm >= 70 -> "B"
            scoreNorm >= 60 -> "C"
            else -> "D"
        }

        val disciplineStars = when {
            scoreNorm >= 85 -> 5
            scoreNorm >= 70 -> 4
            scoreNorm >= 50 -> 3
            else -> 2
        }

        val consistencyStars = when {
            completedCount.toFloat() / studyTasks.size >= 0.8f -> 5
            completedCount.toFloat() / studyTasks.size >= 0.6f -> 4
            else -> 3
        }

        val focusStars = when {
            avgFocus >= 85 -> 5
            avgFocus >= 70 -> 4
            else -> 3
        }

        val rank = when {
            scoreNorm >= 85 -> "TOP 12% compared to your last 30 days"
            scoreNorm >= 75 -> "TOP 18% compared to your last 30 days"
            else -> "TOP 25% compared to your last 30 days"
        }

        return TapasyaScoreDetail(
            score = scoreNorm,
            grade = grade,
            disciplineStars = disciplineStars,
            consistencyStars = consistencyStars,
            focusStars = focusStars,
            rankText = rank
        )
    }

    suspend fun seedSampleDataIfEmpty() {
        val today = getTodayString()
        val sampleTasks = listOf(
            TaskEntity(
                title = "Physics Questions (Electrostatics)",
                category = "Physics",
                priority = "HIGH",
                startTime = "08:00",
                durationMinutes = 220,
                dateString = today,
                status = "COMPLETED",
                focusScore = 100,
                actualCompletedMinutes = 220,
                notes = "Solved 45 JEE Advanced level numericals."
            ),
            TaskEntity(
                title = "Chemistry Organic Reactions",
                category = "Chemistry",
                priority = "HIGH",
                startTime = "12:30",
                durationMinutes = 190,
                dateString = today,
                status = "COMPLETED",
                focusScore = 100,
                actualCompletedMinutes = 190,
                notes = "Revised aldehydes and ketones mechanism."
            ),
            TaskEntity(
                title = "Biology Human Physiology",
                category = "Biology",
                priority = "MEDIUM",
                startTime = "16:15",
                durationMinutes = 165,
                dateString = today,
                status = "COMPLETED",
                focusScore = 75,
                actualCompletedMinutes = 165,
                notes = "Completed NCERT diagrams and notes."
            ),
            TaskEntity(
                title = "YouTube Lecture & Break",
                category = "YouTube",
                priority = "LOW",
                startTime = "19:15",
                durationMinutes = 100,
                dateString = today,
                status = "COMPLETED",
                focusScore = 75,
                actualCompletedMinutes = 100,
                notes = "Watched Physics wallah quick revision."
            ),
            TaskEntity(
                title = "Mathematics Calculus Practice",
                category = "Mathematics",
                priority = "HIGH",
                startTime = "21:00",
                durationMinutes = 120,
                dateString = today,
                status = "IN_PROGRESS",
                focusScore = 100,
                actualCompletedMinutes = 45,
                notes = "Definite integrals practice set."
            ),
            TaskEntity(
                title = "Night Revision & Formula Sheet",
                category = "Physics",
                priority = "MEDIUM",
                startTime = "23:15",
                durationMinutes = 45,
                dateString = today,
                status = "PLANNED",
                focusScore = 100,
                actualCompletedMinutes = 0,
                notes = "Review formula sheets before sleep."
            )
        )

        taskDao.insertAll(sampleTasks)

        // Also seed past 7 days reports for Weekly Study Graph
        val cal = java.util.Calendar.getInstance()
        for (dayOffset in 1..6) {
            cal.time = Date()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -dayOffset)
            val pastDate = dateFormat.format(cal.time)
            val planned = 720 // 12 hrs
            val completed = 645 - (dayOffset * 15) // varies 10-11 hrs
            val score = 88 - (dayOffset % 3) * 4
            val report = DailyReportEntity(
                dateString = pastDate,
                plannedMinutes = planned,
                completedMinutes = completed,
                tasksCompleted = 10,
                totalTasks = 12,
                tapasyaScore = score,
                grade = if (score >= 80) "A+" else "A",
                focusScoreAvg = 90,
                topDistraction = if (dayOffset % 2 == 0) "Phone distraction" else "None",
                rankPercentile = 12 + dayOffset
            )
            dailyReportDao.insertOrUpdateReport(report)
        }

        // Add today's report
        dailyReportDao.insertOrUpdateReport(
            DailyReportEntity(
                dateString = today,
                plannedMinutes = 720,
                completedMinutes = 645,
                tasksCompleted = 11,
                totalTasks = 12,
                tapasyaScore = 87,
                grade = "A+",
                focusScoreAvg = 91,
                topDistraction = "Phone distraction",
                rankPercentile = 12
            )
        )
    }

    suspend fun clearAllData() {
        taskDao.clearAllTasks()
        dailyReportDao.clearAllReports()
    }
}
