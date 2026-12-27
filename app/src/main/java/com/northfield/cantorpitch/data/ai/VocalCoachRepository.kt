package com.northfield.cantorpitch.data.ai

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.model.AiCoachDiagnostic
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID

class VocalCoachRepository(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateCoachDiagnostic(
        takes: List<PracticeTakeRecord>,
        rangeAnalysis: RangeAnalysis,
    ): AiCoachDiagnostic =
        withContext(Dispatchers.IO) {
            val payload = TelemetryPromptPayload(
                classifiedFach = rangeAnalysis.detectedFach.displayName,
                primoPassaggio = rangeAnalysis.primoPassaggioNote,
                secondoPassaggio = rangeAnalysis.secondoPassaggioNote,
                lowNote = PitchMath.midiToNoteName(rangeAnalysis.lowMidi),
                highNote = PitchMath.midiToNoteName(rangeAnalysis.highMidi),
                recentTakes = takes.take(5).map {
                    TakeMetricSummary(
                        note = it.targetNote,
                        inBandPercent = it.inBandPercent,
                        meanCentsOffset = it.meanCentsOffset,
                        vibratoRateHz = it.vibratoRateHz,
                        vibratoExtentCents = it.vibratoExtentCents,
                        onsetScoopCents = it.onsetScoopCents,
                    )
                },
            )

            val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
            if (hasFirebase) {
                val aiResult = runCatching { callGeminiCoach(payload) }.getOrNull()
                if (aiResult != null) {
                    return@withContext aiResult
                }
            }

            buildDeterministicCoachReport(takes, rangeAnalysis)
        }

    private suspend fun callGeminiCoach(payload: TelemetryPromptPayload): AiCoachDiagnostic? {
        val model = Firebase.ai.generativeModel("gemini-2.5-flash")
        val prompt = buildString {
            appendLine("You are an elite vocal pedagogy coach analyzing acoustic pitch & vibrato telemetry.")
            appendLine("Return ONLY valid JSON matching this schema (no markdown fences):")
            appendLine(
                """{"diagnosisTitle":"...","summary":"...","scoopFindings":"...","vibratoAssessment":"...","warmupDrillTitle":"...","warmupSteps":["step 1","step 2","step 3"]}""",
            )
            appendLine("Telemetry JSON:")
            appendLine(json.encodeToString(payload))
        }
        val responseText = model.generateContent(prompt).text?.trim() ?: return null
        val cleaned = responseText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = json.decodeFromString<GeminiCoachJsonResponse>(cleaned)
        return AiCoachDiagnostic(
            id = UUID.randomUUID().toString(),
            createdAtMs = System.currentTimeMillis(),
            diagnosisTitle = parsed.diagnosisTitle,
            summary = parsed.summary,
            scoopFindings = parsed.scoopFindings,
            vibratoAssessment = parsed.vibratoAssessment,
            warmupDrillTitle = parsed.warmupDrillTitle,
            warmupSteps = parsed.warmupSteps.take(4),
            isPreviewFallback = false,
        )
    }

    private fun buildDeterministicCoachReport(
        takes: List<PracticeTakeRecord>,
        rangeAnalysis: RangeAnalysis,
    ): AiCoachDiagnostic {
        val avgScoop = if (takes.isNotEmpty()) takes.map { it.onsetScoopCents }.average() else -12.0
        val avgVibRate = if (takes.isNotEmpty()) takes.map { it.vibratoRateHz }.average() else 5.4
        val avgVibExtent = if (takes.isNotEmpty()) takes.map { it.vibratoExtentCents }.average() else 28.0
        val avgStability = if (takes.isNotEmpty()) takes.map { it.inBandPercent }.average() else 84.0

        val hasScoop = avgScoop < -18.0
        val hasWobble = avgVibRate in 1.0..4.6 || avgVibExtent > 55.0
        val diagnosisTitle = when {
            hasScoop -> "Flat Onset Scoop & Breath Support Calibration"
            hasWobble -> "Slow Vibrato Wobble Stabilization (${String.format(Locale.US, "%.1f", avgVibRate)} Hz)"
            avgStability >= 85.0 -> "Balanced Conservatory Resonance (${rangeAnalysis.detectedFach.displayName})"
            else -> "Passaggio Transition Centering (${rangeAnalysis.primoPassaggioNote}–${rangeAnalysis.secondoPassaggioNote})"
        }

        val scoopText = if (hasScoop) {
            "Average onset starts ${String.format(Locale.US, "%.0f", kotlin.math.abs(avgScoop))} cents flat before settling. Engage silent pre-phonation breath compression before releasing tone."
        } else {
            "Clean vocal onset (${String.format(Locale.US, "%.1f", avgScoop)} cents). Pitch locks promptly inside your tolerance corridor."
        }

        val vibratoText = when {
            avgVibRate < 0.5 -> "Straight-tone phonation detected. Release jaw and pharyngeal tension to invite natural 5.2–6.0 Hz oscillation."
            hasWobble -> "Vibrato speed (${String.format(Locale.US, "%.1f", avgVibRate)} Hz, ±${String.format(Locale.US, "%.0f", avgVibExtent)} cents) trends wide. Energize abdominal support."
            else -> "Healthy conservatory vibrato at ${String.format(Locale.US, "%.1f", avgVibRate)} Hz with ±${String.format(Locale.US, "%.0f", avgVibExtent)} cents extent."
        }

        return AiCoachDiagnostic(
            id = UUID.randomUUID().toString(),
            createdAtMs = System.currentTimeMillis(),
            diagnosisTitle = diagnosisTitle,
            summary = "Analyzed ${takes.size.coerceAtLeast(1)} recent phrase(s) for ${rangeAnalysis.detectedFach.displayName} (${String.format(Locale.US, "%.0f", avgStability)}% in-band stability).",
            scoopFindings = scoopText,
            vibratoAssessment = vibratoText,
            warmupDrillTitle = "5-Minute Conservatory Precision Drill",
            warmupSteps = listOf(
                "1. Straw phonation sirens across ${rangeAnalysis.primoPassaggioNote} to ${rangeAnalysis.secondoPassaggioNote} (90s).",
                "2. Staccato-to-legato fifths on [gi]-[ga] with ±15c tolerance ribbon active (120s).",
                "3. Sustained messa di voce on ${takes.firstOrNull()?.targetNote ?: "A4"} matching drone without onset scoop (90s).",
            ),
            isPreviewFallback = true,
        )
    }
}

@Serializable
private data class TelemetryPromptPayload(
    val classifiedFach: String,
    val primoPassaggio: String,
    val secondoPassaggio: String,
    val lowNote: String,
    val highNote: String,
    val recentTakes: List<TakeMetricSummary>,
)

@Serializable
private data class TakeMetricSummary(
    val note: String,
    val inBandPercent: Double,
    val meanCentsOffset: Double,
    val vibratoRateHz: Double,
    val vibratoExtentCents: Double,
    val onsetScoopCents: Double,
)

@Serializable
private data class GeminiCoachJsonResponse(
    val diagnosisTitle: String,
    val summary: String,
    val scoopFindings: String,
    val vibratoAssessment: String,
    val warmupDrillTitle: String,
    val warmupSteps: List<String>,
)
