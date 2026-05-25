package com.example.priviguard.ui.dashboard

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.priviguard.data.model.AppInfo
import com.example.priviguard.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryListContent(
    uiState: DashboardUiState,
    onCategoryClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onGuideClick: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PriviGuard Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PrivacyHealthScoreCard(uiState)
            }
            
            item {
                GuideShortcutCard(onClick = onGuideClick)
            }

            item {
                Text(
                    "Sensitive Permissions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            val categories = listOf(
                PermissionCategory(Manifest.permission.CAMERA, "Camera", Icons.Rounded.CameraAlt, PermissionCamera),
                PermissionCategory(Manifest.permission.RECORD_AUDIO, "Microphone", Icons.Rounded.Mic, PermissionMic),
                PermissionCategory(Manifest.permission.ACCESS_FINE_LOCATION, "Location", Icons.Rounded.LocationOn, PermissionLocation),
                PermissionCategory(Manifest.permission.READ_CONTACTS, "Contacts", Icons.Rounded.Contacts, PermissionContacts)
            )

            items(categories) { category ->
                val count = uiState.apps.count { it.grantedPermissions.contains(category.permission) }
                CategoryCard(
                    category = category,
                    count = count,
                    onClick = { onCategoryClick(category.permission) }
                )
            }
        }
    }
}

data class PermissionCategory(
    val permission: String,
    val label: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun PrivacyHealthScoreCard(uiState: DashboardUiState) {
    val totalApps = uiState.apps.size
    
    // Calculate score using a weighted risk matrix
    // Camera: 10, Mic: 10, Location: 7, Contacts: 4
    val totalPossibleRiskPerApp = 31
    val totalMaxRisk = totalApps * totalPossibleRiskPerApp
    
    val currentRisk = uiState.apps.sumOf { app ->
        app.grantedPermissions.sumOf { perm ->
            when (perm) {
                Manifest.permission.CAMERA -> 10
                Manifest.permission.RECORD_AUDIO -> 10
                Manifest.permission.ACCESS_FINE_LOCATION -> 7
                Manifest.permission.READ_CONTACTS -> 4
                else -> 0
            }.toInt()
        }
    }

    val score = if (totalMaxRisk > 0) {
        (100 - (currentRisk.toFloat() / totalMaxRisk.toFloat() * 100 * 5)).toInt().coerceIn(0, 100)
    } else 100

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Privacy Health Score", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "$score",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                when {
                    score > 80 -> "Looking Good!"
                    score > 50 -> "Fair Protection"
                    else -> "Action Recommended"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            Text(
                "Last Scan: ${if (uiState.lastScanTime > 0) dateFormat.format(Date(uiState.lastScanTime)) else "Never"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun GuideShortcutCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Privacy Best Practices",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Improve your privacy score",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
fun CategoryCard(
    category: PermissionCategory,
    count: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = category.color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = category.color,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    category.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(category.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$count apps with access", style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListContent(
    permission: String,
    apps: List<AppInfo>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val title = when (permission) {
        Manifest.permission.CAMERA -> "Camera Access"
        Manifest.permission.RECORD_AUDIO -> "Microphone Access"
        Manifest.permission.ACCESS_FINE_LOCATION -> "Location Access"
        Manifest.permission.READ_CONTACTS -> "Contacts Access"
        else -> "App Access"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (apps.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No apps found")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(apps) { app ->
                    AppItem(
                        app = app,
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", app.packageName, null)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppItem(
    app: AppInfo,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            app.icon?.let {
                Image(
                    bitmap = it.toBitmap().asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } ?: Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                if (app.isSystemApp) {
                    Text(
                        "System App",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            
            Icon(
                Icons.Rounded.Settings,
                contentDescription = "Manage",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
@Composable
fun EmptyDetailContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.Security,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Select a category to view apps", color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SummaryListPreview() {
    PriviguardTheme {
        SummaryListContent(
            uiState = DashboardUiState(),
            onCategoryClick = {},
            onRefresh = {},
            onGuideClick = {}
        )
    }
}
