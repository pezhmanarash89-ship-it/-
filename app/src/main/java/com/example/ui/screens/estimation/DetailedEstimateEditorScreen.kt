package com.example.ui.screens.estimation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CostEstimateEntity
import com.example.data.local.CostEstimateFull
import com.example.data.local.EstimateCostItemEntity
import com.example.domain.calc.NumberFormatter
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.CostEstimationEngine
import com.example.domain.estimation.DetailedCostItemInput
import com.example.domain.estimation.IranMeasurementUnit
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.IllustrativeWarningBanner
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft
import kotlinx.coroutines.launch

@Composable
fun DetailedEstimateEditorScreen(
    estimateFull: CostEstimateFull?,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenReport: (Long) -> Unit,
    onSaveEstimateSettings: (CostEstimateEntity) -> Unit,
    onSaveItem: (EstimateCostItemEntity) -> Unit,
    onDuplicateItem: (EstimateCostItemEntity) -> Unit,
    onDeleteItem: (itemId: Long, estimateId: Long) -> Unit,
    onCreateSnapshot: (estimateId: Long, title: String) -> Unit
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (estimateFull == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            SakhtYarTopBar(title = strings.est.detailedEstimationTitle, onBackClick = onBack)
        }
        return
    }

    val est = estimateFull.estimate
    val summary = remember(estimateFull) {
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

    val expandedCategories = remember {
        mutableStateMapOf<String, Boolean>().apply {
            put(CostCategoryType.FOUNDATION.id, true)
            put(CostCategoryType.INTERIOR_FINISHING.id, true)
        }
    }

    var editingCategory by remember { mutableStateOf<CostCategoryType?>(null) }
    var editingItem by remember { mutableStateOf<EstimateCostItemEntity?>(null) }
    var showSnapshotDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .testTag("detailed_estimate_editor_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = est.title,
                onBackClick = onBack,
                actions = {
                    IconButton(
                        onClick = { showSnapshotDialog = true },
                        modifier = Modifier.testTag("save_snapshot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = strings.est.saveSnapshot,
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { onOpenReport(est.id) },
                        modifier = Modifier.testTag("open_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = strings.est.viewReport,
                            tint = WarmGold
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (est.isIllustrative) {
                    item {
                        IllustrativeWarningBanner(
                            title = strings.est.illustrativeWarningTitle,
                            body = strings.est.illustrativeWarningBody
                        )
                    }
                }

                // Live Summary Card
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
                            if (est.priceProfileNameSnapshot.isNotBlank()) {
                                val updatedStr = est.priceProfileUpdatedAtSnapshot?.let {
                                    formatJalaliTimestamp(it, language)
                                }.orEmpty()
                                Text(
                                    text = "${strings.est.selectPriceProfileLabel}: ${est.priceProfileNameSnapshot} ($updatedStr)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            ResultMetricRow(
                                label = strings.materialSubtotal,
                                value = formatMoneyFromToman(summary.totalMaterialCost, currency, language)
                            )
                            ResultMetricRow(
                                label = strings.laborSubtotal,
                                value = formatMoneyFromToman(summary.totalLaborCost, currency, language)
                            )
                            ResultMetricRow(
                                label = strings.est.equipmentSubtotalLabel,
                                value = formatMoneyFromToman(summary.totalEquipmentCost, currency, language)
                            )
                            ResultMetricRow(
                                label = strings.est.adminIndirectSubtotalLabel,
                                value = formatMoneyFromToman(summary.administrativeAndIndirectCost, currency, language)
                            )
                            ResultMetricRow(
                                label = "${strings.est.contingencyAllowanceLabel} (${NumberFormatter.formatDecimal(summary.contingencyPercent)}%)",
                                value = formatMoneyFromToman(summary.contingencyAmount, currency, language)
                            )
                            summary.costPerSqm?.let { perSqm ->
                                ResultMetricRow(
                                    label = strings.est.costPerSqmShort,
                                    value = formatMoneyFromToman(perSqm, currency, language)
                                )
                            }
                            GoldHighlightResultBanner(
                                label = strings.est.grandTotalLabel,
                                value = formatMoneyFromToman(summary.grandTotal, currency, language)
                            )
                        }
                    }
                }

                // Duplicate Labor Control Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.est.preventDuplicateLaborTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.est.preventDuplicateLaborDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = est.preventDuplicateLabor,
                                    onCheckedChange = { checked ->
                                        onSaveEstimateSettings(est.copy(preventDuplicateLabor = checked))
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen)
                                )
                            }

                            if (summary.duplicateLaborWarnings.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmGoldSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.WarningAmber,
                                                contentDescription = null,
                                                tint = ForestGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.est.duplicateLaborWarningHeader,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        summary.duplicateLaborWarnings.forEach { warn ->
                                            val catTitle = if (language == AppLanguage.PERSIAN) warn.targetCategory.titleFa else warn.targetCategory.titleEn
                                            Text(
                                                text = "• ${warn.laborItemName} ($catTitle) — ${strings.est.excludedAmountLabel} ${formatMoneyFromToman(warn.excludedLaborAmount, currency, language)}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 16 Construction Categories
                items(CostCategoryType.entries.size) { catIdx ->
                    val category = CostCategoryType.entries[catIdx]
                    val catBreakdown = summary.categoryBreakdowns.first { it.category == category }
                    val catItems = estimateFull.items.filter { it.categoryId == category.id }
                    val isExpanded = expandedCategories[category.id] == true
                    val catTitle = "${category.order}. ${if (language == AppLanguage.PERSIAN) category.titleFa else category.titleEn}"

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_card_${category.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedCategories[category.id] = !isExpanded }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = catTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${catItems.size} آیتم • ${NumberFormatter.formatDecimal(catBreakdown.percentageOfSubtotal)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatMoneyFromToman(catBreakdown.categoryTotal, currency, language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                    if (catItems.isEmpty()) {
                                        Text(
                                            text = strings.est.noItemsInCategory,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    } else {
                                        catItems.forEach { item ->
                                            val itemTotal = summary.itemBreakdowns[item.id]?.itemTotal ?: 0.0
                                            val unitTitle = IranMeasurementUnit.fromId(item.unitId).let {
                                                if (language == AppLanguage.PERSIAN) it.titleFa else it.titleEn
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = item.itemName,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "${NumberFormatter.formatDecimal(item.quantity)} $unitTitle • ${formatMoneyFromToman(itemTotal, currency, language)}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = ForestGreen,
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                            if (item.supplierInfo.isNotBlank() || item.notes.isNotBlank()) {
                                                                Text(
                                                                    text = listOf(item.supplierInfo, item.notes)
                                                                        .filter { it.isNotBlank() }
                                                                        .joinToString(" | "),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                editingCategory = category
                                                                editingItem = item
                                                            }
                                                        ) {
                                                            Icon(Icons.Default.Edit, contentDescription = strings.edit)
                                                        }
                                                        IconButton(onClick = { onDuplicateItem(item) }) {
                                                            Icon(Icons.Default.ContentCopy, contentDescription = strings.est.duplicateItem)
                                                        }
                                                        IconButton(onClick = { onDeleteItem(item.id, est.id) }) {
                                                            Icon(
                                                                Icons.Default.DeleteOutline,
                                                                contentDescription = strings.delete,
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    TextButton(
                                        onClick = {
                                            editingCategory = category
                                            editingItem = null
                                        },
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .testTag("add_item_cat_${category.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.est.addCostItem)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        EstimateCostItemEditorDialog(
            estimateId = est.id,
            category = cat,
            initialItem = editingItem,
            currency = currency,
            language = language,
            onDismiss = {
                editingCategory = null
                editingItem = null
            },
            onSave = { item ->
                onSaveItem(item)
                editingCategory = null
                editingItem = null
            }
        )
    }

    if (showSnapshotDialog) {
        var snapTitle by remember {
            mutableStateOf("${est.title} - ${formatJalaliTimestamp(System.currentTimeMillis(), language)}")
        }
        AlertDialog(
            onDismissRequest = { showSnapshotDialog = false },
            title = { Text(strings.est.saveSnapshot, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = snapTitle,
                    onValueChange = { snapTitle = it },
                    label = { Text(strings.est.snapshotTitlePrompt) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateSnapshot(est.id, snapTitle)
                        showSnapshotDialog = false
                        scope.launch { snackbarHostState.showSnackbar(strings.est.snapshotSavedMsg) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text(strings.save, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSnapshotDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
