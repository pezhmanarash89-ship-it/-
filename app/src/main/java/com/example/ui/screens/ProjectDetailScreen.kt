package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectWithCalculations
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.ToolType
import com.example.domain.calc.NumberFormatter
import com.example.domain.monetization.EntitlementFeature
import com.example.domain.monetization.EntitlementState
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.GoldHighlightResultBanner
import com.example.ui.components.ProUpgradeInfoDialog
import com.example.ui.components.ProjectEditorDialog
import com.example.ui.components.SakhtYarTopBar
import com.example.ui.components.ToolIllustration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectDetailScreen(
    projectData: ProjectWithCalculations?,
    currency: AppCurrency,
    language: AppLanguage,
    entitlement: EntitlementState,
    onBack: () -> Unit,
    onUpdateProject: (project: ProjectEntity, newName: String, newDesc: String) -> Unit,
    onDeleteCalculation: (Long) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val currencySymbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn

    var showEditDialog by remember { mutableStateOf(false) }
    var deletingCalculation by remember { mutableStateOf<SavedCalculationEntity?>(null) }
    var showProReportDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("project_detail_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SakhtYarTopBar(
            title = projectData?.project?.name ?: strings.projectDetailsTitle,
            onBackClick = onBack,
            actions = {
                if (projectData != null) {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = strings.editProject,
                            tint = Color.White
                        )
                    }
                }
            }
        )

        if (projectData == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.noProjectsYetTitle)
            }
        } else {
            val dateStr = remember(projectData.project.createdAtMillis) {
                SimpleDateFormat("yyyy/MM/dd", Locale.US)
                    .format(Date(projectData.project.createdAtMillis))
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_project_default),
                                    contentDescription = projectData.project.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = projectData.project.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${strings.createdOn} $dateStr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (projectData.project.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = projectData.project.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            GoldHighlightResultBanner(
                                label = strings.estimatedCostLabel.trimEnd(':', '：'),
                                value = "${NumberFormatter.formatCurrency(projectData.totalEstimatedCost)} $currencySymbol"
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    if (entitlement.hasFeature(EntitlementFeature.EXPORT_PROJECT_REPORT)) {
                                        val reportText = buildString {
                                            appendLine("${projectData.project.name} - $dateStr")
                                            if (projectData.project.description.isNotBlank()) {
                                                appendLine(projectData.project.description)
                                            }
                                            appendLine("---")
                                            projectData.calculations.forEach { calc ->
                                                appendLine("• ${calc.title}: ${calc.resultSummary}")
                                            }
                                            appendLine("---")
                                            appendLine("${strings.totalEstimatedCost}: ${NumberFormatter.formatCurrency(projectData.totalEstimatedCost)} $currencySymbol")
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, reportText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, strings.exportSummaryReport))
                                    } else {
                                        showProReportDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("export_report_button")
                            ) {
                                Icon(
                                    imageVector = if (entitlement.hasFeature(EntitlementFeature.EXPORT_PROJECT_REPORT)) {
                                        Icons.Default.FileUpload
                                    } else {
                                        Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.exportSummaryReport)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "${strings.savedCalculationsTitle} (${projectData.calculationCount})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (projectData.calculations.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.noSavedCalculations,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(projectData.calculations.sortedByDescending { it.createdAtMillis }, key = { it.id }) { calc ->
                        val toolType = ToolType.fromId(calc.toolType)
                        Card(
                            shape = RoundedCornerShape(16.dp),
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
                                ToolIllustration(toolType = toolType, size = 48.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = calc.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = calc.inputSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = calc.resultSummary,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { deletingCalculation = calc }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showEditDialog) {
                ProjectEditorDialog(
                    initialProject = projectData.project,
                    onDismiss = { showEditDialog = false },
                    onConfirm = { newName, newDesc ->
                        onUpdateProject(projectData.project, newName, newDesc)
                        showEditDialog = false
                    }
                )
            }
        }
    }

    deletingCalculation?.let { calc ->
        AlertDialog(
            onDismissRequest = { deletingCalculation = null },
            title = { Text(strings.delete, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteCalculationConfirm) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCalculation(calc.id)
                        deletingCalculation = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.delete, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCalculation = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showProReportDialog) {
        ProUpgradeInfoDialog(
            title = strings.proFeatureLockedTitle,
            description = strings.proFeatureLockedDesc,
            onDismiss = { showProReportDialog = false }
        )
    }
}
