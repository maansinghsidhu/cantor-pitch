package com.northfield.cantorpitch.ui.screens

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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.model.AppTier
import com.northfield.cantorpitch.domain.model.VocalExercisePreset
import com.northfield.cantorpitch.ui.CantorUiState
import com.northfield.cantorpitch.ui.components.PianoRollVibratoCanvas
import com.northfield.cantorpitch.ui.theme.TabularCaptionStyle
import com.northfield.cantorpitch.ui.theme.TabularTelemetryStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PitchLabScreen(
    uiState: CantorUiState,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onSwitchToDemo: () -> Unit,
    onSelectPreset: (VocalExercisePreset) -> Unit,
    onToleranceChange: (Int) -> Unit,
    onStepDrone: (Int) -> Unit,
    onToggleDrone: () -> Unit,
    onSaveTake: () -> Unit,
    onClearContour: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val stage = uiState.stage
    val prefs = uiState.prefs
    val centsRounded = stage.latestFrame.smoothedCentsOffset.roundToInt()
    val centsFormatted = if (centsRounded >= 0) "+$centsRounded" else "$centsRounded"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Stage HUD Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "A4=${prefs.a4ReferenceHz.toInt()} Hz · ${prefs.temperament.name}",
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = stage.isLiveMicActive,
                    onClick = {
                        if (stage.isLiveMicActive) {
                            onSwitchToDemo()
                        } else {
                            onRequestMicPermission()
                        }
                    },
                    label = {
                        Text(
                            text = if (stage.isLiveMicActive) {
                                stringResource(R.string.stage_mode_live_mic)
                            } else {
                                stringResource(R.string.stage_mode_demo)
                            },
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (stage.isLiveMicActive) Icons.Default.Mic else Icons.Default.GraphicEq,
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier.testTag("btn_toggle_mic_mode"),
                )

                Surface(
                    onClick = onOpenPaywall,
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.billing.effectiveTier == AppTier.PRO) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.testTag("btn_open_paywall"),
                ) {
                    Text(
                        text = if (uiState.billing.effectiveTier == AppTier.PRO) {
                            stringResource(R.string.studio_pro_active)
                        } else {
                            "PRO"
                        },
                        style = TabularCaptionStyle,
                        color = if (uiState.billing.effectiveTier == AppTier.PRO) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Primary Note & Cent Telemetry Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stage.latestFrame.noteName,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("stage_note_name"),
                    )
                    Text(
                        text = stringResource(R.string.stage_hz_readout_fmt, stage.latestFrame.frequencyHz),
                        style = TabularCaptionStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.stage_cent_readout_fmt, centsFormatted),
                        style = TabularTelemetryStyle,
                        color = if (stage.latestFrame.inTolerance) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.testTag("stage_cents_readout"),
                    )
                    val statusText = when {
                        stage.latestFrame.inTolerance -> stringResource(R.string.stage_status_locked)
                        centsRounded > 0 -> stringResource(R.string.stage_status_sharp)
                        else -> stringResource(R.string.stage_status_flat)
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("stage_tuning_status"),
                    )
                }
            }
        }

        if (!hasMicPermission && stage.isLiveMicActive) {
            OutlinedButton(
                onClick = onRequestMicPermission,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.stage_grant_mic))
            }
        }

        // Exercise Preset Ribbon
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(VocalExercisePreset.entries) { preset ->
                val labelRes = when (preset) {
                    VocalExercisePreset.BELTED_SUSTAIN -> R.string.preset_belted_sustain
                    VocalExercisePreset.PASSAGGIO_GLIDE -> R.string.preset_passaggio_glide
                    VocalExercisePreset.OPERATIC_VIBRATO -> R.string.preset_operatic_vibrato
                    VocalExercisePreset.SCOOP_ONSET -> R.string.preset_scoop_onset
                }
                FilterChip(
                    selected = stage.selectedPreset == preset,
                    onClick = { onSelectPreset(preset) },
                    label = { Text(text = stringResource(labelRes), maxLines = 1) },
                    modifier = Modifier.testTag("preset_${preset.name.lowercase()}"),
                )
            }
        }

        // Signature 60 FPS Scrolling Piano-Roll & Vibrato Telemetry Canvas
        PianoRollVibratoCanvas(
            targetMidi = stage.targetMidi,
            toleranceCents = prefs.toleranceCents,
            contourHistory = stage.contourHistory,
            vibrato = stage.vibrato,
            modifier = Modifier.testTag("piano_roll_vibrato_canvas"),
        )

        // 3-Column Vibrato & Stability Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricMiniTile(
                label = stringResource(R.string.stage_vibrato_rate_label),
                value = String.format(Locale.US, "%.1f Hz", stage.vibrato.rateHz),
                modifier = Modifier.weight(1f).testTag("metric_vibrato_rate"),
            )
            MetricMiniTile(
                label = stringResource(R.string.stage_vibrato_extent_label),
                value = String.format(Locale.US, "±%.0fc", stage.vibrato.extentCents),
                modifier = Modifier.weight(1f).testTag("metric_vibrato_extent"),
            )
            MetricMiniTile(
                label = stringResource(R.string.stage_stability_label),
                value = String.format(Locale.US, "%.0f%%", stage.inBandPercent),
                modifier = Modifier.weight(1f).testTag("metric_in_band"),
            )
        }

        // Adjustable Human-Ear Tolerance Band (10..25 cents)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.stage_tolerance_label),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.stage_tolerance_value_fmt, prefs.toleranceCents),
                        style = TabularCaptionStyle,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("tolerance_band_value"),
                    )
                }
                Slider(
                    value = prefs.toleranceCents.toFloat(),
                    onValueChange = { onToleranceChange(it.roundToInt()) },
                    valueRange = 10f..25f,
                    steps = 14,
                    modifier = Modifier.testTag("slider_tolerance_band"),
                )
            }
        }

        // Low-Latency Reference Drone + Take Save Deck
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.stage_drone_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val droneFreq = PitchMath.midiToFrequency(
                            stage.droneMidi,
                            prefs.a4ReferenceHz,
                            temperament = prefs.temperament,
                        )
                        Text(
                            text = "${PitchMath.midiToNoteName(stage.droneMidi)} · " +
                                String.format(Locale.US, "%.1f Hz", droneFreq),
                            style = TabularCaptionStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("drone_note_label"),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepDrone(-1)
                            },
                            modifier = Modifier.testTag("btn_drone_down"),
                        ) {
                            Icon(
                                Icons.Default.Remove,
                                contentDescription = stringResource(R.string.stage_drone_note_down),
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepDrone(1)
                            },
                            modifier = Modifier.testTag("btn_drone_up"),
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.stage_drone_note_up),
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleDrone()
                        },
                        colors = if (stage.isDronePlaying) {
                            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier.testTag("btn_toggle_drone"),
                    ) {
                        Icon(
                            imageVector = if (stage.isDronePlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (stage.isDronePlaying) {
                                stringResource(R.string.stage_drone_stop)
                            } else {
                                stringResource(R.string.stage_drone_start)
                            },
                        )
                    }

                    OutlinedButton(
                        onClick = onSaveTake,
                        modifier = Modifier.testTag("btn_save_take"),
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(text = stringResource(R.string.stage_save_take))
                    }

                    OutlinedButton(
                        onClick = onClearContour,
                        modifier = Modifier.testTag("btn_clear_contour"),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(text = stringResource(R.string.stage_reset_contour))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MetricMiniTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = TabularTelemetryStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                maxLines = 1,
            )
        }
    }
}
