package com.northfield.cantorpitch.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.range.VocalRangeMapper
import com.northfield.cantorpitch.ui.RangeCalibrationState
import com.northfield.cantorpitch.ui.theme.CanvasStageBrass
import com.northfield.cantorpitch.ui.theme.CanvasStageCobalt
import com.northfield.cantorpitch.ui.theme.CanvasStageCrimson
import com.northfield.cantorpitch.ui.theme.TabularCaptionStyle
import com.northfield.cantorpitch.ui.theme.TabularTelemetryStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FachRangeScreen(
    range: RangeCalibrationState,
    onStepLow: (Int) -> Unit,
    onStepHigh: (Int) -> Unit,
    onCaptureLow: () -> Unit,
    onCaptureHigh: () -> Unit,
    onApplyFachPreset: (String) -> Unit,
    onPlayBoundaryDrone: (Int) -> Unit,
    onSaveProfile: () -> Unit,
    onExportSummary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val analysis = range.analysis

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.range_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.range_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Detected Fach & Passaggio Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.range_detected_fach),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = analysis.detectedFach.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("fach_detected_name"),
                )
                Text(
                    text = stringResource(
                        R.string.range_span_semitones_fmt,
                        analysis.semitoneSpan,
                        analysis.octaveSpan,
                    ),
                    style = TabularCaptionStyle,
                    modifier = Modifier.testTag("range_span_text"),
                )
                Text(
                    text = stringResource(
                        R.string.range_passaggio_fmt,
                        analysis.primoPassaggioNote,
                        analysis.secondoPassaggioNote,
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("range_passaggio_text"),
                )

                RangeKeyboardRibbon(
                    lowMidi = range.lowMidi,
                    highMidi = range.highMidi,
                    comfortMidi = range.comfortCenterMidi,
                    primoMidi = analysis.detectedFach.primoPassaggioMidi,
                    secondoMidi = analysis.detectedFach.secondoPassaggioMidi,
                )
            }
        }

        // Low & High Boundary Stepper Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BoundaryControlCard(
                title = stringResource(R.string.range_lowest_note),
                noteLabel = PitchMath.midiToNoteName(range.lowMidi),
                noteTag = "text_low_note",
                minusTag = "btn_low_minus",
                plusTag = "btn_low_plus",
                captureLabel = stringResource(R.string.range_capture_lowest),
                captureTag = "btn_capture_low",
                onMinus = { onStepLow(-1) },
                onPlus = { onStepLow(1) },
                onCapture = onCaptureLow,
                modifier = Modifier.weight(1f),
            )
            BoundaryControlCard(
                title = stringResource(R.string.range_highest_note),
                noteLabel = PitchMath.midiToNoteName(range.highMidi),
                noteTag = "text_high_note",
                minusTag = "btn_high_minus",
                plusTag = "btn_high_plus",
                captureLabel = stringResource(R.string.range_capture_highest),
                captureTag = "btn_capture_high",
                onMinus = { onStepHigh(-1) },
                onPlus = { onStepHigh(1) },
                onCapture = onCaptureHigh,
                modifier = Modifier.weight(1f),
            )
        }

        // Quick Reference Fach Presets
        Text(
            text = stringResource(R.string.range_voice_preset_apply),
            style = MaterialTheme.typography.titleMedium,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(VocalRangeMapper.standardFachs) { fach ->
                FilterChip(
                    selected = analysis.detectedFach.id == fach.id,
                    onClick = { onApplyFachPreset(fach.id) },
                    label = { Text(text = fach.displayName, maxLines = 1) },
                    modifier = Modifier.testTag("chip_fach_${fach.id}"),
                )
            }
        }

        // Action Buttons
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onPlayBoundaryDrone(range.comfortCenterMidi) },
                modifier = Modifier.testTag("btn_range_drone"),
            ) {
                Icon(Icons.Default.Hearing, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.range_play_boundary_drone))
            }
            Button(
                onClick = onSaveProfile,
                modifier = Modifier.testTag("btn_save_range_profile"),
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.range_save_profile))
            }
            OutlinedButton(
                onClick = onExportSummary,
                modifier = Modifier.testTag("btn_export_range_text"),
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(text = stringResource(R.string.range_export_summary))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun BoundaryControlCard(
    title: String,
    noteLabel: String,
    noteTag: String,
    minusTag: String,
    plusTag: String,
    captureLabel: String,
    captureTag: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = noteLabel,
                style = TabularTelemetryStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag(noteTag),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onMinus, modifier = Modifier.testTag(minusTag)) {
                    Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.range_decrement_note))
                }
                IconButton(onClick = onPlus, modifier = Modifier.testTag(plusTag)) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.range_increment_note))
                }
            }
            OutlinedButton(
                onClick = onCapture,
                modifier = Modifier.fillMaxWidth().testTag(captureTag),
            ) {
                Text(text = captureLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RangeKeyboardRibbon(
    lowMidi: Int,
    highMidi: Int,
    comfortMidi: Int,
    primoMidi: Int,
    secondoMidi: Int,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(trackColor),
    ) {
        val totalSpan = (PitchMath.MAX_VOCAL_MIDI - PitchMath.MIN_VOCAL_MIDI).toFloat()
        fun xForMidi(midi: Int): Float =
            ((midi - PitchMath.MIN_VOCAL_MIDI).coerceIn(0, totalSpan.toInt()) / totalSpan) * size.width

        val lowX = xForMidi(lowMidi)
        val highX = xForMidi(highMidi)
        drawRect(
            color = CanvasStageCobalt.copy(alpha = 0.45f),
            topLeft = Offset(lowX, 4f),
            size = Size((highX - lowX).coerceAtLeast(8f), size.height - 8f),
        )
        val comfortX = xForMidi(comfortMidi)
        drawRect(
            color = CanvasStageBrass,
            topLeft = Offset(comfortX - 4f, 2f),
            size = Size(8f, size.height - 4f),
        )
        listOf(primoMidi, secondoMidi).forEach { bridgeMidi ->
            val bx = xForMidi(bridgeMidi)
            drawLine(
                color = CanvasStageCrimson,
                start = Offset(bx, 0f),
                end = Offset(bx, size.height),
                strokeWidth = 3f,
            )
        }
    }
}
