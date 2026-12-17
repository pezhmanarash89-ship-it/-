package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ToolType
import com.example.localization.AppThemeMode
import com.example.localization.LocalStrings
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ProjectEditorDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.calculators.CalculatorHostScreen
import com.example.ui.theme.SakhtYarTheme
import kotlinx.coroutines.launch

object SakhtYarRoutes {
    const val HOME = "home"
    const val TOOLS = "tools"
    const val PROJECTS = "projects"
    const val SETTINGS = "settings"
    const val CALCULATOR = "calculator/{toolId}"
    const val PROJECT_DETAIL = "project_detail/{projectId}"

    fun calculator(toolType: ToolType) = "calculator/${toolType.id}"
    fun projectDetail(projectId: Long) = "project_detail/$projectId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SakhtYarApp(viewModel: SakhtYarViewModel) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val entitlement by viewModel.entitlement.collectAsStateWithLifecycle()

    val isDark = when (preferences.themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    SakhtYarTheme(
        darkTheme = isDark,
        language = preferences.language
    ) {
        val strings = LocalStrings.current
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val scope = rememberCoroutineScope()

        var showHomeCreateProjectDialog by remember { mutableStateOf(false) }
        var showHomeProLimitDialog by remember { mutableStateOf(false) }

        val tabs = remember(strings) {
            listOf(
                BottomNavTab(
                    route = SakhtYarRoutes.HOME,
                    label = strings.navHome,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home"
                ),
                BottomNavTab(
                    route = SakhtYarRoutes.TOOLS,
                    label = strings.navTools,
                    selectedIcon = Icons.Filled.Build,
                    unselectedIcon = Icons.Outlined.Build,
                    testTag = "nav_tools"
                ),
                BottomNavTab(
                    route = SakhtYarRoutes.PROJECTS,
                    label = strings.navProjects,
                    selectedIcon = Icons.Filled.Folder,
                    unselectedIcon = Icons.Outlined.Folder,
                    testTag = "nav_projects"
                ),
                BottomNavTab(
                    route = SakhtYarRoutes.SETTINGS,
                    label = strings.navSettings,
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    testTag = "nav_settings"
                )
            )
        }

        val showPrimaryNav = currentRoute in setOf(
            SakhtYarRoutes.HOME,
            SakhtYarRoutes.TOOLS,
            SakhtYarRoutes.PROJECTS,
            SakhtYarRoutes.SETTINGS
        )

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showPrimaryNav && !useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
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
                    if (showPrimaryNav && useNavigationRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = SakhtYarRoutes.HOME
                        ) {
                            composable(SakhtYarRoutes.HOME) {
                                HomeScreen(
                                    recentProjects = projects,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onStartCalculating = { navigateToTab(SakhtYarRoutes.TOOLS) },
                                    onOpenTool = { tool ->
                                        navController.navigate(SakhtYarRoutes.calculator(tool))
                                    },
                                    onOpenProjects = { navigateToTab(SakhtYarRoutes.PROJECTS) },
                                    onOpenProjectDetail = { projectId ->
                                        navController.navigate(SakhtYarRoutes.projectDetail(projectId))
                                    },
                                    onCreateProjectClick = {
                                        if (entitlement.canCreateProject(projects.size)) {
                                            showHomeCreateProjectDialog = true
                                        } else {
                                            showHomeProLimitDialog = true
                                        }
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.TOOLS) {
                                ToolsScreen(
                                    onSelectTool = { tool ->
                                        navController.navigate(SakhtYarRoutes.calculator(tool))
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.PROJECTS) {
                                ProjectsScreen(
                                    projects = projects,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    entitlement = entitlement,
                                    onOpenProject = { projectId ->
                                        navController.navigate(SakhtYarRoutes.projectDetail(projectId))
                                    },
                                    onCreateProject = { name, desc ->
                                        viewModel.createProject(name, desc)
                                    },
                                    onUpdateProject = { project, newName, newDesc ->
                                        viewModel.updateProject(project, newName, newDesc)
                                    },
                                    onDeleteProject = { projectId ->
                                        viewModel.deleteProject(projectId)
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.SETTINGS) {
                                SettingsScreen(
                                    preferences = preferences,
                                    entitlement = entitlement,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetUnitSystem = viewModel::setUnitSystem,
                                    onSetCurrency = viewModel::setCurrency
                                )
                            }

                            composable(
                                route = SakhtYarRoutes.CALCULATOR,
                                arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val toolId = backStackEntry.arguments?.getString("toolId").orEmpty()
                                val toolType = ToolType.fromId(toolId)
                                CalculatorHostScreen(
                                    toolType = toolType,
                                    preferences = preferences,
                                    projects = projects,
                                    entitlement = entitlement,
                                    onBack = { navController.popBackStack() },
                                    onSaveToExistingProject = { projectId, calc, label ->
                                        viewModel.saveCalculationToProject(
                                            projectId = projectId,
                                            toolType = calc.toolType,
                                            title = label,
                                            inputSummary = calc.inputSummary,
                                            resultSummary = calc.resultSummary,
                                            estimatedCost = calc.estimatedCost
                                        )
                                    },
                                    onCreateAndSaveProject = { name, desc ->
                                        viewModel.createProject(name, desc)
                                    }
                                )
                            }

                            composable(
                                route = SakhtYarRoutes.PROJECT_DETAIL,
                                arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
                                val projectData by viewModel.observeProject(projectId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                ProjectDetailScreen(
                                    projectData = projectData,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    entitlement = entitlement,
                                    onBack = { navController.popBackStack() },
                                    onUpdateProject = { project, newName, newDesc ->
                                        viewModel.updateProject(project, newName, newDesc)
                                    },
                                    onDeleteCalculation = { calcId ->
                                        viewModel.deleteCalculation(calcId)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showHomeCreateProjectDialog) {
            ProjectEditorDialog(
                onDismiss = { showHomeCreateProjectDialog = false },
                onConfirm = { name, desc ->
                    showHomeCreateProjectDialog = false
                    scope.launch {
                        val outcome = viewModel.createProject(name, desc)
                        if (outcome is CreateProjectOutcome.FreeTierLimitReached) {
                            showHomeProLimitDialog = true
                        }
                    }
                }
            )
        }

        if (showHomeProLimitDialog) {
            ProUpgradeInfoDialog(
                title = strings.freeLimitBannerTitle,
                description = strings.freeLimitBannerDesc,
                onDismiss = { showHomeProLimitDialog = false }
            )
        }
    }
}
