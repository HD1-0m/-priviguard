package com.example.priviguard.data.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable?,
    val grantedPermissions: List<String>,
    val isSystemApp: Boolean
)
