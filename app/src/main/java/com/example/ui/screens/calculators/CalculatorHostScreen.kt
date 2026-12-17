package com.example.ui.screens.calculators

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectWithCalculations
import com.example.data.local.ToolType
import com.example.data.preferences.UserPreferences
import com.example.domain.monetization.EntitlementState
import com.example.localization.LocalStrings
import com.example.ui.CreateProjectOutcome
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.SaveToProjectDialog
import kotlinx.coroutines.launch

data class PendingSaveCalculation(
    val toolType: ToolType,
    val defaultTitle: String,
    val inputSummary: String,
    val resultSummary: String,
    val estimatedCost: Double = 0.0
)

@Composable
fun CalculatorHostScreen(
    toolType: ToolType,
    preferences: UserPreferences,
    projects: List<ProjectWithCalculations>,
    entitlement: EntitlementState,
    onBack: () -> Unit,
    onSaveToExistingProject: (projectId: Long, calc: PendingSaveCalculation, label: String) -> Unit,
    onCreateAndSaveProject: suspend (name: String, desc: String) -> CreateProjectOutcome
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingSave by remember { mutableStateOf<PendingSaveCalculation?>(null) }
    var showProLimitDialog by remember { mutableStateOf(false) }

    val title = when (toolType) {
        ToolType.TILE -> strings.tileHeaderTitle
        ToolType.PAINT -> strings.paintHeaderTitle
        ToolType.CONCRETE -> strings.concreteHeaderTitle
        ToolType.FLOORING -> strings.flooringHeaderTitle
        ToolType.AREA -> strings.areaHeaderTitle
        ToolType.COST -> strings.costHeaderTitle
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = title,
                onBackClick = onBack
            )

            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                val requestSave: (PendingSaveCalculation) -> Unit = { calc ->
                    pendingSave = calc
                }
                when (toolType) {
                    ToolType.TILE -> TileCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                    ToolType.PAINT -> PaintCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                    ToolType.CONCRETE -> ConcreteCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                    ToolType.FLOORING -> FlooringCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                    ToolType.AREA -> AreaCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                    ToolType.COST -> CostEstimatorContent(
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave
                    )
                }
            }
        }
    }

    pendingSave?.let { calc ->
        SaveToProjectDialog(
            projects = projects,
            defaultLabel = calc.defaultTitle,
            canCreateNewProject = entitlement.canCreateProject(projects.size),
            onDismiss = { pendingSave = null },
            onSaveToExisting = { projectId, customLabel ->
                onSaveToExistingProject(projectId, calc, customLabel)
                pendingSave = null
                scope.launch {
                    snackbarHostState.showSnackbar(strings.savedToProjectSuccess)
                }
            },
            onCreateAndSave = { name, desc, customLabel ->
                scope.launch {
                    when (val outcome = onCreateAndSaveProject(name, desc)) {
                        is CreateProjectOutcome.Created -> {
                            onSaveToExistingProject(outcome.projectId, calc, customLabel)
                            pendingSave = null
                            snackbarHostState.showSnackbar(strings.savedToProjectSuccess)
                        }
                        is CreateProjectOutcome.FreeTierLimitReached -> {
                            pendingSave = null
                            showProLimitDialog = true
                        }
                        is CreateProjectOutcome.EmptyName -> Unit
                    }
                }
            },
            onShowProLimitInfo = {
                pendingSave = null
                showProLimitDialog = true
            }
        )
    }

    if (showProLimitDialog) {
        ProUpgradeInfoDialog(
            title = strings.freeLimitBannerTitle,
            description = strings.freeLimitBannerDesc,
            onDismiss = { showProLimitDialog = false }
        )
    }
}
