package com.northfield.cantorpitch.domain.dsp

import com.northfield.cantorpitch.domain.model.ScaleTemperament
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

object PitchMath {
    const val MIN_VOCAL_MIDI = 24 // C1
    const val MAX_VOCAL_MIDI = 107 // B7
    const val DEFAULT_A4_HZ = 440.0

    private val noteNames = arrayOf(
        "C",
        "C#",
        "D",
        "D#",
        "E",
        "F",
        "F#",
        "G",
        "G#",
        "A",
        "A#",
        "B",
    )

    private val justRatios = doubleArrayOf(
        1.0,
        16.0 / 15.0,
        9.0 / 8.0,
        6.0 / 5.0,
        5.0 / 4.0,
        4.0 / 3.0,
        45.0 / 32.0,
        3.0 / 2.0,
        8.0 / 5.0,
        5.0 / 3.0,
        9.0 / 5.0,
        15.0 / 8.0,
    )

    private val pythagoreanRatios = doubleArrayOf(
        1.0,
        256.0 / 243.0,
        9.0 / 8.0,
        32.0 / 27.0,
        81.0 / 64.0,
        4.0 / 3.0,
        729.0 / 512.0,
        3.0 / 2.0,
        128.0 / 81.0,
        27.0 / 16.0,
        16.0 / 9.0,
        243.0 / 128.0,
    )

    fun frequencyToMidiFloat(
        frequencyHz: Double,
        a4Hz: Double = DEFAULT_A4_HZ,
    ): Double {
        if (frequencyHz <= 0.0 || a4Hz <= 0.0) return 69.0
        return 69.0 + 12.0 * (ln(frequencyHz / a4Hz) / ln(2.0))
    }

    fun midiToFrequency(
        midiNote: Int,
        a4Hz: Double = DEFAULT_A4_HZ,
        keyRootMidi: Int = 60,
        temperament: ScaleTemperament = ScaleTemperament.EQUAL,
    ): Double {
        val clampedMidi = midiNote.coerceIn(MIN_VOCAL_MIDI, MAX_VOCAL_MIDI)
        if (temperament == ScaleTemperament.EQUAL) {
            return a4Hz * 2.0.pow((clampedMidi - 69) / 12.0)
        }
        val rootFreq = a4Hz * 2.0.pow((keyRootMidi - 69) / 12.0)
        val semitoneDelta = clampedMidi - keyRootMidi
        val octaveShift = Math.floorDiv(semitoneDelta, 12)
        val degree = Math.floorMod(semitoneDelta, 12)
        val ratio = when (temperament) {
            ScaleTemperament.EQUAL -> 2.0.pow(degree / 12.0)
            ScaleTemperament.JUST -> justRatios[degree]
            ScaleTemperament.PYTHAGOREAN -> pythagoreanRatios[degree]
        }
        return rootFreq * ratio * 2.0.pow(octaveShift.toDouble())
    }

    fun midiToNoteName(midiNote: Int): String {
        val clamped = midiNote.coerceIn(0, 127)
        val octave = (clamped / 12) - 1
        val noteIndex = clamped % 12
        return "${noteNames[noteIndex]}$octave"
    }

    fun centsBetween(
        measuredHz: Double,
        targetHz: Double,
    ): Double {
        if (measuredHz <= 0.0 || targetHz <= 0.0) return 0.0
        return 1200.0 * (ln(measuredHz / targetHz) / ln(2.0))
    }

    fun nearestMidiAndCents(
        measuredHz: Double,
        a4Hz: Double = DEFAULT_A4_HZ,
        temperament: ScaleTemperament = ScaleTemperament.EQUAL,
        keyRootMidi: Int = 60,
    ): Pair<Int, Double> {
        val midiFloat = frequencyToMidiFloat(measuredHz, a4Hz)
        val nearest = midiFloat.roundToInt().coerceIn(MIN_VOCAL_MIDI, MAX_VOCAL_MIDI)
        val targetHz = midiToFrequency(nearest, a4Hz, keyRootMidi, temperament)
        return nearest to centsBetween(measuredHz, targetHz)
    }
}
