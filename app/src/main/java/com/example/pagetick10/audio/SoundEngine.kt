package com.example.pagetick10.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.pagetick10.model.SoundScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight offline procedural PCM audio engine:
 * - Mechanical split-flap flip click
 * - Warm harmonic hourly chime
 * - Seamless ambient soundscapes (rain, fireplace, ocean, wind, cafe)
 */
class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var ambientJob: Job? = null
    @Volatile
    private var currentScene: SoundScene = SoundScene.NONE
    @Volatile
    private var currentVolume: Float = 0.65f
    @Volatile
    private var isMuted: Boolean = false

    fun playFlipClick() {
        if (isMuted) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSamples = (sampleRate * 0.055).toInt()
                val pcm = ShortArray(durationSamples)
                val rng = Random(System.nanoTime())
                for (i in 0 until durationSamples) {
                    val t = i.toDouble() / sampleRate
                    // Crisp two-stage mechanical flap snap
                    val snap1 = exp(-t * 165.0) * (sin(2.0 * PI * 420.0 * t) * 0.55 + (rng.nextDouble() * 2 - 1) * 0.45)
                    val snap2 = if (t > 0.018) {
                        val t2 = t - 0.018
                        exp(-t2 * 130.0) * sin(2.0 * PI * 260.0 * t2) * 0.48
                    } else 0.0
                    val sample = ((snap1 + snap2) * 0.55).coerceIn(-1.0, 1.0)
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playOneShotPcm(pcm, sampleRate)
            }
        }
    }

    fun playHourlyChime() {
        if (isMuted) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSamples = (sampleRate * 1.1).toInt()
                val pcm = ShortArray(durationSamples)
                for (i in 0 until durationSamples) {
                    val t = i.toDouble() / sampleRate
                    val note1 = exp(-t * 3.8) * (sin(2.0 * PI * 523.25 * t) * 0.7 + sin(2.0 * PI * 1046.5 * t) * 0.25)
                    val note2 = if (t > 0.28) {
                        val t2 = t - 0.28
                        exp(-t2 * 3.2) * (sin(2.0 * PI * 783.99 * t2) * 0.65 + sin(2.0 * PI * 1567.98 * t2) * 0.2)
                    } else 0.0
                    val sample = ((note1 + note2) * 0.38).coerceIn(-1.0, 1.0)
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playOneShotPcm(pcm, sampleRate)
            }
        }
    }

    fun updateAmbient(scene: SoundScene, volume: Float, muted: Boolean) {
        currentVolume = volume.coerceIn(0f, 1f)
        isMuted = muted
        val targetScene = if (muted) SoundScene.NONE else scene
        if (targetScene == currentScene) return

        currentScene = targetScene
        ambientJob?.cancel()
        ambientJob = null

        if (targetScene == SoundScene.NONE) return

        ambientJob = scope.launch {
            runCatching { streamAmbient(targetScene) }
        }
    }

    private fun streamAmbient(scene: SoundScene) {
        val sampleRate = 22050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        val buffer = ShortArray(1024)
        val rng = Random(42)
        var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
        var brown = 0.0
        var phase = 0.0

        try {
            track.play()
            while (scope.isActive && currentScene == scene && !isMuted) {
                val gain = currentVolume * 0.35
                for (i in buffer.indices) {
                    val white = rng.nextDouble() * 2.0 - 1.0
                    phase += 1.0 / sampleRate

                    val raw = when (scene) {
                        SoundScene.RAIN -> {
                            // Filtered pink noise for gentle rain
                            b0 = 0.997 * b0 + white * 0.029
                            b1 = 0.985 * b1 + white * 0.032
                            b2 = 0.950 * b2 + white * 0.048
                            (b0 + b1 + b2 + white * 0.12) * 0.65
                        }
                        SoundScene.FIREPLACE -> {
                            // Warm brown rumble + occasional soft wood crackle
                            brown = (brown + white * 0.04).coerceIn(-1.0, 1.0) * 0.995
                            val crackle = if (rng.nextDouble() < 0.0016) (rng.nextDouble() * 2.0 - 1.0) * 0.85 else 0.0
                            brown * 0.85 + crackle * 0.55
                        }
                        SoundScene.OCEAN -> {
                            // Slow wave swell modulating warm pink/brown noise
                            val swell = 0.45 + 0.55 * (0.5 + 0.5 * sin(2.0 * PI * 0.13 * phase))
                            brown = (brown + white * 0.05).coerceIn(-1.0, 1.0) * 0.992
                            b0 = 0.97 * b0 + white * 0.06
                            (brown * 0.75 + b0 * 0.45) * swell
                        }
                        SoundScene.WIND -> {
                            val gust = 0.4 + 0.6 * (0.5 + 0.5 * sin(2.0 * PI * 0.19 * phase))
                            b0 = 0.992 * b0 + white * 0.025
                            b1 = 0.94 * b1 + b0 * 0.08
                            b1 * 1.4 * gust
                        }
                        SoundScene.CAFE -> {
                            // Cozy low-pass ambient room tone
                            brown = (brown + white * 0.025).coerceIn(-1.0, 1.0) * 0.996
                            b0 = 0.98 * b0 + white * 0.015
                            (brown * 0.65 + b0 * 0.35)
                        }
                        SoundScene.NONE -> 0.0
                    }

                    buffer[i] = ((raw * gain).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                }
                track.write(buffer, 0, buffer.size)
            }
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private fun playOneShotPcm(pcm: ShortArray, sampleRate: Int) {
        val byteLen = pcm.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(byteLen)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size.toDouble() / sampleRate) * 1000).toLong() + 40L)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        ambientJob?.cancel()
        scope.cancel()
    }
}
