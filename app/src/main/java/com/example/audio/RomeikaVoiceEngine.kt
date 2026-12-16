package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "RomeikaVoiceEngine"

data class VoicePlaybackState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeLabel: String? = null,
    val slowMode: Boolean = false,
    val statusNote: String? = null
)

/**
 * Regional accent voice synthesizer for Romeika (Solaklı & Haldizen) pronunciation.
 * Combines Android TextToSpeech (tuned for Turkish Latin phonetic cadence) with
 * an acoustic AudioTrack syllable cue so pronunciations feel tactile and responsive.
 */
class RomeikaVoiceEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null

    private val _state = MutableStateFlow(VoicePlaybackState())
    val state: StateFlow<VoicePlaybackState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            _state.value = _state.value.copy(
                isReady = false,
                statusNote = "Ses motoru başlatılamadı."
            )
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _state.value = _state.value.copy(
                isReady = false,
                statusNote = "Cihazda sesli okuma (TTS) motoru bulunamadı."
            )
            return
        }

        val engine = tts ?: return
        val turkishLocale = Locale("tr", "TR")
        val trResult = engine.setLanguage(turkishLocale)
        val localeNote = if (trResult == TextToSpeech.LANG_MISSING_DATA ||
            trResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.setLanguage(Locale.getDefault())
            "Türkçe ses paketi eksik; varsayılan ses kullanılıyor."
        } else {
            null
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = true)
            }

            override fun onDone(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false, activeLabel = null)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false, activeLabel = null)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _state.value = _state.value.copy(isSpeaking = false, activeLabel = null)
            }
        })

        _state.value = _state.value.copy(isReady = true, statusNote = localeNote)
    }

    /**
     * Speaks the Romeika expression using its Latin phonetic breakdown tailored
     * for Çaykara-Dernekpazarı regional intonation.
     */
    fun speakRomeika(displayLabel: String, phoneticText: String, slow: Boolean = false) {
        val cleaned = buildRegionalPhoneticText(phoneticText, slow)
        if (cleaned.isBlank()) return

        playWarmAccentCue(slow)

        val engine = tts
        if (engine == null || !_state.value.isReady) {
            _state.value = _state.value.copy(
                statusNote = "Ses sentezi hazırlanıyor, lütfen tekrar deneyin."
            )
            return
        }

        // Tuned cadence for warm Black Sea / Romeika inflection
        engine.setPitch(if (slow) 1.02f else 1.06f)
        engine.setSpeechRate(if (slow) 0.62f else 0.88f)

        _state.value = _state.value.copy(
            isSpeaking = true,
            activeLabel = displayLabel,
            slowMode = slow
        )

        val utteranceId = UUID.randomUUID().toString()
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(isSpeaking = false, activeLabel = null)
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }

    private fun buildRegionalPhoneticText(raw: String, slow: Boolean): String {
        val normalized = raw
            .replace("/", ", ")
            .replace("(", " ")
            .replace(")", " ")
            .trim()
        return if (slow) {
            // Preserve syllable pauses for slow learning pronunciation
            normalized.replace("-", ", ")
        } else {
            // Smooth flow for natural Çaykara-Dernekpazarı accent rhythm
            normalized.replace("-", "")
        }
    }

    /**
     * Plays a brief, gentle wooden kemençe pizzicato accent cue via AudioTrack
     * before reading the Romeika word aloud.
     */
    private fun playWarmAccentCue(slow: Boolean) {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationSec = 0.14
                val numSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(numSamples)
                val baseFreq = if (slow) 392.0 else 440.0 // G4 or A4
                val fifthFreq = baseFreq * 1.498 // Traditional Karadeniz 5th resonance

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 22.0) * (1.0 - exp(-t * 220.0))
                    val wave = 0.65 * sin(2.0 * PI * baseFreq * t) +
                        0.25 * sin(2.0 * PI * fifthFreq * t) +
                        0.10 * sin(2.0 * PI * baseFreq * 2.0 * t)
                    buffer[i] = (wave * env * 6500.0).toInt().coerceIn(-32767, 32767).toShort()
                }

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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay(180L)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.w(TAG, "Optional acoustic cue skipped", e)
            }
        }
    }
}
