package com.northfield.cantorpitch.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.data.export.ExportResult
import com.northfield.cantorpitch.ui.components.PaywallBottomSheet
import com.northfield.cantorpitch.ui.screens.FachRangeScreen
import com.northfield.cantorpitch.ui.screens.PitchLabScreen
import com.northfield.cantorpitch.ui.screens.StudioSettingsScreen
import com.northfield.cantorpitch.ui.screens.TakesVaultScreen
import com.northfield.cantorpitch.ui.theme.CantorPitchTheme

@Composable
fun CantorPitchAppRoot(
    viewModel: CantorPitchViewModel,
    activity: Activity?,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMicPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO,
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        viewModel.enableLiveMic(granted)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importBackupUri(uri)
    }

    AppEffectsHost(
        banner = uiState.bannerMessage,
        pendingExport = uiState.pendingExport,
        snackbarHostState = snackbarHostState,
        onClearBanner = viewModel::clearBanner,
        onConsumeExport = viewModel::consumePendingExport,
    )

    CantorPitchTheme(
        themePreference = uiState.prefs.themePreference,
        dynamicColor = uiState.prefs.dynamicColorEnabled,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                ConservatoryBottomRail(
                    activeTab = uiState.activeTab,
                    onSelectTab = viewModel::selectTab,
                )
            },
        ) { innerPadding ->
            ConservatoryScreenContent(
                uiState = uiState,
                hasMicPermission = hasMicPermission,
                viewModel = viewModel,
                activity = activity,
                onRequestMic = {
                    if (hasMicPermission) {
                        viewModel.enableLiveMic(true)
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onImportBackup = {
                    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            )
            if (uiState.showPaywallSheet) {
                PaywallBottomSheet(
                    billing = uiState.billing,
                    onSelectAndPurchase = { productId -> viewModel.launchPurchase(activity, productId) },
                    onRestorePurchases = viewModel::restorePurchases,
                    onDismiss = viewModel::dismissPaywall,
                )
            }
        }
    }
}

@Composable
private fun AppEffectsHost(
    banner: String?,
    pendingExport: ExportResult?,
    snackbarHostState: SnackbarHostState,
    onClearBanner: () -> Unit,
    onConsumeExport: () -> Unit,
) {
    val context = LocalContext.current
    val savedTakeMsg = stringResource(R.string.stage_take_saved_toast)
    val savedProfileMsg = stringResource(R.string.range_profile_saved)
    val importErrorMsg = stringResource(R.string.vault_import_error)

    LaunchedEffect(banner) {
        if (banner != null) {
            val text = when {
                banner == "take_saved" -> savedTakeMsg
                banner == "profile_saved" -> savedProfileMsg
                banner == "import_error" -> importErrorMsg
                banner.startsWith("import_ok:") -> {
                    val count = banner.substringAfter("import_ok:").toIntOrNull() ?: 0
                    context.getString(R.string.vault_import_success, count)
                }
                else -> banner
            }
            snackbarHostState.showSnackbar(text)
            onClearBanner()
        }
    }

    LaunchedEffect(pendingExport) {
        if (pendingExport != null) {
            onConsumeExport()
            if (pendingExport.contentUri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = pendingExport.mimeType
                    putExtra(Intent.EXTRA_STREAM, pendingExport.contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching {
                    context.startActivity(
                        Intent.createChooser(shareIntent, context.getString(R.string.action_share)),
                    )
                }
            }
            snackbarHostState.showSnackbar(
                context.getString(R.string.vault_export_ready, pendingExport.fileName),
            )
        }
    }
}

@Composable
private fun ConservatoryScreenContent(
    uiState: CantorUiState,
    hasMicPermission: Boolean,
    viewModel: CantorPitchViewModel,
    activity: Activity?,
    onRequestMic: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (uiState.activeTab) {
            ConservatoryTab.STAGE -> PitchLabScreen(
                uiState = uiState,
                hasMicPermission = hasMicPermission,
                onRequestMicPermission = onRequestMic,
                onSwitchToDemo = viewModel::switchToDemoSignal,
                onSelectPreset = viewModel::selectExercisePreset,
                onToleranceChange = { viewModel.updateStudioSetting(StudioSetting.Tolerance(it)) },
                onStepDrone = viewModel::stepDroneNote,
                onToggleDrone = { viewModel.toggleDrone() },
                onSaveTake = viewModel::saveCurrentTake,
                onClearContour = viewModel::clearContourRibbon,
                onOpenPaywall = viewModel::openPaywall,
            )
            ConservatoryTab.RANGE -> FachRangeScreen(
                range = uiState.range,
                onStepLow = { delta -> viewModel.updateRangeBounds(lowDelta = delta) },
                onStepHigh = { delta -> viewModel.updateRangeBounds(highDelta = delta) },
                onCaptureLow = viewModel::captureCurrentPitchAsLow,
                onCaptureHigh = viewModel::captureCurrentPitchAsHigh,
                onApplyFachPreset = viewModel::applyFachPreset,
                onPlayBoundaryDrone = { midi -> viewModel.toggleDrone(midi) },
                onSaveProfile = viewModel::saveVocalProfile,
                onExportSummary = { viewModel.exportVault(ExportFormat.RANGE_TEXT) },
            )
            ConservatoryTab.VAULT -> TakesVaultScreen(
                takes = uiState.takes,
                isProUnlocked = uiState.billing.isProUnlocked,
                aiCoach = uiState.aiCoach,
                onGenerateAiCoach = viewModel::runAiCoachDiagnostic,
                onDeleteTake = viewModel::deleteTake,
                onExportCsv = { viewModel.exportVault(ExportFormat.CSV) },
                onExportJson = { viewModel.exportVault(ExportFormat.JSON) },
                onImportJson = onImportBackup,
                onExportPdf = { viewModel.exportVault(ExportFormat.PDF_DOSSIER) },
                onGoToStage = { viewModel.selectTab(ConservatoryTab.STAGE) },
            )
            ConservatoryTab.STUDIO -> StudioSettingsScreen(
                uiState = uiState,
                onSetA4Reference = { viewModel.updateStudioSetting(StudioSetting.A4Reference(it)) },
                onSetTemperament = { viewModel.updateStudioSetting(StudioSetting.Temperament(it)) },
                onSetTransposition = { viewModel.updateStudioSetting(StudioSetting.Transposition(it)) },
                onSetThemePreference = { viewModel.updateStudioSetting(StudioSetting.Theme(it)) },
                onSetDynamicColor = { viewModel.updateStudioSetting(StudioSetting.DynamicColor(it)) },
                onOpenPaywall = viewModel::openPaywall,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleDebugProPreview = { viewModel.updateStudioSetting(StudioSetting.DebugProPreview(it)) },
                onSignInGoogle = { viewModel.signInWithGoogle(activity) },
                onSignOutGoogle = viewModel::signOutGoogle,
                onSyncVault = viewModel::syncCloudVault,
            )
        }
    }
}

@Composable
private fun ConservatoryBottomRail(
    activeTab: ConservatoryTab,
    onSelectTab: (ConservatoryTab) -> Unit,
) {
    NavigationBar(modifier = Modifier.navigationBarsPadding()) {
        NavigationBarItem(
            selected = activeTab == ConservatoryTab.STAGE,
            onClick = { onSelectTab(ConservatoryTab.STAGE) },
            icon = { Icon(Icons.Default.GraphicEq, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_pitch_lab)) },
            modifier = Modifier.testTag("nav_stage"),
        )
        NavigationBarItem(
            selected = activeTab == ConservatoryTab.RANGE,
            onClick = { onSelectTab(ConservatoryTab.RANGE) },
            icon = { Icon(Icons.Default.Piano, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_fach_range)) },
            modifier = Modifier.testTag("nav_range"),
        )
        NavigationBarItem(
            selected = activeTab == ConservatoryTab.VAULT,
            onClick = { onSelectTab(ConservatoryTab.VAULT) },
            icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_takes_coach)) },
            modifier = Modifier.testTag("nav_vault"),
        )
        NavigationBarItem(
            selected = activeTab == ConservatoryTab.STUDIO,
            onClick = { onSelectTab(ConservatoryTab.STUDIO) },
            icon = { Icon(Icons.Default.Tune, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_studio)) },
            modifier = Modifier.testTag("nav_studio"),
        )
    }
}
