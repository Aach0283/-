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
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Cozy, 100% offline synthesized sound effects manager for سوق الترتيب.
 * Produces soft, rounded wooden taps, gentle kalimba chimes, and a warm victory arpeggio
 * directly in code via AudioTrack — zero external audio files required.
 */
class SouqSoundManager {

    enum class SouqSound {
        SELECT,
        DESELECT,
        MOVE,
        INVALID,
        SHELF_COMPLETE,
        UNDO,
        RESTART,
        BUTTON,
        WIN
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22_050
    private val tracks = mutableMapOf<SouqSound, ByteArray>()

    @Volatile
    private var enabled: Boolean = true

    @Volatile
    private var initialized: Boolean = false

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val audioFormat: AudioFormat = AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(sampleRate)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

    init {
        scope.launch {
            precomputeAll()
        }
    }

    fun setEnabled(value: Boolean) {
        enabled = value
    }

    fun play(sound: SouqSound) {
        if (!enabled) return
        scope.launch {
            if (!initialized) {
                precomputeAll()
            }
            val pcm = tracks[sound] ?: return@launch
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setBufferSizeInBytes(pcm.size)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setNotificationMarkerPosition(pcm.size / 2)
                track.setPlaybackPositionUpdateListener(
                    object : AudioTrack.OnPlaybackPositionUpdateListener {
                        override fun onMarkerReached(t: AudioTrack?) {
                            runCatching {
                                t?.stop()
                                t?.release()
                            }
                        }

                        override fun onPeriodicNotification(t: AudioTrack?) = Unit
                    }
                )
                track.play()
            }
        }
    }

    fun release() {
        scope.cancel()
        tracks.clear()
    }

    @Synchronized
    private fun precomputeAll() {
        if (initialized) return
        // Soft, rounded wooden bubble tap when picking up an item
        tracks[SouqSound.SELECT] = pcmToBytes(
            synthesizeTone(freqStart = 440.0, freqEnd = 560.0, durationMs = 95, volume = 0.24, warmth = 0.22, decay = 7.5)
        )
        // Soft lower wood tap when deselecting
        tracks[SouqSound.DESELECT] = pcmToBytes(
            synthesizeTone(freqStart = 480.0, freqEnd = 360.0, durationMs = 80, volume = 0.20, warmth = 0.18, decay = 8.5)
        )
        // Cozy wooden shelf placement + light chime shimmer
        tracks[SouqSound.MOVE] = pcmToBytes(
            mixSequence(
                totalMs = 175,
                ToneSpec(startMs = 0, freqStart = 392.0, freqEnd = 494.0, durationMs = 105, volume = 0.24, warmth = 0.25, decay = 7.0),
                ToneSpec(startMs = 48, freqStart = 784.0, freqEnd = 784.0, durationMs = 125, volume = 0.12, warmth = 0.10, decay = 6.2)
            )
        )
        // Playful soft muffled double thump for invalid shelf (never harsh!)
        tracks[SouqSound.INVALID] = pcmToBytes(
            mixSequence(
                totalMs = 200,
                ToneSpec(startMs = 0, freqStart = 240.0, freqEnd = 195.0, durationMs = 85, volume = 0.20, warmth = 0.15, decay = 9.0),
                ToneSpec(startMs = 95, freqStart = 210.0, freqEnd = 165.0, durationMs = 95, volume = 0.17, warmth = 0.12, decay = 9.0)
            )
        )
        // Heartwarming rising 3-note kalimba chime when a shelf fills with 4 matching items
        tracks[SouqSound.SHELF_COMPLETE] = pcmToBytes(
            mixSequence(
                totalMs = 520,
                ToneSpec(startMs = 0, freqStart = 587.33, freqEnd = 587.33, durationMs = 220, volume = 0.22, warmth = 0.22, decay = 5.2),   // D5
                ToneSpec(startMs = 105, freqStart = 739.99, freqEnd = 739.99, durationMs = 240, volume = 0.23, warmth = 0.20, decay = 5.0), // F#5
                ToneSpec(startMs = 210, freqStart = 880.0, freqEnd = 880.0, durationMs = 300, volume = 0.25, warmth = 0.18, decay = 4.2)    // A5
            )
        )
        // Soft descending puff-tap for undo
        tracks[SouqSound.UNDO] = pcmToBytes(
            mixSequence(
                totalMs = 165,
                ToneSpec(startMs = 0, freqStart = 523.25, freqEnd = 466.16, durationMs = 85, volume = 0.18, warmth = 0.16, decay = 8.0),
                ToneSpec(startMs = 55, freqStart = 415.30, freqEnd = 370.0, durationMs = 100, volume = 0.16, warmth = 0.14, decay = 7.5)
            )
        )
        // Calm descending ripple for restart
        tracks[SouqSound.RESTART] = pcmToBytes(
            mixSequence(
                totalMs = 290,
                ToneSpec(startMs = 0, freqStart = 659.25, freqEnd = 659.25, durationMs = 110, volume = 0.16, warmth = 0.16, decay = 6.5),
                ToneSpec(startMs = 70, freqStart = 523.25, freqEnd = 523.25, durationMs = 120, volume = 0.16, warmth = 0.16, decay = 6.5),
                ToneSpec(startMs = 140, freqStart = 392.0, freqEnd = 392.0, durationMs = 140, volume = 0.17, warmth = 0.16, decay = 5.8)
            )
        )
        // Whisper-soft rounded bubble click for UI buttons
        tracks[SouqSound.BUTTON] = pcmToBytes(
            synthesizeTone(freqStart = 520.0, freqEnd = 620.0, durationMs = 62, volume = 0.16, warmth = 0.14, decay = 9.5)
        )
        // Serene, cheerful Arabic-inspired warm kalimba victory melody (D major with gentle warmth)
        tracks[SouqSound.WIN] = pcmToBytes(
            mixSequence(
                totalMs = 980,
                ToneSpec(startMs = 0, freqStart = 523.25, freqEnd = 523.25, durationMs = 240, volume = 0.21, warmth = 0.24, decay = 4.6),   // C5
                ToneSpec(startMs = 110, freqStart = 659.25, freqEnd = 659.25, durationMs = 240, volume = 0.22, warmth = 0.22, decay = 4.6), // E5
                ToneSpec(startMs = 220, freqStart = 783.99, freqEnd = 783.99, durationMs = 260, volume = 0.23, warmth = 0.20, decay = 4.4), // G5
                ToneSpec(startMs = 340, freqStart = 987.77, freqEnd = 987.77, durationMs = 320, volume = 0.22, warmth = 0.18, decay = 4.0), // B5
                ToneSpec(startMs = 460, freqStart = 1046.5, freqEnd = 1046.5, durationMs = 500, volume = 0.24, warmth = 0.18, decay = 3.1), // C6
                ToneSpec(startMs = 460, freqStart = 523.25, freqEnd = 523.25, durationMs = 500, volume = 0.13, warmth = 0.14, decay = 3.2)  // warm bass C5
            )
        )
        initialized = true
    }

