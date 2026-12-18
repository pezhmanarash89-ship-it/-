package com.example.ui.screens.estimation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EstimateCostItemEntity
import com.example.domain.calc.NumberParser
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.CostEstimationEngine
import com.example.domain.estimation.CostItemCatalog
import com.example.domain.estimation.DetailedCostItemInput
import com.example.domain.estimation.IranMeasurementUnit
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CalcNumberField
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGoldSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimateCostItemEditorDialog(
    estimateId: Long,
    category: CostCategoryType,
    initialItem: EstimateCostItemEntity?,
    currency: AppCurrency,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (EstimateCostItemEntity) -> Unit
) {
    val strings = LocalStrings.current
    val templates = remember(category) { CostItemCatalog.itemsForCategory(category) }

    var itemName by remember { mutableStateOf(initialItem?.itemName.orEmpty()) }
    var quantityText by remember { mutableStateOf(initialItem?.quantity?.takeIf { it > 0.0 }?.toString() ?: "1") }
    var selectedUnit by remember {
        mutableStateOf(
            initialItem?.let { IranMeasurementUnit.fromId(it.unitId) } ?: IranMeasurementUnit.SQ_METER
        )
    }
    var materialPriceText by remember { mutableStateOf(initialItem?.materialUnitPrice?.toLong()?.toString() ?: "0") }
    var laborPriceText by remember { mutableStateOf(initialItem?.laborUnitPrice?.toLong()?.toString() ?: "0") }
    var equipmentPriceText by remember { mutableStateOf(initialItem?.equipmentUnitPrice?.toLong()?.toString() ?: "0") }
    var additionalCostText by remember { mutableStateOf(initialItem?.additionalCost?.toLong()?.toString() ?: "0") }
    var applyWaste by remember { mutableStateOf(initialItem?.applyWaste ?: false) }
    var wastePercentText by remember { mutableStateOf(initialItem?.wastePercent?.toString() ?: "5") }
    var targetLaborCategory by remember {
        mutableStateOf(initialItem?.targetCategoryForLaborId?.let { CostCategoryType.fromId(it) })
    }
    var supplierInfo by remember { mutableStateOf(initialItem?.supplierInfo.orEmpty()) }
    var notes by remember { mutableStateOf(initialItem?.notes.orEmpty()) }

    var templateExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var targetCatExpanded by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val previewBreakdown = CostEstimationEngine.calculateItemBreakdown(
        DetailedCostItemInput(
            id = initialItem?.id ?: 0L,
            category = category,
            itemName = itemName,
            quantity = NumberParser.parseDoubleOrNull(quantityText) ?: 0.0,
            unit = selectedUnit,
            materialUnitPrice = NumberParser.parseDoubleOrNull(materialPriceText) ?: 0.0,
            laborUnitPrice = NumberParser.parseDoubleOrNull(laborPriceText) ?: 0.0,
            equipmentUnitPrice = NumberParser.parseDoubleOrNull(equipmentPriceText) ?: 0.0,
            additionalCost = NumberParser.parseDoubleOrNull(additionalCostText) ?: 0.0,
            wastePercent = NumberParser.parseDoubleOrNull(wastePercentText) ?: 0.0,
            applyWaste = applyWaste
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) strings.est.addCostItem else strings.est.editCostItem,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (initialItem == null && templates.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = templateExpanded,
                        onExpandedChange = { templateExpanded = !templateExpanded }
                    ) {
                        OutlinedTextField(
                            value = itemName.ifBlank { strings.est.selectCatalogTemplate },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.est.selectCatalogTemplate) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = templateExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = templateExpanded,
                            onDismissRequest = { templateExpanded = false }
                        ) {
                            templates.forEach { tmpl ->
                                DropdownMenuItem(
                                    text = { Text(if (language == AppLanguage.PERSIAN) tmpl.titleFa else tmpl.titleEn) },
                                    onClick = {
                                        itemName = if (language == AppLanguage.PERSIAN) tmpl.titleFa else tmpl.titleEn
                                        selectedUnit = tmpl.defaultUnit
                                        applyWaste = tmpl.applyWasteByDefault
                                        if (tmpl.applyWasteByDefault && (NumberParser.parseDoubleOrNull(wastePercentText) ?: 0.0) == 0.0) {
                                            wastePercentText = "5"
                                        }
                                        nameError = null
                                        templateExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it; nameError = null },
                    label = { Text(strings.est.itemNameLabel) },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cost_item_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcNumberField(
                        label = strings.est.quantityLabel,
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        modifier = Modifier.weight(1f),
                        testTag = "cost_item_qty_input"
                    )
                    ExposedDropdownMenuBox(
                        expanded = unitExpanded,
                        onExpandedChange = { unitExpanded = !unitExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = if (language == AppLanguage.PERSIAN) selectedUnit.titleFa else selectedUnit.titleEn,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.est.unitLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = unitExpanded,
                            onDismissRequest = { unitExpanded = false }
                        ) {
                            IranMeasurementUnit.entries.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(if (language == AppLanguage.PERSIAN) u.titleFa else u.titleEn) },
                                    onClick = { selectedUnit = u; unitExpanded = false }
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcNumberField(
                        label = strings.est.materialUnitPriceLabel,
                        value = materialPriceText,
                        onValueChange = { materialPriceText = it },
                        modifier = Modifier.weight(1f),
                        testTag = "cost_item_material_price_input"
                    )
                    CalcNumberField(
                        label = strings.est.laborUnitPriceLabel,
                        value = laborPriceText,
                        onValueChange = { laborPriceText = it },
                        modifier = Modifier.weight(1f),
                        testTag = "cost_item_labor_price_input"
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcNumberField(
                        label = strings.est.equipmentUnitPriceLabel,
                        value = equipmentPriceText,
                        onValueChange = { equipmentPriceText = it },
                        modifier = Modifier.weight(1f)
                    )
                    CalcNumberField(
                        label = strings.est.additionalCostLabel,
                        value = additionalCostText,
                        onValueChange = { additionalCostText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = applyWaste, onCheckedChange = { applyWaste = it })
                    Text(strings.est.applyWasteLabel, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    if (applyWaste) {
                        Spacer(modifier = Modifier.width(6.dp))
                        CalcNumberField(
                            label = "%",
                            value = wastePercentText,
                            onValueChange = { wastePercentText = it },
                            modifier = Modifier.width(86.dp)
                        )
                    }
                }

                if (category == CostCategoryType.LABOR_WORKFORCE) {
                    ExposedDropdownMenuBox(
                        expanded = targetCatExpanded,
                        onExpandedChange = { targetCatExpanded = !targetCatExpanded }
                    ) {
                        val currentLabel = targetLaborCategory?.let {
                            if (language == AppLanguage.PERSIAN) it.titleFa else it.titleEn
                        } ?: strings.est.noSpecificTargetCategory
                        OutlinedTextField(
                            value = currentLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.est.targetCategoryForLaborLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = targetCatExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = targetCatExpanded,
                            onDismissRequest = { targetCatExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.est.noSpecificTargetCategory) },
                                onClick = { targetLaborCategory = null; targetCatExpanded = false }
                            )
                            CostCategoryType.entries
                                .filter { it != CostCategoryType.LABOR_WORKFORCE && !it.isIndirectOrLegal }
                                .forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text("${cat.order}. ${if (language == AppLanguage.PERSIAN) cat.titleFa else cat.titleEn}") },
                                        onClick = { targetLaborCategory = cat; targetCatExpanded = false }
                                    )
                                }
                        }
                    }
                }

                OutlinedTextField(
                    value = supplierInfo,
                    onValueChange = { supplierInfo = it },
                    label = { Text(strings.est.supplierInfoLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.est.notesLabel) },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmGoldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.est.itemTotalLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatMoneyFromToman(previewBreakdown.itemTotal, currency, language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (itemName.trim().isEmpty()) {
                        nameError = strings.errProjectNameEmpty
                    } else {
                        onSave(
                            EstimateCostItemEntity(
                                id = initialItem?.id ?: 0L,
                                estimateId = estimateId,
                                categoryId = category.id,
                                itemName = itemName.trim(),
                                quantity = (NumberParser.parseDoubleOrNull(quantityText) ?: 0.0).coerceAtLeast(0.0),
                                unitId = selectedUnit.id,
                                materialUnitPrice = (NumberParser.parseDoubleOrNull(materialPriceText) ?: 0.0).coerceAtLeast(0.0),
                                laborUnitPrice = (NumberParser.parseDoubleOrNull(laborPriceText) ?: 0.0).coerceAtLeast(0.0),
                                equipmentUnitPrice = (NumberParser.parseDoubleOrNull(equipmentPriceText) ?: 0.0).coerceAtLeast(0.0),
                                additionalCost = (NumberParser.parseDoubleOrNull(additionalCostText) ?: 0.0).coerceAtLeast(0.0),
                                wastePercent = (NumberParser.parseDoubleOrNull(wastePercentText) ?: 0.0).coerceIn(0.0, 100.0),
                                applyWaste = applyWaste,
                                linkedToolType = initialItem?.linkedToolType,
                                notes = notes.trim(),
                                supplierInfo = supplierInfo.trim(),
                                targetCategoryForLaborId = targetLaborCategory?.id,
                                sortOrder = initialItem?.sortOrder ?: 0
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("confirm_cost_item_button")
            ) {
                Text(strings.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
