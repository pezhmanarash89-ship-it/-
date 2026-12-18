package com.example.ui.screens.estimation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CostEstimateFull
import com.example.domain.calc.NumberFormatter
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.CostEstimationEngine
import com.example.domain.estimation.DetailedCostItemInput
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.ProjectCondition
import com.example.domain.estimation.QuickEstimateInput
import com.example.domain.estimation.QuickEstimateResult
import com.example.domain.estimation.QuickProjectType
import com.example.domain.estimation.StructuralSystem
import com.example.domain.monetization.EntitlementFeature
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.IllustrativeWarningBanner
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.ConcreteAccent
import com.example.ui.theme.CostAccent
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.PaintAccent
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EstimateReportScreen(
    estimateFull: CostEstimateFull?,
    entitlement: EntitlementState,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onCreateSnapshot: (estimateId: Long, title: String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showProExportDialog by remember { mutableStateOf(false) }

    if (estimateFull == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            SakhtYarTopBar(title = strings.est.reportScreenTitle, onBackClick = onBack)
        }
        return
    }

    val est = estimateFull.estimate
    val isDetailed = est.mode == "DETAILED"

    val detailedSummary = remember(estimateFull) {
        if (!isDetailed) null
        else {
            val inputs = estimateFull.items.map { item ->
                DetailedCostItemInput(
                    id = item.id,
                    category = CostCategoryType.fromId(item.categoryId),
                    itemName = item.itemName,
                    quantity = item.quantity,
                    unit = IranMeasurementUnit.fromId(item.unitId),
                    materialUnitPrice = item.materialUnitPrice,
                    laborUnitPrice = item.laborUnitPrice,
                    equipmentUnitPrice = item.equipmentUnitPrice,
                    additionalCost = item.additionalCost,
                    wastePercent = item.wastePercent,
                    applyWaste = item.applyWaste,
                    targetCategoryForLabor = item.targetCategoryForLaborId?.let { CostCategoryType.fromId(it) }
                )
            }
            CostEstimationEngine.calculateDetailedEstimateSummary(
                items = inputs,
                totalBuiltArea = est.totalBuiltArea,
                contingencyPercent = est.contingencyPercent,
                preventDuplicateLabor = est.preventDuplicateLabor
            )
        }
    }

    val quickOutput = remember(est) {
        if (isDetailed) null
        else {
            val res = CostEstimationEngine.calculateQuickEstimate(
                QuickEstimateInput(
                    projectType = QuickProjectType.fromId(est.projectTypeId),
                    province = est.province,
                    city = est.city,
                    landArea = est.landArea,
                    builtUpPerFloor = est.builtUpPerFloor,
                    aboveGroundFloors = est.aboveGroundFloors,
                    basementFloors = est.basementFloors,
                    structuralSystem = StructuralSystem.fromId(est.structuralSystemId),
                    quality = ConstructionQuality.fromId(est.qualityId),
                    condition = ProjectCondition.fromId(est.conditionId),
                    startDateText = est.startDateText,
                    customBaseCostPerSqmToman = est.customBaseCostPerSqmToman,
                    profileBaseCostPerSqmToman = null,
                    profileName = est.priceProfileNameSnapshot.ifBlank { null },
                    profileUpdatedAtMillis = est.priceProfileUpdatedAtSnapshot,
                    isSampleProfile = est.isIllustrative,
                    contingencyPercent = est.contingencyPercent
                )
            )
            (res as? QuickEstimateResult.Success)?.data
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        ReportExportUtils.writePdfToStream(
                            context = context,
                            estimateFull = estimateFull,
                            summary = detailedSummary,
                            quickOutput = quickOutput,
                            currency = currency,
                            language = language,
                            outputStream = out
                        )
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.est.pdfExportedMsg)
                }
            }
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val csv = ReportExportUtils.generateEstimateCsv(
                        estimateFull = estimateFull,
                        summary = detailedSummary,
                        currency = currency,
                        language = language
                    )
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(csv) }
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.est.csvExportedMsg)
                }
            }
        }
    }

    val currentQuality = ConstructionQuality.fromId(est.qualityId)
    val baseGrandTotal = detailedSummary?.grandTotal ?: quickOutput?.totalEstimatedCostToman ?: est.cachedTotalToman

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .testTag("estimate_report_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = strings.est.reportScreenTitle,
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (est.isIllustrative) {
                    item {
                        IllustrativeWarningBanner(
                            title = strings.est.illustrativeWarningTitle,
                            body = strings.est.illustrativeWarningBody
                        )
                    }
                }

                // KPI Summary Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = est.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${est.province} - ${est.city} • ${formatJalaliTimestamp(est.updatedAtMillis, language)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (est.priceProfileNameSnapshot.isNotBlank()) {
                                val snapDate = est.priceProfileUpdatedAtSnapshot?.let { formatJalaliTimestamp(it, language) }.orEmpty()
                                Text(
                                    text = "${strings.est.selectPriceProfileLabel}: ${est.priceProfileNameSnapshot} ($snapDate)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen
                                )
                            }

                            if (detailedSummary != null) {
                                ResultMetricRow(strings.materialSubtotal, formatMoneyFromToman(detailedSummary.totalMaterialCost, currency, language))
                                ResultMetricRow(strings.laborSubtotal, formatMoneyFromToman(detailedSummary.totalLaborCost, currency, language))
                                ResultMetricRow(strings.est.equipmentSubtotalLabel, formatMoneyFromToman(detailedSummary.totalEquipmentCost, currency, language))
                                ResultMetricRow(strings.est.adminIndirectSubtotalLabel, formatMoneyFromToman(detailedSummary.administrativeAndIndirectCost, currency, language))
                                ResultMetricRow(strings.est.contingencyAllowanceLabel, formatMoneyFromToman(detailedSummary.contingencyAmount, currency, language))
                                detailedSummary.costPerSqm?.let {
                                    ResultMetricRow(strings.est.costPerSqmShort, formatMoneyFromToman(it, currency, language))
                                }
                            } else if (quickOutput != null) {
                                ResultMetricRow(strings.est.totalConstructionAreaLabel, "${NumberFormatter.formatDecimal(quickOutput.totalConstructionArea)} ${strings.squareMeterShort}")
                                ResultMetricRow(strings.est.costPerSqmShort, formatMoneyFromToman(quickOutput.costPerSqmToman, currency, language))
                                ResultMetricRow(strings.est.contingencyAllowanceLabel, formatMoneyFromToman(quickOutput.contingencyAmountToman, currency, language))
                            }

                            GoldHighlightResultBanner(
                                label = strings.est.grandTotalLabel,
                                value = formatMoneyFromToman(baseGrandTotal, currency, language)
                            )
                        }
                    }
                }

                // Export & Print Actions
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                ReportExportUtils.printReport(
                                    context = context,
                                    estimateFull = estimateFull,
                                    summary = detailedSummary,
                                    quickOutput = quickOutput,
                                    currency = currency,
                                    language = language
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("print_report_button")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.est.printReportButton, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                if (entitlement.hasFeature(EntitlementFeature.PDF_EXPORT)) {
                                    pdfLauncher.launch("SakhtYar_${est.id}.pdf")
                                } else {
                                    showProExportDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("export_pdf_button")
                        ) {
                            Icon(
                                imageVector = if (entitlement.hasFeature(EntitlementFeature.PDF_EXPORT)) Icons.Default.PictureAsPdf else Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.est.exportPdfButton)
                        }

                        if (isDetailed) {
                            OutlinedButton(
                                onClick = {
                                    if (entitlement.hasFeature(EntitlementFeature.SPREADSHEET_EXPORT)) {
                                        csvLauncher.launch("SakhtYar_${est.id}.csv")
                                    } else {
                                        showProExportDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("export_csv_button")
                            ) {
                                Icon(
                                    imageVector = if (entitlement.hasFeature(EntitlementFeature.SPREADSHEET_EXPORT)) Icons.Default.TableChart else Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.est.exportCsvButton)
                            }
                        }
                    }
                }

                // Cost Composition Stacked Bar Chart (for detailed)
                if (detailedSummary != null && detailedSummary.subtotalBeforeContingency > 0.0) {
                    item {
                        val sub = detailedSummary.subtotalBeforeContingency
                        val matRatio = (detailedSummary.totalMaterialCost / sub).toFloat()
                        val labRatio = (detailedSummary.totalLaborCost / sub).toFloat()
                        val eqRatio = (detailedSummary.totalEquipmentCost / sub).toFloat()
                        val addRatio = (detailedSummary.totalAdditionalCost / sub).toFloat()

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.est.costCompositionChartTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    var x = 0f
                                    val segments = listOf(
                                        matRatio to ForestGreen,
                                        labRatio to WarmGold,
                                        eqRatio to CostAccent,
                                        addRatio to PaintAccent
                                    )
                                    segments.forEach { (ratio, color) ->
                                        val segW = w * ratio.coerceIn(0f, 1f)
                                        if (segW > 0f) {
                                            drawRect(color = color, topLeft = Offset(x, 0f), size = Size(segW, h))
                                            x += segW
                                        }
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LegendDot(ForestGreen, "${strings.materialSubtotal} (${(matRatio * 100).toInt()}%)")
                                    LegendDot(WarmGold, "${strings.laborSubtotal} (${(labRatio * 100).toInt()}%)")
                                    LegendDot(CostAccent, "${strings.est.equipmentSubtotalLabel} (${(eqRatio * 100).toInt()}%)")
                                    LegendDot(PaintAccent, "${strings.additionalSubtotal} (${(addRatio * 100).toInt()}%)")
                                }
                            }
                        }
                    }

                    // Top Categories Horizontal Distribution
                    val nonEmptyCats = detailedSummary.categoryBreakdowns
                        .filter { it.categoryTotal > 0.0 }
                        .sortedByDescending { it.categoryTotal }
                    if (nonEmptyCats.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = strings.est.categoryDistributionChartTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    nonEmptyCats.forEach { cat ->
                                        val title = if (language == AppLanguage.PERSIAN) cat.category.titleFa else cat.category.titleEn
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${cat.category.order}. $title (${NumberFormatter.formatDecimal(cat.percentageOfSubtotal)}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = formatMoneyFromToman(cat.categoryTotal, currency, language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreen
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (cat.percentageOfSubtotal / 100.0).toFloat().coerceIn(0f, 1f) },
                                                color = ForestGreen,
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Tier Quality Comparison
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.est.qualityComparisonTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            ConstructionQuality.entries.forEach { q ->
                                val scaledTotal = baseGrandTotal * (q.multiplier / currentQuality.multiplier)
                                val perSqm = if (est.totalBuiltArea > 0.0) scaledTotal / est.totalBuiltArea else null
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (q == currentQuality) WarmGoldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = if (language == AppLanguage.PERSIAN) q.titleFa else q.titleEn,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            perSqm?.let {
                                                Text(
                                                    text = "${formatMoneyFromToman(it, currency, language)} / ${strings.squareMeterShort}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = formatMoneyFromToman(scaledTotal, currency, language),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Snapshots History
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.est.snapshotsHistoryTitle} (${estimateFull.snapshots.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isDetailed) {
                                    OutlinedButton(
                                        onClick = {
                                            onCreateSnapshot(
                                                est.id,
                                                "${est.title} (${formatJalaliTimestamp(System.currentTimeMillis(), language)})"
                                            )
                                            scope.launch { snackbarHostState.showSnackbar(strings.est.snapshotSavedMsg) }
                                        }
                                    ) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.est.saveSnapshot)
                                    }
                                }
                            }

                            if (estimateFull.snapshots.isEmpty()) {
                                Text(
                                    text = strings.est.noSnapshotsYet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                estimateFull.snapshots.sortedByDescending { it.createdAtMillis }.forEach { snap ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = snap.snapshotTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = formatJalaliTimestamp(snap.createdAtMillis, language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = formatMoneyFromToman(snap.grandTotal, currency, language),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ForestGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProExportDialog) {
        ProUpgradeInfoDialog(
            title = strings.proFeatureLockedTitle,
            description = strings.est.proReportExportDesc,
            onDismiss = { showProExportDialog = false }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
