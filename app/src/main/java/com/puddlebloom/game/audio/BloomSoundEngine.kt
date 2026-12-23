package com.puddlebloom.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Artisanal zero-asset acoustic synthesizer:
 * - Rosewood Marimba + Celesta harmonic plucks layered with authentic Minnaert water-droplet chirp.
 * - Gentle toggleable Courtyard Rain-on-Bamboo pink-noise soundscape (pauses automatically in background).
 */
class BloomSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var rainJob: Job? = null

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var rainPrefEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = false

    // Warm D-Major Pentatonic spanning 2.5 octaves
    private val pentatonicHz = doubleArrayOf(
        587.33,  // D5
        659.25,  // E5
        739.99,  // F#5
        880.00,  // A5
        987.77,  // B5
        1174.66, // D6
        1318.51, // E6
        1479.98, // F#6
        1760.00, // A6
        1975.53, // B6
        2349.32  // D7
    )

    fun updateAmbientRainState(prefEnabled: Boolean, isForeground: Boolean) {
        rainPrefEnabled = prefEnabled
        appInForeground = isForeground
        val shouldPlay = prefEnabled && isForeground
        if (shouldPlay && (rainJob == null || rainJob?.isActive != true)) {
            startAmbientRainLoop()
        } else if (!shouldPlay) {
            rainJob?.cancel()
            rainJob = null
        }
    }

    /**
     * Gentle interactive droplet chime when touching the Sanctuary Home koi pond.
     */
    fun playPondTouchPluck() {
        if (!enabled) return
        val note = pentatonicHz[Random.nextInt(2, 8)]
        scope.launch {
            playAcousticMarimbaDrop(freqHz = note, durationMs = 240, volume = 0.24f, withWaterBubble = true)
        }
    }

    /**
     * Cascading ascending water-marimba arpeggio scaled to flood wave depth & captured tile count.
     */
    fun playBloomWave(capturedCount: Int, maxWaveDepth: Int) {
        if (!enabled || capturedCount <= 0) return
        val noteCount = when {
            capturedCount >= 18 -> 6
            capturedCount >= 12 -> 5
            capturedCount >= 7 -> 4
            capturedCount >= 3 -> 3
            else -> 2
        }.coerceAtMost(maxWaveDepth.coerceAtLeast(2) + 2)

        val baseIndex = (capturedCount / 5).coerceIn(0, 3)
        scope.launch {
            for (i in 0 until noteCount) {
                val freq = pentatonicHz[(baseIndex + i).coerceAtMost(pentatonicHz.lastIndex)]
                val vol = (0.30f + i * 0.035f).coerceAtMost(0.50f)
                launch {
                    playAcousticMarimbaDrop(
                        freqHz = freq,
                        durationMs = 250,
                        volume = vol,
                        withWaterBubble = (i == 0)
                    )
                }
                delay(46L)
            }
        }
    }

    /**
     * Soft dry ceramic stone knock when tapping a colour with 0 touching tiles.
     */
    fun playNoOpTap() {
        if (!enabled) return
        scope.launch {
            playAcousticMarimbaDrop(freqHz = 210.0, durationMs = 78, volume = 0.20f, withWaterBubble = false)
        }
    }

    /**
     * Gentle descending two-note condensation rewind for Undo.
     */
    fun playUndo() {
        if (!enabled) return
        scope.launch {
            launch { playAcousticMarimbaDrop(739.99, durationMs = 140, volume = 0.24f, withWaterBubble = false) }
            delay(58L)
            playAcousticMarimbaDrop(587.33, durationMs = 180, volume = 0.22f, withWaterBubble = true)
        }
    }

    /**
     * Crystalline kintsugi bell interval for Compass Hint.
     */
    fun playHint() {
        if (!enabled) return
        scope.launch {
            launch { playAcousticMarimbaDrop(1174.66, durationMs = 260, volume = 0.28f, withWaterBubble = false) }
            delay(70L)
            playAcousticMarimbaDrop(1760.00, durationMs = 360, volume = 0.30f, withWaterBubble = false)
        }
    }

    /**
     * Lush koto/celesta sanctuary chord flourish on completing a garden.
     */
    fun playWinFanfare(stars: Int) {
        if (!enabled) return
        val chord = when (stars) {
            3 -> doubleArrayOf(587.33, 739.99, 880.00, 1174.66, 1479.98, 1760.00)
            2 -> doubleArrayOf(587.33, 739.99, 880.00, 1174.66, 1479.98)
            else -> doubleArrayOf(587.33, 739.99, 880.00, 1174.66)
        }
        scope.launch {
            for (freq in chord) {
                launch { playAcousticMarimbaDrop(freq, durationMs = 460, volume = 0.32f, withWaterBubble = false) }
                delay(62L)
            }
        }
    }

    /**
     * Warm gentle dusk cadence when dewdrops run out (never a harsh buzzer).
     */
    fun playOutOfDrops() {
        if (!enabled) return
        scope.launch {
            launch { playAcousticMarimbaDrop(493.88, durationMs = 280, volume = 0.22f, withWaterBubble = false) }
            delay(115L)
            playAcousticMarimbaDrop(392.00, durationMs = 380, volume = 0.20f, withWaterBubble = false)
        }
    }

    fun release() {
        rainJob?.cancel()
        scope.cancel()
    }

    private fun startAmbientRainLoop() {
        rainJob?.cancel()
        rainJob = scope.launch {
            val sampleRate = 22_050
            val chunkSamples = sampleRate / 5 // 200ms streaming frames
            val pcm = ShortArray(chunkSamples)
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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

                track.play()

                // Paul Kellet pink-noise filter state + warm wooden veranda low-pass
                var b0 = 0.0
                var b1 = 0.0
                var b2 = 0.0
                var lp = 0.0
                var lp2 = 0.0
                var sampleCounter = 0L
                val rng = Random(777)

                while (isActive && rainPrefEnabled && appInForeground) {
                    for (i in 0 until chunkSamples) {
                        val white = rng.nextDouble(-1.0, 1.0)
                        b0 = 0.99765 * b0 + white * 0.0990460
                        b1 = 0.96300 * b1 + white * 0.2965164
                        b2 = 0.57000 * b2 + white * 1.0526913
                        val pink = (b0 + b1 + b2 + white * 0.1848) * 0.16

                        // Dual-pole warm low-pass filter so rain sounds soft on leaves, never harsh hiss
                        lp += 0.14 * (pink - lp)
                        lp2 += 0.18 * (lp - lp2)

                        // Slow organic breeze swell (7-second breathing period)
                        val tSec = sampleCounter.toDouble() / sampleRate.toDouble()
                        val breeze = 0.022 + 0.008 * sin(2.0 * PI * tSec / 7.2)
                        val out = (lp2 * breeze).coerceIn(-0.15, 0.15)
                        pcm[i] = (out * Short.MAX_VALUE).toInt().toShort()
                        sampleCounter++
                    }
                    track.write(pcm, 0, chunkSamples)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun playAcousticMarimbaDrop(
        freqHz: Double,
        durationMs: Int,
        volume: Float,
        withWaterBubble: Boolean
    ) {
        val sampleRate = 44_100
        val numSamples = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate.toDouble()
            // Rounded mallet attack + resonant wooden body decay
            val attack = (t / 0.005).coerceAtMost(1.0)
            val bodyDecay = exp(-t * 9.8)

            // Rosewood marimba tuning: fundamental + fast-decaying 4x arch harmonic + 2x celesta air
            val fundamental = sin(2.0 * PI * freqHz * t) * bodyDecay
            val marimbaPartial = 0.22 * sin(2.0 * PI * (freqHz * 3.98) * t) * exp(-t * 28.0)
            val celestaAir = 0.16 * sin(2.0 * PI * (freqHz * 2.0) * t) * exp(-t * 16.0)

            // Authentic Minnaert water-droplet bubble chirp (upward pitch sweep over first 45ms)
            val bubble = if (withWaterBubble && t < 0.055) {
                val bt = t / 0.055
                val chirpFreq = (freqHz * 0.75) * (1.0 + 0.42 * bt * bt)
                0.28 * sin(2.0 * PI * chirpFreq * t) * sin(PI * bt)
            } else {
                0.0
            }

            val sample = (fundamental + marimbaPartial + celestaAir + bubble) * attack * volume
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 28L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
