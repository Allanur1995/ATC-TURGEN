package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

object AtcAudioManager {
    private var staticTrack: AudioTrack? = null
    private var engineTrack: AudioTrack? = null
    private var staticJob: Job? = null
    private var engineJob: Job? = null

    var isStaticActive: Boolean = false
        private set

    var isEngineActive: Boolean = false
        private set

    fun toggleRadioStatic(active: Boolean) {
        isStaticActive = active
        if (active) {
            startRadioStatic()
        } else {
            stopRadioStatic()
        }
    }

    fun toggleEngineDrone(active: Boolean) {
        isEngineActive = active
        if (active) {
            startEngineDrone()
        } else {
            stopEngineDrone()
        }
    }

    private fun startRadioStatic() {
        if (staticJob?.isActive == true) return
        staticJob = CoroutineScope(Dispatchers.IO).launch {
            val sampleRate = 16000
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            staticTrack = track
            track.play()

            val pcm = ShortArray(bufferSize)
            val random = Random.Default

            while (isActive && isStaticActive) {
                for (i in pcm.indices) {
                    // White noise filtered with crackle
                    val noise = (random.nextFloat() * 2f - 1f) * 4500f
                    val crackle = if (random.nextFloat() < 0.015f) (random.nextFloat() * 14000f - 7000f) else 0f
                    pcm[i] = (noise + crackle).toInt().coerceIn(-32768, 32767).toShort()
                }
                track.write(pcm, 0, pcm.size)
            }
            track.stop()
            track.release()
            staticTrack = null
        }
    }

    private fun stopRadioStatic() {
        isStaticActive = false
        staticJob?.cancel()
        staticJob = null
        try {
            staticTrack?.stop()
            staticTrack?.release()
        } catch (_: Exception) {
        }
        staticTrack = null
    }

    private fun startEngineDrone() {
        if (engineJob?.isActive == true) return
        engineJob = CoroutineScope(Dispatchers.IO).launch {
            val sampleRate = 16000
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            engineTrack = track
            track.play()

            val pcm = ShortArray(bufferSize)
            var angle = 0.0
            val freq = 55.0 // Low 55 Hz cockpit engine drone frequency
            val random = Random.Default

            while (isActive && isEngineActive) {
                for (i in pcm.indices) {
                    val sine = sin(angle) * 8000.0
                    val rumble = (random.nextFloat() * 2f - 1f) * 1200f
                    pcm[i] = (sine + rumble).toInt().coerceIn(-32768, 32767).toShort()
                    angle += 2.0 * Math.PI * freq / sampleRate
                    if (angle > 2.0 * Math.PI) angle -= 2.0 * Math.PI
                }
                track.write(pcm, 0, pcm.size)
            }
            track.stop()
            track.release()
            engineTrack = null
        }
    }

    private fun stopEngineDrone() {
        isEngineActive = false
        engineJob?.cancel()
        engineJob = null
        try {
            engineTrack?.stop()
            engineTrack?.release()
        } catch (_: Exception) {
        }
        engineTrack = null
    }

    fun stopAll() {
        stopRadioStatic()
        stopEngineDrone()
    }
}
