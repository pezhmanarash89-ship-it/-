package com.example.ui.screens.calculators

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ToolType
import com.example.domain.calc.AreaCalculationOutput
import com.example.domain.calc.CalculationResult
import com.example.domain.calc.ConstructionCalculator
import com.example.domain.calc.CostCalculationOutput
import com.example.domain.calc.GeometryShape
import com.example.domain.calc.MaterialCostInput
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.calc.ValidationErrorCode
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.MeasurementUnitSystem
import com.example.ui.components.CalcNumberField
import com.example.ui.components.CalculatePrimaryButton
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.ResultsCardContainer
import com.example.ui.components.SectionCostResultBanner
import com.example.ui.components.toLocalizedMessage
import com.example.ui.theme.AreaAccent
import com.example.ui.theme.ForestGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AreaCalculatorContent(
    unitSystem: MeasurementUnitSystem,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit
) {
    val strings = LocalStrings.current
    val lenUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.meterShort else strings.feetShort
    val areaUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.squareMeterShort else strings.squareFeetShort
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn
    val unitPriceLabel = if (unitSystem == MeasurementUnitSystem.METRIC) strings.unitPricePerSqMeter else strings.unitPricePerSqFoot

    var selectedShape by rememberSaveable { mutableStateOf(GeometryShape.RECTANGLE) }
    var dim1 by rememberSaveable { mutableStateOf("5") }
    var dim2 by rememberSaveable { mutableStateOf("4") }
    var unitPrice by rememberSaveable { mutableStateOf("") }
    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<AreaCalculationOutput?>(null) }

    val shapeName: (GeometryShape) -> String = { shape ->
        when (shape) {
            GeometryShape.RECTANGLE -> strings.shapeRectangle
            GeometryShape.SQUARE -> strings.shapeSquare
            GeometryShape.TRIANGLE -> strings.shapeTriangle
            GeometryShape.CIRCLE -> strings.shapeCircle
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("area_calculator_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                    Text(
                        text = strings.selectShape,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeometryShape.entries.forEach { shape ->
                            val selected = shape == selectedShape
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedShape = shape
                                    errors = emptyMap()
                                    output = null
                                },
                                label = { Text(shapeName(shape)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("shape_chip_${shape.name.lowercase()}")
                            )
                        }
                    }

                    // Shape Blueprint Visual Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(width = 140.dp, height = 74.dp)) {
                            val w = size.width
                            val h = size.height
                            val stroke = Stroke(width = 6f)
                            when (selectedShape) {
                                GeometryShape.RECTANGLE -> {
                                    drawRect(AreaAccent.copy(alpha = 0.18f), Offset(w * 0.1f, h * 0.15f), Size(w * 0.8f, h * 0.7f))
                                    drawRect(ForestGreen, Offset(w * 0.1f, h * 0.15f), Size(w * 0.8f, h * 0.7f), style = stroke)
                                }
                                GeometryShape.SQUARE -> {
                                    val s = minOf(w, h) * 0.76f
                                    val left = (w - s) / 2f
                                    val top = (h - s) / 2f
                                    drawRect(AreaAccent.copy(alpha = 0.18f), Offset(left, top), Size(s, s))
                                    drawRect(ForestGreen, Offset(left, top), Size(s, s), style = stroke)
                                }
                                GeometryShape.TRIANGLE -> {
                                    val tri = Path().apply {
                                        moveTo(w * 0.5f, h * 0.10f)
                                        lineTo(w * 0.84f, h * 0.88f)
                                        lineTo(w * 0.16f, h * 0.88f)
                                        close()
                                    }
                                    drawPath(tri, AreaAccent.copy(alpha = 0.18f))
                                    drawPath(tri, ForestGreen, style = stroke)
                                }
                                GeometryShape.CIRCLE -> {
                                    val r = minOf(w, h) * 0.38f
                                    drawCircle(AreaAccent.copy(alpha = 0.18f), radius = r)
                                    drawCircle(ForestGreen, radius = r, style = stroke)
                                }
                            }
                        }
                    }

                    val dim1Label = when (selectedShape) {
                        GeometryShape.RECTANGLE -> strings.roomLength
                        GeometryShape.SQUARE -> strings.sideLength
                        GeometryShape.TRIANGLE -> strings.baseLength
                        GeometryShape.CIRCLE -> strings.radiusLength
                    }

                    CalcNumberField(
                        label = dim1Label,
                        unitSuffix = lenUnit,
                        value = dim1,
                        onValueChange = { dim1 = it; errors = errors - "dim1" },
                        errorText = errors["dim1"]?.toLocalizedMessage(strings),
                        testTag = "area_dim1_input"
                    )

                    if (selectedShape == GeometryShape.RECTANGLE || selectedShape == GeometryShape.TRIANGLE) {
                        val dim2Label = if (selectedShape == GeometryShape.RECTANGLE) strings.roomWidth else strings.heightLength
                        CalcNumberField(
                            label = dim2Label,
                            unitSuffix = lenUnit,
                            value = dim2,
                            onValueChange = { dim2 = it; errors = errors - "dim2" },
                            errorText = errors["dim2"]?.toLocalizedMessage(strings),
                            testTag = "area_dim2_input"
                        )
                    }

                    CalcNumberField(
                        label = unitPriceLabel,
                        unitSuffix = currencySymbol,
                        value = unitPrice,
                        onValueChange = { unitPrice = it; errors = errors - "unitPrice" },
                        errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                        testTag = "area_unit_price_input"
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    CalculatePrimaryButton(
                        onClick = {
                            val res = ConstructionCalculator.calculateArea(
                                shape = selectedShape,
                                dim1 = NumberParser.parseDoubleOrNull(dim1),
                                dim2 = NumberParser.parseDoubleOrNull(dim2),
                                unitPrice = NumberParser.parseOptionalDouble(unitPrice)
                            )
                            when (res) {
                                is CalculationResult.Success -> {
                                    errors = emptyMap()
                                    output = res.data
                                }
                                is CalculationResult.Error -> {
                                    errors = res.fieldErrors
                                    output = null
                                }
                            }
                        },
                        testTag = "area_calculate_button"
                    )
                }
            }

        AnimatedVisibility(visible = output != null) {
            output?.let { data ->
                ResultsCardContainer(
                    onSaveToProject = {
                        val costSuffix = data.estimatedCost?.let {
                            " | ${NumberFormatter.formatCurrency(it)} $currencySymbol"
                        }.orEmpty()
                        onRequestSave(
                            PendingSaveCalculation(
                                toolType = ToolType.AREA,
                                defaultTitle = "${strings.areaHeaderTitle} - ${shapeName(data.shape)}",
                                inputSummary = data.formulaText,
                                resultSummary = "${NumberFormatter.formatDecimal(data.area, true)} $areaUnit$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    }
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = strings.formulaLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = data.formulaText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    data.perimeter?.let { perimeter ->
                        ResultMetricRow(
                            label = strings.calculatedPerimeter,
                            value = "${NumberFormatter.formatDecimal(perimeter, true)} $lenUnit"
                        )
                    }
                    GoldHighlightResultBanner(
                        label = strings.calculatedArea,
                        value = "${NumberFormatter.formatDecimal(data.area, true)} $areaUnit"
                    )
                    data.estimatedCost?.let { cost ->
                        SectionCostResultBanner(
                            label = strings.estimatedSectionCost,
                            value = "${NumberFormatter.formatCurrency(cost)} $currencySymbol"
                        )
                    }
                }
            }
        }
    }
}

private class EditableMaterialRow(
    val id: Long,
    initialName: String,
    initialQty: String,
    initialPrice: String
) {
    var name by mutableStateOf(initialName)
    var quantity by mutableStateOf(initialQty)
    var unitPrice by mutableStateOf(initialPrice)
}

@Composable
fun CostEstimatorContent(
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit
) {
    val strings = LocalStrings.current
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn

    var dimensionsNote by rememberSaveable { mutableStateOf("") }
    var nextRowId by remember { mutableLongStateOf(2L) }
    val materialRows = remember {
        mutableStateListOf(
            EditableMaterialRow(
                id = 1L,
                initialName = strings.costItemDefaultName,
                initialQty = "10",
                initialPrice = "120000"
            )
        )
    }
    var laborCost by rememberSaveable { mutableStateOf("2500000") }
    var additionalExpenses by rememberSaveable { mutableStateOf("300000") }

    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<CostCalculationOutput?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cost_estimator_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = dimensionsNote,
                        onValueChange = { dimensionsNote = it },
                        label = { Text(strings.projectDimensionsHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    materialRows.forEachIndexed { index, row ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = row.name,
                                        onValueChange = { row.name = it },
                                        label = { Text(strings.materialName) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (materialRows.size > 1) {
                                        IconButton(
                                            onClick = { materialRows.removeAt(index) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = strings.removeItem,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    CalcNumberField(
                                        label = strings.materialQty,
                                        value = row.quantity,
                                        onValueChange = { row.quantity = it; errors = errors - "qty_$index" },
                                        errorText = errors["qty_$index"]?.toLocalizedMessage(strings),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CalcNumberField(
                                        label = strings.unitPrice,
                                        unitSuffix = currencySymbol,
                                        value = row.unitPrice,
                                        onValueChange = { row.unitPrice = it; errors = errors - "price_$index" },
                                        errorText = errors["price_$index"]?.toLocalizedMessage(strings),
                                        modifier = Modifier.weight(1.3f)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val newId = nextRowId++
                            materialRows.add(
                                EditableMaterialRow(
                                    id = newId,
                                    initialName = "",
                                    initialQty = "1",
                                    initialPrice = "0"
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_material_row_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addMaterialItem)
                    }

                    CalcNumberField(
                        label = strings.laborCost,
                        unitSuffix = currencySymbol,
                        value = laborCost,
                        onValueChange = { laborCost = it; errors = errors - "labor" },
                        errorText = errors["labor"]?.toLocalizedMessage(strings),
                        testTag = "cost_labor_input"
                    )
                    CalcNumberField(
                        label = strings.additionalExpenses,
                        unitSuffix = currencySymbol,
                        value = additionalExpenses,
                        onValueChange = { additionalExpenses = it; errors = errors - "additional" },
                        errorText = errors["additional"]?.toLocalizedMessage(strings),
                        testTag = "cost_additional_input"
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    CalculatePrimaryButton(
                        onClick = {
                            val parsedRows = mutableListOf<MaterialCostInput>()
                            val localErrors = mutableMapOf<String, ValidationErrorCode>()
                            materialRows.forEachIndexed { idx, row ->
                                val q = NumberParser.parseDoubleOrNull(row.quantity)
                                val p = NumberParser.parseDoubleOrNull(row.unitPrice)
                                if (q == null) localErrors["qty_$idx"] = ValidationErrorCode.INVALID_NUMBER
                                if (p == null) localErrors["price_$idx"] = ValidationErrorCode.INVALID_NUMBER
                                if (q != null && p != null) {
                                    parsedRows.add(
                                        MaterialCostInput(
                                            id = row.id,
                                            name = row.name.ifBlank { strings.costItemDefaultName },
                                            quantity = q,
                                            unitPrice = p
                                        )
                                    )
                                }
                            }
                            if (localErrors.isNotEmpty()) {
                                errors = localErrors
                                output = null
                            } else {
                                val res = ConstructionCalculator.calculateCost(
                                    materials = parsedRows,
                                    laborCost = if (laborCost.isBlank()) 0.0 else NumberParser.parseDoubleOrNull(laborCost),
                                    additionalExpenses = if (additionalExpenses.isBlank()) 0.0 else NumberParser.parseDoubleOrNull(additionalExpenses)
                                )
                                when (res) {
                                    is CalculationResult.Success -> {
                                        errors = emptyMap()
                                        output = res.data
                                    }
                                    is CalculationResult.Error -> {
                                        errors = res.fieldErrors
                                        output = null
                                    }
                                }
                            }
                        },
                        testTag = "cost_calculate_button"
                    )
                }
            }
        }

        item {
            AnimatedVisibility(visible = output != null) {
                output?.let { data ->
                    ResultsCardContainer(
                        onSaveToProject = {
                            val scopeSuffix = if (dimensionsNote.isNotBlank()) " ($dimensionsNote)" else ""
                            onRequestSave(
                                PendingSaveCalculation(
                                    toolType = ToolType.COST,
                                    defaultTitle = "${strings.costHeaderTitle}$scopeSuffix",
                                    inputSummary = "${materialRows.size} ${strings.materialName}$scopeSuffix",
                                    resultSummary = "${NumberFormatter.formatCurrency(data.totalEstimatedCost)} $currencySymbol",
                                    estimatedCost = data.totalEstimatedCost
                                )
                            )
                        }
                    ) {
                        ResultMetricRow(
                            label = strings.materialSubtotal,
                            value = "${NumberFormatter.formatCurrency(data.materialSubtotal)} $currencySymbol"
                        )
                        ResultMetricRow(
                            label = strings.laborSubtotal,
                            value = "${NumberFormatter.formatCurrency(data.laborSubtotal)} $currencySymbol"
                        )
                        ResultMetricRow(
                            label = strings.additionalSubtotal,
                            value = "${NumberFormatter.formatCurrency(data.additionalSubtotal)} $currencySymbol"
                        )
                        GoldHighlightResultBanner(
                            label = strings.totalEstimatedCost,
                            value = "${NumberFormatter.formatCurrency(data.totalEstimatedCost)} $currencySymbol"
                        )
                    }
                }
            }
        }
    }
}
