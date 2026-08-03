package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tapasya_prefs")

class PreferencesRepository(private val context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val KEY_IS_SOUND_MUTED = booleanPreferencesKey("is_sound_muted")
        val KEY_USER_XP = intPreferencesKey("user_xp")
        val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        val KEY_LONGEST_STREAK = intPreferencesKey("longest_streak")
        val KEY_HAS_SEEDED = booleanPreferencesKey("has_seeded_sample")
        val KEY_ACTIVE_TASK_ID = intPreferencesKey("active_task_id")
    }

    val isDarkModeFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_IS_DARK_MODE] ?: true // default dark mode ON
    }

    val isSoundMutedFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_IS_SOUND_MUTED] ?: false
    }

    val userXpFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_USER_XP] ?: 850 // Monk level by default so progress is visible
    }

    val currentStreakFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_STREAK] ?: 27 // 27 days as user imagined
    }

    val longestStreakFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_LONGEST_STREAK] ?: 34
    }

    val hasSeededFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_HAS_SEEDED] ?: false
    }

    val activeTaskIdFlow: Flow<Int?> = dataStore.data.map { prefs ->
        val id = prefs[KEY_ACTIVE_TASK_ID]
        if (id == null || id <= 0) null else id
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_DARK_MODE] = enabled
        }
    }

    suspend fun setSoundMuted(muted: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_SOUND_MUTED] = muted
        }
    }

    suspend fun addXp(amount: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_USER_XP] ?: 850
            prefs[KEY_USER_XP] = current + amount
        }
    }

    suspend fun incrementStreak() {
        dataStore.edit { prefs ->
            val current = prefs[KEY_CURRENT_STREAK] ?: 27
            val longest = prefs[KEY_LONGEST_STREAK] ?: 34
            val next = current + 1
            prefs[KEY_CURRENT_STREAK] = next
            if (next > longest) {
                prefs[KEY_LONGEST_STREAK] = next
            }
        }
    }

    suspend fun setHasSeeded(seeded: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_HAS_SEEDED] = seeded
        }
    }

    suspend fun setActiveTaskId(taskId: Int?) {
        dataStore.edit { prefs ->
            if (taskId == null) {
                prefs.remove(KEY_ACTIVE_TASK_ID)
            } else {
                prefs[KEY_ACTIVE_TASK_ID] = taskId
            }
        }
    }
}
