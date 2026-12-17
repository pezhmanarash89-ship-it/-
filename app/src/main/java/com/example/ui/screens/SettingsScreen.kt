package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserPreferences
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.AppThemeMode
import com.example.localization.LocalStrings
import com.example.localization.MeasurementUnitSystem
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.theme.AreaAccent
import com.example.ui.theme.CostAccent
import com.example.ui.theme.FlooringAccent
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.TileAccent
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    entitlement: EntitlementState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetUnitSystem: (MeasurementUnitSystem) -> Unit,
    onSetCurrency: (AppCurrency) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showUnitsDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showProDialog by remember { mutableStateOf(false) }

    val themeSummary = when (preferences.themeMode) {
        AppThemeMode.LIGHT -> strings.themeLight
        AppThemeMode.DARK -> strings.themeDark
        AppThemeMode.SYSTEM -> strings.themeSystem
    }

    val unitsSummary = when (preferences.unitSystem) {
        MeasurementUnitSystem.METRIC -> strings.unitsMetricDesc
        MeasurementUnitSystem.IMPERIAL -> strings.unitsImperialDesc
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SakhtYarTopBar(
            title = strings.settingsHeaderTitle,
            actions = {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pro Plan Status Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmGoldSoft.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showProDialog = true }
                        .testTag("settings_pro_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = WarmGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.proTierTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C2420)
                            )
                            Text(
                                text = if (entitlement.isPro) strings.proPlanBadge else strings.freePlanBadge,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Core Preferences matching Reference Screen 5
            item {
                SettingsRowCard(
                    icon = Icons.Default.Language,
                    iconTint = TileAccent,
                    title = strings.appLanguageLabel,
                    subtitle = preferences.language.nativeName,
                    testTag = "settings_language_row",
                    onClick = { showLanguageDialog = true }
                )
            }

            item {
                SettingsRowCard(
                    icon = if (preferences.themeMode == AppThemeMode.DARK) Icons.Default.DarkMode else Icons.Default.WbSunny,
                    iconTint = AreaAccent,
                    title = strings.appThemeLabel,
                    subtitle = themeSummary,
                    testTag = "settings_theme_row",
                    onClick = { showThemeDialog = true }
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Default.Straighten,
                    iconTint = FlooringAccent,
                    title = strings.measurementUnitsLabel,
                    subtitle = unitsSummary,
                    testTag = "settings_units_row",
                    onClick = { showUnitsDialog = true }
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Default.AttachMoney,
                    iconTint = WarmGold,
                    title = strings.defaultCurrencyLabel,
                    subtitle = strings.currencyLabel(preferences.currency),
                    testTag = "settings_currency_row",
                    onClick = { showCurrencyDialog = true }
                )
            }

            // Info & Support Card Group
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsInnerRow(
                            icon = Icons.Default.Info,
                            iconTint = CostAccent,
                            title = strings.aboutSakhtYar,
                            trailingText = null,
                            onClick = { showAboutDialog = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        SettingsInnerRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            iconTint = CostAccent,
                            title = strings.helpAndSupport,
                            trailingText = null,
                            onClick = { showHelpDialog = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        SettingsInnerRow(
                            icon = Icons.Default.Verified,
                            iconTint = ForestGreen,
                            title = strings.appVersionLabel,
                            trailingText = "1.0.0",
                            onClick = null
                        )
                    }
                }
            }

            // Share App Button matching Reference Screen 5
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, strings.shareAppText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, strings.shareAppButton))
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("settings_share_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.shareAppButton,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        OptionSelectionDialog(
            title = strings.appLanguageLabel,
            options = AppLanguage.entries,
            selectedOption = preferences.language,
            labelProvider = { it.nativeName },
            onSelect = {
                onSetLanguage(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        OptionSelectionDialog(
            title = strings.appThemeLabel,
            options = AppThemeMode.entries,
            selectedOption = preferences.themeMode,
            labelProvider = {
                when (it) {
                    AppThemeMode.LIGHT -> strings.themeLight
                    AppThemeMode.DARK -> strings.themeDark
                    AppThemeMode.SYSTEM -> strings.themeSystem
                }
            },
            onSelect = {
                onSetThemeMode(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showUnitsDialog) {
        OptionSelectionDialog(
            title = strings.measurementUnitsLabel,
            options = MeasurementUnitSystem.entries,
            selectedOption = preferences.unitSystem,
            labelProvider = {
                when (it) {
                    MeasurementUnitSystem.METRIC -> strings.unitsMetricDesc
                    MeasurementUnitSystem.IMPERIAL -> strings.unitsImperialDesc
                }
            },
            onSelect = {
                onSetUnitSystem(it)
                showUnitsDialog = false
            },
            onDismiss = { showUnitsDialog = false }
        )
    }

    if (showCurrencyDialog) {
        OptionSelectionDialog(
            title = strings.defaultCurrencyLabel,
            options = AppCurrency.entries,
            selectedOption = preferences.currency,
            labelProvider = { strings.currencyLabel(it) },
            onSelect = {
                onSetCurrency(it)
                showCurrencyDialog = false
            },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(strings.aboutSakhtYar, fontWeight = FontWeight.Bold) },
            text = { Text(strings.aboutSakhtYarBody) },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(strings.helpAndSupport, fontWeight = FontWeight.Bold) },
            text = { Text(strings.helpAndSupportBody) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }

    if (showProDialog) {
        ProUpgradeInfoDialog(
            title = strings.proTierTitle,
            description = strings.proFeatureLockedDesc,
            onDismiss = { showProDialog = false }
        )
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsInnerRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingText: String?,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun <T> OptionSelectionDialog(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { option ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(option) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = option == selectedOption,
                                onClick = { onSelect(option) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = labelProvider(option),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close)
            }
        }
    )
}
