package com.example.ui.screens.estimation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PriceProfileWithItems
import com.example.domain.calc.NumberParser
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.CreateProfileOutcome
import com.example.ui.components.CalcNumberField
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ProvinceCityPicker
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.SampleProfileBadge
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PriceProfilesScreen(
    profiles: List<PriceProfileWithItems>,
    entitlement: EntitlementState,
    currency: AppCurrency,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenProfileDetail: (Long) -> Unit,
    onCreateProfile: suspend (
        name: String,
        desc: String,
        province: String,
        city: String,
        baseSqmCost: Double
    ) -> CreateProfileOutcome,
    onCreateSampleProfile: suspend () -> CreateProfileOutcome,
    onDuplicateProfile: suspend (Long, String) -> CreateProfileOutcome,
    onDeleteProfile: (Long) -> Unit,
    onExportJson: (PriceProfileWithItems) -> String,
    onImportJson: suspend (String) -> CreateProfileOutcome
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var deleteConfirmId by remember { mutableStateOf<Long?>(null) }
    var pendingExportProfile by remember { mutableStateOf<PriceProfileWithItems?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("Empty file")
                }.onSuccess { json ->
                    when (val outcome = onImportJson(json)) {
                        is CreateProfileOutcome.Created -> {
                            snackbarHostState.showSnackbar(strings.est.profileImportedMsg)
                            onOpenProfileDetail(outcome.profileId)
                        }
                        is CreateProfileOutcome.FreeTierLimitReached -> showLimitDialog = true
                        is CreateProfileOutcome.EmptyName -> Unit
                    }
                }.onFailure {
                    snackbarHostState.showSnackbar(strings.est.profileImportErrorMsg)
                }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val profile = pendingExportProfile
        if (uri != null && profile != null) {
            scope.launch {
                runCatching {
                    val json = onExportJson(profile)
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.est.profileExportedMsg)
                }
            }
        }
        pendingExportProfile = null
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (entitlement.canCreatePriceProfile(profiles.size)) {
                        showCreateDialog = true
                    } else {
                        showLimitDialog = true
                    }
                },
                containerColor = WarmGold,
                contentColor = CharcoalText,
                modifier = Modifier.testTag("create_price_profile_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.est.newPriceProfile)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .testTag("price_profiles_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SakhtYarTopBar(
                title = strings.est.priceProfilesTitle,
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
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
                                    text = "${strings.freePlanBadge}: ${profiles.size} / ${entitlement.maxFreePriceProfiles}",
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

                // Quick actions: Sample Demo Profile & Import JSON
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    when (val outcome = onCreateSampleProfile()) {
                                        is CreateProfileOutcome.Created -> onOpenProfileDetail(outcome.profileId)
                                        is CreateProfileOutcome.FreeTierLimitReached -> showLimitDialog = true
                                        is CreateProfileOutcome.EmptyName -> Unit
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("create_sample_profile_button")
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.est.createSampleProfileButton)
                        }

                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("import_json_profile_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.est.importJsonProfile)
                        }
                    }
                }

                items(profiles, key = { it.profile.id }) { profWithItems ->
                    val p = profWithItems.profile
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenProfileDetail(p.id) }
                            .testTag("price_profile_card_${p.id}")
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
                                        text = p.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${p.province} - ${p.city} • ${profWithItems.items.size} آیتم",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pendingExportProfile = profWithItems
                                        exportLauncher.launch("sakhtyar_profile_${p.id}.json")
                                    }
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = strings.est.exportJsonProfile)
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            when (val res = onDuplicateProfile(p.id, "${p.name} (کپی)")) {
                                                is CreateProfileOutcome.Created -> onOpenProfileDetail(res.profileId)
                                                is CreateProfileOutcome.FreeTierLimitReached -> showLimitDialog = true
                                                is CreateProfileOutcome.EmptyName -> Unit
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = strings.est.duplicateProfile)
                                }
                                IconButton(onClick = { deleteConfirmId = p.id }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            if (p.isSampleProfile) {
                                SampleProfileBadge(text = strings.est.sampleProfileWarningBadge)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.est.priceProfileUpdatedAt} ${formatJalaliTimestamp(p.updatedAtMillis, language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (p.baseCostPerSqmToman > 0.0) {
                                        "${formatMoneyFromToman(p.baseCostPerSqmToman, currency, language)} / ${strings.squareMeterShort}"
                                    } else "-",
                                    style = MaterialTheme.typography.labelLarge,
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

    if (showCreateDialog) {
        CreatePriceProfileDialog(
            language = language,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, desc, prov, city, baseCost ->
                showCreateDialog = false
                scope.launch {
                    when (val outcome = onCreateProfile(name, desc, prov, city, baseCost)) {
                        is CreateProfileOutcome.Created -> onOpenProfileDetail(outcome.profileId)
                        is CreateProfileOutcome.FreeTierLimitReached -> showLimitDialog = true
                        is CreateProfileOutcome.EmptyName -> Unit
                    }
                }
            }
        )
    }

    deleteConfirmId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteConfirmId = null },
            title = { Text(strings.delete) },
            text = { Text(strings.est.deleteProfileConfirm) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(id)
                        deleteConfirmId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.delete, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmId = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showLimitDialog) {
        ProUpgradeInfoDialog(
            title = strings.est.profileLimitReachedTitle,
            description = strings.est.profileLimitReachedDesc,
            onDismiss = { showLimitDialog = false }
        )
    }
}

@Composable
private fun CreatePriceProfileDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (name: String, desc: String, province: String, city: String, baseCost: Double) -> Unit
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("تهران") }
    var city by remember { mutableStateOf("تهران") }
    var baseSqmText by remember { mutableStateOf("20000000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.est.newPriceProfile, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(strings.est.profileNameLabel) },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("${strings.est.profileDescLabel} (${strings.optional})") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ProvinceCityPicker(
                    selectedProvinceFa = province,
                    selectedCityFa = city,
                    language = language,
                    onProvinceCitySelected = { p, c -> province = p; city = c }
                )
                CalcNumberField(
                    label = strings.est.profileBaseSqmPriceLabel,
                    unitSuffix = strings.est.tomanUnit,
                    value = baseSqmText,
                    onValueChange = { baseSqmText = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        errorMsg = strings.errProjectNameEmpty
                    } else {
                        val base = (NumberParser.parseDoubleOrNull(baseSqmText) ?: 0.0).coerceAtLeast(0.0)
                        onConfirm(name.trim(), desc.trim(), province, city, base)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("confirm_create_profile_button")
            ) {
                Text(strings.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
