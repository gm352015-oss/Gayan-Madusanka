package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural WebAudio-style synthesizer built natively on Android AudioTrack.
 * Generates zero-copyright futuristic RPG SFX and an optional soft ambient sci-fi drone.
 * Respects mute/volume settings and never autoplays loudly on launch.
 */
class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var sfxVolume: Float = 0.6f
    @Volatile private var ambientEnabled: Boolean = false
    @Volatile private var ambientVolume: Float = 0.25f

    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null

    fun configure(
        sfxEnabled: Boolean,
        sfxVolume: Float,
        ambientEnabled: Boolean,
        ambientVolume: Float
    ) {
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        val prevAmbient = this.ambientEnabled
        this.ambientEnabled = ambientEnabled
        this.ambientVolume = ambientVolume.coerceIn(0f, 1f)

        if (ambientEnabled && !prevAmbient) {
            startAmbient()
        } else if (!ambientEnabled && prevAmbient) {
            stopAmbient()
        }
    }

    fun playClick() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(listOf(Tone(680.0, 35, 0.25)), sfxVolume)
    }

    fun playXpGain() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(
            listOf(
                Tone(523.25, 65, 0.35), // C5
                Tone(659.25, 75, 0.38), // E5
                Tone(783.99, 130, 0.35) // G5
            ),
            sfxVolume
        )
    }

    fun playUndo() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(
            listOf(
                Tone(392.0, 60, 0.24),
                Tone(329.63, 90, 0.20)
            ),
            sfxVolume
        )
    }

    fun playMissionComplete() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(
            listOf(
                Tone(440.0, 70, 0.30),
                Tone(554.37, 70, 0.32),
                Tone(659.25, 80, 0.34),
                Tone(880.0, 220, 0.40)
            ),
            sfxVolume
        )
    }

    fun playAchievementUnlock() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(
            listOf(
                Tone(587.33, 85, 0.32),
                Tone(739.99, 85, 0.35),
                Tone(880.0, 100, 0.38),
                Tone(1174.66, 300, 0.42)
            ),
            sfxVolume
        )
    }

    fun playLevelUp() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playToneSequence(
            listOf(
                Tone(392.0, 90, 0.35),
                Tone(523.25, 90, 0.38),
                Tone(659.25, 100, 0.40),
                Tone(783.99, 120, 0.42),
                Tone(1046.50, 380, 0.46)
            ),
            sfxVolume
        )
    }

    fun playWeeklyVictory() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playChordSequence(sfxVolume)
    }

    private data class Tone(val freqHz: Double, val durationMs: Int, val gain: Double)

    private fun playToneSequence(tones: List<Tone>, masterVolume: Float) {
        scope.launch {
            runCatching {
                val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (tone in tones) {
                    val count = (sampleRate * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = (1.0 - exp(-i.toDouble() / (sampleRate * 0.008))) *
                            exp(-i.toDouble() / (count * 0.65))
                        val wave = sin(2.0 * PI * tone.freqHz * t) +
                            0.22 * sin(4.0 * PI * tone.freqHz * t)
                        val sample = (wave * env * tone.gain * masterVolume * 0.55 * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }
                writeOneShotPcm(pcm)
            }
        }
    }

    private fun playChordSequence(masterVolume: Float) {
        scope.launch {
            runCatching {
                val durationMs = 780
                val count = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(count)
                val freqs = doubleArrayOf(261.63, 329.63, 392.0, 523.25, 659.25)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = (1.0 - exp(-i.toDouble() / (sampleRate * 0.03))) *
                        exp(-i.toDouble() / (count * 0.55))
                    var sum = 0.0
                    for (idx in freqs.indices) {
                        val startDelay = idx * 0.045
                        if (t >= startDelay) {
                            sum += sin(2.0 * PI * freqs[idx] * (t - startDelay))
                        }
                    }
                    val sample = ((sum / freqs.size) * env * masterVolume * 0.65 * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = sample.toShort()
                }
                writeOneShotPcm(pcm)
            }
        }
    }

    private fun writeOneShotPcm(pcm: ShortArray) {
        val byteSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteSize)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private fun startAmbient() {
        stopAmbient()
        ambientJob = scope.launch {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(sampleRate / 2)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                ambientTrack = track
                track.play()

                val chunk = ShortArray(2048)
                var phase = 0L
                while (isActive && ambientEnabled) {
                    val vol = ambientVolume * 0.14
                    for (i in chunk.indices) {
                        val t = (phase + i).toDouble() / sampleRate
                        // Soft deep space synth chord (A1 + E2 + B2) with slow breathing LFO
                        val lfo = 0.65 + 0.35 * sin(2.0 * PI * 0.08 * t)
                        val pad = 0.55 * sin(2.0 * PI * 55.0 * t) +
                            0.30 * sin(2.0 * PI * 82.41 * t) +
                            0.15 * sin(2.0 * PI * 123.47 * t)
                        chunk[i] = (pad * lfo * vol * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    phase += chunk.size
                    track.write(chunk, 0, chunk.size)
                }
            }
        }
    }

    private fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
        ambientTrack?.let { t ->
            runCatching { t.pause() }
            runCatching { t.flush() }
            runCatching { t.release() }
        }
        ambientTrack = null
    }

    fun release() {
        stopAmbient()
    }
}
