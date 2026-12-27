package com.northfield.cantorpitch.domain

import com.northfield.cantorpitch.domain.dsp.ContourAndVibratoEngine
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.dsp.YinPitchTracker
import com.northfield.cantorpitch.domain.export.CsvAndTextSanitizer
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.ScaleTemperament
import com.northfield.cantorpitch.domain.range.VocalRangeMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class VocalEngineUnitTest {
    @Test
    fun yinTrackerDetectsA4WithStrongHarmonicsWithoutOctaveJump() {
        val sampleRate = 48_000
        val fundamental = 440.0
        val samples = FloatArray(1536) { i ->
            val phase = 2.0 * PI * fundamental * i / sampleRate
            // Strong 2nd harmonic that triggers octave jumps in naive trackers
            (0.45 * sin(phase) + 0.50 * sin(phase * 2.0) + 0.20 * sin(phase * 3.0)).toFloat()
        }
        val tracker = YinPitchTracker(sampleRateHz = sampleRate)
        val estimate = tracker.detectPitch(samples)
        assertNotNull(estimate)
        assertTrue(abs(estimate!!.frequencyHz - fundamental) < 3.0)
        assertTrue(estimate.confidence > 0.75)
    }

    @Test
    fun yinTrackerDetectsLowTenorC3AndRejectsSilence() {
        val sampleRate = 48_000
        val targetHz = 130.81
        val samples = FloatArray(2048) { i ->
            val phase = 2.0 * PI * targetHz * i / sampleRate
            (0.6 * sin(phase) + 0.25 * sin(phase * 2.0)).toFloat()
        }
        val tracker = YinPitchTracker(sampleRateHz = sampleRate)
        val estimate = tracker.detectPitch(samples)
        assertNotNull(estimate)
        assertTrue(abs(estimate!!.frequencyHz - targetHz) < 2.5)
        assertNull(tracker.detectPitch(FloatArray(1536)))
    }

    @Test
    fun pitchMathSupportsConcertTuningsAndTemperaments() {
        assertEquals(440.0, PitchMath.midiToFrequency(69, 440.0, temperament = ScaleTemperament.EQUAL), 0.01)
        assertEquals(432.0, PitchMath.midiToFrequency(69, 432.0, temperament = ScaleTemperament.EQUAL), 0.01)
        val c4 = PitchMath.midiToFrequency(60, 440.0, keyRootMidi = 60, temperament = ScaleTemperament.JUST)
        val e4Just = PitchMath.midiToFrequency(64, 440.0, keyRootMidi = 60, temperament = ScaleTemperament.JUST)
        assertEquals(5.0 / 4.0, e4Just / c4, 0.001)
        assertEquals("C1", PitchMath.midiToNoteName(24))
        assertEquals("B7", PitchMath.midiToNoteName(107))
    }

    @Test
    fun vibratoExtractorRecoversRateAndExtentFromSinusoid() {
        val frameRateHz = 30.0
        val targetRate = 5.8
        val targetExtent = 38.0
        val raw = List(90) { idx ->
            targetExtent * sin(2.0 * PI * targetRate * idx / frameRateHz)
        }
        val smoothed = ContourAndVibratoEngine.smoothContour(raw)
        val metrics = ContourAndVibratoEngine.extractVibrato(smoothed, frameRateHz)
        assertTrue(metrics.isActive)
        assertTrue(abs(metrics.rateHz - targetRate) <= 0.45)
        assertTrue(metrics.extentCents in 25.0..50.0)
        assertTrue(metrics.regularityPercent > 75.0)
    }

    @Test
    fun vocalRangeMapperClassifiesFachsAndPassaggios() {
        val tenor = VocalRangeMapper.analyzeRange(lowMidi = 48, highMidi = 72, comfortCenterMidi = 61)
        assertEquals("lyric_tenor", tenor.detectedFach.id)
        assertEquals(24, tenor.semitoneSpan)
        assertEquals("C4", tenor.primoPassaggioNote)

        val bass = VocalRangeMapper.analyzeRange(lowMidi = 36, highMidi = 60, comfortCenterMidi = 48)
        assertEquals("basso_profundo", bass.detectedFach.id)
    }

    @Test
    fun csvSanitizerEscapesFormulaPrefixesAndBoundsBackups() {
        assertEquals("\"'=cmd|calc\"", CsvAndTextSanitizer.sanitizeCsvCell("=cmd|calc"))
        assertEquals("\"'+12.0\"", CsvAndTextSanitizer.sanitizeCsvCell("+12.0"))
        assertEquals("\"'-14.2\"", CsvAndTextSanitizer.sanitizeCsvCell("-14.2"))
        assertEquals("\"'@SUM(A1)\"", CsvAndTextSanitizer.sanitizeCsvCell("@SUM(A1)"))

        val sampleTake = PracticeTakeRecord(
            id = "t1",
            title = "A4 Sustain",
            targetNote = "A4",
            targetMidi = 69,
            createdAtMs = 1_000L,
            durationSec = 10,
            inBandPercent = 91.5,
            meanCentsOffset = -2.0,
            vibratoRateHz = 5.6,
            vibratoExtentCents = 28.0,
            vibratoRegularityPercent = 88.0,
            onsetScoopCents = -5.0,
            toleranceCents = 15,
        )
        val encoded = CsvAndTextSanitizer.encodeBackupJson(listOf(sampleTake), 2_000L)
        val decoded = CsvAndTextSanitizer.decodeBackupJson(encoded.encodeToByteArray())
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().size)

        val oversized = ByteArray(CsvAndTextSanitizer.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        assertTrue(CsvAndTextSanitizer.decodeBackupJson(oversized).isFailure)
    }
}
