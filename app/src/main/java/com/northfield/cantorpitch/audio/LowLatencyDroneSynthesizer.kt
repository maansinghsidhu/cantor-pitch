package com.northfield.cantorpitch.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LowLatencyDroneSynthesizer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var droneJob: Job? = null

    @Volatile
    private var targetFrequencyHz: Double = 440.0

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun setFrequency(frequencyHz: Double) {
        targetFrequencyHz = frequencyHz.coerceIn(32.0, 2200.0)
    }

    fun toggle(frequencyHz: Double) {
        setFrequency(frequencyHz)
        if (_isPlaying.value) {
            stop()
        } else {
            start(frequencyHz)
        }
    }

    fun start(frequencyHz: Double) {
        setFrequency(frequencyHz)
        if (_isPlaying.value) return
        _isPlaying.value = true
        droneJob = scope.launch {
            runSynthesisLoop()
        }
    }

    fun stop() {
        _isPlaying.value = false
        droneJob?.cancel()
        droneJob = null
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private fun runSynthesisLoop() {
        val sampleRate = 48_000
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT,
        ).coerceAtLeast(1024 * 4)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(minBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
        }.getOrNull()

        if (track == null || track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track?.release() }
            // Keep UI state active for headless/no-audio CI devices without crashing
            return
        }

        val bufferSizeFloats = 512
        val buffer = FloatArray(bufferSizeFloats)
        var phase = 0.0
        var gain = 0.0
        var smoothedFreq = targetFrequencyHz

        runCatching {
            track.play()
            while (scope.isActive && _isPlaying.value) {
                val target = targetFrequencyHz
                for (i in buffer.indices) {
                    smoothedFreq += (target - smoothedFreq) * 0.002
                    gain += (0.22 - gain) * 0.003
                    val phaseStep = 2.0 * PI * smoothedFreq / sampleRate
                    phase = (phase + phaseStep) % (2.0 * PI)
                    val sample = 0.65 * sin(phase) +
                        0.24 * sin(phase * 2.0) +
                        0.11 * sin(phase * 3.0)
                    buffer[i] = (sample * gain).toFloat()
                }
                track.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
            }
            track.pause()
            track.flush()
            track.release()
        }.onFailure {
            runCatching { track.release() }
        }
    }
}
