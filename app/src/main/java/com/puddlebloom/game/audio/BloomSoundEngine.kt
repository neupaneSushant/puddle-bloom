package com.puddlebloom.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-asset synthesized ASMR water-harp & pentatonic marimba sound engine.
 *
 * Uses Android's AudioTrack to generate warm, glassy raindrop chimes in D-major pentatonic.
 * Bigger flood chains cascade upward through the pentatonic scale for unmistakable tactile juice.
 */
class BloomSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    // D Major Pentatonic spanning 2+ octaves (warm, Studio-Ghibli rain-garden tuning)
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

    /**
     * Plays a cascading ascending water-drop arpeggio scaled to the wave depth & captured tile count.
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

        val baseIndex = ((capturedCount / 4).coerceIn(0, 3))
        scope.launch {
            for (i in 0 until noteCount) {
                val freq = pentatonicHz[(baseIndex + i).coerceAtMost(pentatonicHz.lastIndex)]
                val vol = (0.34f + i * 0.04f).coerceAtMost(0.55f)
                launch { playWaterPluck(freq, durationMs = 210, volume = vol, shimmer = true) }
                delay(42L)
            }
        }
    }

    /**
     * Soft muted wood tap when player taps a colour that captures 0 tiles.
     */
    fun playNoOpTap() {
        if (!enabled) return
        scope.launch {
            playWaterPluck(freqHz = 220.0, durationMs = 85, volume = 0.22f, shimmer = false)
        }
    }

    /**
     * Gentle descending two-note rewind for Undo.
     */
    fun playUndo() {
        if (!enabled) return
        scope.launch {
            launch { playWaterPluck(739.99, durationMs = 130, volume = 0.26f, shimmer = false) }
            delay(55L)
            playWaterPluck(587.33, durationMs = 160, volume = 0.24f, shimmer = false)
        }
    }

    /**
     * Sparkly golden bell interval for Hint activation.
     */
    fun playHint() {
        if (!enabled) return
        scope.launch {
            launch { playWaterPluck(1174.66, durationMs = 240, volume = 0.30f, shimmer = true) }
            delay(65L)
            playWaterPluck(1760.00, durationMs = 320, volume = 0.32f, shimmer = true)
        }
    }

    /**
     * Euphoric botanical harp flourish on winning a level.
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
                launch { playWaterPluck(freq, durationMs = 420, volume = 0.34f, shimmer = true) }
                delay(58L)
            }
        }
    }

    /**
     * Gentle cozy misty rain sigh on running out of drops (never a harsh buzzer).
     */
    fun playOutOfDrops() {
        if (!enabled) return
        scope.launch {
            launch { playWaterPluck(493.88, durationMs = 260, volume = 0.24f, shimmer = false) }
            delay(110L)
            playWaterPluck(392.00, durationMs = 360, volume = 0.22f, shimmer = false)
        }
    }

    fun release() {
        scope.cancel()
    }

    private fun playWaterPluck(
        freqHz: Double,
        durationMs: Int,
        volume: Float,
        shimmer: Boolean
    ) {
        val sampleRate = 44_100
        val numSamples = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate.toDouble()
            // Fast tactile attack + smooth exponential glassy decay
            val attack = (t / 0.006).coerceAtMost(1.0)
            val decay = exp(-t * 11.5)
            // Subtle upward pitch bend right at attack mimics a real water droplet "bloop"
            val pitchBend = 1.0 + 0.045 * exp(-t * 48.0)
            val fundamental = sin(2.0 * PI * freqHz * pitchBend * t)
            val overtone = if (shimmer) {
                0.28 * sin(2.0 * PI * freqHz * 2.0 * t) * exp(-t * 16.0) +
                    0.10 * sin(2.0 * PI * freqHz * 3.0 * t) * exp(-t * 22.0)
            } else {
                0.12 * sin(2.0 * PI * freqHz * 2.0 * t) * exp(-t * 20.0)
            }
            val sample = (fundamental + overtone) * attack * decay * volume
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }

        val bufferBytes = pcm.size * 2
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
        } catch (_: Throwable) {
            // Audio device unavailable or muted environment — fail silently without disturbing play
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
