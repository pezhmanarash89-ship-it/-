package com.example.ui.screens.calculators

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CostEstimateFull
import com.example.data.local.ProjectWithCalculations
import com.example.data.local.ToolType
import com.example.data.preferences.UserPreferences
import com.example.domain.calc.NumberParser
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.StructuralSystem
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.SpecialtyToolCatalog
import com.example.ui.CreateEstimateOutcome
import com.example.ui.CreateProjectOutcome
import com.example.ui.components.CalcNumberField
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.SaveToProjectDialog
import com.example.ui.theme.ForestGreen
import kotlinx.coroutines.launch

data class PendingSaveCalculation(
    val toolType: ToolType,
    val defaultTitle: String,
    val inputSummary: String,
    val resultSummary: String,
    val estimatedCost: Double = 0.0
)

data class PendingTransferCalculation(
    val toolType: ToolType,
    val suggestedCategory: CostCategoryType,
    val defaultItemName: String,
    val quantity: Double,
    val unit: IranMeasurementUnit,
    val materialUnitPrice: Double,
    val wastePercent: Double,
    val notes: String
)

@Composable
fun CalculatorHostScreen(
    toolType: ToolType,
    preferences: UserPreferences,
    projects: List<ProjectWithCalculations>,
    detailedEstimates: List<CostEstimateFull>,
    entitlement: EntitlementState,
    onBack: () -> Unit,
    onSaveToExistingProject: (projectId: Long, calc: PendingSaveCalculation, label: String) -> Unit,
    onCreateAndSaveProject: suspend (name: String, desc: String) -> CreateProjectOutcome,
    onTransferToDetailedEstimate: (
        estimateId: Long,
        category: CostCategoryType,
        itemName: String,
        quantity: Double,
        unit: IranMeasurementUnit,
        materialPrice: Double,
        laborPrice: Double,
        wastePercent: Double,
        linkedToolType: ToolType,
        notes: String
    ) -> Unit,
    onCreateNewDetailedEstimateForTransfer: suspend (title: String) -> CreateEstimateOutcome
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingSave by remember { mutableStateOf<PendingSaveCalculation?>(null) }
    var pendingTransfer by remember { mutableStateOf<PendingTransferCalculation?>(null) }
    var showProLimitDialog by remember { mutableStateOf(false) }
    var proLimitTitle by remember { mutableStateOf("") }
    var proLimitDesc by remember { mutableStateOf("") }

    val title = remember(toolType, strings, preferences.language) {
        SpecialtyToolCatalog.headerTitle(toolType, strings, preferences.language)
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
                val requestTransfer: (PendingTransferCalculation) -> Unit = { tr ->
                    pendingTransfer = tr
                }
                when (toolType) {
                    ToolType.TILE -> TileCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave,
                        onRequestTransfer = requestTransfer
                    )
                    ToolType.PAINT -> PaintCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave,
                        onRequestTransfer = requestTransfer
                    )
                    ToolType.CONCRETE -> ConcreteCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave,
                        onRequestTransfer = requestTransfer
                    )
                    ToolType.FLOORING -> FlooringCalculatorContent(
                        unitSystem = preferences.unitSystem,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave,
                        onRequestTransfer = requestTransfer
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
                    else -> SpecialtyCalculatorContent(
                        toolType = toolType,
                        currency = preferences.currency,
                        language = preferences.language,
                        onRequestSave = requestSave,
                        onRequestTransfer = requestTransfer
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
                            proLimitTitle = strings.freeLimitBannerTitle
                            proLimitDesc = strings.freeLimitBannerDesc
                            showProLimitDialog = true
                        }
                        is CreateProjectOutcome.EmptyName -> Unit
                    }
                }
            },
            onShowProLimitInfo = {
                pendingSave = null
                proLimitTitle = strings.freeLimitBannerTitle
                proLimitDesc = strings.freeLimitBannerDesc
                showProLimitDialog = true
            }
        )
    }

    pendingTransfer?.let { transfer ->
        TransferToEstimateDialog(
            transfer = transfer,
            detailedEstimates = detailedEstimates.filter { it.estimate.mode == "DETAILED" },
            canCreateNewEstimate = entitlement.canCreateDetailedEstimate(
                detailedEstimates.count { it.estimate.mode == "DETAILED" }
            ),
            language = preferences.language,
            onDismiss = { pendingTransfer = null },
            onTransferExisting = { estimateId, category, name, qty, unit, matPrice, labPrice, waste ->
                onTransferToDetailedEstimate(
                    estimateId, category, name, qty, unit, matPrice, labPrice, waste,
                    transfer.toolType, transfer.notes
                )
                pendingTransfer = null
                scope.launch {
                    snackbarHostState.showSnackbar(strings.est.transferredSuccessMsg)
                }
            },
            onCreateNewAndTransfer = { newEstTitle, category, name, qty, unit, matPrice, labPrice, waste ->
                scope.launch {
                    when (val outcome = onCreateNewDetailedEstimateForTransfer(newEstTitle)) {
                        is CreateEstimateOutcome.Created -> {
                            onTransferToDetailedEstimate(
                                outcome.estimateId, category, name, qty, unit, matPrice, labPrice, waste,
                                transfer.toolType, transfer.notes
                            )
                            pendingTransfer = null
                            snackbarHostState.showSnackbar(strings.est.transferredSuccessMsg)
                        }
                        is CreateEstimateOutcome.FreeTierLimitReached -> {
                            pendingTransfer = null
                            proLimitTitle = strings.est.detailedLimitReachedTitle
                            proLimitDesc = strings.est.detailedLimitReachedDesc
                            showProLimitDialog = true
                        }
                        is CreateEstimateOutcome.EmptyTitle -> Unit
                    }
                }
            },
            onShowProLimitInfo = {
                pendingTransfer = null
                proLimitTitle = strings.est.detailedLimitReachedTitle
                proLimitDesc = strings.est.detailedLimitReachedDesc
                showProLimitDialog = true
            }
        )
    }

    if (showProLimitDialog) {
        ProUpgradeInfoDialog(
            title = proLimitTitle.ifBlank { strings.freeLimitBannerTitle },
            description = proLimitDesc.ifBlank { strings.freeLimitBannerDesc },
            onDismiss = { showProLimitDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransferToEstimateDialog(
    transfer: PendingTransferCalculation,
    detailedEstimates: List<CostEstimateFull>,
    canCreateNewEstimate: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onTransferExisting: (
        estimateId: Long,
        category: CostCategoryType,
        itemName: String,
        qty: Double,
        unit: IranMeasurementUnit,
        matPrice: Double,
        labPrice: Double,
        wastePct: Double
    ) -> Unit,
    onCreateNewAndTransfer: (
        newEstimateTitle: String,
        category: CostCategoryType,
        itemName: String,
        qty: Double,
        unit: IranMeasurementUnit,
        matPrice: Double,
        labPrice: Double,
        wastePct: Double
    ) -> Unit,
    onShowProLimitInfo: () -> Unit
) {
    val strings = LocalStrings.current
    var category by remember { mutableStateOf(transfer.suggestedCategory) }
    var itemName by remember { mutableStateOf(transfer.defaultItemName) }
    var qtyText by remember { mutableStateOf(transfer.quantity.toString()) }
    var matPriceText by remember { mutableStateOf(transfer.materialUnitPrice.toLong().toString()) }
    var labPriceText by remember { mutableStateOf("0") }
    var createNewMode by remember { mutableStateOf(detailedEstimates.isEmpty()) }
    var newEstTitle by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.est.transferToEstimate, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.est.transferReviewSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded }
                ) {
                    OutlinedTextField(
                        value = "${category.order}. ${if (language == AppLanguage.PERSIAN) category.titleFa else category.titleEn}",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        CostCategoryType.entries.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.order}. ${if (language == AppLanguage.PERSIAN) c.titleFa else c.titleEn}") },
                                onClick = { category = c; catExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text(strings.est.itemNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcNumberField(
                        label = strings.est.quantityLabel,
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        modifier = Modifier.weight(1f)
                    )
                    CalcNumberField(
                        label = strings.est.materialUnitPriceLabel,
                        value = matPriceText,
                        onValueChange = { matPriceText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                CalcNumberField(
                    label = strings.est.laborUnitPriceLabel,
                    value = labPriceText,
                    onValueChange = { labPriceText = it }
                )

                val qty = (NumberParser.parseDoubleOrNull(qtyText) ?: transfer.quantity).coerceAtLeast(0.0)
                val mat = (NumberParser.parseDoubleOrNull(matPriceText) ?: 0.0).coerceAtLeast(0.0)
                val lab = (NumberParser.parseDoubleOrNull(labPriceText) ?: 0.0).coerceAtLeast(0.0)
                val name = itemName.ifBlank { transfer.defaultItemName }

                if (!createNewMode && detailedEstimates.isNotEmpty()) {
                    Text(
                        text = strings.est.selectDetailedEstimate,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((detailedEstimates.size.coerceAtMost(3) * 56).dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(detailedEstimates, key = { it.estimate.id }) { estFull ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onTransferExisting(
                                            estFull.estimate.id,
                                            category,
                                            name,
                                            qty,
                                            transfer.unit,
                                            mat,
                                            lab,
                                            transfer.wastePercent
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ListAlt, contentDescription = null, tint = ForestGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = estFull.estimate.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            if (canCreateNewEstimate) createNewMode = true else onShowProLimitInfo()
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.est.createNewDetailedForTransfer)
                    }
                } else {
                    OutlinedTextField(
                        value = newEstTitle,
                        onValueChange = { newEstTitle = it },
                        label = { Text(strings.est.estimateTitleLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (detailedEstimates.isNotEmpty()) {
                        TextButton(onClick = { createNewMode = false }) {
                            Text(strings.est.selectDetailedEstimate)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (createNewMode) {
                Button(
                    onClick = {
                        if (!canCreateNewEstimate) {
                            onShowProLimitInfo()
                        } else {
                            val qty = (NumberParser.parseDoubleOrNull(qtyText) ?: transfer.quantity).coerceAtLeast(0.0)
                            val mat = (NumberParser.parseDoubleOrNull(matPriceText) ?: 0.0).coerceAtLeast(0.0)
                            val lab = (NumberParser.parseDoubleOrNull(labPriceText) ?: 0.0).coerceAtLeast(0.0)
                            onCreateNewAndTransfer(
                                newEstTitle.ifBlank { strings.est.newDetailedEstimate },
                                category,
                                itemName.ifBlank { transfer.defaultItemName },
                                qty,
                                transfer.unit,
                                mat,
                                lab,
                                transfer.wastePercent
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text(strings.save, color = Color.White) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
