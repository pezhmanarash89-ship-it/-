package com.example.ui.screens.calculators

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ToolType
import com.example.domain.calc.CalculationResult
import com.example.domain.calc.ConstructionCalculator
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.calc.TileCalculationOutput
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
import com.example.ui.components.ToolIllustration
import com.example.ui.components.toLocalizedMessage

@Composable
fun TileCalculatorContent(
    unitSystem: MeasurementUnitSystem,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit,
    onRequestTransfer: ((PendingTransferCalculation) -> Unit)? = null
) {
    val strings = LocalStrings.current
    val mainUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.meterShort else strings.feetShort
    val smallUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.centimeterShort else strings.inchShort
    val areaUnit = if (unitSystem == MeasurementUnitSystem.METRIC) strings.squareMeterShort else strings.squareFeetShort
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn

    var roomLength by rememberSaveable { mutableStateOf("5") }
    var roomWidth by rememberSaveable { mutableStateOf("4") }
    var tileLength by rememberSaveable { mutableStateOf("30") }
    var tileWidth by rememberSaveable { mutableStateOf("30") }
    var wastePercent by rememberSaveable { mutableStateOf("10") }
    var unitPrice by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<TileCalculationOutput?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("tile_calculator_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Architectural header banner matching Reference Screen 3
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_tile_banner),
                    contentDescription = strings.tileHeaderTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                ToolIllustration(
                    toolType = ToolType.TILE,
                    size = 46.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        // Inputs Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CalcNumberField(
                        label = strings.roomLength,
                        unitSuffix = mainUnit,
                        value = roomLength,
                        onValueChange = { roomLength = it; errors = errors - "roomLength" },
                        errorText = errors["roomLength"]?.toLocalizedMessage(strings),
                        testTag = "tile_room_length_input"
                    )
                    CalcNumberField(
                        label = strings.roomWidth,
                        unitSuffix = mainUnit,
                        value = roomWidth,
                        onValueChange = { roomWidth = it; errors = errors - "roomWidth" },
                        errorText = errors["roomWidth"]?.toLocalizedMessage(strings),
                        testTag = "tile_room_width_input"
                    )

                    Text(
                        text = "${strings.tileDimensionsLabel} ($smallUnit)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalcNumberField(
                            label = strings.tileLength,
                            value = tileLength,
                            onValueChange = { tileLength = it; errors = errors - "tileLength" },
                            errorText = errors["tileLength"]?.toLocalizedMessage(strings),
                            modifier = Modifier.weight(1f),
                            testTag = "tile_length_input"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "×",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CalcNumberField(
                            label = strings.tileWidth,
                            value = tileWidth,
                            onValueChange = { tileWidth = it; errors = errors - "tileWidth" },
                            errorText = errors["tileWidth"]?.toLocalizedMessage(strings),
                            modifier = Modifier.weight(1f),
                            testTag = "tile_width_input"
                        )
                    }

                    CalcNumberField(
                        label = strings.wastePercent,
                        value = wastePercent,
                        onValueChange = { wastePercent = it; errors = errors - "wastePercent" },
                        errorText = errors["wastePercent"]?.toLocalizedMessage(strings),
                        testTag = "tile_waste_input"
                    )

                    CalcNumberField(
                        label = strings.unitPricePerTile,
                        unitSuffix = currencySymbol,
                        value = unitPrice,
                        onValueChange = { unitPrice = it; errors = errors - "unitPrice" },
                        errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                        testTag = "tile_unit_price_input"
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    CalculatePrimaryButton(
                        onClick = {
                            val res = ConstructionCalculator.calculateTile(
                                roomLength = NumberParser.parseDoubleOrNull(roomLength),
                                roomWidth = NumberParser.parseDoubleOrNull(roomWidth),
                                tileLength = NumberParser.parseDoubleOrNull(tileLength),
                                tileWidth = NumberParser.parseDoubleOrNull(tileWidth),
                                wastePercent = NumberParser.parseDoubleOrNull(wastePercent),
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
                        testTag = "tile_calculate_button"
                    )
                }
            }
        // Results Section
        AnimatedVisibility(visible = output != null) {
            output?.let { data ->
                ResultsCardContainer(
                    onSaveToProject = {
                        val costSuffix = data.estimatedCost?.let {
                            " | ${NumberFormatter.formatCurrency(it)} $currencySymbol"
                        }.orEmpty()
                        onRequestSave(
                            PendingSaveCalculation(
                                toolType = ToolType.TILE,
                                defaultTitle = "${strings.tileHeaderTitle} (${roomLength}×${roomWidth} $mainUnit)",
                                inputSummary = "${roomLength}×${roomWidth} $mainUnit | ${tileLength}×${tileWidth} $smallUnit | +${wastePercent}%",
                                resultSummary = "${NumberFormatter.formatInteger(data.finalPurchaseQuantity)} ${strings.countUnit} (${NumberFormatter.formatDecimal(data.totalFloorArea, true)} $areaUnit)$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    },
                    onTransferToEstimate = onRequestTransfer?.let { transfer ->
                        {
                            transfer(
                                PendingTransferCalculation(
                                    toolType = ToolType.TILE,
                                    suggestedCategory = CostCategoryType.INTERIOR_FINISHING,
                                    defaultItemName = "${strings.tileHeaderTitle} (${roomLength}×${roomWidth} $mainUnit)",
                                    quantity = data.finalPurchaseQuantity.toDouble(),
                                    unit = IranMeasurementUnit.PIECE,
                                    materialUnitPrice = NumberParser.parseOptionalDouble(unitPrice)?.takeIf { !it.isNaN() } ?: 0.0,
                                    wastePercent = 0.0, // finalPurchaseQuantity already includes waste
                                    notes = "${roomLength}×${roomWidth} $mainUnit | ${tileLength}×${tileWidth} $smallUnit"
                                )
                            )
                        }
                    }
                ) {
                    ResultMetricRow(
                        label = strings.totalFloorArea,
                        value = "${NumberFormatter.formatDecimal(data.totalFloorArea, true)} $areaUnit"
                    )
                    ResultMetricRow(
                        label = strings.netTileCount,
                        value = "${NumberFormatter.formatInteger(data.netTilesCount)} ${strings.countUnit}"
                    )
                    ResultMetricRow(
                        label = strings.extraWasteTiles,
                        value = "${NumberFormatter.formatInteger(data.extraWasteTiles)} ${strings.countUnit}"
                    )
                    GoldHighlightResultBanner(
                        label = strings.finalPurchaseQty,
                        value = "${NumberFormatter.formatInteger(data.finalPurchaseQuantity)} ${strings.countUnit}"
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
