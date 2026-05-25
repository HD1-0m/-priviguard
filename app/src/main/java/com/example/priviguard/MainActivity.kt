package com.example.priviguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import com.example.priviguard.ui.dashboard.AppListContent
import com.example.priviguard.ui.dashboard.DashboardViewModel
import com.example.priviguard.ui.dashboard.EmptyDetailContent
import com.example.priviguard.ui.dashboard.SummaryListContent
import com.example.priviguard.ui.guide.PrivacyGuideScreen
import com.example.priviguard.ui.navigation.Route
import com.example.priviguard.ui.theme.PriviguardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PriviguardTheme {
                PriviguardApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PriviguardApp() {
    val backStack = remember { mutableStateListOf<NavKey>(Route.Dashboard) }
    val viewModel: DashboardViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    val windowAdaptiveInfo = currentWindowAdaptiveInfo()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
        sceneStrategy = listDetailStrategy,
        entryProvider = entryProvider {
            entry<Route.Dashboard>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = { EmptyDetailContent() }
                )
            ) {
                SummaryListContent(
                    uiState = uiState,
                    onCategoryClick = { permission ->
                        backStack.add(Route.PermissionDetail(permission))
                    },
                    onRefresh = { viewModel.scanApps() },
                    onGuideClick = { backStack.add(Route.PrivacyGuide) }
                )
            }
            entry<Route.PermissionDetail>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { route ->
                AppListContent(
                    permission = route.permission,
                    apps = uiState.apps.filter { it.grantedPermissions.contains(route.permission) },
                    onBack = { backStack.removeAt(backStack.size - 1) }
                )
            }
            entry<Route.PrivacyGuide>(
                metadata = ListDetailSceneStrategy.extraPane()
            ) {
                PrivacyGuideScreen(
                    onBack = { backStack.removeAt(backStack.size - 1) }
                )
            }
        }
    )
}
