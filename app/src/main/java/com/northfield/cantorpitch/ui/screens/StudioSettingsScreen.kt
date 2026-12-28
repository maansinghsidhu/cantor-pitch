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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.BuildConfig
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.domain.model.AppTier
import com.northfield.cantorpitch.domain.model.ScaleTemperament
import com.northfield.cantorpitch.domain.model.ThemePreference
import com.northfield.cantorpitch.ui.CantorUiState
import com.northfield.cantorpitch.ui.theme.TabularCaptionStyle
import kotlin.math.roundToInt

@Composable
fun StudioSettingsScreen(
    uiState: CantorUiState,
    onSetA4Reference: (Double) -> Unit,
    onSetTemperament: (ScaleTemperament) -> Unit,
    onSetTransposition: (Int) -> Unit,
    onSetThemePreference: (ThemePreference) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncVault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.studio_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        StudioProBillingCard(
            uiState = uiState,
            onOpenPaywall = onOpenPaywall,
            onRestorePurchases = onRestorePurchases,
            onToggleDebugProPreview = onToggleDebugProPreview,
        )
        StudioAcousticCard(
            uiState = uiState,
            onSetA4Reference = onSetA4Reference,
            onSetTemperament = onSetTemperament,
            onSetTransposition = onSetTransposition,
        )
        StudioAppearanceCard(
            uiState = uiState,
            onSetThemePreference = onSetThemePreference,
            onSetDynamicColor = onSetDynamicColor,
        )
        StudioCloudSyncCard(
            uiState = uiState,
            onSignInGoogle = onSignInGoogle,
            onSignOutGoogle = onSignOutGoogle,
            onSyncVault = onSyncVault,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioProBillingCard(
    uiState: CantorUiState,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
) {
    val prefs = uiState.prefs
    val isPro = uiState.billing.effectiveTier == AppTier.PRO
    val tierColor = if (isPro) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.studio_pro_card_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (isPro) {
                    stringResource(R.string.studio_pro_active)
                } else {
                    stringResource(R.string.studio_pro_free)
                },
                style = TabularCaptionStyle,
                color = tierColor,
                modifier = Modifier.testTag("text_pro_tier_status"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onOpenPaywall, modifier = Modifier.testTag("btn_studio_upgrade")) {
                    Text(text = stringResource(R.string.studio_upgrade_cta))
                }
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.testTag("btn_restore_purchases"),
                ) {
                    Text(text = stringResource(R.string.studio_restore_purchases))
                }
            }
            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.studio_pro_preview_toggle),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(R.string.studio_pro_preview_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = prefs.debugProPreview,
                        onCheckedChange = onToggleDebugProPreview,
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioAcousticCard(
    uiState: CantorUiState,
    onSetA4Reference: (Double) -> Unit,
    onSetTemperament: (ScaleTemperament) -> Unit,
    onSetTransposition: (Int) -> Unit,
) {
    val prefs = uiState.prefs
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.studio_tuning_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.studio_reference_a4),
                style = MaterialTheme.typography.bodyMedium,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(432.0, 440.0, 442.0).forEach { hz ->
                    FilterChip(
                        selected = prefs.a4ReferenceHz == hz,
                        onClick = { onSetA4Reference(hz) },
                        label = { Text(text = "${hz.toInt()} Hz") },
                        modifier = Modifier.testTag("chip_a4_${hz.toInt()}"),
                    )
                }
            }
            Text(
                text = stringResource(R.string.studio_temperament),
                style = MaterialTheme.typography.bodyMedium,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScaleTemperament.entries.forEach { temp ->
                    val labelRes = when (temp) {
                        ScaleTemperament.EQUAL -> R.string.temperament_equal
                        ScaleTemperament.JUST -> R.string.temperament_just
                        ScaleTemperament.PYTHAGOREAN -> R.string.temperament_pythagorean
                    }
                    FilterChip(
                        selected = prefs.temperament == temp,
                        onClick = { onSetTemperament(temp) },
                        label = { Text(text = stringResource(labelRes)) },
                        modifier = Modifier.testTag("chip_temperament_${temp.name.lowercase()}"),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.stage_transposition_label),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val sign = if (prefs.transpositionSemitones >= 0) "+" else ""
                Text(
                    text = stringResource(
                        R.string.stage_transposition_fmt,
                        "$sign${prefs.transpositionSemitones}",
                    ),
                    style = TabularCaptionStyle,
                )
            }
            Slider(
                value = prefs.transpositionSemitones.toFloat(),
                onValueChange = { onSetTransposition(it.roundToInt()) },
                valueRange = -6f..6f,
                steps = 11,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioAppearanceCard(
    uiState: CantorUiState,
    onSetThemePreference: (ThemePreference) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
) {
    val prefs = uiState.prefs
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.studio_appearance_section),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemePreference.entries.forEach { mode ->
                    val labelRes = when (mode) {
                        ThemePreference.SYSTEM -> R.string.theme_system
                        ThemePreference.LIGHT -> R.string.theme_light
                        ThemePreference.DARK -> R.string.theme_dark
                    }
                    FilterChip(
                        selected = prefs.themePreference == mode,
                        onClick = { onSetThemePreference(mode) },
                        label = { Text(text = stringResource(labelRes)) },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = stringResource(R.string.studio_dynamic_color),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.studio_dynamic_color_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = prefs.dynamicColorEnabled,
                    onCheckedChange = onSetDynamicColor,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioCloudSyncCard(
    uiState: CantorUiState,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncVault: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.studio_cloud_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.studio_cloud_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.cloudAuth.isSignedIn) {
                Text(
                    text = stringResource(
                        R.string.studio_signed_in_as,
                        uiState.cloudAuth.userEmail ?: uiState.cloudAuth.uid.orEmpty(),
                    ),
                    style = TabularCaptionStyle,
                )
            }
            when (uiState.cloudAuth.statusMessage) {
                "synced" -> Text(
                    text = stringResource(R.string.studio_sync_status_done),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.secondary,
                )
                "unavailable" -> Text(
                    text = stringResource(R.string.studio_sync_unavailable),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (uiState.cloudAuth.isSignedIn) {
                    Button(onClick = onSyncVault, modifier = Modifier.testTag("btn_sync_vault")) {
                        Text(text = stringResource(R.string.studio_sync_now))
                    }
                    OutlinedButton(onClick = onSignOutGoogle) {
                        Text(text = stringResource(R.string.studio_sign_out))
                    }
                } else {
                    Button(onClick = onSignInGoogle, modifier = Modifier.testTag("btn_google_signin")) {
                        Text(text = stringResource(R.string.studio_sign_in_google))
                    }
                    OutlinedButton(onClick = onSyncVault, modifier = Modifier.testTag("btn_sync_vault")) {
                        Text(text = stringResource(R.string.studio_sync_now))
                    }
                }
            }
            Text(
                text = stringResource(R.string.studio_privacy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
