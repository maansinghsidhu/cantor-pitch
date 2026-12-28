package com.northfield.cantorpitch.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.cantorpitch.BuildConfig
import com.northfield.cantorpitch.audio.LiveMicCaptureEngine
import com.northfield.cantorpitch.audio.LowLatencyDroneSynthesizer
import com.northfield.cantorpitch.data.ai.VocalCoachRepository
import com.northfield.cantorpitch.data.billing.BillingUiState
import com.northfield.cantorpitch.data.billing.PlayBillingRepository
import com.northfield.cantorpitch.data.export.DossierExportManager
import com.northfield.cantorpitch.data.export.ExportResult
import com.northfield.cantorpitch.data.local.CantorDatabase
import com.northfield.cantorpitch.data.local.PracticeTakeEntity
import com.northfield.cantorpitch.data.local.VocalProfileEntity
import com.northfield.cantorpitch.data.local.toDomain
import com.northfield.cantorpitch.data.local.toEntity
import com.northfield.cantorpitch.data.prefs.ConservatoryPreferences
import com.northfield.cantorpitch.data.prefs.ConservatoryPreferencesStore
import com.northfield.cantorpitch.data.sync.CloudAuthState
import com.northfield.cantorpitch.data.sync.CloudVaultRepository
import com.northfield.cantorpitch.domain.dsp.ContourAndVibratoEngine
import com.northfield.cantorpitch.domain.dsp.ExerciseSignalConfig
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.dsp.YinPitchTracker
import com.northfield.cantorpitch.domain.export.CsvAndTextSanitizer
import com.northfield.cantorpitch.domain.model.AiCoachDiagnostic
import com.northfield.cantorpitch.domain.model.PitchFrame
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import com.northfield.cantorpitch.domain.model.ScaleTemperament
import com.northfield.cantorpitch.domain.model.ThemePreference
import com.northfield.cantorpitch.domain.model.VibratoMetrics
import com.northfield.cantorpitch.domain.model.VocalExercisePreset
import com.northfield.cantorpitch.domain.range.VocalRangeMapper
import com.northfield.cantorpitch.widget.CantorStreakWidget
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CantorPitchViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val database = CantorDatabase.getInstance(appContext)
    private val prefsStore = ConservatoryPreferencesStore(appContext)
    private val billingRepo = PlayBillingRepository(appContext)
    private val coachRepo = VocalCoachRepository(appContext)
    private val cloudRepo = CloudVaultRepository(appContext)
    private val exportManager = DossierExportManager(appContext)
    private val droneSynth = LowLatencyDroneSynthesizer()
    private val micEngine = LiveMicCaptureEngine()
    private val yinTracker = YinPitchTracker()

    private val initialTab = savedStateHandle.get<String>("active_tab")
        ?.let { runCatching { ConservatoryTab.valueOf(it) }.getOrNull() }
        ?: ConservatoryTab.STAGE
    private val initialPreset = savedStateHandle.get<String>("selected_preset")
        ?.let { runCatching { VocalExercisePreset.valueOf(it) }.getOrNull() }
        ?: VocalExercisePreset.OPERATIC_VIBRATO
    private val initialTargetMidi = savedStateHandle.get<Int>("target_midi") ?: initialPreset.targetMidi
    private val initialDroneMidi = savedStateHandle.get<Int>("drone_midi") ?: initialTargetMidi

    private val activeTabFlow = MutableStateFlow(initialTab)
    private val stageFlow = MutableStateFlow(
        StageHudState(
            selectedPreset = initialPreset,
            targetMidi = initialTargetMidi,
            droneMidi = initialDroneMidi,
        ),
    )
    private val rangeFlow = MutableStateFlow(RangeCalibrationState())
    private val aiCoachFlow = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    private val showPaywallFlow = MutableStateFlow(savedStateHandle.get<Boolean>("show_paywall") == true)
    private val pendingExportFlow = MutableStateFlow<ExportResult?>(null)
    private val bannerMessageFlow = MutableStateFlow<String?>(null)

    private val contourLock = Any()
    private val rawCentsRing = ArrayDeque<Double>(128)
    private val smoothedCentsRing = ArrayDeque<Double>(128)
    private var demoLoopJob: Job? = null
    private var elapsedDemoSec = 0.0

    val uiState: StateFlow<CantorUiState> = combine(
        activeTabFlow,
        prefsStore.preferencesFlow,
        stageFlow,
        rangeFlow,
        database.practiceTakeDao().observeAll(),
        billingRepo.state,
        cloudRepo.authState,
        aiCoachFlow,
        showPaywallFlow,
        pendingExportFlow,
        bannerMessageFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val takeEntities = values[4] as List<PracticeTakeEntity>
        CantorUiState(
            activeTab = values[0] as ConservatoryTab,
            prefs = values[1] as ConservatoryPreferences,
            stage = values[2] as StageHudState,
            range = values[3] as RangeCalibrationState,
            takes = takeEntities.map { it.toDomain() },
            billing = values[5] as BillingUiState,
            cloudAuth = values[6] as CloudAuthState,
            aiCoach = values[7] as AiCoachUiState,
            showPaywallSheet = values[8] as Boolean,
            pendingExport = values[9] as ExportResult?,
            bannerMessage = values[10] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CantorUiState(),
    )

    init {
        billingRepo.startConnection()
        observeSavedProfile()
        observeLatestCoachReport()
        observeBillingDebugSync()
        observeDronePlaying()
        startDemoSignalLoop()
    }

    fun selectTab(tab: ConservatoryTab) {
        activeTabFlow.value = tab
        savedStateHandle["active_tab"] = tab.name
    }

    fun handleLaunchDestination(dest: String?) {
        when (dest) {
            "range" -> selectTab(ConservatoryTab.RANGE)
            "vault" -> selectTab(ConservatoryTab.VAULT)
            "studio" -> selectTab(ConservatoryTab.STUDIO)
            "stage" -> selectTab(ConservatoryTab.STAGE)
        }
    }

    fun onAppResumed() {
        billingRepo.onAppResumed()
        cloudRepo.refreshCurrentUser()
    }

    fun selectExercisePreset(preset: VocalExercisePreset) {
        val transposedTarget = (preset.targetMidi + uiState.value.prefs.transpositionSemitones)
            .coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI)
        synchronized(contourLock) {
            rawCentsRing.clear()
            smoothedCentsRing.clear()
        }
        savedStateHandle["selected_preset"] = preset.name
        savedStateHandle["target_midi"] = transposedTarget
        savedStateHandle["drone_midi"] = transposedTarget
        stageFlow.update {
            it.copy(
                selectedPreset = preset,
                targetMidi = transposedTarget,
                droneMidi = transposedTarget,
                contourHistory = emptyList(),
            )
        }
        updateDroneFrequencyIfPlaying(transposedTarget)
    }

    fun stepDroneNote(deltaSemitones: Int) {
        val nextMidi = (stageFlow.value.droneMidi + deltaSemitones)
            .coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI)
        savedStateHandle["target_midi"] = nextMidi
        savedStateHandle["drone_midi"] = nextMidi
        stageFlow.update { it.copy(droneMidi = nextMidi, targetMidi = nextMidi) }
        updateDroneFrequencyIfPlaying(nextMidi)
    }

    fun toggleDrone(midiOverride: Int? = null) {
        val prefs = uiState.value.prefs
        val targetMidi = midiOverride ?: stageFlow.value.droneMidi
        val freq = PitchMath.midiToFrequency(
            midiNote = targetMidi,
            a4Hz = prefs.a4ReferenceHz,
            temperament = prefs.temperament,
        )
        stageFlow.update { it.copy(droneMidi = targetMidi) }
        droneSynth.toggle(freq)
    }

    fun enableLiveMic(granted: Boolean) {
        if (!granted) {
            stageFlow.update { it.copy(isLiveMicActive = false) }
            startDemoSignalLoop()
            return
        }
        demoLoopJob?.cancel()
        stageFlow.update { it.copy(isLiveMicActive = true) }
        micEngine.start(
            onFrame = { pcm -> processAudioSamples(pcm) },
            onError = {
                stageFlow.update { it.copy(isLiveMicActive = false) }
                startDemoSignalLoop()
            },
        )
    }

    fun switchToDemoSignal() {
        micEngine.stop()
        stageFlow.update { it.copy(isLiveMicActive = false) }
        startDemoSignalLoop()
    }

    fun clearContourRibbon() {
        synchronized(contourLock) {
            rawCentsRing.clear()
            smoothedCentsRing.clear()
        }
        stageFlow.update { it.copy(contourHistory = emptyList()) }
    }

    fun updateStudioSetting(setting: StudioSetting) {
        if (setting is StudioSetting.DebugProPreview) {
            if (!BuildConfig.DEBUG) return
            billingRepo.setDebugProPreview(setting.enabled)
        }
        viewModelScope.launch {
            when (setting) {
                is StudioSetting.Tolerance -> prefsStore.setToleranceCents(setting.cents)
                is StudioSetting.A4Reference -> {
                    prefsStore.setA4Reference(setting.hz)
                    updateDroneFrequencyIfPlaying(stageFlow.value.droneMidi)
                }
                is StudioSetting.Temperament -> {
                    prefsStore.setTemperament(setting.temperament)
                    updateDroneFrequencyIfPlaying(stageFlow.value.droneMidi)
                }
                is StudioSetting.Transposition -> {
                    prefsStore.setTranspositionSemitones(setting.semis)
                    val preset = stageFlow.value.selectedPreset
                    val shifted = (preset.targetMidi + setting.semis)
                        .coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI)
                    stageFlow.update { it.copy(targetMidi = shifted, droneMidi = shifted) }
                    updateDroneFrequencyIfPlaying(shifted)
                }
                is StudioSetting.Theme -> prefsStore.setThemePreference(setting.pref)
                is StudioSetting.DynamicColor -> prefsStore.setDynamicColorEnabled(setting.enabled)
                is StudioSetting.DebugProPreview -> prefsStore.setDebugProPreview(setting.enabled)
            }
        }
    }

    fun saveCurrentTake() {
        val currentStage = stageFlow.value
        val prefs = uiState.value.prefs
        val history = currentStage.contourHistory
        val meanCents = if (history.isNotEmpty()) history.map { it.smoothedCentsOffset }.average() else 0.0
        val scoop = ContourAndVibratoEngine.computeOnsetScoop(history.map { it.smoothedCentsOffset })
        val noteName = PitchMath.midiToNoteName(currentStage.targetMidi)
        val take = PracticeTakeRecord(
            id = UUID.randomUUID().toString(),
            title = "$noteName · ${currentStage.selectedPreset.name.lowercase().replace('_', ' ')}",
            targetNote = noteName,
            targetMidi = currentStage.targetMidi,
            createdAtMs = System.currentTimeMillis(),
            durationSec = (history.size / 15).coerceAtLeast(4),
            inBandPercent = currentStage.inBandPercent,
            meanCentsOffset = meanCents,
            vibratoRateHz = currentStage.vibrato.rateHz,
            vibratoExtentCents = currentStage.vibrato.extentCents,
            vibratoRegularityPercent = currentStage.vibrato.regularityPercent,
            onsetScoopCents = scoop,
            toleranceCents = prefs.toleranceCents,
            temperament = prefs.temperament.name,
        )
        viewModelScope.launch {
            database.practiceTakeDao().upsert(take.toEntity())
            prefsStore.recordSessionPractice(
                accuracyPercent = currentStage.inBandPercent.toInt(),
                vibratoHz = currentStage.vibrato.rateHz,
            )
            runCatching { CantorStreakWidget().updateAll(appContext) }
            bannerMessageFlow.value = "take_saved"
        }
    }

    fun deleteTake(id: String) {
        viewModelScope.launch {
            database.practiceTakeDao().deleteById(id)
        }
    }

    fun updateRangeBounds(
        lowDelta: Int = 0,
        highDelta: Int = 0,
        comfortDelta: Int = 0,
    ) {
        rangeFlow.update { current ->
            val nextLow = (current.lowMidi + lowDelta).coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI - 2)
            val nextHigh = (current.highMidi + highDelta)
                .coerceIn(nextLow + 2, PitchMath.MAX_VOCAL_MIDI)
            val nextComfort = (current.comfortCenterMidi + comfortDelta).coerceIn(nextLow, nextHigh)
            val analysis = VocalRangeMapper.analyzeRange(nextLow, nextHigh, nextComfort)
            RangeCalibrationState(nextLow, nextHigh, nextComfort, analysis)
        }
    }

    fun captureCurrentPitchAsLow() {
        val midi = stageFlow.value.latestFrame.midiNote.coerceIn(PitchMath.MIN_VOCAL_MIDI, rangeFlow.value.highMidi - 2)
        rangeFlow.update { current ->
            val comfort = current.comfortCenterMidi.coerceIn(midi, current.highMidi)
            RangeCalibrationState(
                lowMidi = midi,
                highMidi = current.highMidi,
                comfortCenterMidi = comfort,
                analysis = VocalRangeMapper.analyzeRange(midi, current.highMidi, comfort),
            )
        }
    }

    fun captureCurrentPitchAsHigh() {
        val midi = stageFlow.value.latestFrame.midiNote.coerceIn(rangeFlow.value.lowMidi + 2, PitchMath.MAX_VOCAL_MIDI)
        rangeFlow.update { current ->
            val comfort = current.comfortCenterMidi.coerceIn(current.lowMidi, midi)
            RangeCalibrationState(
                lowMidi = current.lowMidi,
                highMidi = midi,
                comfortCenterMidi = comfort,
                analysis = VocalRangeMapper.analyzeRange(current.lowMidi, midi, comfort),
            )
        }
    }

    fun applyFachPreset(fachId: String) {
        val fach = VocalRangeMapper.standardFachs.firstOrNull { it.id == fachId } ?: return
        rangeFlow.value = RangeCalibrationState(
            lowMidi = fach.lowMidi,
            highMidi = fach.highMidi,
            comfortCenterMidi = fach.comfortMidMidi,
            analysis = VocalRangeMapper.analyzeRange(fach.lowMidi, fach.highMidi, fach.comfortMidMidi),
        )
    }

    fun saveVocalProfile() {
        val r = rangeFlow.value
        viewModelScope.launch {
            database.vocalProfileDao().upsert(
                VocalProfileEntity(
                    id = "primary",
                    lowMidi = r.lowMidi,
                    highMidi = r.highMidi,
                    comfortCenterMidi = r.comfortCenterMidi,
                    detectedFachId = r.analysis.detectedFach.id,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
            bannerMessageFlow.value = "profile_saved"
        }
    }

    fun runAiCoachDiagnostic() {
        if (!uiState.value.billing.isProUnlocked) {
            showPaywallFlow.value = true
            return
        }
        viewModelScope.launch {
            aiCoachFlow.value = AiCoachUiState.Loading
            val report = runCatching {
                coachRepo.generateCoachDiagnostic(
                    takes = uiState.value.takes,
                    rangeAnalysis = rangeFlow.value.analysis,
                )
            }
            report.onSuccess { diagnostic ->
                database.aiCoachReportDao().upsert(diagnostic.toEntity())
                aiCoachFlow.value = AiCoachUiState.Ready(diagnostic)
            }.onFailure { err ->
                aiCoachFlow.value = AiCoachUiState.Error(err.message ?: "Diagnostic unavailable")
            }
        }
    }

    fun exportVault(format: ExportFormat) {
        if (format == ExportFormat.PDF_DOSSIER && !uiState.value.billing.isProUnlocked) {
            showPaywallFlow.value = true
            return
        }
        viewModelScope.launch {
            pendingExportFlow.value = when (format) {
                ExportFormat.CSV -> exportManager.exportCsv(uiState.value.takes)
                ExportFormat.JSON -> exportManager.exportJsonBackup(uiState.value.takes)
                ExportFormat.RANGE_TEXT -> exportManager.exportRangeTextSummary(
                    analysis = rangeFlow.value.analysis,
                    a4Hz = uiState.value.prefs.a4ReferenceHz,
                )
                ExportFormat.PDF_DOSSIER -> exportManager.exportPdfDossier(
                    takes = uiState.value.takes,
                    analysis = rangeFlow.value.analysis,
                    a4Hz = uiState.value.prefs.a4ReferenceHz,
                )
            }
        }
    }

    fun importBackupUri(uri: Uri) {
        viewModelScope.launch {
            val rawBytes = withContext(Dispatchers.IO) {
                runCatching {
                    appContext.contentResolver.openInputStream(uri)?.use { stream ->
                        val out = ByteArrayOutputStream()
                        val buf = ByteArray(8192)
                        var total = 0
                        val limit = CsvAndTextSanitizer.MAX_IMPORT_BYTES + 1
                        while (total < limit) {
                            val read = stream.read(buf, 0, minOf(buf.size, limit - total))
                            if (read <= 0) break
                            out.write(buf, 0, read)
                            total += read
                        }
                        out.toByteArray()
                    }
                }.getOrNull()
            }
            if (rawBytes == null) {
                bannerMessageFlow.value = "import_error"
                return@launch
            }
            val parsed = CsvAndTextSanitizer.decodeBackupJson(rawBytes)
            parsed.onSuccess { takes ->
                database.practiceTakeDao().upsertAll(takes.map { it.toEntity() })
                bannerMessageFlow.value = "import_ok:${takes.size}"
            }.onFailure {
                bannerMessageFlow.value = "import_error"
            }
        }
    }

    fun openPaywall() {
        showPaywallFlow.value = true
        savedStateHandle["show_paywall"] = true
    }

    fun dismissPaywall() {
        showPaywallFlow.value = false
        savedStateHandle["show_paywall"] = false
    }

    fun launchPurchase(
        activity: Activity?,
        productId: String,
    ) {
        billingRepo.launchPurchaseFlow(activity, productId)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity?) {
        viewModelScope.launch {
            cloudRepo.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        cloudRepo.signOut()
    }

    fun syncCloudVault() {
        if (!uiState.value.billing.isProUnlocked) {
            showPaywallFlow.value = true
            return
        }
        viewModelScope.launch {
            val latestReport = (aiCoachFlow.value as? AiCoachUiState.Ready)?.report
            val ok = cloudRepo.syncVault(
                takes = uiState.value.takes,
                rangeAnalysis = rangeFlow.value.analysis,
                prefs = uiState.value.prefs,
                latestDiagnostic = latestReport,
            )
            if (ok) {
                prefsStore.markSynced(System.currentTimeMillis())
            }
        }
    }

    fun consumePendingExport() {
        pendingExportFlow.value = null
    }

    fun clearBanner() {
        bannerMessageFlow.value = null
    }

    private fun observeSavedProfile() {
        viewModelScope.launch {
            database.vocalProfileDao().observePrimary().collect { entity ->
                if (entity != null) {
                    rangeFlow.value = RangeCalibrationState(
                        lowMidi = entity.lowMidi,
                        highMidi = entity.highMidi,
                        comfortCenterMidi = entity.comfortCenterMidi,
                        analysis = VocalRangeMapper.analyzeRange(
                            entity.lowMidi,
                            entity.highMidi,
                            entity.comfortCenterMidi,
                        ),
                    )
                }
            }
        }
    }

    private fun observeLatestCoachReport() {
        viewModelScope.launch {
            database.aiCoachReportDao().observeRecent().collect { list ->
                val latest = list.firstOrNull()?.toDomain()
                if (latest != null && aiCoachFlow.value is AiCoachUiState.Idle) {
                    aiCoachFlow.value = AiCoachUiState.Ready(latest)
                }
            }
        }
    }

    private fun observeBillingDebugSync() {
        viewModelScope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                if (BuildConfig.DEBUG) {
                    billingRepo.setDebugProPreview(prefs.debugProPreview)
                }
            }
        }
    }

    private fun observeDronePlaying() {
        viewModelScope.launch {
            droneSynth.isPlaying.collect { playing ->
                stageFlow.update { it.copy(isDronePlaying = playing) }
            }
        }
    }

    private fun startDemoSignalLoop() {
        demoLoopJob?.cancel()
        demoLoopJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive && !stageFlow.value.isLiveMicActive) {
                val prefs = uiState.value.prefs
                val preset = stageFlow.value.selectedPreset
                val samples = ContourAndVibratoEngine.synthesizeExerciseFrame(
                    ExerciseSignalConfig(
                        preset = preset,
                        elapsedSec = elapsedDemoSec,
                        a4Hz = prefs.a4ReferenceHz,
                        temperament = prefs.temperament,
                        transpositionSemitones = prefs.transpositionSemitones,
                    ),
                )
                elapsedDemoSec += 0.045
                processAudioSamples(samples)
                delay(45L)
            }
        }
    }

    private fun processAudioSamples(samples: FloatArray) {
        val prefs = uiState.value.prefs
        val estimate = yinTracker.detectPitch(samples) ?: return
        val (nearestMidi, rawCents) = PitchMath.nearestMidiAndCents(
            measuredHz = estimate.frequencyHz,
            a4Hz = prefs.a4ReferenceHz,
            temperament = prefs.temperament,
        )
        val (smoothedCents, vibrato) = synchronized(contourLock) {
            if (rawCentsRing.size >= 110) rawCentsRing.removeFirst()
            rawCentsRing.addLast(rawCents)
            val smoothed = ContourAndVibratoEngine.smoothLatestCent(rawCentsRing.toList())
            if (smoothedCentsRing.size >= 110) smoothedCentsRing.removeFirst()
            smoothedCentsRing.addLast(smoothed)
            val vib = ContourAndVibratoEngine.extractVibrato(smoothedCentsRing.toList(), frameRateHz = 22.0)
            smoothed to vib
        }

        val inTolerance = abs(smoothedCents) <= prefs.toleranceCents
        val frame = PitchFrame(
            timestampMs = System.currentTimeMillis(),
            frequencyHz = estimate.frequencyHz,
            midiNote = nearestMidi,
            noteName = PitchMath.midiToNoteName(nearestMidi),
            rawCentsOffset = rawCents,
            smoothedCentsOffset = smoothedCents,
            confidence = estimate.confidence,
            inTolerance = inTolerance,
        )

        stageFlow.update { current ->
            val updatedHistory = (current.contourHistory + frame).takeLast(110)
            val inBandPct = if (updatedHistory.isEmpty()) {
                100.0
            } else {
                (updatedHistory.count { it.inTolerance } * 100.0) / updatedHistory.size
            }
            current.copy(
                latestFrame = frame,
                contourHistory = updatedHistory,
                vibrato = vibrato,
                inBandPercent = inBandPct,
            )
        }
    }

    private fun updateDroneFrequencyIfPlaying(midiNote: Int) {
        if (droneSynth.isPlaying.value) {
            val prefs = uiState.value.prefs
            val freq = PitchMath.midiToFrequency(
                midiNote = midiNote,
                a4Hz = prefs.a4ReferenceHz,
                temperament = prefs.temperament,
            )
            droneSynth.setFrequency(freq)
        }
    }

    override fun onCleared() {
        super.onCleared()
        demoLoopJob?.cancel()
        micEngine.release()
        droneSynth.release()
    }
}

