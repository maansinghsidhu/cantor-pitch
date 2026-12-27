package com.northfield.cantorpitch.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LiveMicCaptureEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var captureJob: Job? = null

    @SuppressLint("MissingPermission")
    fun start(
        onFrame: (FloatArray) -> Unit,
        onError: () -> Unit,
    ) {
        stop()
        captureJob = scope.launch {
            val sampleRate = 48_000
            val frameSize = 1536
            val minBuffer = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(frameSize * 4)

            val recorder = createRecorder(sampleRate, minBuffer)
            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                runCatching { recorder?.release() }
                onError()
                return@launch
            }

            val pcmShort = ShortArray(frameSize)
            val pcmFloat = FloatArray(frameSize)
            runCatching {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(pcmShort, 0, frameSize)
                    if (read > 0) {
                        for (i in 0 until read) {
                            pcmFloat[i] = pcmShort[i] / 32768f
                        }
                        onFrame(pcmFloat.copyOf(read))
                    }
                }
            }.onFailure {
                onError()
            }
            runCatching {
                recorder.stop()
                recorder.release()
            }
        }
    }

    fun stop() {
        captureJob?.cancel()
        captureJob = null
    }

    fun release() {
        stop()
        scope.cancel()
    }

    @SuppressLint("MissingPermission")
    private fun createRecorder(
        sampleRate: Int,
        bufferBytes: Int,
    ): AudioRecord? {
        val sources = listOf(
            MediaRecorder.AudioSource.UNPROCESSED,
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.MIC,
        )
        for (src in sources) {
            val candidate = runCatching {
                AudioRecord(
                    src,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferBytes,
                )
            }.getOrNull()
            if (candidate != null && candidate.state == AudioRecord.STATE_INITIALIZED) {
                return candidate
            }
            runCatching { candidate?.release() }
        }
        return null
    }
}
