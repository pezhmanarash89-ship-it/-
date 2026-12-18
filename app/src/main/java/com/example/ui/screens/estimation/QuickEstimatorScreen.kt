package com.example.ui.screens.estimation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PriceProfileWithItems
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.calc.ValidationErrorCode
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostEstimationEngine
import com.example.domain.estimation.CurrencyConverter
import com.example.domain.estimation.PersianCalendarUtils
import com.example.domain.estimation.ProjectCondition
import com.example.domain.estimation.QuickEstimateInput
import com.example.domain.estimation.QuickEstimateOutput
import com.example.domain.estimation.QuickEstimateResult
import com.example.domain.estimation.QuickProjectType
import com.example.domain.estimation.StructuralSystem
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.CreateEstimateOutcome
import com.example.ui.components.CalcNumberField
import com.example.ui.components.CalculatePrimaryButton
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.IllustrativeWarningBanner
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ProvinceCityPicker
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.components.toLocalizedMessage
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuickEstimatorScreen(
    priceProfiles: List<PriceProfileWithItems>,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onSaveQuickEstimate: suspend (
        title: String,
        input: QuickEstimateInput,
        output: QuickEstimateOutput,
        profile: PriceProfileWithItems?
    ) -> Long,
    onConvertToDetailedEstimate: suspend (
        title: String,
        province: String,
        city: String,
        totalBuiltArea: Double,
        structuralSystem: StructuralSystem,
        quality: ConstructionQuality,
        contingencyPercent: Double,
        priceProfile: PriceProfileWithItems?
    ) -> CreateEstimateOutcome,
    onOpenDetailedEstimateEditor: (Long) -> Unit
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val defaultJalali = remember {
        PersianCalendarUtils.fromMillis(System.currentTimeMillis())
            .formatNumeric(usePersianDigits = language == AppLanguage.PERSIAN)
    }

    var estimateTitle by rememberSaveable { mutableStateOf(strings.est.defaultQuickEstimateTitle) }
    var projectType by rememberSaveable { mutableStateOf(QuickProjectType.APARTMENT) }
    var selectedProvince by rememberSaveable { mutableStateOf("تهران") }
    var selectedCity by rememberSaveable { mutableStateOf("تهران") }
    var landAreaText by rememberSaveable { mutableStateOf("300") }
    var builtUpPerFloorText by rememberSaveable { mutableStateOf("180") }
    var aboveGroundFloorsText by rememberSaveable { mutableStateOf("4") }
    var basementFloorsText by rememberSaveable { mutableStateOf("1") }
    var structuralSystem by rememberSaveable { mutableStateOf(StructuralSystem.REINFORCED_CONCRETE) }
    var quality by rememberSaveable { mutableStateOf(ConstructionQuality.STANDARD) }
    var condition by rememberSaveable { mutableStateOf(ProjectCondition.NEW_CONSTRUCTION) }
    var startDateText by rememberSaveable { mutableStateOf(defaultJalali) }
    var selectedProfileId by rememberSaveable { mutableStateOf<Long?>(null) }
    var customBaseCostText by rememberSaveable { mutableStateOf("") }
    var contingencyText by rememberSaveable { mutableStateOf("10") }

    var profileMenuExpanded by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf<Map<String, ValidationErrorCode>>(emptyMap()) }
    var output by remember { mutableStateOf<QuickEstimateOutput?>(null) }
    var lastInput by remember { mutableStateOf<QuickEstimateInput?>(null) }
    var showProLimitDialog by remember { mutableStateOf(false) }

    val selectedProfile = remember(priceProfiles, selectedProfileId) {
        priceProfiles.firstOrNull { it.profile.id == selectedProfileId }
    }

    val runCalculation = {
        val input = QuickEstimateInput(
            projectType = projectType,
            province = selectedProvince,
            city = selectedCity,
            landArea = NumberParser.parseDoubleOrNull(landAreaText),
            builtUpPerFloor = NumberParser.parseDoubleOrNull(builtUpPerFloorText),
            aboveGroundFloors = NumberParser.parseIntOrNull(aboveGroundFloorsText),
            basementFloors = NumberParser.parseIntOrNull(basementFloorsText),
            structuralSystem = structuralSystem,
            quality = quality,
            condition = condition,
            startDateText = startDateText,
            customBaseCostPerSqmToman = NumberParser.parseOptionalDouble(customBaseCostText),
            profileBaseCostPerSqmToman = selectedProfile?.profile?.baseCostPerSqmToman,
            profileName = selectedProfile?.profile?.name,
            profileUpdatedAtMillis = selectedProfile?.profile?.updatedAtMillis,
            isSampleProfile = selectedProfile?.profile?.isSampleProfile ?: false,
            contingencyPercent = NumberParser.parseOptionalDouble(contingencyText)
        )
        when (val res = CostEstimationEngine.calculateQuickEstimate(input)) {
            is QuickEstimateResult.Success -> {
                errors = emptyMap()
                lastInput = input
                output = res.data
            }
            is QuickEstimateResult.Error -> {
                errors = res.fieldErrors
                output = null
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = strings.est.quickWizardTitle,
                onBackClick = onBack
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .animateContentSize()
                    .testTag("quick_estimator_screen"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step 1: Project Identity & Location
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
                            value = estimateTitle,
                            onValueChange = { estimateTitle = it },
                            label = { Text(strings.est.estimateTitleLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_title_input")
                        )

                        Text(
                            text = strings.est.projectTypeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickProjectType.entries.forEach { type ->
                                FilterChip(
                                    selected = projectType == type,
                                    onClick = { projectType = type },
                                    label = {
                                        Text(if (language == AppLanguage.PERSIAN) type.titleFa else type.titleEn)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        ProvinceCityPicker(
                            selectedProvinceFa = selectedProvince,
                            selectedCityFa = selectedCity,
                            language = language,
                            onProvinceCitySelected = { prov, city ->
                                selectedProvince = prov
                                selectedCity = city
                            }
                        )

                        OutlinedTextField(
                            value = startDateText,
                            onValueChange = { startDateText = it },
                            label = { Text(strings.est.startDateLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Step 2: Areas & Floors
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
                                label = strings.est.landAreaLabel,
                                unitSuffix = strings.squareMeterShort,
                                value = landAreaText,
                                onValueChange = { landAreaText = it; errors = errors - "landArea" },
                                errorText = errors["landArea"]?.toLocalizedMessage(strings),
                                modifier = Modifier.weight(1f),
                                testTag = "quick_land_area_input"
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            CalcNumberField(
                                label = strings.est.builtUpPerFloorLabel,
                                unitSuffix = strings.squareMeterShort,
                                value = builtUpPerFloorText,
                                onValueChange = { builtUpPerFloorText = it; errors = errors - "builtUpPerFloor" },
                                errorText = errors["builtUpPerFloor"]?.toLocalizedMessage(strings),
                                modifier = Modifier.weight(1f),
                                testTag = "quick_built_area_input"
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            CalcNumberField(
                                label = strings.est.aboveGroundFloorsLabel,
                                value = aboveGroundFloorsText,
                                onValueChange = { aboveGroundFloorsText = it; errors = errors - "aboveGroundFloors" },
                                errorText = errors["aboveGroundFloors"]?.toLocalizedMessage(strings),
                                modifier = Modifier.weight(1f),
                                testTag = "quick_above_floors_input"
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            CalcNumberField(
                                label = strings.est.basementFloorsLabel,
                                value = basementFloorsText,
                                onValueChange = { basementFloorsText = it; errors = errors - "basementFloors" },
                                errorText = errors["basementFloors"]?.toLocalizedMessage(strings),
                                modifier = Modifier.weight(1f),
                                testTag = "quick_basement_floors_input"
                            )
                        }
                    }
                }

                // Step 3: Structure, Quality, Condition & Price Profile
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
                            text = strings.est.structuralSystemLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StructuralSystem.entries.forEach { sys ->
                                FilterChip(
                                    selected = structuralSystem == sys,
                                    onClick = { structuralSystem = sys },
                                    label = { Text(if (language == AppLanguage.PERSIAN) sys.titleFa else sys.titleEn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text(
                            text = strings.est.constructionQualityLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ConstructionQuality.entries.forEach { q ->
                                FilterChip(
                                    selected = quality == q,
                                    onClick = { quality = q },
                                    label = { Text(if (language == AppLanguage.PERSIAN) q.titleFa else q.titleEn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text(
                            text = strings.est.projectConditionLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProjectCondition.entries.forEach { cond ->
                                FilterChip(
                                    selected = condition == cond,
                                    onClick = {
                                        condition = cond
                                        contingencyText = cond.defaultContingencyPercent.toInt().toString()
                                    },
                                    label = { Text(if (language == AppLanguage.PERSIAN) cond.titleFa else cond.titleEn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = profileMenuExpanded,
                            onExpandedChange = { profileMenuExpanded = !profileMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedProfile?.profile?.name ?: strings.est.noProfileSelectedIllustrative,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strings.est.selectPriceProfileLabel) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profileMenuExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = profileMenuExpanded,
                                onDismissRequest = { profileMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.est.noProfileSelectedIllustrative) },
                                    onClick = {
                                        selectedProfileId = null
                                        profileMenuExpanded = false
                                    }
                                )
                                priceProfiles.forEach { prof ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${prof.profile.name} (${formatMoneyFromToman(prof.profile.baseCostPerSqmToman, AppCurrency.IRT, language)})",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        onClick = {
                                            selectedProfileId = prof.profile.id
                                            if (prof.profile.baseCostPerSqmToman > 0.0) {
                                                customBaseCostText = prof.profile.baseCostPerSqmToman.toLong().toString()
                                            }
                                            profileMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        CalcNumberField(
                            label = strings.est.editableUnitCostSqmLabel,
                            unitSuffix = strings.est.tomanUnit,
                            value = customBaseCostText,
                            onValueChange = { customBaseCostText = it; errors = errors - "customUnitCost" },
                            errorText = errors["customUnitCost"]?.toLocalizedMessage(strings),
                            testTag = "quick_custom_unit_cost_input"
                        )

                        CalcNumberField(
                            label = strings.est.contingencyPercentLabel,
                            unitSuffix = strings.percentSymbol,
                            value = contingencyText,
                            onValueChange = { contingencyText = it; errors = errors - "contingency" },
                            errorText = errors["contingency"]?.toLocalizedMessage(strings),
                            testTag = "quick_contingency_input"
                        )

                        CalculatePrimaryButton(
                            onClick = runCalculation,
                            testTag = "quick_calculate_button"
                        )
                    }
                }

                // Results Section
                AnimatedVisibility(visible = output != null) {
                    output?.let { data ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (data.isIllustrativeEstimate) {
                                IllustrativeWarningBanner(
                                    title = strings.est.illustrativeWarningTitle,
                                    body = strings.est.illustrativeWarningBody
                                )
                            }

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quick_results_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = strings.resultsTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    data.priceProfileUpdatedAtMillis?.let { ts ->
                                        Text(
                                            text = "${strings.est.priceProfileUpdatedAt} ${formatJalaliTimestamp(ts, language)} (${data.priceProfileName.orEmpty()})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                                    ResultMetricRow(
                                        label = strings.est.totalConstructionAreaLabel,
                                        value = "${NumberFormatter.formatDecimal(data.totalConstructionArea)} ${strings.squareMeterShort}"
                                    )
                                    ResultMetricRow(
                                        label = strings.est.estimatedCostPerSqmLabel,
                                        value = "${formatMoneyFromToman(data.costPerSqmToman, currency, language)} / ${strings.squareMeterShort}"
                                    )
                                    ResultMetricRow(
                                        label = strings.est.baseCostLabel,
                                        value = formatMoneyFromToman(data.baseConstructionCostToman, currency, language)
                                    )
                                    ResultMetricRow(
                                        label = "${strings.est.contingencyAllowanceLabel} (${NumberFormatter.formatDecimal(data.contingencyPercent)}%)",
                                        value = formatMoneyFromToman(data.contingencyAmountToman, currency, language)
                                    )

                                    GoldHighlightResultBanner(
                                        label = strings.est.totalQuickCostLabel,
                                        value = formatMoneyFromToman(data.totalEstimatedCostToman, currency, language)
                                    )

                                    if (currency == AppCurrency.IRT) {
                                        Text(
                                            text = "${strings.est.equivalentInRial} ${NumberFormatter.formatCurrency(CurrencyConverter.tomanToRial(data.totalEstimatedCostToman))} ${strings.est.rialUnit}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Scenarios Card
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = strings.est.costScenariosTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    ResultMetricRow(
                                        label = strings.est.lowScenarioLabel,
                                        value = formatMoneyFromToman(data.lowScenarioToman, currency, language)
                                    )
                                    ResultMetricRow(
                                        label = strings.est.mediumScenarioLabel,
                                        value = formatMoneyFromToman(data.mediumScenarioToman, currency, language)
                                    )
                                    ResultMetricRow(
                                        label = strings.est.highScenarioLabel,
                                        value = formatMoneyFromToman(data.highScenarioToman, currency, language)
                                    )
                                }
                            }

                            // Stage Breakdown
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = strings.est.stageBreakdownTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    data.stageBreakdowns.forEach { stage ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${if (language == AppLanguage.PERSIAN) stage.titleFa else stage.titleEn} (${stage.percent.toInt()}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = formatMoneyFromToman(stage.amountToman, currency, language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreen
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (stage.percent / 100.0).toFloat() },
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

                            // 4-Tier Quality Comparison
                            Card(
                                shape = RoundedCornerShape(20.dp),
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
                                    data.qualityComparisons.forEach { row ->
                                        val isSelected = row.quality == quality
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) WarmGoldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                                                        text = if (language == AppLanguage.PERSIAN) row.quality.titleFa else row.quality.titleEn,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${formatMoneyFromToman(row.costPerSqmToman, currency, language)} / ${strings.squareMeterShort}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = formatMoneyFromToman(row.totalCostToman, currency, language),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreen
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Assumptions & Limitations
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.est.assumptionsTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    strings.est.assumptionsList.forEach { note ->
                                        Text(
                                            text = "• $note",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Save & Convert Actions
                            Button(
                                onClick = {
                                    val inp = lastInput ?: return@Button
                                    scope.launch {
                                        onSaveQuickEstimate(
                                            estimateTitle.ifBlank { strings.est.defaultQuickEstimateTitle },
                                            inp,
                                            data,
                                            selectedProfile
                                        )
                                        snackbarHostState.showSnackbar(strings.est.savedQuickEstimateMsg)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("save_quick_estimate_button")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.est.saveQuickEstimate, color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val outcome = onConvertToDetailedEstimate(
                                            estimateTitle.ifBlank { strings.est.defaultQuickEstimateTitle },
                                            selectedProvince,
                                            selectedCity,
                                            data.totalConstructionArea,
                                            structuralSystem,
                                            quality,
                                            data.contingencyPercent,
                                            selectedProfile
                                        )
                                        when (outcome) {
                                            is CreateEstimateOutcome.Created -> onOpenDetailedEstimateEditor(outcome.estimateId)
                                            is CreateEstimateOutcome.FreeTierLimitReached -> showProLimitDialog = true
                                            is CreateEstimateOutcome.EmptyTitle -> Unit
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, ForestGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("convert_to_detailed_button")
                            ) {
                                Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.est.convertToDetailedEstimate, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProLimitDialog) {
        ProUpgradeInfoDialog(
            title = strings.est.detailedLimitReachedTitle,
            description = strings.est.detailedLimitReachedDesc,
            onDismiss = { showProLimitDialog = false }
        )
    }
}
