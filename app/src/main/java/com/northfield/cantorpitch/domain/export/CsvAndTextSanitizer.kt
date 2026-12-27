package com.northfield.cantorpitch.domain.export

import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import com.northfield.cantorpitch.domain.model.TakeBackupPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

object CsvAndTextSanitizer {
    const val MAX_IMPORT_BYTES = 1_000_000
    const val MAX_IMPORT_TAKES = 500

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.replace("\r\n", " ").replace('\n', ' ')
        val needsPrefix = trimmed.isNotEmpty() &&
            when (trimmed.first()) {
                '=', '+', '-', '@', '\t', '\r' -> true
                else -> false
            }
        val guarded = if (needsPrefix) "'$trimmed" else trimmed
        val escapedQuotes = guarded.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun buildTakesCsv(takes: List<PracticeTakeRecord>): String {
        val header = listOf(
            "id",
            "title",
            "target_note",
            "duration_sec",
            "in_band_pct",
            "mean_cents",
            "vibrato_hz",
            "vibrato_extent_cents",
            "vibrato_regularity_pct",
            "onset_scoop_cents",
            "tolerance_cents",
            "temperament",
        ).joinToString(",")

        val rows = takes.map { take ->
            listOf(
                take.id,
                take.title,
                take.targetNote,
                take.durationSec.toString(),
                String.format(Locale.US, "%.1f", take.inBandPercent),
                String.format(Locale.US, "%.1f", take.meanCentsOffset),
                String.format(Locale.US, "%.2f", take.vibratoRateHz),
                String.format(Locale.US, "%.1f", take.vibratoExtentCents),
                String.format(Locale.US, "%.1f", take.vibratoRegularityPercent),
                String.format(Locale.US, "%.1f", take.onsetScoopCents),
                take.toleranceCents.toString(),
                take.temperament,
            ).joinToString(",") { cell -> sanitizeCsvCell(cell) }
        }

        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildRangeSummaryText(
        analysis: RangeAnalysis,
        a4Hz: Double,
    ): String {
        val lowNote = PitchMath.midiToNoteName(analysis.lowMidi)
        val highNote = PitchMath.midiToNoteName(analysis.highMidi)
        val comfortNote = PitchMath.midiToNoteName(analysis.comfortCenterMidi)
        return buildString {
            appendLine("CantorPitch Vocal Range & Fach Summary")
            appendLine("Classified Fach: ${analysis.detectedFach.displayName}")
            appendLine("Full Range: $lowNote – $highNote (${analysis.semitoneSpan} semitones)")
            appendLine("Comfort Tessitura Center: $comfortNote")
            appendLine("Primo Passaggio: ${analysis.primoPassaggioNote}")
            appendLine("Secondo Passaggio: ${analysis.secondoPassaggioNote}")
            appendLine("Concert Tuning Reference: A4 = ${a4Hz.toInt()} Hz")
        }
    }

    fun encodeBackupJson(
        takes: List<PracticeTakeRecord>,
        nowMs: Long,
    ): String {
        val payload = TakeBackupPayload(
            exportedAtMs = nowMs,
            takes = takes.take(MAX_IMPORT_TAKES),
        )
        return json.encodeToString(payload)
    }

    fun decodeBackupJson(rawBytes: ByteArray): Result<List<PracticeTakeRecord>> {
        if (rawBytes.isEmpty() || rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup payload empty or exceeds $MAX_IMPORT_BYTES bytes"))
        }
        return runCatching {
            val payload = json.decodeFromString<TakeBackupPayload>(rawBytes.decodeToString())
            if (payload.takes.size > MAX_IMPORT_TAKES) {
                throw IllegalArgumentException("Backup contains more than $MAX_IMPORT_TAKES takes")
            }
            payload.takes.map { take ->
                take.copy(
                    id = take.id.take(64).ifBlank { "imported_${take.createdAtMs}" },
                    title = take.title.take(120).ifBlank { "Imported Take" },
                    targetNote = take.targetNote.take(8).ifBlank { "A4" },
                )
            }
        }
    }
}
