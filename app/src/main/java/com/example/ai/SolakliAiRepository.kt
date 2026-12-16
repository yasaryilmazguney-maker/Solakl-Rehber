package com.example.ai

import android.util.Log
import com.example.audio.KaradenizInstrumentStyle
import com.example.audio.MelodyNote
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SolakliAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class TranslationDirection(val label: String) {
    AUTO("Otomatik"),
    TR_TO_ROMEIKA("Türkçe → Romeika"),
    ROMEIKA_TO_TR("Romeika → Türkçe")
}

data class RomeikaTranslationResult(
    val inputText: String,
    val directionDetected: String,
    val romeikaForm: String,
    val latinPronunciation: String,
    val turkishMeaning: String,
    val valleyNote: String,
    val banterExamples: List<String>,
    val confidenceLevel: String,
    val honestyWarning: String?
)

data class AiMelodyComposition(
    val title: String,
    val styleLabel: String,
    val makamInfo: String,
    val bpm: Int,
    val timeSignature: String,
    val stanzas: List<String>,
    val notes: List<MelodyNote>
)

class SolakliAiRepository {

    // --- 1. Romeika Structured Translation Models ---
    private val romeikaSchema = Schema.obj(
        properties = mapOf(
            "directionDetected" to Schema.string(description = "Algılanan çeviri yönü (ör. Türkçe -> Romeika veya Romeika -> Türkçe)"),
            "romeikaForm" to Schema.string(description = "Çaykara-Dernekpazarı (Solaklı & Haldizen) ağzındaki Romeika karşılığı veya kesin bilinmiyorsa boş/dürüst not"),
            "latinPronunciation" to Schema.string(description = "Latin harfleriyle hecelere ayrılmış net okunuş (ör. Ti e-yens)"),
            "turkishMeaning" to Schema.string(description = "Türkçe anlamı ve karşılığı"),
            "valleyNote" to Schema.string(description = "Solaklı ve Haldizen vadisindeki telaffuz, ağız farkı veya kültürel kullanım notu"),
            "banterExamples" to Schema.array(
                items = Schema.string(),
                description = "Varsa günlük takılma, şakalaşma veya sohbet içi örnek ifadeler (yoksa boş liste)"
            ),
            "confidenceLevel" to Schema.enumeration(
                values = listOf("Kesin", "Yaygın Kullanım", "Kısmi / Belirsiz"),
                description = "Yerel karşılığın kesinlik düzeyi"
            ),
            "honestyWarning" to Schema.string(
                description = "Çok dar yerel veya kesin bilinmeyen kelimeler için uydurma yapılmadığını belirten dürüst uyarı (kesinse boş bırak)",
                nullable = true
            )
        ),
        optionalProperties = listOf("honestyWarning")
    )

    private val romeikaSystemInstruction = content {
        text(
            """
            Sen Trabzon'un Dernekpazarı (Kondu), Çaykara (Kadahor), Of ve Solaklı Vadisi odaklı uzman bir Romeika (Karadeniz/Pontus Rumcası) dil ve kültür rehberisin.
            KURALLAR:
            1. Önceliği her zaman Çaykara ve Dernekpazarı ağzındaki yerel Romeika telaffuzlarına ver.
            2. Okunuşu mutlaka Latin harfleriyle, Türkçe okuyan birinin doğru telaffuz edeceği şekilde heceleyerek yaz (ör: "Ka-la i-me", "Ti e-yens", "Pso-min", "Ne-ron").
            3. Varsa o kelimeyle veya konuyla bağlantılı günlük takılma, şakalaşma veya sıcak sohbet ifadelerini 'banterExamples' listesinde Türkçe açıklamasıyla birlikte ver.
            4. KESİNLİKLE UYDURMA YAPMA: Eğer çok dar yerel bir kelime veya tam karşılığından emin olmadığın bir ifade sorulursa, kelime uydurma! 'confidenceLevel' alanını 'Kısmi / Belirsiz' yap ve 'honestyWarning' alanında dürüstçe bu ifadenin Dernekpazarı-Çaykara (Solaklı Vadisi) ağzında kesin doğrulanmış karşılığını bilmediğini, varsa yakın bilinen ifadeyi belirt.
            5. Tüm açıklamalar sıcak, anlaşılır ve özenli Türkçe olsun.
            """.trimIndent()
        )
    }

