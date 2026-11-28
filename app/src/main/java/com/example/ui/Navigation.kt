package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localization.stringsFor
import com.example.model.AppLanguage
import com.example.model.UiState
import com.example.ui.components.KsafTopBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FindPhoneScreen
import com.example.ui.screens.LostModeScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SlateText
import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

@Serializable
data object FindPhoneRoute

@Serializable
data object LostModeRoute

@Serializable
data object SecurityRoute

private data class NavItemSpec(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun GuardMainScaffold(
    viewModel: GuardViewModel,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSignOutClick: () -> Unit
) {
    val strings = stringsFor(language)
    val dashboardUi by viewModel.dashboardState.collectAsStateWithLifecycle()
    val logsUi by viewModel.locationLogsState.collectAsStateWithLifecycle()
    val feedback by viewModel.actionFeedback.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navItems = listOf(
        NavItemSpec(
            route = DashboardRoute,
            label = strings.navDashboard,
            selectedIcon = Icons.Filled.Dashboard,
            unselectedIcon = Icons.Outlined.Dashboard,
            testTag = "nav_dashboard"
        ),
        NavItemSpec(
            route = FindPhoneRoute,
            label = strings.navFindPhone,
            selectedIcon = Icons.Filled.Map,
            unselectedIcon = Icons.Outlined.Map,
            testTag = "nav_find_phone"
        ),
        NavItemSpec(
            route = LostModeRoute,
            label = strings.navLostMode,
            selectedIcon = Icons.Filled.Warning,
            unselectedIcon = Icons.Outlined.WarningAmber,
            testTag = "nav_lost_mode"
        ),
        NavItemSpec(
            route = SecurityRoute,
            label = strings.navSecurity,
            selectedIcon = Icons.Filled.Security,
            unselectedIcon = Icons.Outlined.Security,
            testTag = "nav_security"
        )
    )

    val navigateTo: (Any) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = NavyBackground,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                KsafTopBar(
                    strings = strings,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onSignOutClick = onSignOutClick,
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = NavyVoid,
                        contentColor = IceWhite
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyanNeon,
                                    selectedTextColor = CyanNeon,
                                    indicatorColor = CyanContainer,
                                    unselectedIconColor = SlateText,
                                    unselectedTextColor = SlateText
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = NavyVoid,
                        contentColor = IceWhite
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CyanNeon,
                                    selectedTextColor = CyanNeon,
                                    indicatorColor = CyanContainer,
                                    unselectedIconColor = SlateText,
                                    unselectedTextColor = SlateText
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                when (val state = dashboardUi) {
                    is UiState.Loading -> {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanNeon)
                        }
                    }
                    is UiState.Error -> {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.message, color = IceWhite)
                        }
                    }
                    is UiState.Success -> {
                        NavHost(
                            navController = navController,
                            startDestination = DashboardRoute,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable<DashboardRoute> {
                                DashboardScreen(
                                    model = state.data,
                                    feedback = feedback,
                                    strings = strings,
                                    onRefreshLocation = { viewModel.refreshLiveLocation("MANUAL_REFRESH") },
                                    onPermissionResult = { viewModel.refreshSystemTelemetry() },
                                    onActivateLostMode = { viewModel.toggleLostPhoneMode(true) },
                                    onNavigateToFindPhone = { navigateTo(FindPhoneRoute) },
                                    onNavigateToLostMode = { navigateTo(LostModeRoute) },
                                    onNavigateToSecurity = { navigateTo(SecurityRoute) }
                                )
                            }
                            composable<FindPhoneRoute> {
                                FindPhoneScreen(
                                    model = state.data,
                                    feedback = feedback,
                                    strings = strings,
                                    onRefreshLocation = { viewModel.refreshLiveLocation("MANUAL_REFRESH") },
                                    onPermissionResult = { viewModel.refreshSystemTelemetry() }
                                )
                            }
                            composable<LostModeRoute> {
                                LostModeScreen(
                                    model = state.data,
                                    logsState = logsUi,
                                    feedback = feedback,
                                    language = language,
                                    strings = strings,
                                    onToggleLostMode = { active -> viewModel.toggleLostPhoneMode(active) },
                                    onSaveOwnerSettings = { email, consent ->
                                        viewModel.saveOwnerSettings(
                                            email = email,
                                            consentEnabled = consent,
                                            successMessage = strings.settingsSavedMsg,
                                            invalidEmailMessage = strings.invalidEmailMsg
                                        )
                                    },
                                    onClearHistory = { viewModel.clearLocationHistory() }
                                )
                            }
                            composable<SecurityRoute> {
                                SecurityScreen(strings = strings)
                            }
                        }
                    }
                }
            }
        }
    }
}