enum class ConservatoryTab {
    STAGE,
    RANGE,
    VAULT,
    STUDIO,
}

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class Ready(val report: AiCoachDiagnostic) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

data class StageHudState(
    val isLiveMicActive: Boolean = false,
    val selectedPreset: VocalExercisePreset = VocalExercisePreset.OPERATIC_VIBRATO,
    val targetMidi: Int = 67,
    val latestFrame: PitchFrame = PitchFrame(
        timestampMs = 0L,
        frequencyHz = 392.0,
        midiNote = 67,
        noteName = "G4",
        rawCentsOffset = 0.0,
        smoothedCentsOffset = 0.0,
        confidence = 0.96,
        inTolerance = true,
    ),
    val contourHistory: List<PitchFrame> = emptyList(),
    val vibrato: VibratoMetrics = VibratoMetrics(
        rateHz = 5.8,
        extentCents = 34.0,
        regularityPercent = 89.0,
        isActive = true,
    ),
    val inBandPercent: Double = 88.0,
    val isDronePlaying: Boolean = false,
    val droneMidi: Int = 67,
)

data class RangeCalibrationState(
    val lowMidi: Int = 48,
    val highMidi: Int = 72,
    val comfortCenterMidi: Int = 60,
    val analysis: RangeAnalysis = VocalRangeMapper.analyzeRange(48, 72, 60),
)

data class CantorUiState(
    val activeTab: ConservatoryTab = ConservatoryTab.STAGE,
    val prefs: ConservatoryPreferences = ConservatoryPreferences(),
    val stage: StageHudState = StageHudState(),
    val range: RangeCalibrationState = RangeCalibrationState(),
    val takes: List<PracticeTakeRecord> = emptyList(),
    val billing: BillingUiState = BillingUiState(),
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val aiCoach: AiCoachUiState = AiCoachUiState.Idle,
    val showPaywallSheet: Boolean = false,
    val pendingExport: ExportResult? = null,
    val bannerMessage: String? = null,
)

sealed interface StudioSetting {
    data class Tolerance(val cents: Int) : StudioSetting
    data class A4Reference(val hz: Double) : StudioSetting
    data class Temperament(val temperament: ScaleTemperament) : StudioSetting
    data class Transposition(val semis: Int) : StudioSetting
    data class Theme(val pref: ThemePreference) : StudioSetting
    data class DynamicColor(val enabled: Boolean) : StudioSetting
    data class DebugProPreview(val enabled: Boolean) : StudioSetting
}

enum class ExportFormat {
    CSV,
    JSON,
    RANGE_TEXT,
    PDF_DOSSIER,
}
