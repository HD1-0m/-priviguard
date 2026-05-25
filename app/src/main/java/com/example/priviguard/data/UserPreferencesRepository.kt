package com.example.priviguard.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val LAST_SCAN_TIME = longPreferencesKey("last_scan_time")
        val COMPLETED_GUIDE_TASKS = stringSetPreferencesKey("completed_guide_tasks")
    }

    val lastScanTime: Flow<Long> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.LAST_SCAN_TIME] ?: 0L
        }

    val completedGuideTasks: Flow<Set<String>> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.COMPLETED_GUIDE_TASKS] ?: emptySet()
        }

    suspend fun updateLastScanTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_SCAN_TIME] = time
        }
    }

    suspend fun toggleGuideTask(taskId: String, completed: Boolean) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.COMPLETED_GUIDE_TASKS] ?: emptySet()
            val updated = if (completed) {
                current + taskId
            } else {
                current - taskId
            }
            preferences[PreferencesKeys.COMPLETED_GUIDE_TASKS] = updated
        }
    }
}
