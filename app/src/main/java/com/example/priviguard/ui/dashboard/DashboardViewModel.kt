package com.example.priviguard.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.priviguard.data.PermissionScanner
import com.example.priviguard.data.UserPreferencesRepository
import com.example.priviguard.data.model.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val apps: List<AppInfo> = emptyList(),
    val isScanning: Boolean = false,
    val lastScanTime: Long = 0L,
    val selectedPermission: String? = null
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val scanner = PermissionScanner(application)
    private val repository = UserPreferencesRepository(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val lastTime = repository.lastScanTime.first()
            _uiState.update { it.copy(lastScanTime = lastTime) }
            scanApps()
        }
    }

    fun scanApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val apps = scanner.scanInstalledApps()
            val currentTime = System.currentTimeMillis()
            repository.updateLastScanTime(currentTime)
            _uiState.update { 
                it.copy(
                    apps = apps, 
                    isScanning = false, 
                    lastScanTime = currentTime 
                ) 
            }
        }
    }

    fun selectPermission(permission: String?) {
        _uiState.update { it.copy(selectedPermission = permission) }
    }
}
