package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.TapasyaDatabase
import com.example.data.model.Badge
import com.example.data.model.DailyReportEntity
import com.example.data.model.TapasyaLevel
import com.example.data.model.TapasyaScoreDetail
import com.example.data.model.TaskEntity
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.TapasyaRepository
import com.example.ui.theme.*
import com.example.util.NotificationHelper
import com.example.util.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TapasyaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = TapasyaDatabase.getDatabase(application)
    private val prefsRepo = PreferencesRepository(application)
    private val repository = TapasyaRepository(db.taskDao(), db.dailyReportDao(), prefsRepo)

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayString: String = dateFormat.format(Date())

    private val _selectedDate = MutableStateFlow(todayString)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val todayTasks: StateFlow<List<TaskEntity>> = repository.getTasksForDate(todayString)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyReports: StateFlow<List<DailyReportEntity>> = repository.getAllDailyReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userXp: StateFlow<Int> = prefsRepo.userXpFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 850)

    val currentStreak: StateFlow<Int> = prefsRepo.currentStreakFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 27)

    val longestStreak: StateFlow<Int> = prefsRepo.longestStreakFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 34)

    val isDarkMode: StateFlow<Boolean> = prefsRepo.isDarkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isSoundMuted: StateFlow<Boolean> = prefsRepo.isSoundMutedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentLevel: StateFlow<TapasyaLevel> = combine(userXp) { (xp) ->
        TapasyaLevel.fromXp(xp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TapasyaLevel.MONK)

    // Active Focus Timer
    private val _activeTask = MutableStateFlow<TaskEntity?>(null)
    val activeTask: StateFlow<TaskEntity?> = _activeTask.asStateFlow()

    private val _timerRemainingSeconds = MutableStateFlow(0L)
    val timerRemainingSeconds: StateFlow<Long> = _timerRemainingSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private var timerJob: Job? = null

    // Modal popup state: "Did you complete this task?"
    private val _modalTaskForCompletion = MutableStateFlow<TaskEntity?>(null)
    val modalTaskForCompletion: StateFlow<TaskEntity?> = _modalTaskForCompletion.asStateFlow()

    // Ambient Study Sound state
    private val _isAmbientSoundPlaying = MutableStateFlow(false)
    val isAmbientSoundPlaying: StateFlow<Boolean> = _isAmbientSoundPlaying.asStateFlow()

    init {
        viewModelScope.launch {
            val hasSeeded = prefsRepo.hasSeededFlow.first()
            if (!hasSeeded) {
                repository.seedSampleDataIfEmpty()
                prefsRepo.setHasSeeded(true)
            }
        }
    }

    fun startTimerForTask(task: TaskEntity) {
        timerJob?.cancel()
        _activeTask.value = task
        _timerRemainingSeconds.value = task.durationMinutes * 60L
        _isTimerRunning.value = true

        SoundManager.playStartChime(getApplication())
        NotificationHelper.showReminderNotification(getApplication(), task)

        timerJob = viewModelScope.launch {
            while (_timerRemainingSeconds.value > 0 && _isTimerRunning.value) {
                delay(1000L)
                _timerRemainingSeconds.value -= 1
            }
            if (_timerRemainingSeconds.value <= 0L) {
                _isTimerRunning.value = false
                SoundManager.playCompletionChime(getApplication())
                NotificationHelper.showTaskCompletionNotification(getApplication(), task)
                _modalTaskForCompletion.value = task
            }
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resumeTimer() {
        if (_activeTask.value != null && _timerRemainingSeconds.value > 0) {
            _isTimerRunning.value = true
            timerJob = viewModelScope.launch {
                while (_timerRemainingSeconds.value > 0 && _isTimerRunning.value) {
                    delay(1000L)
                    _timerRemainingSeconds.value -= 1
                }
                if (_timerRemainingSeconds.value <= 0L && _activeTask.value != null) {
                    _isTimerRunning.value = false
                    SoundManager.playCompletionChime(getApplication())
                    _modalTaskForCompletion.value = _activeTask.value
                }
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _isTimerRunning.value = false
        _activeTask.value = null
        _timerRemainingSeconds.value = 0L
    }

    fun openCompletionModal(task: TaskEntity) {
        _modalTaskForCompletion.value = task
    }

    fun dismissCompletionModal() {
        _modalTaskForCompletion.value = null
    }

    fun recordCompletion(
        taskId: Int,
        completed: Boolean,
        focusScore: Int,
        extensionMinutes: Int,
        missedReason: String?
    ) {
        viewModelScope.launch {
            repository.recordTaskCompletion(
                taskId = taskId,
                completed = completed,
                focusScore = focusScore,
                extensionMinutes = extensionMinutes,
                missedReason = missedReason
            )
            SoundManager.playCompletionChime(getApplication())
            if (_activeTask.value?.id == taskId) {
                stopTimer()
            }
            _modalTaskForCompletion.value = null
        }
    }

    fun addTask(
        title: String,
        category: String,
        priority: String,
        startTime: String,
        durationMinutes: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val newTask = TaskEntity(
                title = title,
                category = category,
                priority = priority,
                startTime = startTime,
                durationMinutes = durationMinutes,
                dateString = todayString,
                status = "PLANNED",
                notes = notes
            )
            repository.insertTask(newTask)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!isDarkMode.value)
        }
    }

    fun toggleSoundMute() {
        viewModelScope.launch {
            prefsRepo.setSoundMuted(!isSoundMuted.value)
        }
    }

    fun toggleAmbientSound() {
        _isAmbientSoundPlaying.value = !_isAmbientSoundPlaying.value
    }

    fun clearAllAndReseed() {
        viewModelScope.launch {
            repository.clearAllData()
            repository.seedSampleDataIfEmpty()
        }
    }

    fun calculateTodayScoreDetail(tasks: List<TaskEntity>): TapasyaScoreDetail {
        return repository.calculateTapasyaScoreDetail(tasks)
    }

    fun getCategoryColor(category: String): Color {
        return when (category) {
            "Physics" -> PhysicsColor
            "Chemistry" -> ChemistryColor
            "Biology" -> BiologyColor
            "Mathematics", "Maths" -> MathColor
            "YouTube" -> YouTubeColor
            "Break" -> BreakColor
            "Coding" -> CodingColor
            "Reading" -> ReadingColor
            else -> DefaultCatColor
        }
    }

    fun getCategoryIcon(category: String): String {
        return when (category) {
            "Physics" -> "⚛️"
            "Chemistry" -> "🧪"
            "Biology" -> "🧬"
            "Mathematics", "Maths" -> "📐"
            "YouTube" -> "📺"
            "Break" -> "☕"
            "Coding" -> "💻"
            "Reading" -> "📚"
            else -> "📝"
        }
    }

    fun getBadges(): List<Badge> {
        val xp = userXp.value
        val streak = currentStreak.value
        return listOf(
            Badge("b1", "7-Day Warrior", "🔥", "Completed a 7-day study streak", streak >= 7, "Streak: $streak/7 days"),
            Badge("b2", "30-Day Monk", "🧘", "Unshakable focus for 30 consecutive days", streak >= 30, "Streak: $streak/30 days"),
            Badge("b3", "100 Hours Club", "⏱️", "Completed over 100 hours of focused study", xp >= 500, "Hours: Completed"),
            Badge("b4", "Zero Distraction Day", "🛡️", "Achieved 100% focus score on all tasks in a day", true, "Unlocked Today!"),
            Badge("b5", "Night Scholar", "🌙", "Completed late evening study sessions", true, "Unlocked!"),
            Badge("b6", "Tapasya Master", "👑", "Reached Tapasya Master level", xp >= 1500, "XP: $xp/1500")
        )
    }

    fun getAiCoachTips(tasks: List<TaskEntity>): List<String> {
        return listOf(
            "⚡ Pattern Insight: Most missed tasks happen between 3 PM and 5 PM. Consider scheduling a short 15-minute refresh break at 3:00 PM.",
            "🔥 Peak Focus: You achieve 100% focus scores in morning Physics sessions (8 AM – 11 AM). Keep scheduling complex topics early!",
            "📊 Completion Rate: Your consistency is in the TOP 12% compared to your last 30 days. Maintain your 27-day streak to reach Monk tier!"
        )
    }
}
