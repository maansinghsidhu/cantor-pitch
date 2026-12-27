package com.northfield.cantorpitch.domain.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class YinPitchTracker(
    private val sampleRateHz: Int = 48_000,
    private val minFrequencyHz: Double = 60.0,
    private val maxFrequencyHz: Double = 1400.0,
    private val threshold: Double = 0.16,
) {
    fun detectPitch(samples: FloatArray): YinEstimate? {
        if (samples.size < 256 || computeRms(samples) < 0.008) return null

        val maxLag = min(samples.size / 2, (sampleRateHz / minFrequencyHz).toInt())
        val minLag = max(4, (sampleRateHz / maxFrequencyHz).toInt())
        if (maxLag <= minLag + 2) return null

        val cmnd = buildCmndArray(samples, maxLag)
        val candidateLag = pickBestLag(cmnd, minLag, maxLag) ?: return null
        val refinedLag = parabolicRefine(cmnd, candidateLag)
        val octaveCheckedLag = suppressOctaveJump(samples, cmnd, refinedLag, minLag, maxLag)
        val freq = sampleRateHz / octaveCheckedLag
        return if (freq in minFrequencyHz..maxFrequencyHz) {
            val confidence = (1.0 - cmnd[candidateLag]).coerceIn(0.0, 1.0)
            YinEstimate(frequencyHz = freq, confidence = confidence)
        } else {
            null
        }
    }

    private fun buildCmndArray(
        samples: FloatArray,
        maxLag: Int,
    ): DoubleArray {
        val diff = DoubleArray(maxLag + 1)
        val cmnd = DoubleArray(maxLag + 1)
        cmnd[0] = 1.0
        var runningSum = 0.0
        for (tau in 1..maxLag) {
            var sum = 0.0
            val limit = samples.size - tau
            for (i in 0 until limit) {
                val delta = samples[i].toDouble() - samples[i + tau].toDouble()
                sum += delta * delta
            }
            diff[tau] = sum
            runningSum += sum
            cmnd[tau] = if (runningSum > 0.0) diff[tau] * tau / runningSum else 1.0
        }
        return cmnd
    }

    private fun pickBestLag(
        cmnd: DoubleArray,
        minLag: Int,
        maxLag: Int,
    ): Int? {
        var tau = minLag
        while (tau < maxLag) {
            if (cmnd[tau] < threshold) {
                while (tau + 1 <= maxLag && cmnd[tau + 1] < cmnd[tau]) {
                    tau++
                }
                return tau
            }
            tau++
        }
        var bestLag = minLag
        var bestVal = cmnd[minLag]
        for (i in (minLag + 1)..maxLag) {
            if (cmnd[i] < bestVal) {
                bestVal = cmnd[i]
                bestLag = i
            }
        }
        return if (bestVal < 0.45) bestLag else null
    }

    private fun parabolicRefine(
        cmnd: DoubleArray,
        lag: Int,
    ): Double {
        if (lag <= 1 || lag >= cmnd.lastIndex) return lag.toDouble()
        val s0 = cmnd[lag - 1]
        val s1 = cmnd[lag]
        val s2 = cmnd[lag + 1]
        val denom = 2.0 * (2.0 * s1 - s2 - s0)
        if (kotlin.math.abs(denom) < 1e-9) return lag.toDouble()
        val shift = (s2 - s0) / denom
        return (lag + shift.coerceIn(-0.5, 0.5))
    }

    private fun suppressOctaveJump(
        samples: FloatArray,
        cmnd: DoubleArray,
        lag: Double,
        minLag: Int,
        maxLag: Int,
    ): Double {
        val doubleLag = (lag * 2.0).toInt()
        if (doubleLag in (minLag + 1) until maxLag && cmnd[doubleLag] < 0.25) {
            val baseEnergy = goertzelPower(samples, sampleRateHz / lag)
            val subEnergy = goertzelPower(samples, sampleRateHz / (lag * 2.0))
            if (subEnergy > baseEnergy * 0.45) {
                return parabolicRefine(cmnd, doubleLag)
            }
        }
        val halfLag = floor(lag * 0.5).toInt()
        if (halfLag in (minLag + 1) until maxLag && cmnd[halfLag] < cmnd[lag.toInt()] * 0.72) {
            val hpsHalf = goertzelHpsScore(samples, sampleRateHz / (lag * 0.5))
            val hpsFull = goertzelHpsScore(samples, sampleRateHz / lag)
            if (hpsHalf > hpsFull * 1.15) {
                return parabolicRefine(cmnd, halfLag)
            }
        }
        return lag
    }

    private fun goertzelHpsScore(
        samples: FloatArray,
        fundamentalHz: Double,
    ): Double {
        val f1 = goertzelPower(samples, fundamentalHz)
        val f2 = goertzelPower(samples, fundamentalHz * 2.0)
        val f3 = goertzelPower(samples, fundamentalHz * 3.0)
        return f1 * max(f2, 1e-9) * max(f3, 1e-9)
    }

    private fun goertzelPower(
        samples: FloatArray,
        targetFreqHz: Double,
    ): Double {
        if (targetFreqHz >= sampleRateHz * 0.45) return 0.0
        val omega = 2.0 * PI * targetFreqHz / sampleRateHz
        val coeff = 2.0 * cos(omega)
        var s0: Double
        var s1 = 0.0
        var s2 = 0.0
        for (sample in samples) {
            s0 = sample.toDouble() + coeff * s1 - s2
            s2 = s1
            s1 = s0
        }
        return max(0.0, s1 * s1 + s2 * s2 - coeff * s1 * s2)
    }

    private fun computeRms(samples: FloatArray): Double {
        var sum = 0.0
        for (sample in samples) {
            val d = sample.toDouble()
            sum += d * d
        }
        return sqrt(sum / samples.size)
    }
}

data class YinEstimate(
    val frequencyHz: Double,
    val confidence: Double,
)
