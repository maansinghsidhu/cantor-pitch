package com.northfield.cantorpitch.domain.dsp

import com.northfield.cantorpitch.domain.model.ScaleTemperament
import com.northfield.cantorpitch.domain.model.VibratoMetrics
import com.northfield.cantorpitch.domain.model.VocalExercisePreset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object ContourAndVibratoEngine {
    private val sgWeights5 = doubleArrayOf(-3.0, 12.0, 17.0, 12.0, -3.0)
    private const val SG_DIVISOR_5 = 35.0
    private const val VIBRATO_MIN_HZ = 4.2
    private const val VIBRATO_MAX_HZ = 7.6

    fun smoothLatestCent(history: List<Double>): Double {
        if (history.isEmpty()) return 0.0
        if (history.size < 5) return history.average()
        val tail = history.takeLast(5)
        var acc = 0.0
        for (i in 0 until 5) {
            acc += tail[i] * sgWeights5[i]
        }
        return acc / SG_DIVISOR_5
    }

    fun smoothContour(rawCents: List<Double>): List<Double> {
        if (rawCents.size < 5) return rawCents
        return rawCents.indices.map { idx ->
            when {
                idx < 2 -> rawCents.subList(0, minOf(3, rawCents.size)).average()
                idx > rawCents.lastIndex - 2 -> {
                    val start = maxOf(0, rawCents.lastIndex - 2)
                    rawCents.subList(start, rawCents.size).average()
                }
                else -> {
                    var acc = 0.0
                    for (k in -2..2) {
                        acc += rawCents[idx + k] * sgWeights5[k + 2]
                    }
                    acc / SG_DIVISOR_5
                }
            }
        }
    }

    fun extractVibrato(
        smoothedCents: List<Double>,
        frameRateHz: Double = 30.0,
    ): VibratoMetrics {
        if (smoothedCents.size < 20 || frameRateHz <= 0.0) {
            return VibratoMetrics()
        }
        val window = smoothedCents.takeLast(minOf(smoothedCents.size, 60))
        val mean = window.average()
        val detrended = window.map { it - mean }

        var bestRate = 0.0
        var bestMag = 0.0
        var totalEnergy = 0.0
        for (value in detrended) {
            totalEnergy += value * value
        }
        if (totalEnergy < 1e-6) return VibratoMetrics()

        var freq = VIBRATO_MIN_HZ
        while (freq <= VIBRATO_MAX_HZ + 1e-6) {
            var real = 0.0
            var imag = 0.0
            for (i in detrended.indices) {
                val angle = 2.0 * PI * freq * i / frameRateHz
                real += detrended[i] * cos(angle)
                imag -= detrended[i] * sin(angle)
            }
            val mag = hypot(real, imag) * 2.0 / detrended.size
            if (mag > bestMag) {
                bestMag = mag
                bestRate = freq
            }
            freq += 0.2
        }

        val rmsDeviation = sqrt(totalEnergy / detrended.size)
        val extentCents = maxOf(bestMag, rmsDeviation * 1.414)
        val sinusoidalRatio = ((bestMag / 1.414) / maxOf(rmsDeviation, 0.5)).coerceIn(0.0, 1.0)
        val isActive = extentCents >= 10.0 && bestRate in VIBRATO_MIN_HZ..VIBRATO_MAX_HZ
        val regularity = if (isActive) (sinusoidalRatio * 100.0).coerceIn(35.0, 99.0) else 0.0

        return VibratoMetrics(
            rateHz = if (isActive) bestRate else 0.0,
            extentCents = extentCents,
            regularityPercent = regularity,
            isActive = isActive,
        )
    }

    fun synthesizeExerciseFrame(config: ExerciseSignalConfig): FloatArray {
        val preset = config.preset
        val phrasePos = config.elapsedSec % 6.0
        val glideSemis = when (preset) {
            VocalExercisePreset.PASSAGGIO_GLIDE -> ((phrasePos / 6.0) * 7.0) - 3.5
            else -> 0.0
        }
        val scoopDecay = if (phrasePos < 0.7) {
            preset.onsetScoopCents * (1.0 - phrasePos / 0.7)
        } else {
            0.0
        }
        val vibratoMod = preset.vibratoExtentCents * sin(2.0 * PI * preset.vibratoRateHz * config.elapsedSec)
        val totalCentsOffset = glideSemis * 100.0 + scoopDecay + vibratoMod

        val baseFreq = PitchMath.midiToFrequency(
            midiNote = preset.targetMidi + config.transpositionSemitones,
            a4Hz = config.a4Hz,
            temperament = config.temperament,
        )
        val instantaneousFreq = baseFreq * 2.0.pow(totalCentsOffset / 1200.0)

        return FloatArray(config.sampleCount) { i ->
            val t = config.elapsedSec + i.toDouble() / config.sampleRateHz
            val phase = 2.0 * PI * instantaneousFreq * t
            val fundamental = 0.62 * sin(phase)
            val second = 0.24 * sin(phase * 2.0)
            val third = 0.10 * sin(phase * 3.0)
            (fundamental + second + third).toFloat()
        }
    }

    fun computeOnsetScoop(smoothedCents: List<Double>): Double {
        if (smoothedCents.size < 10) return 0.0
        val onsetAvg = smoothedCents.take(5).average()
        val steadyAvg = smoothedCents.drop(5).average()
        return abs(onsetAvg - steadyAvg).let { delta ->
            if (onsetAvg < steadyAvg) -delta else delta
        }
    }
}

data class ExerciseSignalConfig(
    val preset: VocalExercisePreset,
    val elapsedSec: Double,
    val a4Hz: Double,
    val temperament: ScaleTemperament,
    val transpositionSemitones: Int,
    val sampleCount: Int = 1024,
    val sampleRateHz: Int = 48_000,
)
