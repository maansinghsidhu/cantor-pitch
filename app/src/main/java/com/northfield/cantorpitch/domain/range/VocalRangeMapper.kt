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
            lowMidi = 60,
            highMidi = 89,
            primoPassaggioMidi = 64,
            secondoPassaggioMidi = 78,
            comfortMidMidi = 73,
        ),
        FachProfile(
            id = "lyric_soprano",
            displayName = "Lyric Soprano",
            lowMidi = 59,
            highMidi = 84,
            primoPassaggioMidi = 64,
            secondoPassaggioMidi = 77,
            comfortMidMidi = 71,
        ),
        FachProfile(
            id = "mezzo_soprano",
            displayName = "Dramatic Mezzo-Soprano",
            lowMidi = 55,
            highMidi = 81,
            primoPassaggioMidi = 62,
            secondoPassaggioMidi = 74,
            comfortMidMidi = 67,
        ),
        FachProfile(
            id = "contralto",
            displayName = "Contralto",
            lowMidi = 52,
            highMidi = 77,
            primoPassaggioMidi = 60,
            secondoPassaggioMidi = 72,
            comfortMidMidi = 64,
        ),
        FachProfile(
            id = "lyric_tenor",
            displayName = "Lyric Tenor",
            lowMidi = 48,
            highMidi = 72,
            primoPassaggioMidi = 60,
            secondoPassaggioMidi = 65,
            comfortMidMidi = 61,
        ),
        FachProfile(
            id = "dramatic_tenor",
            displayName = "Dramatic Tenor",
            lowMidi = 46,
            highMidi = 70,
            primoPassaggioMidi = 58,
            secondoPassaggioMidi = 63,
            comfortMidMidi = 59,
        ),
        FachProfile(
            id = "lyric_baritone",
            displayName = "Lyric Baritone",
            lowMidi = 43,
            highMidi = 68,
            primoPassaggioMidi = 55,
            secondoPassaggioMidi = 62,
            comfortMidMidi = 56,
        ),
        FachProfile(
            id = "bass_baritone",
            displayName = "Bass-Baritone",
            lowMidi = 40,
            highMidi = 64,
            primoPassaggioMidi = 53,
            secondoPassaggioMidi = 59,
            comfortMidMidi = 52,
        ),
        FachProfile(
            id = "basso_profundo",
            displayName = "Basso Profundo",
            lowMidi = 36,
            highMidi = 60,
            primoPassaggioMidi = 50,
            secondoPassaggioMidi = 57,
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
