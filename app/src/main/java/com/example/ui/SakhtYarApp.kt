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
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.StructuralSystem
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
import com.example.ui.screens.estimation.DetailedEstimateEditorScreen
import com.example.ui.screens.estimation.DetailedEstimatesListScreen
import com.example.ui.screens.estimation.EstimateReportScreen
import com.example.ui.screens.estimation.EstimationHubScreen
import com.example.ui.screens.estimation.PriceProfileDetailScreen
import com.example.ui.screens.estimation.PriceProfilesScreen
import com.example.ui.screens.estimation.QuickEstimatorScreen
import com.example.ui.theme.SakhtYarTheme
import kotlinx.coroutines.launch

object SakhtYarRoutes {
    const val HOME = "home"
    const val TOOLS = "tools"
    const val PROJECTS = "projects"
    const val SETTINGS = "settings"
    const val CALCULATOR = "calculator/{toolId}"
    const val PROJECT_DETAIL = "project_detail/{projectId}"

    const val ESTIMATION_HUB = "estimation_hub"
    const val QUICK_ESTIMATOR = "quick_estimator"
    const val DETAILED_ESTIMATES = "detailed_estimates"
    const val DETAILED_ESTIMATE_EDITOR = "detailed_estimate/{estimateId}"
    const val ESTIMATE_REPORT = "estimate_report/{estimateId}"
    const val PRICE_PROFILES = "price_profiles"
    const val PRICE_PROFILE_DETAIL = "price_profile_detail/{profileId}"