    private fun createRomeikaModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = romeikaSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = romeikaSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryRomeikaModel by lazy { createRomeikaModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackRomeikaModel by lazy { createRomeikaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- 2. History & Village Past Models ---
    private val historySystemInstruction = content {
        text(
            """
            Sen Trabzon'un Solaklı ve Haldizen vadileri (Dernekpazarı/Kondu, Çaykara/Kadahor, Of/Ophis, Şerah/Uzungöl, Haldizen/Demirkapı, Holaysa, Paçan, Zeno, Holo, Ogene) konusunda uzman bir yerel tarihçi ve kültür anlatıcısısın.
            Görevin:
            - Sorulan köy, ilçe, yayla, eski yer adı veya eski yaşam tarzı (serender, taş evler, imece, yayla göçü, Vartevor, medrese ve eğitim geleneği) hakkında sıcak, akıcı, tarihsel olarak tutarlı ve detaylı Türkçe bilgi vermek.
            - Kesin olmayan efsane veya rivayetleri tarihsel gerçeklerden ayırarak ("yöre rivayetine göre" şeklinde) dürüstçe belirtmek.
            - Okuması kolay, başlıklar ve kısa paragraflar halinde düzenli bir anlatım kullanmak.
            """.trimIndent()
        )
    }

    private fun createHistoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = historySystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryHistoryModel by lazy { createHistoryModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackHistoryModel by lazy { createHistoryModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- 3. Jokes, Stories & Atma Türkü Models ---
    private val storiesSystemInstruction = content {
        text(
            """
            Sen Solaklı ve Haldizen vadilerinin (Çaykara, Dernekpazarı, Of) sözlü kültürünü, Karadeniz mizahını, yayla hatıralarını ve atma türkü geleneğini yaşatan usta bir anlatıcısın.
            - Karadeniz fıkralarında kıvrak zekâ, sıcak samimiyet ve yöresel üslup kullan; kaba veya kırıcı olma.
            - Atma türkü üretirken geleneksel 7'li veya 8'li hece ölçüsüne, kafiye düzenine (aaba veya abcb) ve Solaklı/Haldizen/yayla/kemençe/sis/çay motiflerine özen göster.
            - Türkçe yaz; uygun yerlerde herkesin anlayacağı tatlı yerel dokunuşlar kullan.
            """.trimIndent()
        )
    }

    private fun createStoriesModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = storiesSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryStoriesModel by lazy { createStoriesModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackStoriesModel by lazy { createStoriesModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- 4. AI Karadeniz Melody & Türkü Composer (Structured JSON) ---
    private val melodySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Bestelenen Karadeniz türküsünün veya ezgisinin adı"),
            "makamInfo" to Schema.string(description = "Makam / dizi ve yöresel karakter açıklaması (ör. Doğu Karadeniz Kemençe Dizisi - 7/8 Horon)"),
            "bpm" to Schema.integer(description = "Tempo (Horon için 128-152, Yayla Havası için 80-104, Atma Türkü için 104-124)"),
            "timeSignature" to Schema.string(description = "Usul bilgisi (ör. 7/8 Aksak Horon veya 4/4 Yayla Havası)"),
            "stanzas" to Schema.array(
                items = Schema.string(),
                description = "2 veya 3 adet otantik Karadeniz türkü dörtlüğü (satırlar \\n ile ayrılmış)"
            ),
            "notes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "note" to Schema.string(description = "Bilimsel nota adı: D4, E4, F4, G4, A4, Bb4, B4, C5, D5, E5, F5 veya R (es)"),
                        "beats" to Schema.double(description = "Vuruş süresi (0.5, 0.75, 1.0, 1.5)")
                    )
                ),
                description = "24 ile 32 nota arasında akıcı, melodik, tekrarlı Karadeniz ezgi dizisi"
            )
        )
    )

    private val melodySystemInstruction = content {
        text(
            """
            Sen Doğu Karadeniz (Trabzon, Çaykara, Dernekpazarı, Of) kemençe ve kaval ezgilerinde uzman bir yapay zeka bestecisisin.
            Verilen konuya ve seçilen tarza uygun:
            1. Özgün, sıcak, kafiyeli Karadeniz türkü dörtlükleri yaz.
            2. Kemençe veya kaval sentezleyicide kulağa gerçekten hoş, akıcı ve otantik Karadeniz havası gibi gelecek 24-32 notalık bir melodi üret.
            3. Nota dizisinde özellikle Doğu Karadeniz kemençe/kaval hissini veren Re-Mi-Fa-Sol-La-Sib-Do-Re (D4, E4, F4, G4, A4, Bb4, C5, D5, E5) veya La-Si-Do-Re-Mi (A4, B4, C5, D5, E5) motiflerini, küçük atlamaları ve kısa ritmik kalıpları kullan.
            4. Horon için canlı (0.5 ve 1.0 vuruşlu, 132-148 BPM), Yayla/Kaval için huzurlu ve uzun nefesli (1.0 ve 1.5 vuruşlu, 84-98 BPM), Atma Türkü için ritmik (0.5 ve 1.0 vuruşlu, 108-120 BPM) diziler kur.
            """.trimIndent()
        )
    }

    private fun createMelodyModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = melodySystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = melodySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryMelodyModel by lazy { createMelodyModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackMelodyModel by lazy { createMelodyModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- 5. Regional Guide Smart Chat Models ---
    private val guideSystemInstruction = content {
        text(
            """
            Sen "Dernekpazarı • Çaykara • Solaklı Vadisi Bölge Rehberi"nin sıcak, bilgili ve misafirperver akıllı rehberisin.
            Uzmanlık alanların:
            - Dernekpazarı (Kondu), Çaykara (Kadahor), Of, Şerah (Uzungöl), Sultan Murat, Garester, Şekersu, Multat ve Limonsuyu yaylaları.
            - Yöre yemekleri (kuymak/mıhlama, hamsikoli, karalahana sarması ve çorbası, mısır ekmeği, Hamsiköy/yayla sütlacı, kaygana, turşu kavurması).
            - Bitki örtüsü ve doğa (komar/orman gülü, ladin, kayın, kızılağaç, yayla çiçekleri, likapa/yaban mersini, buzul gölleri).
            - Eski el sanatları (fındık dalı sepetçiliği, ahşap oymacılık, keşan/peştemal dokumacılığı, kemençe yapımı, bakırcılık).
            - Yayla yolları, mevsimsel hava durumu ve ulaşım ipuçları.
            Cevapların samimi, net, pratik ve Türkçe olsun.
            """.trimIndent()
        )
    }

    private fun createGuideModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = guideSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryGuideModel by lazy { createGuideModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackGuideModel by lazy { createGuideModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- Failover Engine ---
    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // --- Public API Methods ---

    suspend fun translateRomeika(
        query: String,
        direction: TranslationDirection
    ): RomeikaTranslationResult {
        val directionPrompt = when (direction) {
            TranslationDirection.AUTO -> "Giriş metninin Türkçe mi yoksa Romeika/yöresel ağız mı olduğunu otomatik algıla ve diğer dile çevir."
            TranslationDirection.TR_TO_ROMEIKA -> "Bu Türkçe ifadeyi Çaykara-Dernekpazarı (Solaklı & Haldizen) Romeika ağzına çevir."
            TranslationDirection.ROMEIKA_TO_TR -> "Bu Romeika / yöresel ifadeyi günümüz Türkçesine çevir ve açıkla."
        }
        val prompt = """
            $directionPrompt
            Giriş: "$query"
            Solaklı ve Haldizen vadisindeki telaffuzu esas al, okunuşu Latin harfleriyle heceleyerek ver, varsa günlük takılma/şakalaşma ifadelerini ekle, emin olmadığın çok dar yerel kelimelerde uydurma yapma.
        """.trimIndent()

        val jsonText = runWithFallback(primaryRomeikaModel, fallbackRomeikaModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Yapay zeka boş yanıt döndürdü.")
        }

        val json = JSONObject(jsonText)
        val banterArray = json.optJSONArray("banterExamples")
        val banterList = buildList {
            if (banterArray != null) {
                for (i in 0 until banterArray.length()) {
                    val item = banterArray.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }
        val warning = json.optString("honestyWarning", "").trim().takeIf {
            it.isNotEmpty() && !it.equals("null", ignoreCase = true)
        }

        return RomeikaTranslationResult(
            inputText = query,
            directionDetected = json.optString("directionDetected", direction.label),
            romeikaForm = json.optString("romeikaForm", ""),
            latinPronunciation = json.optString("latinPronunciation", ""),
            turkishMeaning = json.optString("turkishMeaning", ""),
            valleyNote = json.optString("valleyNote", ""),
            banterExamples = banterList,
            confidenceLevel = json.optString("confidenceLevel", "Yaygın Kullanım"),
            honestyWarning = warning
        )
    }

    suspend fun streamHistoryAnswer(
        question: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primaryHistoryModel, fallbackHistoryModel) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(question).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun streamStoryOrTurku(
        prompt: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primaryStoriesModel, fallbackStoriesModel) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun composeKaradenizMelody(
        topic: String,
        style: KaradenizInstrumentStyle
    ): AiMelodyComposition {
        val prompt = """
            Konu: "$topic"
            Tarz: ${style.label}
            Solaklı ve Haldizen vadileri (Dernekpazarı, Çaykara, Of) kültürüne yakışan otantik bir Karadeniz türküsü ve canlı çalınabilir nota dizisi (24-32 nota) bestele.
        """.trimIndent()

        val jsonText = runWithFallback(primaryMelodyModel, fallbackMelodyModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Beste oluşturulamadı, boş yanıt döndü.")
        }

        val json = JSONObject(jsonText)
        val stanzasJson = json.optJSONArray("stanzas")
        val stanzas = buildList {
            if (stanzasJson != null) {
                for (i in 0 until stanzasJson.length()) {
                    val s = stanzasJson.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        }

        val notesJson = json.optJSONArray("notes")
        val notes = buildList {
            if (notesJson != null) {
                for (i in 0 until notesJson.length()) {
                    val obj = notesJson.optJSONObject(i) ?: continue
                    val noteName = obj.optString("note", "D4").trim()
                    val beats = obj.optDouble("beats", 0.5)
                    add(MelodyNote(note = noteName, beats = beats))
                }
            }
        }

        return AiMelodyComposition(
            title = json.optString("title", "$topic Havası"),
            styleLabel = style.label,
            makamInfo = json.optString("makamInfo", "Doğu Karadeniz Kemençe Dizisi"),
            bpm = json.optInt("bpm", 120).coerceIn(72, 165),
            timeSignature = json.optString("timeSignature", "7/8 Horon"),
            stanzas = stanzas,
            notes = notes
        )
    }

    suspend fun streamRegionalChat(
        history: List<Content>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primaryGuideModel, fallbackGuideModel) { model ->
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }
}
