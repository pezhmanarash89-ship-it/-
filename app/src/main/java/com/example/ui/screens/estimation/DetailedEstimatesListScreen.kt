package com.example.ui.screens.estimation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CostEstimateFull
import com.example.data.local.PriceProfileWithItems
import com.example.domain.calc.NumberFormatter
import com.example.domain.calc.NumberParser
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.StructuralSystem
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.CreateEstimateOutcome
import com.example.ui.components.CalcNumberField
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ProvinceCityPicker
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft
import kotlinx.coroutines.launch

@Composable
fun DetailedEstimatesListScreen(
    estimates: List<CostEstimateFull>,
    priceProfiles: List<PriceProfileWithItems>,
    entitlement: EntitlementState,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenEstimateEditor: (Long) -> Unit,
    onOpenEstimateReport: (Long) -> Unit,
    onCreateDetailedEstimate: suspend (
        title: String,
        province: String,
        city: String,
        totalBuiltArea: Double,
        structuralSystem: StructuralSystem,
        quality: ConstructionQuality,
        contingencyPercent: Double,
        priceProfile: PriceProfileWithItems?,
        populateStarterTemplate: Boolean
    ) -> CreateEstimateOutcome,
    onDeleteEstimate: (Long) -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val detailedList = remember(estimates) {
        estimates.filter { it.estimate.mode == "DETAILED" }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var deleteConfirmId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (entitlement.canCreateDetailedEstimate(detailedList.size)) {
                        showCreateDialog = true
                    } else {
                        showLimitDialog = true
                    }
                },
                containerColor = WarmGold,
                contentColor = CharcoalText,
                modifier = Modifier.testTag("create_detailed_estimate_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.est.newDetailedEstimate)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .testTag("detailed_estimates_list_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = strings.est.detailedEstimatesTitle,
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!entitlement.isPro) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmGoldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.freePlanBadge}: ${detailedList.size} / ${entitlement.maxFreeDetailedEstimates}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalText
                                )
                                Text(
                                    text = strings.proTierTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (detailedList.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ListAlt,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = strings.est.noDetailedEstimatesTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.est.noDetailedEstimatesDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(detailedList, key = { it.estimate.id }) { estFull ->
                        val est = estFull.estimate
                        val structTitle = StructuralSystem.fromId(est.structuralSystemId).let {
                            if (language == AppLanguage.PERSIAN) it.titleFa else it.titleEn
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenEstimateEditor(est.id) }
                                .testTag("detailed_estimate_card_${est.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = est.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${est.city} • $structTitle • ${NumberFormatter.formatDecimal(est.totalBuiltArea)} ${strings.squareMeterShort}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onOpenEstimateReport(est.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Assessment,
                                            contentDescription = strings.est.viewReport,
                                            tint = ForestGreen
                                        )
                                    }
                                    IconButton(onClick = { deleteConfirmId = est.id }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${strings.est.jalaliDatePrefix} ${formatJalaliTimestamp(est.updatedAtMillis, language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatMoneyFromToman(est.cachedTotalToman, currency, language),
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

    if (showCreateDialog) {
        CreateDetailedEstimateDialog(
            priceProfiles = priceProfiles,
            language = language,
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, prov, city, area, struct, quality, cont, profile, populate ->
                showCreateDialog = false
                scope.launch {
                    val res = onCreateDetailedEstimate(
                        title, prov, city, area, struct, quality, cont, profile, populate
                    )
                    when (res) {
                        is CreateEstimateOutcome.Created -> onOpenEstimateEditor(res.estimateId)
                        is CreateEstimateOutcome.FreeTierLimitReached -> showLimitDialog = true
                        is CreateEstimateOutcome.EmptyTitle -> Unit
                    }
                }
            }
        )
    }

    deleteConfirmId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteConfirmId = null },
            title = { Text(strings.delete) },
            text = { Text(strings.deleteProjectConfirm) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEstimate(id)
                        deleteConfirmId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.delete, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmId = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showLimitDialog) {
        ProUpgradeInfoDialog(
            title = strings.est.detailedLimitReachedTitle,
            description = strings.est.detailedLimitReachedDesc,
            onDismiss = { showLimitDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateDetailedEstimateDialog(
    priceProfiles: List<PriceProfileWithItems>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        province: String,
        city: String,
        totalBuiltArea: Double,
        structuralSystem: StructuralSystem,
        quality: ConstructionQuality,
        contingencyPercent: Double,
        priceProfile: PriceProfileWithItems?,
        populateStarterTemplate: Boolean
    ) -> Unit
) {
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("تهران") }
    var city by remember { mutableStateOf("تهران") }
    var areaText by remember { mutableStateOf("500") }
    var contingencyText by remember { mutableStateOf("10") }
    var structuralSystem by remember { mutableStateOf(StructuralSystem.REINFORCED_CONCRETE) }
    var quality by remember { mutableStateOf(ConstructionQuality.STANDARD) }
    var selectedProfileId by remember { mutableStateOf<Long?>(null) }
    var populateTemplate by remember { mutableStateOf(true) }
    var profileExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.est.newDetailedEstimate,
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
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(strings.est.estimateTitleLabel) },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("detailed_title_input")
                )

                ProvinceCityPicker(
                    selectedProvinceFa = province,
                    selectedCityFa = city,
                    language = language,
                    onProvinceCitySelected = { p, c -> province = p; city = c }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcNumberField(
                        label = strings.est.totalBuiltAreaLabel,
                        value = areaText,
                        onValueChange = { areaText = it },
                        modifier = Modifier.weight(1f)
                    )
                    CalcNumberField(
                        label = strings.est.contingencyPercentLabel,
                        value = contingencyText,
                        onValueChange = { contingencyText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = strings.est.structuralSystemLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

                ExposedDropdownMenuBox(
                    expanded = profileExpanded,
                    onExpandedChange = { profileExpanded = !profileExpanded }
                ) {
                    val currentProfile = priceProfiles.firstOrNull { it.profile.id == selectedProfileId }
                    OutlinedTextField(
                        value = currentProfile?.profile?.name ?: strings.est.noProfileSelectedIllustrative,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.est.selectPriceProfileLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profileExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = profileExpanded,
                        onDismissRequest = { profileExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.est.noProfileSelectedIllustrative) },
                            onClick = { selectedProfileId = null; profileExpanded = false }
                        )
                        priceProfiles.forEach { prof ->
                            DropdownMenuItem(
                                text = { Text(prof.profile.name) },
                                onClick = { selectedProfileId = prof.profile.id; profileExpanded = false }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = populateTemplate,
                        onCheckedChange = { populateTemplate = it }
                    )
                    Text(
                        text = strings.est.populateStarterTemplateLabel,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorMsg = strings.errProjectNameEmpty
                    } else {
                        val area = NumberParser.parseDoubleOrNull(areaText) ?: 0.0
                        val cont = (NumberParser.parseDoubleOrNull(contingencyText) ?: 10.0).coerceIn(0.0, 100.0)
                        val prof = priceProfiles.firstOrNull { it.profile.id == selectedProfileId }
                        onConfirm(title.trim(), province, city, area, structuralSystem, quality, cont, prof, populateTemplate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("confirm_create_detailed_button")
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