    fun calculator(toolType: ToolType) = "calculator/${toolType.id}"
    fun projectDetail(projectId: Long) = "project_detail/$projectId"
    fun detailedEstimateEditor(estimateId: Long) = "detailed_estimate/$estimateId"
    fun estimateReport(estimateId: Long) = "estimate_report/$estimateId"
    fun priceProfileDetail(profileId: Long) = "price_profile_detail/$profileId"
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
    val estimates by viewModel.estimates.collectAsStateWithLifecycle()
    val priceProfiles by viewModel.priceProfiles.collectAsStateWithLifecycle()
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
                                        when (tool) {
                                            ToolType.QUICK_ESTIMATE -> navController.navigate(SakhtYarRoutes.QUICK_ESTIMATOR)
                                            ToolType.DETAILED_ESTIMATE -> navController.navigate(SakhtYarRoutes.DETAILED_ESTIMATES)
                                            else -> navController.navigate(SakhtYarRoutes.calculator(tool))
                                        }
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
                                    },
                                    onOpenEstimationHub = {
                                        navController.navigate(SakhtYarRoutes.ESTIMATION_HUB)
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.TOOLS) {
                                ToolsScreen(
                                    language = preferences.language,
                                    onSelectTool = { tool ->
                                        when (tool) {
                                            ToolType.QUICK_ESTIMATE -> navController.navigate(SakhtYarRoutes.QUICK_ESTIMATOR)
                                            ToolType.DETAILED_ESTIMATE -> navController.navigate(SakhtYarRoutes.DETAILED_ESTIMATES)
                                            else -> navController.navigate(SakhtYarRoutes.calculator(tool))
                                        }
                                    },
                                    onOpenEstimationHub = {
                                        navController.navigate(SakhtYarRoutes.ESTIMATION_HUB)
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
                                    detailedEstimates = estimates,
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
                                    },
                                    onTransferToDetailedEstimate = { estId, cat, itemName, qty, unit, matP, labP, waste, tool, notes ->
                                        viewModel.transferCalculatorResultToEstimate(
                                            estimateId = estId,
                                            category = cat,
                                            itemName = itemName,
                                            quantity = qty,
                                            unit = unit,
                                            materialUnitPrice = matP,
                                            laborUnitPrice = labP,
                                            wastePercent = waste,
                                            linkedToolType = tool,
                                            notes = notes
                                        )
                                    },
                                    onCreateNewDetailedEstimateForTransfer = { estTitle ->
                                        viewModel.createDetailedEstimate(
                                            title = estTitle,
                                            province = "تهران",
                                            city = "تهران",
                                            totalBuiltArea = 0.0,
                                            structuralSystem = StructuralSystem.REINFORCED_CONCRETE,
                                            quality = ConstructionQuality.STANDARD,
                                            contingencyPercent = 10.0,
                                            priceProfile = null,
                                            populateStarterTemplate = false
                                        )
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

                            composable(SakhtYarRoutes.ESTIMATION_HUB) {
                                EstimationHubScreen(
                                    estimates = estimates,
                                    priceProfiles = priceProfiles,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onOpenQuickEstimator = {
                                        navController.navigate(SakhtYarRoutes.QUICK_ESTIMATOR)
                                    },
                                    onOpenDetailedEstimates = {
                                        navController.navigate(SakhtYarRoutes.DETAILED_ESTIMATES)
                                    },
                                    onOpenDetailedEstimateEditor = { id ->
                                        navController.navigate(SakhtYarRoutes.detailedEstimateEditor(id))
                                    },
                                    onOpenEstimateReport = { id ->
                                        navController.navigate(SakhtYarRoutes.estimateReport(id))
                                    },
                                    onOpenPriceProfiles = {
                                        navController.navigate(SakhtYarRoutes.PRICE_PROFILES)
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.QUICK_ESTIMATOR) {
                                QuickEstimatorScreen(
                                    priceProfiles = priceProfiles,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onSaveQuickEstimate = { title, inp, out, prof ->
                                        viewModel.saveQuickEstimate(
                                            title = title,
                                            projectType = inp.projectType,
                                            province = inp.province,
                                            city = inp.city,
                                            landArea = inp.landArea ?: 0.0,
                                            builtUpPerFloor = inp.builtUpPerFloor ?: 0.0,
                                            aboveGroundFloors = inp.aboveGroundFloors ?: 1,
                                            basementFloors = inp.basementFloors ?: 0,
                                            structuralSystem = inp.structuralSystem,
                                            quality = inp.quality,
                                            condition = inp.condition,
                                            startDateText = inp.startDateText,
                                            totalBuiltArea = out.totalConstructionArea,
                                            contingencyPercent = out.contingencyPercent,
                                            priceProfile = prof,
                                            customBaseCostPerSqmToman = inp.customBaseCostPerSqmToman,
                                            isIllustrative = out.isIllustrativeEstimate,
                                            cachedTotalToman = out.totalEstimatedCostToman
                                        )
                                    },
                                    onConvertToDetailedEstimate = { title, prov, city, area, struct, qual, cont, prof ->
                                        viewModel.createDetailedEstimate(
                                            title = title,
                                            province = prov,
                                            city = city,
                                            totalBuiltArea = area,
                                            structuralSystem = struct,
                                            quality = qual,
                                            contingencyPercent = cont,
                                            priceProfile = prof,
                                            populateStarterTemplate = true
                                        )
                                    },
                                    onOpenDetailedEstimateEditor = { id ->
                                        navController.navigate(SakhtYarRoutes.detailedEstimateEditor(id))
                                    }
                                )
                            }

                            composable(SakhtYarRoutes.DETAILED_ESTIMATES) {
                                DetailedEstimatesListScreen(
                                    estimates = estimates,
                                    priceProfiles = priceProfiles,
                                    entitlement = entitlement,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onOpenEstimateEditor = { id ->
                                        navController.navigate(SakhtYarRoutes.detailedEstimateEditor(id))
                                    },
                                    onOpenEstimateReport = { id ->
                                        navController.navigate(SakhtYarRoutes.estimateReport(id))
                                    },
                                    onCreateDetailedEstimate = { title, prov, city, area, struct, qual, cont, prof, populate ->
                                        viewModel.createDetailedEstimate(
                                            title = title,
                                            province = prov,
                                            city = city,
                                            totalBuiltArea = area,
                                            structuralSystem = struct,
                                            quality = qual,
                                            contingencyPercent = cont,
                                            priceProfile = prof,
                                            populateStarterTemplate = populate
                                        )
                                    },
                                    onDeleteEstimate = viewModel::deleteEstimate
                                )
                            }

                            composable(
                                route = SakhtYarRoutes.DETAILED_ESTIMATE_EDITOR,
                                arguments = listOf(navArgument("estimateId") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val estId = backStackEntry.arguments?.getLong("estimateId") ?: 0L
                                val estFull by viewModel.observeEstimate(estId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                DetailedEstimateEditorScreen(
                                    estimateFull = estFull,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onOpenReport = { id ->
                                        navController.navigate(SakhtYarRoutes.estimateReport(id))
                                    },
                                    onSaveEstimateSettings = viewModel::updateEstimateSettings,
                                    onSaveItem = viewModel::saveEstimateItem,
                                    onDuplicateItem = viewModel::duplicateEstimateItem,
                                    onDeleteItem = viewModel::deleteEstimateItem,
                                    onCreateSnapshot = viewModel::createEstimateSnapshot
                                )
                            }

                            composable(
                                route = SakhtYarRoutes.ESTIMATE_REPORT,
                                arguments = listOf(navArgument("estimateId") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val estId = backStackEntry.arguments?.getLong("estimateId") ?: 0L
                                val estFull by viewModel.observeEstimate(estId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                EstimateReportScreen(
                                    estimateFull = estFull,
                                    entitlement = entitlement,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onCreateSnapshot = viewModel::createEstimateSnapshot
                                )
                            }

                            composable(SakhtYarRoutes.PRICE_PROFILES) {
                                PriceProfilesScreen(
                                    profiles = priceProfiles,
                                    entitlement = entitlement,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onOpenProfileDetail = { id ->
                                        navController.navigate(SakhtYarRoutes.priceProfileDetail(id))
                                    },
                                    onCreateProfile = viewModel::createPriceProfile,
                                    onCreateSampleProfile = viewModel::createSampleDemoProfile,
                                    onDuplicateProfile = viewModel::duplicatePriceProfile,
                                    onDeleteProfile = viewModel::deletePriceProfile,
                                    onExportJson = viewModel::exportProfileJson,
                                    onImportJson = viewModel::importProfileJson
                                )
                            }

                            composable(
                                route = SakhtYarRoutes.PRICE_PROFILE_DETAIL,
                                arguments = listOf(navArgument("profileId") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val profId = backStackEntry.arguments?.getLong("profileId") ?: 0L
                                val profileData by viewModel.observePriceProfile(profId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                val historyData by viewModel.observePriceHistory(profId)
                                    .collectAsStateWithLifecycle(initialValue = emptyList())
                                PriceProfileDetailScreen(
                                    profileWithItems = profileData,
                                    history = historyData,
                                    currency = preferences.currency,
                                    language = preferences.language,
                                    onBack = { navController.popBackStack() },
                                    onUpdateProfile = viewModel::updatePriceProfile,
                                    onAddPriceItem = viewModel::addPriceItem,
                                    onUpdatePriceItem = viewModel::updatePriceItem,
                                    onDeletePriceItem = viewModel::deletePriceItem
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
