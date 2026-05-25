package com.example.priviguard.ui.guide

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.priviguard.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GuideTask(
    val id: String,
    val title: String,
    val description: String
)

class PrivacyGuideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserPreferencesRepository(application)

    val completedTasks: StateFlow<Set<String>> = repository.completedGuideTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val tasks = listOf(
        GuideTask("ads", "Reset Advertising ID", "Limit personalized ads by resetting your unique ID."),
        GuideTask("diag", "Disable Usage & Diagnostics", "Prevent the system from sending performance data to manufacturers."),
        GuideTask("loc_hist", "Clear Location History", "Delete saved places and routes from your Google account."),
        GuideTask("admin", "Check Device Admin Apps", "Ensure no unauthorized apps have administrative control.")
    )

    fun toggleTask(taskId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleGuideTask(taskId, completed)
        }
    }
}
