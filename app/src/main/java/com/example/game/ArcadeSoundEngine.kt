package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight retro arcade synthesizer using short AudioTrack PCM bursts.
 * No external audio files needed.
 */
class ArcadeSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    @Volatile
    var enabled: Boolean = true

    private var lastShotMs = 0L

    fun playShot() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastShotMs < 95L) return
        lastShotMs = now
        playTone(freqStart = 780f, freqEnd = 280f, durationMs = 45, volume = 0.08f, noiseMix = 0.05f)
    }

    fun playExplosion(heavy: Boolean = false) {
        if (!enabled) return
        if (heavy) {
            playTone(freqStart = 180f, freqEnd = 42f, durationMs = 260, volume = 0.22f, noiseMix = 0.65f)
        } else {
            playTone(freqStart = 280f, freqEnd = 65f, durationMs = 120, volume = 0.14f, noiseMix = 0.55f)
        }
    }

    fun playPowerUp() {
        if (!enabled) return
        scope.launch {
            playBuffer(synthChime(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f), 45, 0.16f))
        }
    }

    fun playEmpLoop() {
        if (!enabled) return
        playTone(freqStart = 220f, freqEnd = 880f, durationMs = 300, volume = 0.20f, noiseMix = 0.25f)
    }

    fun playLevelUpReward() {
        if (!enabled) return
        scope.launch {
            playBuffer(synthChime(floatArrayOf(587.33f, 783.99f, 987.77f, 1174.66f, 1567.98f), 65, 0.18f))
        }
    }

    fun playPlayerHit() {
        if (!enabled) return
        playTone(freqStart = 320f, freqEnd = 55f, durationMs = 220, volume = 0.22f, noiseMix = 0.45f)
    }

    private fun playTone(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        noiseMix: Float
    ) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val freq = freqStart + (freqEnd - freqStart) * t
                phase += 2.0 * PI * freq / sampleRate
                val tone = sin(phase).toFloat()
                val noise = (Random.nextFloat() * 2f - 1f)
                val env = (1f - t) * (1f - t * 0.4f)
                val sample = ((tone * (1f - noiseMix)) + (noise * noiseMix)) * env * volume
                pcm[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            playBuffer(pcm)
        }
    }

    private fun synthChime(notes: FloatArray, noteMs: Int, volume: Float): ShortArray {
        val perNote = (sampleRate * noteMs) / 1000
        val out = ShortArray(perNote * notes.size)
        var offset = 0
        for (freq in notes) {
            var phase = 0.0
            for (i in 0 until perNote) {
                val t = i.toFloat() / perNote
                phase += 2.0 * PI * freq / sampleRate
                val env = when {
                    t < 0.08f -> t / 0.08f
                    else -> 1f - (t - 0.08f) * 0.85f
                }
                val sample = sin(phase).toFloat() * env * volume
                out[offset + i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            offset += perNote
        }
        return out
    }

    private fun playBuffer(pcm: ShortArray) {
        runCatching {
            val byteSize = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }

    fun release() {
        scope.cancel()
    }
}
