package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMelodyComposition
import com.example.ai.RomeikaTranslationResult
import com.example.ai.SolakliAiRepository
import com.example.ai.TranslationDirection
import com.example.audio.KaradenizInstrumentStyle
import com.example.audio.KaradenizSynthEngine
import com.example.audio.RomeikaVoiceEngine
import com.example.audio.SynthPlaybackState
import com.example.audio.VoicePlaybackState
import com.example.data.CommunityPreferences
import com.example.data.SolakliCulturalData
import com.example.data.YaylaLocation
import com.example.ui.components.TextStreamState
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "SolakliViewModel"

enum class SolakliTab(val route: String, val label: String) {
    DICTIONARY("dictionary", "Sözlük"),
    HISTORY("history", "Tarih"),
    STORIES("stories", "Hikaye & Ezgi"),
    GUIDE("guide", "Rehber")
}

sealed interface RomeikaUiState {
    data object Idle : RomeikaUiState
    data object Loading : RomeikaUiState
    data class Success(val result: RomeikaTranslationResult) : RomeikaUiState
    data class Error(val message: String) : RomeikaUiState
}

sealed interface MelodyUiState {
    data object Idle : MelodyUiState
    data object Loading : MelodyUiState
    data class Success(val composition: AiMelodyComposition) : MelodyUiState
    data class Error(val message: String) : MelodyUiState
}

enum class FolkloreCreationType(val label: String, val hint: String) {
    ATMA_TURKU("Atma Türkü", "Ör: Solaklı sisi, Kondu pazarı, gurbet..."),
    FIKRA("Karadeniz Fıkrası", "Ör: Yayla yolu, çay tarlası, kemençe..."),
    YAYLA_ANISI("Yayla Hikayesi", "Ör: Eski yayla göçü, serender, imece...")
}

data class RegionalChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

class SolakliViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = SolakliAiRepository()
    private val voiceEngine = RomeikaVoiceEngine(application)
    private val synthEngine = KaradenizSynthEngine()
    private val communityPrefs = CommunityPreferences(application)

    // --- Navigation State (Entrance Showcase + 4 Main Tabs) ---
    private val _showEntranceShowcase = MutableStateFlow(true)
    val showEntranceShowcase: StateFlow<Boolean> = _showEntranceShowcase.asStateFlow()

    private val _selectedTab = MutableStateFlow(SolakliTab.DICTIONARY)
    val selectedTab: StateFlow<SolakliTab> = _selectedTab.asStateFlow()

    fun openTab(tab: SolakliTab) {
        _selectedTab.value = tab
        _showEntranceShowcase.value = false
    }

    fun openEntranceShowcase() {
        _showEntranceShowcase.value = true
    }

    // --- Audio Engines State ---
    val voiceState: StateFlow<VoicePlaybackState> = voiceEngine.state
    val synthState: StateFlow<SynthPlaybackState> = synthEngine.state

    fun speakRomeika(label: String, phoneticText: String, slow: Boolean = false) {
        synthEngine.stop()
        voiceEngine.speakRomeika(label, phoneticText, slow)
    }

    fun stopVoice() {
        voiceEngine.stop()
    }

    // --- TAB 1: Romeika & Yöresel Sözlük ---
    private val _romeikaQuery = MutableStateFlow("")
    val romeikaQuery: StateFlow<String> = _romeikaQuery.asStateFlow()

    private val _translationDirection = MutableStateFlow(TranslationDirection.AUTO)
    val translationDirection: StateFlow<TranslationDirection> = _translationDirection.asStateFlow()

    private val _romeikaState = MutableStateFlow<RomeikaUiState>(RomeikaUiState.Idle)
    val romeikaState: StateFlow<RomeikaUiState> = _romeikaState.asStateFlow()

    private val _selectedGlossaryCategory = MutableStateFlow("Tümü")
    val selectedGlossaryCategory: StateFlow<String> = _selectedGlossaryCategory.asStateFlow()

    private var romeikaJob: Job? = null

    fun updateRomeikaQuery(value: String) {
        _romeikaQuery.value = value
    }

    fun updateTranslationDirection(direction: TranslationDirection) {
        _translationDirection.value = direction
    }

    fun selectGlossaryCategory(category: String) {
        _selectedGlossaryCategory.value = category
    }

    fun translateRomeika(customQuery: String? = null) {
        val text = (customQuery ?: _romeikaQuery.value).trim()
        if (text.isEmpty()) return
        if (customQuery != null) {
            _romeikaQuery.value = text
        }

        romeikaJob?.cancel()
        romeikaJob = viewModelScope.launch {
            _romeikaState.value = RomeikaUiState.Loading
            try {
                val result = aiRepository.translateRomeika(text, _translationDirection.value)
                _romeikaState.value = RomeikaUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Romeika translation timed out", e)
                _romeikaState.value = RomeikaUiState.Error(
                    "Çeviri zaman aşımına uğradı. Lütfen tekrar deneyin."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Romeika translation failed", e)
                _romeikaState.value = RomeikaUiState.Error(
                    e.localizedMessage ?: "Çeviri sırasında bir hata oluştu."
                )
            }
        }
    }

    // --- TAB 2: Tarih & Köy Geçmişi ---
    private val _selectedYayla = MutableStateFlow(SolakliCulturalData.yaylaLocations.first())
    val selectedYayla: StateFlow<YaylaLocation> = _selectedYayla.asStateFlow()

    private val _historyQuestion = MutableStateFlow("")
    val historyQuestion: StateFlow<String> = _historyQuestion.asStateFlow()

    private val _activeHistoryTitle = MutableStateFlow("Dernekpazarı & Çaykara Tarihi")
    val activeHistoryTitle: StateFlow<String> = _activeHistoryTitle.asStateFlow()

    private val _historyStreamState = MutableStateFlow<TextStreamState>(TextStreamState.Idle)
    val historyStreamState: StateFlow<TextStreamState> = _historyStreamState.asStateFlow()

    private var lastHistoryPrompt: String? = null
    private var historyJob: Job? = null

    fun selectYayla(yayla: YaylaLocation) {
        _selectedYayla.value = yayla
    }

    fun updateHistoryQuestion(q: String) {
        _historyQuestion.value = q
    }

    fun askHistoryQuestion(title: String, prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        lastHistoryPrompt = trimmed
        _activeHistoryTitle.value = title

        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            _historyStreamState.value = TextStreamState.Loading
            try {
                val fullText = aiRepository.streamHistoryAnswer(trimmed) { partial ->
                    _historyStreamState.value = TextStreamState.Streaming(partial)
                }
                if (fullText.isNotBlank()) {
                    _historyStreamState.value = TextStreamState.Success(fullText)
                } else {
                    _historyStreamState.value = TextStreamState.Error("Yapay zeka boş yanıt döndürdü.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "History streaming timed out", e)
                _historyStreamState.value = TextStreamState.Error(
                    "Tarih yanıtı zaman aşımına uğradı. Lütfen tekrar deneyin."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "History streaming failed", e)
                _historyStreamState.value = TextStreamState.Error(
                    e.localizedMessage ?: "Tarih bilgisi alınırken bir hata oluştu."
                )
            }
        }
    }

    fun retryHistory() {
        val prompt = lastHistoryPrompt ?: return
        askHistoryQuestion(_activeHistoryTitle.value, prompt)
    }

    // --- TAB 3: Fıkralar, Hikayeler & AI Ezgi Stüdyosu ---
    private val _folkloreTopic = MutableStateFlow("")
    val folkloreTopic: StateFlow<String> = _folkloreTopic.asStateFlow()

    private val _folkloreType = MutableStateFlow(FolkloreCreationType.ATMA_TURKU)
    val folkloreType: StateFlow<FolkloreCreationType> = _folkloreType.asStateFlow()

    private val _folkloreStreamState = MutableStateFlow<TextStreamState>(TextStreamState.Idle)
    val folkloreStreamState: StateFlow<TextStreamState> = _folkloreStreamState.asStateFlow()

    private val _melodyTopic = MutableStateFlow("Solaklı Vadisi ve Kemençe")
    val melodyTopic: StateFlow<String> = _melodyTopic.asStateFlow()

    private val _melodyStyle = MutableStateFlow(KaradenizInstrumentStyle.HORON_KEMENCE)
    val melodyStyle: StateFlow<KaradenizInstrumentStyle> = _melodyStyle.asStateFlow()

    private val _melodyState = MutableStateFlow<MelodyUiState>(MelodyUiState.Idle)
    val melodyState: StateFlow<MelodyUiState> = _melodyState.asStateFlow()

    private var folkloreJob: Job? = null
    private var melodyJob: Job? = null
    private var lastFolklorePrompt: String? = null

    fun updateFolkloreTopic(topic: String) {
        _folkloreTopic.value = topic
    }

    fun selectFolkloreType(type: FolkloreCreationType) {
        _folkloreType.value = type
    }

    fun generateFolklore(customTopic: String? = null) {
        val topic = (customTopic ?: _folkloreTopic.value).trim().ifEmpty { "Solaklı Vadisi ve yayla özlemi" }
        if (customTopic != null) _folkloreTopic.value = customTopic
        val type = _folkloreType.value

        val prompt = when (type) {
            FolkloreCreationType.ATMA_TURKU ->
                "Konu: \"$topic\". Dernekpazarı, Çaykara ve Solaklı Vadisi ruhuna uygun, 7'li veya 8'li hece ölçüsüyle, kafiyeli ve sıcak 2 adet özgün Karadeniz atma türkü dörtlüğü yaz."
            FolkloreCreationType.FIKRA ->
                "Konu: \"$topic\". Dernekpazarı, Çaykara ve Of kültürüne uygun, kıvrak zekâlı, samimi ve gülümseten özgün bir Karadeniz fıkrası anlat."
            FolkloreCreationType.YAYLA_ANISI ->
                "Konu: \"$topic\". Dernekpazarı, Çaykara, Sultan Murat ve Solaklı Vadisi'ndeki eski yayla günlerinden ilham alan, sıcak ve nostaljik kısa bir yöre hikayesi anlat."
        }
        lastFolklorePrompt = prompt

        folkloreJob?.cancel()
        folkloreJob = viewModelScope.launch {
            _folkloreStreamState.value = TextStreamState.Loading
            try {
                val fullText = aiRepository.streamStoryOrTurku(prompt) { partial ->
                    _folkloreStreamState.value = TextStreamState.Streaming(partial)
                }
                if (fullText.isNotBlank()) {
                    _folkloreStreamState.value = TextStreamState.Success(fullText)
                } else {
                    _folkloreStreamState.value = TextStreamState.Error("Yapay zeka boş yanıt döndürdü.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Folklore generation timed out", e)
                _folkloreStreamState.value = TextStreamState.Error("Üretim zaman aşımına uğradı. Tekrar deneyin.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Folklore generation failed", e)
                _folkloreStreamState.value = TextStreamState.Error(
                    e.localizedMessage ?: "İçerik üretilirken hata oluştu."
                )
            }
        }
    }

    fun retryFolklore() {
        val prompt = lastFolklorePrompt ?: return
        folkloreJob?.cancel()
        folkloreJob = viewModelScope.launch {
            _folkloreStreamState.value = TextStreamState.Loading
            try {
                val fullText = aiRepository.streamStoryOrTurku(prompt) { partial ->
                    _folkloreStreamState.value = TextStreamState.Streaming(partial)
                }
                _folkloreStreamState.value = if (fullText.isNotBlank()) {
                    TextStreamState.Success(fullText)
                } else {
                    TextStreamState.Error("Yapay zeka boş yanıt döndürdü.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _folkloreStreamState.value = TextStreamState.Error(e.localizedMessage ?: "Hata oluştu.")
            }
        }
    }

    fun updateMelodyTopic(topic: String) {
        _melodyTopic.value = topic
    }

    fun selectMelodyStyle(style: KaradenizInstrumentStyle) {
        _melodyStyle.value = style
    }

    fun composeAiMelody() {
        val topic = _melodyTopic.value.trim().ifEmpty { "Dernekpazarı, Çaykara ve Solaklı Vadisi" }
        val style = _melodyStyle.value
        synthEngine.stop()

        melodyJob?.cancel()
        melodyJob = viewModelScope.launch {
            _melodyState.value = MelodyUiState.Loading
            try {
                val composition = aiRepository.composeKaradenizMelody(topic, style)
                _melodyState.value = MelodyUiState.Success(composition)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Melody composition timed out", e)
                _melodyState.value = MelodyUiState.Error("Ezgi besteleme zaman aşımına uğradı. Lütfen tekrar deneyin.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Melody composition failed", e)
                _melodyState.value = MelodyUiState.Error(
                    e.localizedMessage ?: "Ezgi bestelenirken bir hata oluştu."
                )
            }
        }
    }

    fun toggleMelodyPlayback(composition: AiMelodyComposition) {
        if (synthState.value.isPlaying) {
            synthEngine.stop()
        } else {
            voiceEngine.stop()
            synthEngine.playMelody(
                notes = composition.notes,
                bpm = composition.bpm,
                style = _melodyStyle.value
            )
        }
    }

    fun stopMelodyPlayback() {
        synthEngine.stop()
    }

    // --- TAB 4: Bölge Rehberi & Muhabbet ---
    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            RegionalChatMessage(
                isUser = false,
                text = "Hoş geldin hemşerim! Dernekpazarı, Çaykara ve Solaklı Vadisi'nin yöre yemeklerinden (kuymak, hamsikoli, mısır ekmeği) komar çiçekli bitki örtüsüne, yayla yollarından eski sepetçilik ve ahşap sanatlarına kadar dilediğini sorabilirsin."
            )
        )
    )
    val chatMessages: StateFlow<List<RegionalChatMessage>> = _chatMessages.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val geminiHistory = mutableListOf<Content>()
    private var chatJob: Job? = null

    val communityRoomUrl: StateFlow<String> = communityPrefs.communityRoomUrl.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ""
    )

    val communityRoomLabel: StateFlow<String> = communityPrefs.communityRoomLabel.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ""
    )

    fun updateChatInput(text: String) {
        _chatInput.value = text
    }

    fun sendRegionalChatMessage(customMessage: String? = null) {
        val messageText = (customMessage ?: _chatInput.value).trim()
        if (messageText.isEmpty() || _isChatSending.value) return

        if (customMessage == null) _chatInput.value = ""
        _chatError.value = null

        val userMsg = RegionalChatMessage(isUser = true, text = messageText)
        val botPlaceholderId = UUID.randomUUID().toString()
        val botPlaceholder = RegionalChatMessage(
            id = botPlaceholderId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _chatMessages.value = _chatMessages.value + userMsg + botPlaceholder
        _isChatSending.value = true

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                val reply = aiRepository.streamRegionalChat(
                    history = geminiHistory.toList(),
                    userMessage = messageText
                ) { partial ->
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == botPlaceholderId) {
                            msg.copy(text = partial, isStreaming = true)
                        } else {
                            msg
                        }
                    }
                }

                if (reply.isNotBlank()) {
                    geminiHistory.add(content("user") { text(messageText) })
                    geminiHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == botPlaceholderId) {
                            msg.copy(text = reply, isStreaming = false)
                        } else {
                            msg
                        }
                    }
                } else {
                    _chatMessages.value = _chatMessages.value.filterNot { it.id == botPlaceholderId }
                    _chatError.value = "Rehberden yanıt alınamadı. Lütfen tekrar deneyin."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Regional chat timed out", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == botPlaceholderId }
                _chatError.value = "Yanıt zaman aşımına uğradı. Lütfen tekrar gönderin."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regional chat failed", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == botPlaceholderId }
                _chatError.value = e.localizedMessage ?: "Sohbet yanıtı alınırken bir hata oluştu."
            } finally {
                _isChatSending.value = false
            }
        }
    }

    fun clearRegionalChat() {
        chatJob?.cancel()
        geminiHistory.clear()
        _isChatSending.value = false
        _chatError.value = null
        _chatMessages.value = listOf(
            RegionalChatMessage(
                isUser = false,
                text = "Sohbet temizlendi. Dernekpazarı, Çaykara ve Solaklı Vadisi hakkında yeni bir soru sorabilirsin!"
            )
        )
    }

    fun saveCommunityRoom(url: String, label: String) {
        viewModelScope.launch {
            communityPrefs.saveCommunityRoom(url, label)
        }
    }

    fun clearCommunityRoom() {
        viewModelScope.launch {
            communityPrefs.clearCommunityRoom()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
        synthEngine.release()
    }
}
