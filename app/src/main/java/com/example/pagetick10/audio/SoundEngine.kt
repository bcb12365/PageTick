package com.example.pagetick10.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.pagetick10.model.FlipSoundStyle
import com.example.pagetick10.model.SoundScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-precision offline procedural PCM audio engine (44.1kHz):
 * - 4 curated biquad-filtered physical flip sounds (default: Crisp Tick)
 * - Warm harmonic hourly chime
 * - 5 seamless ambient soundscapes (rain, fireplace, ocean, wind, cafe)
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

    fun playFlipClick(style: FlipSoundStyle, ignoreMute: Boolean = false) {
        if (isMuted && !ignoreMute) return
        scope.launch {
            runCatching {
                val sampleRate = 44100
                val pcm = when (style) {
                    FlipSoundStyle.CRISP_TICK -> synthesizeCrispTick(sampleRate)
                    FlipSoundStyle.PAPER -> synthesizePaperFlip(sampleRate)
                    FlipSoundStyle.MECHANICAL -> synthesizeMechanicalFlap(sampleRate)
                    FlipSoundStyle.WOOD -> synthesizeSoftWood(sampleRate)
                }
                playOneShotPcm(pcm, sampleRate)
            }
        }
    }

    /**
     * Option 4 (Default): Ultra-short 10ms precision watch / camera dial click
     * High-pass filtered impulse at 2600Hz with 1ms attack and crisp exponential decay.
     */
    private fun synthesizeCrispTick(sampleRate: Int): ShortArray {
        val len = (sampleRate * 0.016).toInt()
        val pcm = ShortArray(len)
        val rng = Random(System.nanoTime())
        val hp = BiquadFilter.highPass(sampleRate.toDouble(), 2600.0, 0.85)
        val bp = BiquadFilter.bandPass(sampleRate.toDouble(), 4200.0, 1.4)

        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val env = if (t < 0.001) {
                t / 0.001
            } else {
                exp(-(t - 0.001) * 460.0)
            }
            val white = rng.nextDouble() * 2.0 - 1.0
            val filtered = hp.process(white) * 0.65 + bp.process(white) * 0.55
            val sample = (filtered * env * 0.62).coerceIn(-0.98, 0.98)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Option 1: Soft papery slide brush (28ms bandpass 1450Hz) + gentle low damped thud.
     */
    private fun synthesizePaperFlip(sampleRate: Int): ShortArray {
        val len = (sampleRate * 0.048).toInt()
        val pcm = ShortArray(len)
        val rng = Random(System.nanoTime())
        val bp = BiquadFilter.bandPass(sampleRate.toDouble(), 1450.0, 1.1)
        var phase = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            // Paper brush
            val brushEnv = when {
                t < 0.004 -> t / 0.004
                t < 0.030 -> exp(-(t - 0.004) * 145.0)
                else -> 0.0
            }
            val brush = bp.process(rng.nextDouble() * 2.0 - 1.0) * brushEnv * 0.55

            // Gentle damped low landing thud at 16ms
            var thud = 0.0
            if (t >= 0.016) {
                val td = t - 0.016
                val freq = 175.0 * (85.0 / 175.0).pow((td / 0.020).coerceIn(0.0, 1.0))
                phase += 2.0 * PI * freq / sampleRate
                val tri = 2.0 * abs(2.0 * ((phase / (2.0 * PI)) % 1.0) - 1.0) - 1.0
                val thudEnv = if (td < 0.003) td / 0.003 else exp(-(td - 0.003) * 165.0)
                thud = tri * thudEnv * 0.32
            }

            val sample = (brush + thud).coerceIn(-0.98, 0.98)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Option 2: Authentic two-stage Solari split-flap plastic clack.
     */
    private fun synthesizeMechanicalFlap(sampleRate: Int): ShortArray {
        val len = (sampleRate * 0.046).toInt()
        val pcm = ShortArray(len)
        val rng = Random(System.nanoTime())
        val bp1 = BiquadFilter.bandPass(sampleRate.toDouble(), 2200.0, 2.4)
        val bp2 = BiquadFilter.bandPass(sampleRate.toDouble(), 1550.0, 2.4)

        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val w1 = rng.nextDouble() * 2.0 - 1.0
            val w2 = rng.nextDouble() * 2.0 - 1.0

            val e1 = if (t < 0.0015) t / 0.0015 else exp(-(t - 0.0015) * 280.0)
            val s1 = bp1.process(w1) * e1 * 0.58

            val s2 = if (t >= 0.024) {
                val t2 = t - 0.024
                val e2 = if (t2 < 0.0015) t2 / 0.0015 else exp(-(t2 - 0.0015) * 260.0)
                bp2.process(w2) * e2 * 0.72
            } else 0.0

            val sample = (s1 + s2).coerceIn(-0.98, 0.98)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Option 3: Warm short damped wooden tap (310Hz -> 145Hz).
     */
    private fun synthesizeSoftWood(sampleRate: Int): ShortArray {
        val len = (sampleRate * 0.042).toInt()
        val pcm = ShortArray(len)
        var phase = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val freq = 310.0 * (145.0 / 310.0).pow((t / 0.028).coerceIn(0.0, 1.0))
            phase += 2.0 * PI * freq / sampleRate
            val env = if (t < 0.002) t / 0.002 else exp(-(t - 0.002) * 145.0)
            val sample = (sin(phase) * env * 0.55).coerceIn(-0.98, 0.98)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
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
                            b0 = 0.997 * b0 + white * 0.029
                            b1 = 0.985 * b1 + white * 0.032
                            b2 = 0.950 * b2 + white * 0.048
                            (b0 + b1 + b2 + white * 0.12) * 0.65
                        }
                        SoundScene.FIREPLACE -> {
                            brown = (brown + white * 0.04).coerceIn(-1.0, 1.0) * 0.995
                            val crackle = if (rng.nextDouble() < 0.0016) (rng.nextDouble() * 2.0 - 1.0) * 0.85 else 0.0
                            brown * 0.85 + crackle * 0.55
                        }
                        SoundScene.OCEAN -> {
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
            Thread.sleep(((pcm.size.toDouble() / sampleRate) * 1000).toLong() + 35L)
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

private class BiquadFilter(
    private val b0: Double,
    private val b1: Double,
    private val b2: Double,
    private val a1: Double,
    private val a2: Double
) {
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun process(x0: Double): Double {
        val y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1; x1 = x0
        y2 = y1; y1 = y0
        return y0
    }

    companion object {
        fun bandPass(sampleRate: Double, freq: Double, q: Double): BiquadFilter {
            val w0 = 2.0 * PI * freq / sampleRate
            val alpha = sin(w0) / (2.0 * q)
            val cosW0 = cos(w0)
            val a0 = 1.0 + alpha
            return BiquadFilter(
                b0 = alpha / a0,
                b1 = 0.0,
                b2 = -alpha / a0,
                a1 = (-2.0 * cosW0) / a0,
                a2 = (1.0 - alpha) / a0
            )
        }

        fun highPass(sampleRate: Double, freq: Double, q: Double): BiquadFilter {
            val w0 = 2.0 * PI * freq / sampleRate
            val alpha = sin(w0) / (2.0 * q)
            val cosW0 = cos(w0)
            val a0 = 1.0 + alpha
            return BiquadFilter(
                b0 = ((1.0 + cosW0) / 2.0) / a0,
                b1 = (-(1.0 + cosW0)) / a0,
                b2 = ((1.0 + cosW0) / 2.0) / a0,
                a1 = (-2.0 * cosW0) / a0,
                a2 = (1.0 - alpha) / a0
            )
        }
    }
}
