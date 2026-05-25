package com.example.priviguard.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Dashboard : Route
    
    @Serializable
    data class PermissionDetail(val permission: String) : Route

    @Serializable
    data object PrivacyGuide : Route
}