    private data class ToneSpec(
        val startMs: Int,
        val freqStart: Double,
        val freqEnd: Double,
        val durationMs: Int,
        val volume: Double,
        val warmth: Double,
        val decay: Double
    )

    private fun synthesizeTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Double,
        warmth: Double,
        decay: Double
    ): DoubleArray {
        val totalSamples = (sampleRate * durationMs) / 1000
        val out = DoubleArray(totalSamples)
        var phase = 0.0
        val attackSamples = min(totalSamples / 4, (sampleRate * 0.012).toInt()).coerceAtLeast(1)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate

            // Soft sine fundamental + gentle 2nd harmonic for warm wooden/kalimba feel
            val raw = sin(phase) + warmth * sin(phase * 2.0) * exp(-t * 4.0)
            val norm = 1.0 / (1.0 + warmth)

            // Smooth cosine fade-in prevents any audible click
            val attack = if (i < attackSamples) {
                0.5 * (1.0 - kotlin.math.cos(PI * i / attackSamples))
            } else {
                1.0
            }
            val env = attack * exp(-t * decay)
            out[i] = raw * norm * env * volume
        }
        return out
    }

    private fun mixSequence(totalMs: Int, vararg tones: ToneSpec): DoubleArray {
        val totalSamples = (sampleRate * totalMs) / 1000
        val buffer = DoubleArray(totalSamples)
        for (tone in tones) {
            val samples = synthesizeTone(
                freqStart = tone.freqStart,
                freqEnd = tone.freqEnd,
                durationMs = tone.durationMs,
                volume = tone.volume,
                warmth = tone.warmth,
                decay = tone.decay
            )
            val startIdx = (sampleRate * tone.startMs) / 1000
            for (i in samples.indices) {
                val dst = startIdx + i
                if (dst in buffer.indices) {
                    buffer[dst] += samples[i]
                }
            }
        }
        return buffer
    }

    private fun pcmToBytes(samples: DoubleArray): ByteArray {
        val bytes = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            val clamped = samples[i].coerceIn(-0.95, 0.95)
            val s = (clamped * Short.MAX_VALUE).toInt().toShort()
            bytes[i * 2] = (s.toInt() and 0xFF).toByte()
            bytes[i * 2 + 1] = ((s.toInt() shr 8) and 0xFF).toByte()
        }
        return bytes
    }
}
