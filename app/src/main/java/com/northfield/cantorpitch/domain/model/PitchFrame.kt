package com.northfield.cantorpitch.domain.model

import kotlinx.serialization.Serializable

data class PitchFrame(
    val timestampMs: Long,
    val frequencyHz: Double,
    val midiNote: Int,
    val noteName: String,
    val rawCentsOffset: Double,
    val smoothedCentsOffset: Double,
    val confidence: Double,
    val inTolerance: Boolean,
)

enum class AppTier {
    FREE,
    PRO,
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class ScaleTemperament {
    EQUAL,
    JUST,
    PYTHAGOREAN,
}

enum class VocalExercisePreset(
    val targetMidi: Int,
    val vibratoRateHz: Double,
    val vibratoExtentCents: Double,
    val onsetScoopCents: Double,
) {
    BELTED_SUSTAIN(
        targetMidi = 69,
        vibratoRateHz = 5.4,
        vibratoExtentCents = 24.0,
        onsetScoopCents = -6.0,
    ),
    PASSAGGIO_GLIDE(
        targetMidi = 65,
        vibratoRateHz = 5.9,
        vibratoExtentCents = 32.0,
        onsetScoopCents = -14.0,
    ),
    OPERATIC_VIBRATO(
        targetMidi = 67,
        vibratoRateHz = 5.8,
        vibratoExtentCents = 42.0,
        onsetScoopCents = -3.0,
    ),
    SCOOP_ONSET(
        targetMidi = 64,
        vibratoRateHz = 4.9,
        vibratoExtentCents = 18.0,
        onsetScoopCents = -38.0,
    ),
}

data class VibratoMetrics(
    val rateHz: Double = 0.0,
    val extentCents: Double = 0.0,
    val regularityPercent: Double = 0.0,
    val isActive: Boolean = false,
)

data class FachProfile(
    val id: String,
    val displayName: String,
    val lowMidi: Int,
    val highMidi: Int,
    val primoPassaggioMidi: Int,
    val secondoPassaggioMidi: Int,
    val comfortMidMidi: Int,
)

data class RangeAnalysis(
    val lowMidi: Int,
    val highMidi: Int,
    val comfortCenterMidi: Int,
    val semitoneSpan: Int,
    val octaveSpan: Double,
    val detectedFach: FachProfile,
    val primoPassaggioNote: String,
    val secondoPassaggioNote: String,
)

@Serializable
data class PracticeTakeRecord(
    val id: String,
    val title: String,
    val targetNote: String,
    val targetMidi: Int,
    val createdAtMs: Long,
    val durationSec: Int,
    val inBandPercent: Double,
    val meanCentsOffset: Double,
    val vibratoRateHz: Double,
    val vibratoExtentCents: Double,
    val vibratoRegularityPercent: Double,
    val onsetScoopCents: Double,
    val toleranceCents: Int,
    val temperament: String = ScaleTemperament.EQUAL.name,
)

@Serializable
data class AiCoachDiagnostic(
    val id: String,
    val createdAtMs: Long,
    val diagnosisTitle: String,
    val summary: String,
    val scoopFindings: String,
    val vibratoAssessment: String,
    val warmupDrillTitle: String,
    val warmupSteps: List<String>,
    val isPreviewFallback: Boolean,
)

@Serializable
data class TakeBackupPayload(
    val version: Int = 1,
    val exportedAtMs: Long,
    val takes: List<PracticeTakeRecord>,
)
