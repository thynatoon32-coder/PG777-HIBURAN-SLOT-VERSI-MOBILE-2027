package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time procedural ambient winter breeze synthesizer using Android AudioTrack.
 * Produces a gentle, silky low-passed & resonant-swept wind bed with smooth LFO swells
 * and zero external audio asset dependencies or permissions.
 */
class WinterWindAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile
    private var isRunning = false

    fun start() {
        if (isRunning) return
        isRunning = true
        playJob = scope.launch {
            runWindLoop()
        }
    }

    fun stop() {
        isRunning = false
        val job = playJob
        playJob = null
        if (job != null) {
            scope.launch {
                runCatching { job.cancelAndJoin() }
            }
        }
    }

    private suspend fun runWindLoop() {
        val sampleRate = 22050
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val chunkSamples = 1024
        val track = try {
            AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBufBytes * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (t: Throwable) {
            Log.w("WinterWindAudio", "AudioTrack unavailable on this device: ${t.message}")
            isRunning = false
            return
        }

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            isRunning = false
            return
        }

        try {
            track.play()
            val pcm = ShortArray(chunkSamples)

            // Pink noise state (Paul Kellet's refined filter)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var b3 = 0.0

            // Dual gentle resonant lowpass/bandpass states for airy breeze
            var lp1 = 0.0
            var lp2 = 0.0
            var bp1 = 0.0
            var bp2 = 0.0

            var sampleIndex = 0L
            val fadeSamples = (sampleRate * 0.85).toDouble() // 850ms gentle fade-in

            while (isRunning && currentCoroutineContext().isActive) {
                for (i in 0 until chunkSamples) {
                    val t = sampleIndex.toDouble() / sampleRate.toDouble()
                    sampleIndex++

                    // White noise in [-1, 1]
                    val white = Random.nextDouble(-1.0, 1.0)

                    // Pink-weighted noise for warm natural air texture
                    b0 = 0.99765 * b0 + white * 0.0990460
                    b1 = 0.96300 * b1 + white * 0.2965164
                    b2 = 0.57000 * b2 + white * 1.0526913
                    val pink = (b0 + b1 + b2 + b3 + white * 0.1848) * 0.08
                    b3 = white * 0.115926

                    // Overlapping slow LFO swells for organic winter gusts
                    val swell1 = 0.5 + 0.5 * sin(2.0 * PI * 0.11 * t)
                    val swell2 = 0.5 + 0.5 * sin(2.0 * PI * 0.067 * t + 1.35)
                    val gustEnvelope = 0.28 + 0.42 * swell1 + 0.30 * swell2

                    // Swept low-pass cutoff (gentle wind whoosh between ~170 Hz and ~460 Hz)
                    val cutoffAlpha = 0.045 + 0.065 * (0.6 * swell1 + 0.4 * swell2)
                    lp1 += cutoffAlpha * (pink - lp1)
                    lp2 += (cutoffAlpha * 0.85) * (lp1 - lp2)

                    // Subtle whistling pine-breeze formant
                    val whistleAlpha = 0.08 + 0.07 * swell2
                    bp1 += whistleAlpha * (lp1 - lp2 - bp1)
                    bp2 += 0.03 * (bp1 - bp2)

                    val fadeIn = (sampleIndex.toDouble() / fadeSamples).coerceIn(0.0, 1.0)
                    val mixed = ((lp2 * 1.45) + (bp1 - bp2) * 0.55) * gustEnvelope * fadeIn * 0.32

                    val sampleInt = (mixed * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = sampleInt.toShort()
                }

                val written = track.write(pcm, 0, chunkSamples)
                if (written < 0) break
            }
        } catch (_: Throwable) {
            // Ignore transient audio interruption on stop/background
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                    track.stop()
                }
                track.release()
            }
            isRunning = false
        }
    }
}
