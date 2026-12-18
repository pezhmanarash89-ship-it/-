package com.example.ui.screens.estimation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.PriceItemEntity
import com.example.data.local.PriceProfileEntity
import com.example.data.local.PriceProfileWithItems
import com.example.domain.calc.NumberParser
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.CostItemCatalog
import com.example.domain.estimation.IranMeasurementUnit
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CalcNumberField
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.SampleProfileBadge
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold

@Composable
fun PriceProfileDetailScreen(
    profileWithItems: PriceProfileWithItems?,
    history: List<PriceHistoryEntity>,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onUpdateProfile: (PriceProfileEntity) -> Unit,
    onAddPriceItem: (
        profileId: Long,
        category: CostCategoryType,
        itemName: String,
        unit: IranMeasurementUnit,
        materialPrice: Double,
        laborPrice: Double,
        equipmentPrice: Double,
        notes: String
    ) -> Unit,
    onUpdatePriceItem: (PriceItemEntity) -> Unit,
    onDeletePriceItem: (Long) -> Unit
) {
    val strings = LocalStrings.current
    if (profileWithItems == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            SakhtYarTopBar(title = strings.est.priceProfilesTitle, onBackClick = onBack)
        }
        return
    }

    val p = profileWithItems.profile
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddOrEditItem by remember { mutableStateOf<PriceItemEntity?>(null) }
    var showNewItemDialog by remember { mutableStateOf(false) }
    var showEditHeaderDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showNewItemDialog = true },
                    containerColor = WarmGold,
                    contentColor = CharcoalText,
                    modifier = Modifier.testTag("add_price_item_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = strings.est.addPriceItem)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .testTag("price_profile_detail_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = p.name,
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = { showEditHeaderDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = strings.edit, tint = Color.White)
                    }
                }
            )

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${strings.est.priceProfilesTitle} (${profileWithItems.items.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.est.priceHistoryTitle} (${history.size})") }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (p.isSampleProfile) {
                                    SampleProfileBadge(text = strings.est.sampleProfileWarningBadge)
                                }
                                if (p.description.isNotBlank()) {
                                    Text(
                                        text = p.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${p.province} - ${p.city}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = "${strings.est.priceProfileUpdatedAt} ${formatJalaliTimestamp(p.updatedAtMillis, language)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ForestGreen
                                    )
                                }
                                Text(
                                    text = "${strings.est.profileBaseSqmPriceLabel}: ${formatMoneyFromToman(p.baseCostPerSqmToman, currency, language)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }

                    items(profileWithItems.items, key = { it.id }) { item ->
                        val cat = CostCategoryType.fromId(item.categoryId)
                        val unit = IranMeasurementUnit.fromId(item.unitId)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.itemName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${if (language == AppLanguage.PERSIAN) cat.titleFa else cat.titleEn} • ${if (language == AppLanguage.PERSIAN) unit.titleFa else unit.titleEn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${strings.materialSubtotal}: ${formatMoneyFromToman(item.materialUnitPrice, currency, language)} | ${strings.laborSubtotal}: ${formatMoneyFromToman(item.laborUnitPrice, currency, language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen
                                    )
                                }
                                IconButton(onClick = { showAddOrEditItem = item }) {
                                    Icon(Icons.Default.Edit, contentDescription = strings.edit)
                                }
                                IconButton(onClick = { onDeletePriceItem(item.id) }) {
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
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (history.isEmpty()) {
                        item {
                            Text(
                                text = strings.est.noPriceHistoryYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(history, key = { it.id }) { h ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = ForestGreen)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = h.itemName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${strings.est.materialUnitPriceLabel}: ${formatMoneyFromToman(h.previousMaterialPrice, currency, language)} ← ${formatMoneyFromToman(h.newMaterialPrice, currency, language)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "${strings.est.laborUnitPriceLabel}: ${formatMoneyFromToman(h.previousLaborPrice, currency, language)} ← ${formatMoneyFromToman(h.newLaborPrice, currency, language)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = formatJalaliTimestamp(h.changedAtMillis, language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showNewItemDialog || showAddOrEditItem != null) {
        PriceItemEditorDialog(
            initialItem = showAddOrEditItem,
            language = language,
            onDismiss = {
                showNewItemDialog = false
                showAddOrEditItem = null
            },
            onSave = { cat, name, unit, mat, lab, eq, notes ->
                val editing = showAddOrEditItem
                if (editing == null) {
                    onAddPriceItem(p.id, cat, name, unit, mat, lab, eq, notes)
                } else {
                    onUpdatePriceItem(
                        editing.copy(
                            categoryId = cat.id,
                            itemName = name,
                            unitId = unit.id,
                            materialUnitPrice = mat,
                            laborUnitPrice = lab,
                            equipmentUnitPrice = eq,
                            notes = notes
                        )
                    )
                }
                showNewItemDialog = false
                showAddOrEditItem = null
            }
        )
    }

    if (showEditHeaderDialog) {
        var name by remember { mutableStateOf(p.name) }
        var desc by remember { mutableStateOf(p.description) }
        var baseSqm by remember { mutableStateOf(p.baseCostPerSqmToman.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { showEditHeaderDialog = false },
            title = { Text(strings.edit, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.est.profileNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(strings.est.profileDescLabel) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CalcNumberField(
                        label = strings.est.profileBaseSqmPriceLabel,
                        value = baseSqm,
                        onValueChange = { baseSqm = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(
                            p.copy(
                                name = name.trim().ifBlank { p.name },
                                description = desc.trim(),
                                baseCostPerSqmToman = (NumberParser.parseDoubleOrNull(baseSqm) ?: p.baseCostPerSqmToman).coerceAtLeast(0.0),
                                isSampleProfile = false
                            )
                        )
                        showEditHeaderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text(strings.save, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showEditHeaderDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PriceItemEditorDialog(
    initialItem: PriceItemEntity?,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        category: CostCategoryType,
        itemName: String,
        unit: IranMeasurementUnit,
        materialPrice: Double,
        laborPrice: Double,
        equipmentPrice: Double,
        notes: String
    ) -> Unit
) {
    val strings = LocalStrings.current
    var selectedCategory by remember {
        mutableStateOf(initialItem?.let { CostCategoryType.fromId(it.categoryId) } ?: CostCategoryType.INTERIOR_FINISHING)
    }
    var itemName by remember { mutableStateOf(initialItem?.itemName.orEmpty()) }
    var selectedUnit by remember {
        mutableStateOf(initialItem?.let { IranMeasurementUnit.fromId(it.unitId) } ?: IranMeasurementUnit.SQ_METER)
    }
    var matText by remember { mutableStateOf(initialItem?.materialUnitPrice?.toLong()?.toString() ?: "0") }
    var labText by remember { mutableStateOf(initialItem?.laborUnitPrice?.toLong()?.toString() ?: "0") }
    var eqText by remember { mutableStateOf(initialItem?.equipmentUnitPrice?.toLong()?.toString() ?: "0") }
    var notes by remember { mutableStateOf(initialItem?.notes.orEmpty()) }

    var catExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var tmplExpanded by remember { mutableStateOf(false) }

    val templates = remember(selectedCategory) { CostItemCatalog.itemsForCategory(selectedCategory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) strings.est.addPriceItem else strings.est.editPriceItem,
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
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded }
                ) {
                    OutlinedTextField(
                        value = if (language == AppLanguage.PERSIAN) selectedCategory.titleFa else selectedCategory.titleEn,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        CostCategoryType.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.order}. ${if (language == AppLanguage.PERSIAN) cat.titleFa else cat.titleEn}") },
                                onClick = { selectedCategory = cat; catExpanded = false }
                            )
                        }
                    }
                }

                if (templates.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = tmplExpanded,
                        onExpandedChange = { tmplExpanded = !tmplExpanded }
                    ) {
                        OutlinedTextField(
                            value = itemName.ifBlank { strings.est.selectCatalogTemplate },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tmplExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = tmplExpanded, onDismissRequest = { tmplExpanded = false }) {
                            templates.forEach { tmpl ->
                                DropdownMenuItem(
                                    text = { Text(if (language == AppLanguage.PERSIAN) tmpl.titleFa else tmpl.titleEn) },
                                    onClick = {
                                        itemName = if (language == AppLanguage.PERSIAN) tmpl.titleFa else tmpl.titleEn
                                        selectedUnit = tmpl.defaultUnit
                                        tmplExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text(strings.est.itemNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = !unitExpanded }
                ) {
                    OutlinedTextField(
                        value = if (language == AppLanguage.PERSIAN) selectedUnit.titleFa else selectedUnit.titleEn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.est.unitLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = unitExpanded, onDismissRequest = { unitExpanded = false }) {
                        IranMeasurementUnit.entries.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(if (language == AppLanguage.PERSIAN) u.titleFa else u.titleEn) },
                                onClick = { selectedUnit = u; unitExpanded = false }
                            )
                        }
                    }
                }

                CalcNumberField(label = strings.est.materialUnitPriceLabel, value = matText, onValueChange = { matText = it })
                CalcNumberField(label = strings.est.laborUnitPriceLabel, value = labText, onValueChange = { labText = it })
                CalcNumberField(label = strings.est.equipmentUnitPriceLabel, value = eqText, onValueChange = { eqText = it })
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.est.notesLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (itemName.isNotBlank()) {
                        onSave(
                            selectedCategory,
                            itemName.trim(),
                            selectedUnit,
                            (NumberParser.parseDoubleOrNull(matText) ?: 0.0).coerceAtLeast(0.0),
                            (NumberParser.parseDoubleOrNull(labText) ?: 0.0).coerceAtLeast(0.0),
                            (NumberParser.parseDoubleOrNull(eqText) ?: 0.0).coerceAtLeast(0.0),
                            notes.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text(strings.save, color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
