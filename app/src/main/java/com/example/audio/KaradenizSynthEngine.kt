package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

private const val TAG = "KaradenizSynthEngine"

data class MelodyNote(
    val note: String,
    val beats: Double
)

enum class KaradenizInstrumentStyle(val label: String) {
    HORON_KEMENCE("7/8 Horon (Kemençe)"),
    YAYLA_KAVAL("Yayla Havası (Kaval)"),
    ATMA_TURKU("Atma Türkü Havası")
}

data class SynthPlaybackState(
    val isPlaying: Boolean = false,
    val currentNoteIndex: Int = -1,
    val totalNotes: Int = 0,
    val activeNoteName: String = "",
    val progress: Float = 0f
)

/**
 * Real-time PCM audio synthesizer playing AI-composed Black Sea melodies
 * with kemençe bowed harmonics, drone resonance, and 7/8 horon pulse.
 */
class KaradenizSynthEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    private val _state = MutableStateFlow(SynthPlaybackState())
    val state: StateFlow<SynthPlaybackState> = _state.asStateFlow()

    fun playMelody(
        notes: List<MelodyNote>,
        bpm: Int,
        style: KaradenizInstrumentStyle
    ) {
        if (notes.isEmpty()) return
        stop()

        val safeBpm = bpm.coerceIn(68, 172)
        val beatDurationSec = 60.0 / safeBpm

        playJob = scope.launch {
            val sampleRate = 22050
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val droneFreq = when (style) {
                    KaradenizInstrumentStyle.HORON_KEMENCE -> 220.0 // A3 drone string
                    KaradenizInstrumentStyle.YAYLA_KAVAL -> 146.83 // D3 pastoral drone
                    KaradenizInstrumentStyle.ATMA_TURKU -> 196.0 // G3 drone
                }

                var phaseGlobal = 0.0

                notes.forEachIndexed { index, melodyNote ->
                    if (!isActive) return@launch

                    val freq = noteToFrequency(melodyNote.note)
                    val durationSec = (melodyNote.beats.coerceIn(0.25, 3.0)) * beatDurationSec
                    val sampleCount = (sampleRate * durationSec).toInt().coerceAtLeast(1)
                    val pcm = ShortArray(sampleCount)

                    _state.value = SynthPlaybackState(
                        isPlaying = true,
                        currentNoteIndex = index,
                        totalNotes = notes.size,
                        activeNoteName = melodyNote.note,
                        progress = (index + 1f) / notes.size.toFloat()
                    )

                    val isHoronAccent = style == KaradenizInstrumentStyle.HORON_KEMENCE &&
                        (index % 3 == 0 || index % 7 == 4)

                    for (i in 0 until sampleCount) {
                        val t = i.toDouble() / sampleRate
                        val progressInNote = i.toDouble() / sampleCount
                        val attack = (t / 0.025).coerceAtMost(1.0)
                        val release = ((durationSec - t) / 0.045).coerceIn(0.0, 1.0)
                        val env = attack * release

                        val vibrato = 1.0 + 0.006 * sin(2.0 * PI * 5.6 * (phaseGlobal + t))

                        val melodySample = if (freq <= 0.0) {
                            0.0
                        } else when (style) {
                            KaradenizInstrumentStyle.HORON_KEMENCE -> {
                                // Bowed Karadeniz kemençe rich harmonics + subtle parallel 4th shimmer
                                val f = freq * vibrato
                                val bowed = 0.52 * sin(2.0 * PI * f * t) +
                                    0.26 * sin(2.0 * PI * f * 2.0 * t) +
                                    0.14 * sin(2.0 * PI * f * 3.0 * t) +
                                    0.08 * sin(2.0 * PI * f * 4.0 * t)
                                val doubleStop = 0.14 * sin(2.0 * PI * (f * 0.749) * t)
                                (bowed + doubleStop) * env
                            }

                            KaradenizInstrumentStyle.YAYLA_KAVAL -> {
                                // Warm pastoral kaval flute timbre
                                val f = freq * (1.0 + 0.004 * sin(2.0 * PI * 4.4 * (phaseGlobal + t)))
                                val flute = 0.74 * sin(2.0 * PI * f * t) +
                                    0.18 * sin(2.0 * PI * f * 2.0 * t) +
                                    0.06 * sin(2.0 * PI * f * 3.0 * t)
                                flute * env
                            }

                            KaradenizInstrumentStyle.ATMA_TURKU -> {
                                // Plucked + bowed folk fusion
                                val f = freq * vibrato
                                val decay = exp(-t * 2.2) * 0.4 + 0.6
                                val folk = 0.58 * sin(2.0 * PI * f * t) +
                                    0.24 * sin(2.0 * PI * f * 2.0 * t) +
                                    0.12 * sin(2.0 * PI * f * 3.0 * t)
                                folk * env * decay
                            }
                        }

                        // Soft drone resonance for Black Sea authentic depth
                        val droneSample = 0.12 * sin(2.0 * PI * droneFreq * (phaseGlobal + t)) +
                            0.05 * sin(2.0 * PI * droneFreq * 1.5 * (phaseGlobal + t))

                        // Subtle 7/8 davul pulse on horon accents
                        val percussion = if (isHoronAccent && t < 0.06) {
                            val drumEnv = exp(-t * 55.0)
                            val pitchDrop = 115.0 * exp(-t * 24.0) + 55.0
                            0.22 * drumEnv * sin(2.0 * PI * pitchDrop * t)
                        } else if (style == KaradenizInstrumentStyle.ATMA_TURKU && index % 2 == 0 && t < 0.04) {
                            0.12 * exp(-t * 65.0) * sin(2.0 * PI * 90.0 * t)
                        } else {
                            0.0
                        }

                        val mixed = (melodySample * 0.75 + droneSample + percussion)
                            .coerceIn(-0.95, 0.95)
                        pcm[i] = (mixed * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
                        if (progressInNote > 0.999) break
                    }

                    phaseGlobal += durationSec
                    track.write(pcm, 0, pcm.size)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Synth playback error", e)
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
                _state.value = SynthPlaybackState(isPlaying = false)
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        _state.value = SynthPlaybackState(isPlaying = false)
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private fun noteToFrequency(noteName: String): Double {
        val clean = noteName.trim().uppercase()
        if (clean == "R" || clean == "REST" || clean == "-" || clean.isEmpty()) return 0.0

        val regex = Regex("^([A-G])([#B]?)(-?\\d)$")
        val match = regex.matchEntire(clean) ?: return 440.0
        val letter = match.groupValues[1]
        val accidental = match.groupValues[2]
        val octave = match.groupValues[3].toIntOrNull() ?: 4

        val semitoneBase = when (letter) {
            "C" -> 0
            "D" -> 2
            "E" -> 4
            "F" -> 5
            "G" -> 7
            "A" -> 9
            "B" -> 11
            else -> 9
        }
        val accidentalOffset = when (accidental) {
            "#" -> 1
            "B" -> -1
            else -> 0
        }
        val midi = (octave + 1) * 12 + semitoneBase + accidentalOffset
        return 440.0 * 2.0.pow((midi - 69) / 12.0)
    }
}
