package com.example.priviguard.data

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.priviguard.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PermissionScanner(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    private val sensitivePermissions = listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.READ_CONTACTS
    )

    suspend fun scanInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val installedPackages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }
        
        installedPackages.mapNotNull { packageInfo ->
            val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null
            val name = packageManager.getApplicationLabel(appInfo).toString()
            val packageName = packageInfo.packageName
            val icon = packageManager.getApplicationIcon(appInfo)
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            
            val grantedPermissions = getGrantedSensitivePermissions(packageInfo)
            
            AppInfo(
                name = name,
                packageName = packageName,
                icon = icon,
                grantedPermissions = grantedPermissions,
                isSystemApp = isSystemApp
            )
        }
    }

    private fun getGrantedSensitivePermissions(packageInfo: PackageInfo): List<String> {
        val grantedList = mutableListOf<String>()
        val requestedPermissions = packageInfo.requestedPermissions ?: return emptyList()
        val requestedPermissionsFlags = packageInfo.requestedPermissionsFlags ?: return emptyList()

        requestedPermissions.forEachIndexed { index, permission ->
            if (permission in sensitivePermissions) {
                val isGranted = (requestedPermissionsFlags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                if (isGranted) {
                    grantedList.add(permission)
                }
            }
        }
        return grantedList
    }
}
