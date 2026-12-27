package com.northfield.cantorpitch.domain.range

import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.model.FachProfile
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import kotlin.math.abs

object VocalRangeMapper {
    val standardFachs: List<FachProfile> = listOf(
        FachProfile(
            id = "coloratura_soprano",
            displayName = "Coloratura Soprano",
            lowMidi = 60, // C4
            highMidi = 89, // F6
            primoPassaggioMidi = 64, // E4
            secondoPassaggioMidi = 78, // F#5
            comfortMidMidi = 73,
        ),
        FachProfile(
            id = "lyric_soprano",
            displayName = "Lyric Soprano",
            lowMidi = 59, // B3
            highMidi = 84, // C6
            primoPassaggioMidi = 64, // E4
            secondoPassaggioMidi = 77, // F5
            comfortMidMidi = 71,
        ),
        FachProfile(
            id = "mezzo_soprano",
            displayName = "Dramatic Mezzo-Soprano",
            lowMidi = 55, // G3
            highMidi = 81, // A5
            primoPassaggioMidi = 62, // D4
            secondoPassaggioMidi = 74, // D5
            comfortMidMidi = 67,
        ),
        FachProfile(
            id = "contralto",
            displayName = "Contralto",
            lowMidi = 52, // E3
            highMidi = 77, // F5
            primoPassaggioMidi = 60, // C4
            secondoPassaggioMidi = 72, // C5
            comfortMidMidi = 64,
        ),
        FachProfile(
            id = "lyric_tenor",
            displayName = "Lyric Tenor",
            lowMidi = 48, // C3
            highMidi = 72, // C5
            primoPassaggioMidi = 60, // C4
            secondoPassaggioMidi = 65, // F4
            comfortMidMidi = 61,
        ),
        FachProfile(
            id = "dramatic_tenor",
            displayName = "Dramatic Tenor",
            lowMidi = 46, // A#2
            highMidi = 70, // A#4
            primoPassaggioMidi = 58, // A#3
            secondoPassaggioMidi = 63, // D#4
            comfortMidMidi = 59,
        ),
        FachProfile(
            id = "lyric_baritone",
            displayName = "Lyric Baritone",
            lowMidi = 43, // G2
            highMidi = 68, // G#4
            primoPassaggioMidi = 55, // G3
            secondoPassaggioMidi = 62, // D4
            comfortMidMidi = 56,
        ),
        FachProfile(
            id = "bass_baritone",
            displayName = "Bass-Baritone",
            lowMidi = 40, // E2
            highMidi = 64, // E4
            primoPassaggioMidi = 53, // F3
            secondoPassaggioMidi = 59, // B3
            comfortMidMidi = 52,
        ),
        FachProfile(
            id = "basso_profundo",
            displayName = "Basso Profundo",
            lowMidi = 36, // C2
            highMidi = 60, // C4
            primoPassaggioMidi = 50, // D3
            secondoPassaggioMidi = 57, // A3
            comfortMidMidi = 48,
        ),
    )

    fun analyzeRange(
        lowMidi: Int,
        highMidi: Int,
        comfortCenterMidi: Int? = null,
    ): RangeAnalysis {
        val safeLow = minOf(lowMidi, highMidi).coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI)
        val safeHigh = maxOf(lowMidi, highMidi).coerceIn(PitchMath.MIN_VOCAL_MIDI, PitchMath.MAX_VOCAL_MIDI)
        val computedComfort = comfortCenterMidi?.coerceIn(safeLow, safeHigh) ?: ((safeLow + safeHigh) / 2)
        val span = safeHigh - safeLow
        val octaves = span / 12.0

        val bestFach = standardFachs.minByOrNull { fach ->
            abs(fach.lowMidi - safeLow) +
                abs(fach.highMidi - safeHigh) +
                abs(fach.comfortMidMidi - computedComfort) * 2
        } ?: standardFachs.first()

        return RangeAnalysis(
            lowMidi = safeLow,
            highMidi = safeHigh,
            comfortCenterMidi = computedComfort,
            semitoneSpan = span,
            octaveSpan = octaves,
            detectedFach = bestFach,
            primoPassaggioNote = PitchMath.midiToNoteName(bestFach.primoPassaggioMidi),
            secondoPassaggioNote = PitchMath.midiToNoteName(bestFach.secondoPassaggioMidi),
        )
    }
}
