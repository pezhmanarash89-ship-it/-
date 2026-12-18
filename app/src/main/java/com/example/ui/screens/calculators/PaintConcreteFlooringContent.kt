package com.example.ui.screens.calculators

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ToolType
import com.example.domain.calc.CalculationResult
import com.example.domain.calc.ConcreteCalculationOutput
import com.example.domain.calc.ConstructionCalculator
import com.example.domain.calc.FlooringCalculationOutput
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.calc.PaintCalculationOutput
import com.example.domain.calc.ValidationErrorCode
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.IranMeasurementUnit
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

@Composable
fun PaintCalculatorContent(
    unitSystem: MeasurementUnitSystem,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit,
    onRequestTransfer: ((PendingTransferCalculation) -> Unit)? = null
) {
    val strings = LocalStrings.current
    val lenUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.meterShort else strings.feetShort
    val areaUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.squareMeterShort else strings.squareFeetShort
    val volUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.literShort else strings.gallonShort
    val coverageUnit = "$areaUnit/$volUnit"
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn
    val unitPriceLabel = if (unitSystem == MeasurementUnitSystem.METRIC) strings.unitPricePerLiter else strings.unitPricePerGallon

    var wallLength by rememberSaveable { mutableStateOf("4") }
    var wallHeight by rememberSaveable { mutableStateOf("3") }
    var numberOfWalls by rememberSaveable { mutableStateOf("4") }
    var doorsCount by rememberSaveable { mutableStateOf("1") }
    var windowsCount by rememberSaveable { mutableStateOf("1") }
    var coatsCount by rememberSaveable { mutableStateOf("2") }
    var coverage by rememberSaveable {
        mutableStateOf(if (unitSystem == MeasurementUnitSystem.METRIC) "10" else "350")
    }
    var unitPrice by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<PaintCalculationOutput?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("paint_calculator_screen"),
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
                Row(modifier = Modifier.fillMaxWidth()) {
                    CalcNumberField(
                        label = strings.wallLength,
                        unitSuffix = lenUnit,
                        value = wallLength,
                        onValueChange = { wallLength = it; errors = errors - "wallLength" },
                        errorText = errors["wallLength"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_wall_length_input"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    CalcNumberField(
                        label = strings.wallHeight,
                        unitSuffix = lenUnit,
                        value = wallHeight,
                        onValueChange = { wallHeight = it; errors = errors - "wallHeight" },
                        errorText = errors["wallHeight"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_wall_height_input"
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    CalcNumberField(
                        label = strings.numberOfWalls,
                        value = numberOfWalls,
                        onValueChange = { numberOfWalls = it; errors = errors - "numberOfWalls" },
                        errorText = errors["numberOfWalls"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_walls_count_input"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    CalcNumberField(
                        label = strings.numberOfCoats,
                        value = coatsCount,
                        onValueChange = { coatsCount = it; errors = errors - "numberOfCoats" },
                        errorText = errors["numberOfCoats"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_coats_input"
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    CalcNumberField(
                        label = strings.doorsCount,
                        value = doorsCount,
                        onValueChange = { doorsCount = it; errors = errors - "doorsCount" },
                        errorText = errors["doorsCount"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_doors_input"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    CalcNumberField(
                        label = strings.windowsCount,
                        value = windowsCount,
                        onValueChange = { windowsCount = it; errors = errors - "windowsCount" },
                        errorText = errors["windowsCount"]?.toLocalizedMessage(strings),
                        modifier = Modifier.weight(1f),
                        testTag = "paint_windows_input"
                    )
                }

                CalcNumberField(
                    label = strings.paintCoveragePerLiter,
                    unitSuffix = coverageUnit,
                    value = coverage,
                    onValueChange = { coverage = it; errors = errors - "coverage" },
                    errorText = errors["coverage"]?.toLocalizedMessage(strings),
                    testTag = "paint_coverage_input"
                )

                CalcNumberField(
                    label = unitPriceLabel,
                    unitSuffix = currencySymbol,
                    value = unitPrice,
                    onValueChange = { unitPrice = it; errors = errors - "unitPrice" },
                    errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                    testTag = "paint_unit_price_input"
                )

                Spacer(modifier = Modifier.height(4.dp))
                CalculatePrimaryButton(
                    onClick = {
                        val res = ConstructionCalculator.calculatePaint(
                            wallLength = NumberParser.parseDoubleOrNull(wallLength),
                            wallHeight = NumberParser.parseDoubleOrNull(wallHeight),
                            numberOfWalls = NumberParser.parseIntOrNull(numberOfWalls),
                            doorsCount = NumberParser.parseIntOrNull(doorsCount),
                            windowsCount = NumberParser.parseIntOrNull(windowsCount),
                            numberOfCoats = NumberParser.parseIntOrNull(coatsCount),
                            coveragePerUnit = NumberParser.parseDoubleOrNull(coverage),
                            unitSystem = unitSystem,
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
                    testTag = "paint_calculate_button"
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
                                toolType = ToolType.PAINT,
                                defaultTitle = "${strings.paintHeaderTitle} (${NumberFormatter.formatDecimal(data.totalPaintableArea)} $areaUnit)",
                                inputSummary = "$numberOfWalls × ${wallLength}×${wallHeight} $lenUnit | $coatsCount coats",
                                resultSummary = "${NumberFormatter.formatDecimal(data.recommendedPurchaseQuantity)} $volUnit (${NumberFormatter.formatDecimal(data.totalPaintableArea)} $areaUnit)$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    },
                    onTransferToEstimate = onRequestTransfer?.let { transfer ->
                        {
                            val pricePerLiter = NumberParser.parseOptionalDouble(unitPrice)?.takeIf { !it.isNaN() } ?: 0.0
                            val totalMatCost = data.recommendedPurchaseQuantity * pricePerLiter
                            val areaQty = data.totalPaintableArea
                            transfer(
                                PendingTransferCalculation(
                                    toolType = ToolType.PAINT,
                                    suggestedCategory = CostCategoryType.INTERIOR_FINISHING,
                                    defaultItemName = strings.paintHeaderTitle,
                                    quantity = areaQty,
                                    unit = IranMeasurementUnit.SQ_METER,
                                    materialUnitPrice = if (areaQty > 0 && pricePerLiter > 0) totalMatCost / areaQty else 0.0,
                                    wastePercent = 0.0,
                                    notes = "${NumberFormatter.formatDecimal(data.recommendedPurchaseQuantity)} $volUnit | $coatsCount"
                                )
                            )
                        }
                    }
                ) {
                    ResultMetricRow(
                        label = strings.totalPaintableArea,
                        value = "${NumberFormatter.formatDecimal(data.totalPaintableArea, true)} $areaUnit"
                    )
                    ResultMetricRow(
                        label = strings.requiredPaintVolume,
                        value = "${NumberFormatter.formatDecimal(data.requiredPaintVolume, true)} $volUnit"
                    )
                    GoldHighlightResultBanner(
                        label = strings.recommendedPurchaseQty,
                        value = "${NumberFormatter.formatDecimal(data.recommendedPurchaseQuantity)} $volUnit"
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

@Composable
fun ConcreteCalculatorContent(
    unitSystem: MeasurementUnitSystem,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit,
    onRequestTransfer: ((PendingTransferCalculation) -> Unit)? = null
) {
    val strings = LocalStrings.current
    val lenUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.meterShort else strings.feetShort
    val thickUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.centimeterShort else strings.inchShort
    val volUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.cubicMeterShort else strings.cubicFeetShort
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn
    val unitPriceLabel = if (unitSystem == MeasurementUnitSystem.METRIC) strings.unitPricePerCubicMeter else strings.unitPricePerCubicFoot

    var length by rememberSaveable { mutableStateOf("6") }
    var width by rememberSaveable { mutableStateOf("4") }
    var thickness by rememberSaveable { mutableStateOf("15") }
    var safetyMargin by rememberSaveable { mutableStateOf("5") }
    var unitPrice by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<ConcreteCalculationOutput?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("concrete_calculator_screen"),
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
                CalcNumberField(
                    label = strings.concreteLength,
                    unitSuffix = lenUnit,
                    value = length,
                    onValueChange = { length = it; errors = errors - "length" },
                    errorText = errors["length"]?.toLocalizedMessage(strings),
                    testTag = "concrete_length_input"
                )
                CalcNumberField(
                    label = strings.concreteWidth,
                    unitSuffix = lenUnit,
                    value = width,
                    onValueChange = { width = it; errors = errors - "width" },
                    errorText = errors["width"]?.toLocalizedMessage(strings),
                    testTag = "concrete_width_input"
                )
                CalcNumberField(
                    label = strings.concreteThickness,
                    unitSuffix = thickUnit,
                    value = thickness,
                    onValueChange = { thickness = it; errors = errors - "thickness" },
                    errorText = errors["thickness"]?.toLocalizedMessage(strings),
                    testTag = "concrete_thickness_input"
                )
                CalcNumberField(
                    label = "${strings.safetyMarginPercent} (${strings.optional})",
                    value = safetyMargin,
                    onValueChange = { safetyMargin = it; errors = errors - "safetyMargin" },
                    errorText = errors["safetyMargin"]?.toLocalizedMessage(strings),
                    testTag = "concrete_margin_input"
                )
                CalcNumberField(
                    label = unitPriceLabel,
                    unitSuffix = currencySymbol,
                    value = unitPrice,
                    onValueChange = { unitPrice = it; errors = errors - "unitPrice" },
                    errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                    testTag = "concrete_unit_price_input"
                )

                Spacer(modifier = Modifier.height(4.dp))
                CalculatePrimaryButton(
                    onClick = {
                        val marginVal = if (safetyMargin.isBlank()) 0.0 else NumberParser.parseDoubleOrNull(safetyMargin)
                        val res = ConstructionCalculator.calculateConcrete(
                            length = NumberParser.parseDoubleOrNull(length),
                            width = NumberParser.parseDoubleOrNull(width),
                            thicknessSmallUnit = NumberParser.parseDoubleOrNull(thickness),
                            safetyMarginPercent = marginVal,
                            unitSystem = unitSystem,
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
                    testTag = "concrete_calculate_button"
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
                                toolType = ToolType.CONCRETE,
                                defaultTitle = "${strings.concreteHeaderTitle} (${length}×${width} $lenUnit)",
                                inputSummary = "${length}×${width} $lenUnit × $thickness $thickUnit | +${safetyMargin.ifBlank { "0" }}%",
                                resultSummary = "${NumberFormatter.formatDecimal(data.totalVolume, true)} $volUnit (${data.estimatedCementBags} bags)$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    },
                    onTransferToEstimate = onRequestTransfer?.let { transfer ->
                        {
                            transfer(
                                PendingTransferCalculation(
                                    toolType = ToolType.CONCRETE,
                                    suggestedCategory = CostCategoryType.STRUCTURAL_FRAMEWORK,
                                    defaultItemName = strings.concreteHeaderTitle,
                                    quantity = data.totalVolume,
                                    unit = IranMeasurementUnit.CUBIC_METER,
                                    materialUnitPrice = NumberParser.parseOptionalDouble(unitPrice)?.takeIf { !it.isNaN() } ?: 0.0,
                                    wastePercent = 0.0,
                                    notes = "${length}×${width} $lenUnit × $thickness $thickUnit (${data.estimatedCementBags} bags)"
                                )
                            )
                        }
                    }
                ) {
                    ResultMetricRow(
                        label = strings.netConcreteVolume,
                        value = "${NumberFormatter.formatDecimal(data.netVolume, true)} $volUnit"
                    )
                    ResultMetricRow(
                        label = strings.safetyMarginVolume,
                        value = "${NumberFormatter.formatDecimal(data.safetyMarginVolume, true)} $volUnit"
                    )
                    ResultMetricRow(
                        label = strings.estimatedCementBags,
                        value = "${NumberFormatter.formatInteger(data.estimatedCementBags)} ${strings.countUnit}"
                    )
                    GoldHighlightResultBanner(
                        label = strings.totalConcreteVolume,
                        value = "${NumberFormatter.formatDecimal(data.totalVolume, true)} $volUnit"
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

@Composable
fun FlooringCalculatorContent(
    unitSystem: MeasurementUnitSystem,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit,
    onRequestTransfer: ((PendingTransferCalculation) -> Unit)? = null
) {
    val strings = LocalStrings.current
    val lenUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.meterShort else strings.feetShort
    val areaUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.squareMeterShort else strings.squareFeetShort
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn

    var roomLength by rememberSaveable { mutableStateOf("5") }
    var roomWidth by rememberSaveable { mutableStateOf("4") }
    var packageCoverage by rememberSaveable {
        mutableStateOf(if (unitSystem == MeasurementUnitSystem.METRIC) "2.4" else "25")
    }
    var wastePercent by rememberSaveable { mutableStateOf("10") }
    var unitPrice by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<FlooringCalculationOutput?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("flooring_calculator_screen"),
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
                CalcNumberField(
                    label = strings.roomLength,
                    unitSuffix = lenUnit,
                    value = roomLength,
                    onValueChange = { roomLength = it; errors = errors - "roomLength" },
                    errorText = errors["roomLength"]?.toLocalizedMessage(strings),
                    testTag = "flooring_length_input"
                )
                CalcNumberField(
                    label = strings.roomWidth,
                    unitSuffix = lenUnit,
                    value = roomWidth,
                    onValueChange = { roomWidth = it; errors = errors - "roomWidth" },
                    errorText = errors["roomWidth"]?.toLocalizedMessage(strings),
                    testTag = "flooring_width_input"
                )
                CalcNumberField(
                    label = strings.packageCoverage,
                    unitSuffix = areaUnit,
                    value = packageCoverage,
                    onValueChange = { packageCoverage = it; errors = errors - "packageCoverage" },
                    errorText = errors["packageCoverage"]?.toLocalizedMessage(strings),
                    testTag = "flooring_coverage_input"
                )
                CalcNumberField(
                    label = strings.wastePercent,
                    value = wastePercent,
                    onValueChange = { wastePercent = it; errors = errors - "wastePercent" },
                    errorText = errors["wastePercent"]?.toLocalizedMessage(strings),
                    testTag = "flooring_waste_input"
                )
                CalcNumberField(
                    label = strings.unitPricePerPackage,
                    unitSuffix = currencySymbol,
                    value = unitPrice,
                    onValueChange = { unitPrice = it; errors = errors - "unitPrice" },
                    errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                    testTag = "flooring_unit_price_input"
                )

                Spacer(modifier = Modifier.height(4.dp))
                CalculatePrimaryButton(
                    onClick = {
                        val res = ConstructionCalculator.calculateFlooring(
                            roomLength = NumberParser.parseDoubleOrNull(roomLength),
                            roomWidth = NumberParser.parseDoubleOrNull(roomWidth),
                            packageCoverage = NumberParser.parseDoubleOrNull(packageCoverage),
                            wastePercent = NumberParser.parseDoubleOrNull(wastePercent),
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
                    testTag = "flooring_calculate_button"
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
                                toolType = ToolType.FLOORING,
                                defaultTitle = "${strings.flooringHeaderTitle} (${roomLength}×${roomWidth} $lenUnit)",
                                inputSummary = "${roomLength}×${roomWidth} $lenUnit | $packageCoverage $areaUnit/${strings.packageUnit} | +${wastePercent}%",
                                resultSummary = "${NumberFormatter.formatInteger(data.numberOfPackages)} ${strings.packageUnit} (${NumberFormatter.formatDecimal(data.totalPackageCoverage, true)} $areaUnit)$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    },
                    onTransferToEstimate = onRequestTransfer?.let { transfer ->
                        {
                            val pricePerPkg = NumberParser.parseOptionalDouble(unitPrice)?.takeIf { !it.isNaN() } ?: 0.0
                            val pkgCov = NumberParser.parseDoubleOrNull(packageCoverage) ?: 1.0
                            val areaQty = data.areaWithWaste
                            val totalMatCost = data.numberOfPackages * pricePerPkg
                            transfer(
                                PendingTransferCalculation(
                                    toolType = ToolType.FLOORING,
                                    suggestedCategory = CostCategoryType.INTERIOR_FINISHING,
                                    defaultItemName = "${strings.flooringHeaderTitle} (${roomLength}×${roomWidth} $lenUnit)",
                                    quantity = areaQty,
                                    unit = IranMeasurementUnit.SQ_METER,
                                    materialUnitPrice = if (areaQty > 0 && pricePerPkg > 0) totalMatCost / areaQty else 0.0,
                                    wastePercent = 0.0,
                                    notes = "${data.numberOfPackages} ${strings.packageUnit} ($pkgCov $areaUnit/${strings.packageUnit})"
                                )
                            )
                        }
                    }
                ) {
                    ResultMetricRow(
                        label = strings.requiredArea,
                        value = "${NumberFormatter.formatDecimal(data.requiredArea, true)} $areaUnit"
                    )
                    ResultMetricRow(
                        label = strings.areaWithWaste,
                        value = "${NumberFormatter.formatDecimal(data.areaWithWaste, true)} $areaUnit"
                    )
                    ResultMetricRow(
                        label = strings.totalPackageCoverage,
                        value = "${NumberFormatter.formatDecimal(data.totalPackageCoverage, true)} $areaUnit"
                    )
                    GoldHighlightResultBanner(
                        label = strings.numberOfPackages,
                        value = "${NumberFormatter.formatInteger(data.numberOfPackages)} ${strings.packageUnit}"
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
