package com.northfield.cantorpitch.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.ui.AiCoachUiState
import com.northfield.cantorpitch.ui.theme.CanvasStageBrass
import com.northfield.cantorpitch.ui.theme.CanvasStageCobalt
import com.northfield.cantorpitch.ui.theme.TabularCaptionStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TakesVaultScreen(
    takes: List<PracticeTakeRecord>,
    isProUnlocked: Boolean,
    aiCoach: AiCoachUiState,
    onGenerateAiCoach: () -> Unit,
    onDeleteTake: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportPdf: () -> Unit,
    onGoToStage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDelete = takes.firstOrNull { it.id == pendingDeleteId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.vault_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        // AI Vocal Phrase Coach Card
        AiCoachCard(
            aiCoach = aiCoach,
            isProUnlocked = isProUnlocked,
            onGenerateAiCoach = onGenerateAiCoach,
        )

        // Export / Import Toolbar
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onExportCsv, modifier = Modifier.testTag("btn_export_csv")) {
                Icon(Icons.Default.FileDownload, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.vault_export_csv))
            }
            OutlinedButton(onClick = onExportJson, modifier = Modifier.testTag("btn_export_json")) {
                Icon(Icons.Default.FileDownload, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.vault_export_json))
            }
            OutlinedButton(onClick = onImportJson, modifier = Modifier.testTag("btn_import_json")) {
                Icon(Icons.Default.FileUpload, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.vault_import_json))
            }
            Button(onClick = onExportPdf, modifier = Modifier.testTag("btn_export_pdf")) {
                Icon(Icons.Default.Description, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.vault_export_pdf))
            }
        }

        if (takes.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("vault_empty_card"),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.vault_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.vault_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onGoToStage,
                        modifier = Modifier.testTag("btn_empty_go_stage"),
                    ) {
                        Text(text = stringResource(R.string.vault_empty_cta))
                    }
                }
            }
        } else {
            if (takes.size >= 2) {
                TrendSparklineCard(takes = takes)
            }
            Column(
                modifier = Modifier.fillMaxWidth().testTag("vault_takes_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                takes.forEach { take ->
                    TakeRowCard(
                        take = take,
                        onDeleteClick = { pendingDeleteId = take.id },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = {
                Text(
                    text = stringResource(R.string.vault_delete_confirm_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.vault_delete_confirm_body, target.title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTake(target.id)
                        pendingDeleteId = null
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_delete_take"),
                ) {
                    Text(text = stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteId = null },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_cancel_delete_take"),
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun AiCoachCard(
    aiCoach: AiCoachUiState,
    isProUnlocked: Boolean,
    onGenerateAiCoach: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().testTag("card_ai_coach"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.vault_ai_coach_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isProUnlocked) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Text(
                        text = stringResource(R.string.vault_ai_pro_badge),
                        style = TabularCaptionStyle,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = stringResource(R.string.vault_ai_coach_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (aiCoach) {
                AiCoachUiState.Idle -> Unit
                AiCoachUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(text = stringResource(R.string.vault_ai_analyzing))
                    }
                }
                is AiCoachUiState.Error -> {
                    Text(
                        text = aiCoach.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                is AiCoachUiState.Ready -> {
                    val r = aiCoach.report
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = r.diagnosisTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("ai_diagnosis_title"),
                            )
                            Text(text = r.summary, style = MaterialTheme.typography.bodyMedium)
                            Text(text = r.scoopFindings, style = MaterialTheme.typography.bodyMedium)
                            Text(text = r.vibratoAssessment, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = r.warmupDrillTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            r.warmupSteps.forEach { step ->
                                Text(text = step, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (r.isPreviewFallback) {
                                Text(
                                    text = stringResource(R.string.vault_ai_preview_note),
                                    style = TabularCaptionStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onGenerateAiCoach,
                modifier = Modifier.fillMaxWidth().testTag("btn_generate_ai_coach"),
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (aiCoach is AiCoachUiState.Error) {
                        stringResource(R.string.vault_ai_error_retry)
                    } else {
                        stringResource(R.string.vault_ai_analyze_cta)
                    },
                )
            }
        }
    }
}

@Composable
private fun TrendSparklineCard(takes: List<PracticeTakeRecord>) {
    val chronological = takes.take(12).reversed()
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.vault_trend_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                if (chronological.size < 2) return@Canvas
                val stepX = size.width / (chronological.size - 1).coerceAtLeast(1)
                val accPath = Path()
                val vibPath = Path()
                chronological.forEachIndexed { idx, take ->
                    val x = idx * stepX
                    val yAcc = size.height - ((take.inBandPercent.toFloat().coerceIn(0f, 100f) / 100f) * size.height)
                    val yVib = size.height -
                        ((take.vibratoRegularityPercent.toFloat().coerceIn(0f, 100f) / 100f) * size.height)
                    if (idx == 0) {
                        accPath.moveTo(x, yAcc)
                        vibPath.moveTo(x, yVib)
                    } else {
                        accPath.lineTo(x, yAcc)
                        vibPath.lineTo(x, yVib)
                    }
                    drawCircle(color = CanvasStageCobalt, radius = 5f, center = Offset(x, yAcc))
                }
                drawPath(accPath, color = CanvasStageCobalt, style = Stroke(width = 4f, cap = StrokeCap.Round))
                drawPath(vibPath, color = CanvasStageBrass, style = Stroke(width = 3f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun TakeRowCard(
    take: PracticeTakeRecord,
    onDeleteClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = take.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.0f%% ±%dc · %.1f Hz (±%.0fc)",
                        take.inBandPercent,
                        take.toleranceCents,
                        take.vibratoRateHz,
                        take.vibratoExtentCents,
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.vault_delete_take),
                )
            }
        }
    }
}
