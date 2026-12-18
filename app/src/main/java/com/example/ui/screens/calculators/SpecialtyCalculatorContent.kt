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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ToolType
import com.example.domain.calc.CalculationResult
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.calc.SpecialtyCalculationOutput
import com.example.domain.calc.SpecialtyCalculators
import com.example.domain.calc.ValidationErrorCode
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.SpecialtyToolCatalog
import com.example.ui.components.CalcNumberField
import com.example.ui.components.CalculatePrimaryButton
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.ResultsCardContainer
import com.example.ui.components.SectionCostResultBanner
import com.example.ui.components.ToolIllustration
import com.example.ui.components.toLocalizedMessage
import kotlin.math.roundToInt

@Composable
fun SpecialtyCalculatorContent(
    toolType: ToolType,
    currency: AppCurrency,
    language: AppLanguage,
    onRequestSave: (PendingSaveCalculation) -> Unit,
    onRequestTransfer: ((PendingTransferCalculation) -> Unit)? = null
) {
    val strings = LocalStrings.current
    val spec = remember(toolType) { SpecialtyToolCatalog.getSpec(toolType) } ?: return
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn

    val fieldValues = remember(toolType) {
        mutableStateMapOf<String, String>().apply {
            spec.fields.forEach { put(it.key, it.defaultValue) }
        }
    }
    var unitPrice by remember(toolType) { mutableStateOf("") }
    var errors by remember(toolType) { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember(toolType) { mutableStateOf<SpecialtyCalculationOutput?>(null) }

    val toolTitle = if (language == AppLanguage.PERSIAN) spec.titleFa else spec.titleEn
    val toolDesc = if (language == AppLanguage.PERSIAN) spec.descFa else spec.descEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
            .testTag("specialty_calculator_${toolType.id}"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Summary Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolIllustration(toolType = toolType, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toolTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = toolDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                spec.fields.forEach { field ->
                    val label = if (language == AppLanguage.PERSIAN) field.labelFa else field.labelEn
                    val suffix = when {
                        field.isCurrencyUnit -> currencySymbol
                        language == AppLanguage.PERSIAN -> field.unitFa.ifBlank { null }
                        else -> field.unitEn.ifBlank { null }
                    }
                    CalcNumberField(
                        label = label,
                        unitSuffix = suffix,
                        value = fieldValues[field.key].orEmpty(),
                        onValueChange = { newValue ->
                            fieldValues[field.key] = newValue
                            errors = errors - field.key
                        },
                        errorText = errors[field.key]?.toLocalizedMessage(strings),
                        testTag = "${toolType.id}_input_${field.key}"
                    )
                }

                val priceLabel = if (language == AppLanguage.PERSIAN) spec.unitPriceLabelFa else spec.unitPriceLabelEn
                if (priceLabel != null) {
                    CalcNumberField(
                        label = priceLabel,
                        unitSuffix = currencySymbol,
                        value = unitPrice,
                        onValueChange = {
                            unitPrice = it
                            errors = errors - "unitPrice"
                        },
                        errorText = errors["unitPrice"]?.toLocalizedMessage(strings),
                        testTag = "${toolType.id}_unit_price_input"
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                CalculatePrimaryButton(
                    onClick = {
                        val parsedInputs = spec.fields.associate { field ->
                            field.key to NumberParser.parseDoubleOrNull(fieldValues[field.key].orEmpty())
                        }
                        val parsedPrice = if (priceLabel != null) {
                            NumberParser.parseOptionalDouble(unitPrice)
                        } else null

                        when (val res = SpecialtyCalculators.calculate(toolType, parsedInputs, parsedPrice)) {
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
                    testTag = "${toolType.id}_calculate_button"
                )
            }
        }

        // Results Card
        AnimatedVisibility(visible = output != null) {
            output?.let { data ->
                ResultsCardContainer(
                    onSaveToProject = {
                        val costSuffix = if (!data.highlightIsCurrency && data.estimatedCost != null) {
                            " | ${NumberFormatter.formatCurrency(data.estimatedCost)} $currencySymbol"
                        } else ""
                        onRequestSave(
                            PendingSaveCalculation(
                                toolType = toolType,
                                defaultTitle = toolTitle,
                                inputSummary = data.inputSummary,
                                resultSummary = "${data.resultSummary}$costSuffix",
                                estimatedCost = data.estimatedCost ?: 0.0
                            )
                        )
                    },
                    onTransferToEstimate = data.transferHint?.let { hint ->
                        onRequestTransfer?.let { transfer ->
                            {
                                transfer(
                                    PendingTransferCalculation(
                                        toolType = toolType,
                                        suggestedCategory = hint.category,
                                        defaultItemName = toolTitle,
                                        quantity = hint.quantity,
                                        unit = hint.unit,
                                        materialUnitPrice = hint.materialUnitPrice,
                                        wastePercent = hint.wastePercent,
                                        notes = "${data.inputSummary} -> ${data.resultSummary}"
                                    )
                                )
                            }
                        }
                    }
                ) {
                    data.metrics.forEach { metric ->
                        val mLabel = if (language == AppLanguage.PERSIAN) metric.labelFa else metric.labelEn
                        val mUnit = if (language == AppLanguage.PERSIAN) metric.unitFa else metric.unitEn
                        val formattedValue = when {
                            mUnit.isEmpty() -> "${NumberFormatter.formatCurrency(metric.value)} $currencySymbol"
                            metric.isInteger -> "${NumberFormatter.formatInteger(metric.value.roundToInt())} $mUnit"
                            else -> "${NumberFormatter.formatDecimal(metric.value, true)} $mUnit"
                        }
                        ResultMetricRow(label = mLabel, value = formattedValue)
                    }

                    val hLabel = if (language == AppLanguage.PERSIAN) data.highlightLabelFa else data.highlightLabelEn
                    val hUnit = if (language == AppLanguage.PERSIAN) data.highlightUnitFa else data.highlightUnitEn
                    val hValueFormatted = when {
                        data.highlightIsCurrency -> "${NumberFormatter.formatCurrency(data.highlightValue)} $currencySymbol"
                        data.highlightIsInteger -> "${NumberFormatter.formatInteger(data.highlightValue.roundToInt())} $hUnit"
                        else -> "${NumberFormatter.formatDecimal(data.highlightValue, true)} $hUnit"
                    }
                    GoldHighlightResultBanner(label = hLabel, value = hValueFormatted)

                    if (!data.highlightIsCurrency) {
                        data.estimatedCost?.let { cost ->
                            SectionCostResultBanner(
                                label = strings.estimatedSectionCost,
                                value = "${NumberFormatter.formatCurrency(cost)} $currencySymbol"
                            )
                        }
                    }

                    if (data.formulaNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${strings.formulaLabel}: ${data.formulaNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
